/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.association

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * ONNX Runtime 推理器（官方 Java API，ai.onnxruntime）。
 *
 * 替代 rime 上游未接入构建链的 native 封装（onnx_env.cc / onnx_jni.cc），
 * 在 Kotlin 中逐行复刻其推理与后处理逻辑：
 *  - 输入 input_ids [1, seq] int64，输出 logits [1, seq, vocab] float
 *  - 取末位 logits，跳过前 4 个特殊 id，topK 排序，id→word
 *  - 输入上下文截到最后 64（含 BOS），与 NativeOnnxEngine 对齐
 *
 * 推理串行化（Mutex），与原生版 g_onnx_mutex 一致；全部在后台协程调用。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）ONNX 推理器
 *  2026-12-15  修复 P1：切换模型先释放旧 session 再加载；SessionOptions 用 use 关闭
 */
class OnnxPredictor {
    private val mutex = Mutex()
    private val tokenizer = OnnxTokenizer()
    private var session: OrtSession? = null
    private var loadedModelPath: String? = null

    @Volatile
    var ready: Boolean = false
        private set

    suspend fun load(modelDir: File): Boolean = mutex.withLock {
        val path = modelDir.absolutePath
        if (ready && loadedModelPath == path) return@withLock true
        if (ready) releaseLocked() // 切换模型：先释放旧 session
        val modelFile = File(modelDir, MODEL_NAME)
        val vocabFile = File(modelDir, VOCAB_NAME)
        if (!modelFile.isFile || !vocabFile.isFile) {
            Log.w(TAG, "model/vocab missing in $modelDir")
            return@withLock false
        }
        try {
            if (!tokenizer.load(vocabFile.readText(Charsets.UTF_8))) {
                return@withLock false
            }
            val env = OrtEnvironment.getEnvironment()
            val s = OrtSession.SessionOptions().use { opts ->
                opts.setIntraOpNumThreads(2)
                env.createSession(modelFile.absolutePath, opts)
            }
            session = s
            ready = true
            loadedModelPath = path
            Log.i(TAG, "ONNX session loaded: ${modelFile.name}, vocab=${tokenizer.vocabSize()}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "load session failed", e)
            releaseLocked()
            false
        }
    }

    /**
     * 预测 topK 候选。任何异常均静默返回空（由上层降级）。
     */
    suspend fun predict(text: String, topK: Int): List<AssociationCandidate> = mutex.withLock {
        val s = session
        if (!ready || s == null || text.isBlank() || topK <= 0) {
            return@withLock emptyList()
        }
        try {
            val trimmed = if (text.length > MAX_CTX) text.takeLast(MAX_CTX) else text
            var ids = tokenizer.encode(trimmed)
            if (ids.size > MAX_CTX) {
                // 保留 BOS + 最后 MAX_CTX-1 个 token，与 NativeOnnxEngine 对齐
                ids = longArrayOf(ids.first()) + ids.takeLast(MAX_CTX - 1).toLongArray()
            }
            if (ids.isEmpty()) return@withLock emptyList()

            val env = OrtEnvironment.getEnvironment()
            val input = OnnxTensor.createTensor(env, arrayOf(ids))
            input.use { tensor ->
                s.run(mapOf(INPUT_NAME to tensor)).use { result ->
                    // Result.get(String) 返回 Optional<OnnxValue>，用 orElse(null) 解包
                    val outValue = result.get(OUTPUT_NAME).orElse(null) ?: return@withLock emptyList()
                    // OnnxValue.getValue() 抛出 OrtException 并返回泛型 Object，显式调用 + 转型
                    @Suppress("UNCHECKED_CAST")
                    val logits = outValue.getValue() as? Array<Array<FloatArray>> ?: return@withLock emptyList()
                    val batch = logits.getOrNull(0) ?: return@withLock emptyList()
                    if (batch.isEmpty()) return@withLock emptyList()
                    val row = batch[batch.size - 1] // 末位
                    val vocabSize = row.size
                    if (vocabSize <= SKIP_SPECIAL) return@withLock emptyList()

                    val scores = ArrayList<Pair<Int, Float>>(vocabSize - SKIP_SPECIAL)
                    for (i in SKIP_SPECIAL until vocabSize) {
                        scores.add(i to row[i])
                    }
                    scores.sortByDescending { it.second }

                    val k = minOf(topK, scores.size)
                    val outList = ArrayList<AssociationCandidate>(k)
                    for (idx in 0 until k) {
                        val (id, score) = scores[idx]
                        if (!score.isFinite()) continue
                        val word = tokenizer.getWord(id) ?: continue
                        outList.add(AssociationCandidate(word, score))
                    }
                    outList
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "predict failed", e)
            emptyList()
        }
    }

    suspend fun release() {
        mutex.withLock { releaseLocked() }
    }

    private fun releaseLocked() {
        try {
            session?.close()
        } catch (e: Exception) {
            Log.w(TAG, "close session failed", e)
        }
        session = null
        loadedModelPath = null
        ready = false
    }

    companion object {
        private const val TAG = "OnnxPredictor"
        private const val MODEL_NAME = "model_int8_dynamic.onnx"
        private const val VOCAB_NAME = "vocab.json"
        private const val INPUT_NAME = "input_ids"
        private const val OUTPUT_NAME = "logits"
        private const val MAX_CTX = 64
        private const val SKIP_SPECIAL = 4 // 跳过前 4 个特殊 token id
    }
}
