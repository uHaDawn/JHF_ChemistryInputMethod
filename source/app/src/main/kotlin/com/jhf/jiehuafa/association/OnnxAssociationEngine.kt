/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * 智能联想（中文神经预测）门面，供 JhfImeService 调用。
 *
 * 职责：懒加载模型、串行化加载避免并发重入、异常降级返回空。
 * 模型目录约定：context.filesDir/models/<modelId>/，与上游 ModelStorage 一致。
 * 推理在后台协程执行（调用方负责 dispatcher），不阻塞主线程。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）门面
 *  2026-12-15  修复 P2：releaseSuspending 持 loadMutex 与加载互斥，供删除/切换时调用
 */
object OnnxAssociationEngine {
    private const val TAG = "OnnxAssociationEngine"

    private val predictor = OnnxPredictor()
    private val loadMutex = Mutex()
    @Volatile private var loadedModelId: String? = null

    fun isReady(): Boolean = predictor.ready
    fun activeModelId(): String? = loadedModelId.takeIf { predictor.ready }

    /**
     * 确保模型已加载。已加载则立即返回；并发调用只加载一次。
     * @return true 表示模型可用
     */
    suspend fun ensureLoaded(context: Context, modelId: String): Boolean {
        if (predictor.ready && loadedModelId == modelId) return true
        return loadMutex.withLock {
            if (predictor.ready && loadedModelId == modelId) return@withLock true
            val modelDir = getModelDir(context, modelId)
            val ok = predictor.load(modelDir)
            if (ok) {
                loadedModelId = modelId
                Log.i(TAG, "model ready: $modelId")
            } else {
                loadedModelId = null
            }
            ok
        }
    }

    /**
     * 预测联想候选。模型未就绪时返回空（降级）。
     */
    suspend fun predict(text: String, topK: Int = DEFAULT_TOP_K): List<AssociationCandidate> {
        if (!predictor.ready) return emptyList()
        return predictor.predict(text, topK)
    }

    suspend fun releaseSuspending() = loadMutex.withLock {
        loadedModelId = null
        predictor.release()
    }

    fun getModelDir(context: Context, modelId: String): File =
        File(context.applicationContext.filesDir, "models/$modelId")

    private const val DEFAULT_TOP_K = 6
}
