/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.association

import android.util.Log
import org.json.JSONObject

/**
 * 分词器：把输入文本编码为模型 token id 序列。
 *
 * 逐行对齐 rime 原生实现 app/src/main/jni/onnx_jni.cc 的 BuildMultiIndex / nativeEncode：
 *  - vocab 兼容三种格式：{"model":{"vocab":{...}}} / {"vocab":{...}} / 平铺 {...}
 *  - 编码前置 [BOS]，多字 token 按首字符分组、组内按长度降序，最长匹配优先
 *  - 单字未命中走 [UNK]
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）分词器
 */
class OnnxTokenizer {
    private var word2id: Map<String, Long> = emptyMap()
    private var id2word: Array<String> = emptyArray()
    private var bosId: Long = 1L
    private var unkId: Long = 3L
    private var multiIndex: Map<String, List<String>> = emptyMap()

    @Volatile
    var ready: Boolean = false
        private set

    fun load(vocabJsonText: String): Boolean {
        return try {
            val vocabJson = JSONObject(vocabJsonText)
            val vocabMap = when {
                vocabJson.has("model") -> vocabJson.getJSONObject("model").getJSONObject("vocab")
                vocabJson.has("vocab") -> vocabJson.getJSONObject("vocab")
                else -> vocabJson
            }
            val w2i = HashMap<String, Long>(vocabMap.length() + 16)
            var maxId = 0L
            val keys = vocabMap.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val id = vocabMap.getInt(k).toLong()
                w2i[k] = id
                if (id > maxId) maxId = id
            }
            word2id = w2i
            id2word = Array((maxId + 1).toInt()) { "" }
            for ((w, id) in w2i) {
                val idx = id.toInt()
                if (idx in id2word.indices) id2word[idx] = w
            }
            bosId = word2id["[BOS]"] ?: 1L
            unkId = word2id["[UNK]"] ?: 3L
            buildMultiIndex()
            ready = true
            Log.i(TAG, "Vocab loaded: ${w2i.size} tokens, maxId=$maxId, groups=${multiIndex.size}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "load vocab failed", e)
            ready = false
            false
        }
    }

    /** id → 词，越界返回 null */
    fun getWord(id: Int): String? {
        if (id !in id2word.indices) return null
        val w = id2word[id]
        return if (w.isEmpty()) null else w
    }

    fun vocabSize(): Int = id2word.size

    /**
     * 编码文本为 token id 序列（前置 BOS）。
     * 与 onnx_jni.cc nativeEncode 对齐：UTF-8 按字符切分（BMP 中文下 String 字符等价），
     * 最长匹配优先。
     */
    fun encode(text: String): LongArray {
        val chars = text.toCharArray()
        val ids = ArrayList<Long>(chars.size + 1)
        ids.add(bosId)
        var i = 0
        val n = chars.size
        while (i < n) {
            val cStr = String(chars, i, 1)
            var matched = false
            val candidates = multiIndex[cStr]
            if (candidates != null && n - i >= 2) {
                for (token in candidates) { // 已按长度降序
                    val tlen = token.length
                    if (i + tlen > n) continue
                    val joined = String(chars, i, tlen)
                    if (joined == token) {
                        ids.add(word2id[token] ?: unkId)
                        i += tlen
                        matched = true
                        break
                    }
                }
            }
            if (!matched) {
                ids.add(word2id[cStr] ?: unkId)
                i++
            }
        }
        return ids.toLongArray()
    }

    /**
     * 与 onnx_jni.cc BuildMultiIndex 对齐：
     * 多字 token（长度>1 且非特殊 token）按首字符分组，组内按字符数降序。
     */
    private fun buildMultiIndex() {
        val map = HashMap<String, MutableList<String>>()
        for (token in word2id.keys) {
            if (token.isEmpty()) continue
            val charLen = token.length
            if (charLen <= 1) continue
            if (token == "[PAD]" || token == "[BOS]" || token == "[EOS]" || token == "[UNK]") continue
            val first = token.substring(0, 1)
            map.getOrPut(first) { mutableListOf() }.add(token)
        }
        for (entry in map.values) {
            entry.sortByDescending { it.length }
        }
        multiIndex = map
    }

    companion object {
        private const val TAG = "OnnxTokenizer"
    }
}
