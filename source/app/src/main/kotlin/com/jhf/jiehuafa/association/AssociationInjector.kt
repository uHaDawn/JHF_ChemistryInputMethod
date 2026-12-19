package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import com.jhf.jiehuafa.model.ModelStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 客户反馈中英文都联想不到：语料侧 afterWholeWord 由「前文长度≥2」
 *              改为 false（该参数语义是刚上屏整词、要过滤延续词，本场景需要下一词，
 *              传 true 会把单字上下文候选大量过滤致恒空）。
 *   2026-12-15 英文敲完整词后无联想：resolveCandidates 原来只认「末尾是中文」与
 *              「末尾是 ASCII 字母」两种，末尾是空格 / 标点直接落到 else 返回空；
 *              resolveEnglish 也只拿末尾连续字母做 Trie 前缀，词已打完时前缀为空
 *              必然空手而归。改为末尾非字母但最后一个完整词是英文时同样走英文分支，
 *              并接入内置 EnglishBigramEngine：正在打词时 Trie 前缀补全为主、
 *              bigram 中与当前前缀相容的后词作上下文补充；词已敲完时纯 bigram
 *              预测下一词。两路沿用 dedupKeepOrder 合并去重、保持 topK 语义。
 *              中文分支 resolveChinese 未改动。
 *   2026-12-16 习惯学习接线（移植 Rime 用户词典调频思想）：候选池在去重后、截取 topK 前
 *              先过 AssociationHabitStore.boost 按用户历史点选加权——命中习惯的词前置
 *              （频次降序），其余保持原序；让「越用越准」作用于 ONNX / 语料 / Trie /
 *              bigram 四路融合后的统一排序。lastWholeWord 词提取规则收口到
 *              AssociationHabit（纯 Java 可测），本类不再私有实现两份。
 */
/**
 * 智能联想融合门面：IME 侧只调这里，不直接碰 OnnxAssociationEngine / 语料 / Trie。
 *
 * 当前（A 方案第一版）只接 ONNX 神经预测；Task 3（lccc 语料）与 Task 4（英文 Trie）
 * 完成后在此处融合：神经优先、语料补充去重、英文前文走 Trie。
 *
 * 全部推理在后台协程（Dispatchers.Default），结果通过回调切回主线程；
 * 任何异常静默返回空（降级），绝不影响键盘主链路。
 * 竞态：generation 单调递增，在途旧请求回调时发现不匹配则丢弃结果。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）IME 集成融合门面
 */
object AssociationInjector {
    private const val TAG = "AssociationInjector"
    private const val DEFAULT_TOP_K = 6

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var generation: Int = 0

    /** 请求一次联想（默认 topK=6）。precedingText 为光标前已上屏前文；回调在主线程。 */
    @JvmStatic
    fun request(context: Context, precedingText: String, onResult: (List<String>) -> Unit) {
        request(context, precedingText, DEFAULT_TOP_K, onResult)
    }

    @JvmStatic
    fun request(context: Context, precedingText: String, topK: Int, onResult: (List<String>) -> Unit) {
        val app = context.applicationContext
        val myGen = ++generation
        if (precedingText.isEmpty()) {
            onResult(emptyList())
            return
        }
        scope.launch {
            // 习惯学习（2026-12-16）：懒加载历史记录，必须在后台线程（文件 IO）
            AssociationHabitStore.ensureLoaded(app)
            val cands: List<String> = try {
                if (!AssociationPrefs.isAssociationEnabled(app)) emptyList()
                else resolveCandidates(app, precedingText, topK)
            } catch (t: Throwable) {
                Log.w(TAG, "association failed: ${t.message}")
                emptyList()
            }
            withContext(Dispatchers.Main) {
                Log.i(TAG, "request enabled=${AssociationPrefs.isAssociationEnabled(app)} " +
                    "tail='${precedingText.takeLast(6)}' -> ${cands.size} 条")
                if (myGen == generation) onResult(cands)
            }
        }
    }

    /** 取消在途请求（开始新输入 / 切换 / 收键盘时调用，使旧结果不回填）。 */
    @JvmStatic
    fun cancel() {
        generation++
    }

    /** 按前文末尾语言分发：中文 → ONNX 神经 + lccc 语料融合；ASCII 字母 → 英文 Trie 补全。
     *  各分支返回去重后的完整候选池，统一按习惯表加权重排后再截 topK（2026-12-16）。 */
    private suspend fun resolveCandidates(app: Context, precedingText: String, topK: Int): List<String> {
        val habitKey = AssociationHabit.contextKey(precedingText)
        val last = precedingText[precedingText.length - 1]
        val pool: List<String> = when {
            last in '\u4E00'..'\u9FFF' -> resolveChinese(app, precedingText, topK)
            last.isLetter() && last.code < 128 -> resolveEnglish(app, precedingText, topK)
            // 末尾是空格 / 标点（英文整词刚敲完）：最后一个完整词是英文时仍走英文分支做 bigram 下一词预测。
            // 中文后跟空格等场景 lastWholeWord 返回 null，与原行为一致（不出候选）。
            AssociationHabit.lastWholeWord(precedingText) != null -> resolveEnglish(app, precedingText, topK)
            else -> emptyList()
        }
        return AssociationHabitStore.boost(habitKey, pool).take(topK)
    }

    /** 中文：ONNX 神经预测优先，lccc 语料补充去重（神经未就绪时纯语料降级）。 */
    private suspend fun resolveChinese(app: Context, text: String, topK: Int): List<String> {
        val modelId = AssociationPrefs.getSelectedModel(app)
        val neural = if (ModelStorage.isModelReady(app, modelId) &&
            OnnxAssociationEngine.ensureLoaded(app, modelId)
        ) {
            OnnxAssociationEngine.predict(text, topK).map { it.text }.filter { it.isNotEmpty() }
        } else emptyList()
        // 语料始终可用（内置 assets），加载失败降级为空，不阻塞。
        // afterWholeWord=false：本场景就是要预测「下一词」，不做上游的整词延续过滤
        // （传 true 会把单字上下文的大量候选按 nextWordShare 过滤掉，导致中文联想几乎恒空）。
        CorpusAssociationEngine.ensureLoaded(app)
        val corpus = CorpusAssociationEngine.predict(
            text, topK, afterWholeWord = false
        ).map { it.text }.filter { it.isNotEmpty() }
        return (neural + corpus).dedupKeepOrder()
    }

    /**
     * 英文：末尾是字母（用户正在打词）时以 Trie 前缀补全为主，bigram 结果作上下文相关补充；
     * 末尾是空格 / 标点（整词已敲完）时前缀为空，直接用 bigram 预测下一个词。
     * 两路合并去重后取 topK；bigram 未加载或无词对时退回纯 Trie 结果。
     */
    private suspend fun resolveEnglish(app: Context, text: String, topK: Int): List<String> {
        val prefix = text.takeLastWhile { it in 'a'..'z' || it in 'A'..'Z' }
        val trie = TrieAssociationEngine.getInstance()
        val fromTrie = if (prefix.isNotEmpty() && trie.initialize(app)) {
            trie.predict(prefix, topK).map { it.text }.filter { it.isNotEmpty() }
        } else emptyList()

        val previous = AssociationHabit.lastWholeWord(text) ?: return fromTrie
        if (!EnglishBigramEngine.ensureLoaded(app)) return fromTrie
        val next = EnglishBigramEngine.predict(previous, topK).map { it.text }.filter { it.isNotEmpty() }
        // 正在打词时只接受与已敲前缀相容的后词，避免把与当前输入无关的词混进补全
        val fromBigram = if (prefix.isEmpty()) next else next.filter { it.startsWith(prefix.lowercase()) }
        return (fromTrie + fromBigram).dedupKeepOrder()
    }

    private fun List<String>.dedupKeepOrder(): List<String> {
        val seen = HashSet<String>()
        return filter { seen.add(it) }
    }
}
