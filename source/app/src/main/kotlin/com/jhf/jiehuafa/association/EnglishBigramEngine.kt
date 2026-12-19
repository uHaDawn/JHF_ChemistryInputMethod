package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.FileNotFoundException
import java.io.InputStream
import java.util.zip.GZIPInputStream

/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
/**
 * 英文双词（bigram）联想引擎：懒加载内置语料 assets/association/english-bigrams-v1.gz，
 * 给定「前一个英文词」返回按可能性排序的后词，用于敲完整词后预测下一个英文词。
 *
 * 语料由 rime/tools/glide_lab/build_english_bigrams.py 生成，两段式、空格分隔：
 * 前 9,938 行「词 分数」是 unigram（分数 = -ln P(词) × 10），其后每行「前词 后词 分数」
 * 是 bigram（分数 = -ln P(后|前) × 10，**分数越小越可能**）。词全小写且去掉撇号
 * （i'm → im、don't → dont），故查询前需按同一规则归一化。
 *
 * 存储沿用上游 rime EnglishBigrams.kt 的紧凑做法：unigram 段的行序即词 id（无需 english.txt），
 * 词对压成 Int 排序存放；再按前词分组、组内按分数升序预建成 IntArray + 偏移表，
 * 查询退化为「查 id → 取偏移区间 → 切 topK」，不做运行时排序。
 * 常驻约 2.3 MB（词表 + 27.7 万词对）。
 *
 * 加载失败静默返回 false、predict 返回空，绝不影响键盘主链路。
 *
 * 修改日志：
 *  2026-12-15  新建：内置英文上下文联想语料引擎，支持「输入完整英文单词后预测下一个英文词」
 */
object EnglishBigramEngine {
    private const val TAG = "EnglishBigramEngine"

    /** 内置语料；AGP 打包 assets 时可能把 `.gz` 解压并去掉后缀，故两个名字都要尝试。 */
    private const val ASSET = "association/english-bigrams-v1.gz"

    /** 与上游 EnglishBigrams.kt 一致：词 id 压成一个 Int 时的进制上限（词表 9,938 词，远小于此）。 */
    private const val VOCAB_LIMIT = 1 shl 15

    /** 解析缓冲的初始容量估计（unigram 9,938 行、bigram 277,060 行），超出时自动翻倍扩容。 */
    private const val VOCAB_HINT = 12_000
    private const val PAIR_HINT = 300_000

    private val mutex = Mutex()

    @Volatile
    private var table: BigramTable? = null

    /** 词 id → 词、每个前词的后词区间，以及区间内按分数升序排列的后词 id 与分数。 */
    private class BigramTable(
        val vocab: Array<String>,
        val ids: HashMap<String, Int>,
        val offsets: IntArray,
        val nextIds: IntArray,
        val nextScores: ByteArray,
    ) {
        val pairCount: Int get() = nextIds.size
    }

    suspend fun ensureLoaded(context: Context): Boolean {
        if (table != null) return true
        return mutex.withLock {
            if (table != null) return@withLock true
            withContext(Dispatchers.IO) {
                try {
                    openAsset(context).bufferedReader().use { reader ->
                        table = parse(reader)
                    }
                    Log.i(TAG, "english bigrams loaded: ${table?.pairCount} pairs")
                    true
                } catch (t: Throwable) {
                    Log.w(TAG, "english bigrams load failed: ${t.message}")
                    false
                }
            }
        }
    }

    /**
     * [previous] 之后最可能的后词，按条件概率从大到小（即语料分数从小到大）取前 [topK] 个。
     * [previous] 需已归一化为小写去撇号；未加载、词表里没有该词或该词没有词对时返回空。
     * AssociationCandidate.score 是 -ln P(后|前)（单位 nat），值越小越可能。
     */
    suspend fun predict(previous: String, topK: Int): List<AssociationCandidate> =
        withContext(Dispatchers.Default) {
            val t = table ?: return@withContext emptyList()
            if (topK <= 0) return@withContext emptyList()
            val id = t.ids[previous] ?: return@withContext emptyList()
            val start = t.offsets[id]
            val end = t.offsets[id + 1]
            if (start >= end) return@withContext emptyList()
            val limit = minOf(end, start + topK)
            ArrayList<AssociationCandidate>(limit - start).apply {
                for (i in start until limit) {
                    add(AssociationCandidate(t.vocab[t.nextIds[i]], (t.nextScores[i].toInt() and 0xff) / 10f))
                }
            }
        }

    /** 已加载的词对数（管理页自检用；0 表示未加载/加载失败）。 */
    fun pairCount(): Int = table?.pairCount ?: 0

    /** 语料可能是 gzip（当前即如此），也可能已被 AGP 解压成明文：按魔数 1F 8B 嗅探后透明处理。 */
    private fun openAsset(context: Context): InputStream {
        val names = listOf(ASSET, ASSET.removeSuffix(".gz"))
        var lastError: Throwable? = null
        for (name in names) {
            try {
                return openMaybeGzip(context.assets.open(name))
            } catch (e: FileNotFoundException) {
                lastError = e
            }
        }
        throw lastError ?: FileNotFoundException(ASSET)
    }

    private fun openMaybeGzip(raw: InputStream): InputStream {
        val buffered = BufferedInputStream(raw)
        buffered.mark(2)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()
        return if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(buffered) else buffered
    }

    private fun parse(reader: BufferedReader): BigramTable {
        val vocab = ArrayList<String>(VOCAB_HINT)
        val ids = HashMap<String, Int>(VOCAB_HINT * 2)
        var entries = LongArray(PAIR_HINT)
        var count = 0

        while (true) {
            val line = reader.readLine() ?: break
            if (line.isEmpty()) continue
            val first = line.indexOf(' ')
            if (first < 0) continue
            val last = line.lastIndexOf(' ')
            if (last == first) {
                // 两段式里的 unigram 行只有一个空格；词按出现顺序编号即上游 vocabulary 的行序，
                // 分数此处用不上（查询只看条件概率），不解析。
                val word = line.substring(0, first)
                if (word.isNotEmpty() && !ids.containsKey(word)) {
                    ids[word] = vocab.size
                    vocab.add(word)
                }
                continue
            }
            val score = line.substring(last + 1).toIntOrNull() ?: continue
            // 分数按上游约定压在低 8 位，超出 0..255 的行视为脏数据丢弃
            if (score !in 0..255) continue
            val a = ids[line.substring(0, first)] ?: continue
            val b = ids[line.substring(first + 1, last)] ?: continue
            if (count == entries.size) entries = entries.copyOf(count * 2)
            entries[count++] = (((a * VOCAB_LIMIT + b).toLong()) shl 8) or score.toLong()
        }
        if (vocab.isEmpty() || count == 0) throw IllegalStateException("empty bigram corpus")

        // 先按词对 id 排序（同前词的词对必然连续），再在每个前词内按分数升序重排，
        // 使得「前词 → 后词列表」天然有序，查询时无需再排序。
        java.util.Arrays.sort(entries, 0, count)
        val offsets = IntArray(vocab.size + 1)
        val nextIds = IntArray(count)
        val nextScores = ByteArray(count)
        var group = LongArray(64)
        var groupSize = 0
        var out = 0
        var filled = 0
        var i = 0
        while (i < count) {
            val head = (entries[i] shr 8).toInt()
            val a = head / VOCAB_LIMIT
            // 没有任何词对的前词，区间长度为 0（start == end）
            while (filled <= a) {
                offsets[filled] = out
                filled++
            }
            groupSize = 0
            while (i < count) {
                val key = (entries[i] shr 8).toInt()
                if (key / VOCAB_LIMIT != a) break
                if (groupSize == group.size) group = group.copyOf(groupSize * 2)
                // 高 32 位放分数、低 32 位放后词 id：排序即「分数升序，同分按词序稳定」
                group[groupSize++] = ((entries[i] and 0xffL) shl 32) or (key % VOCAB_LIMIT).toLong()
                i++
            }
            java.util.Arrays.sort(group, 0, groupSize)
            for (k in 0 until groupSize) {
                val packed = group[k]
                nextScores[out] = ((packed shr 32) and 0xffL).toByte()
                nextIds[out] = (packed and 0xffffffffL).toInt()
                out++
            }
        }
        while (filled <= vocab.size) {
            offsets[filled] = out
            filled++
        }
        return BigramTable(vocab.toTypedArray(), ids, offsets, nextIds, nextScores)
    }
}
