package com.jhf.jiehuafa.association

import java.io.Reader

/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
/**
 * 不可变公共先验联想模型，与可写的个人学习分离。最长后缀命中优先。
 * 行数据来自与 T9 词模型同一分词语料（tools/ime_lab/ngram/continuation_build.cc）：
 * score = P(continuation | trailing text)，单一概率尺度。
 *
 * 移植自上游 CyIME（com.kingzcheung.xime.association.BaseAssociationModel），
 * 仅改包名；无外部依赖。数据来自 assets/association/lccc-base-v1.bin 与
 * lccc-base-v1.completions.gz，由 CorpusAssociationEngine 加载。
 *
 * 修改日志：
 *  2026-12-15  移植到 JHF（智能联想 A 方案，内置语料）
 *  2026-12-15  暴露 contextCount 供管理页引擎自检显示
 */
class BaseAssociationModel private constructor(private val rows: Map<String, Row>) {
    /** 已加载的上下文条数（自检用；0 表示语料未加载或解析失败）。 */
    val contextCount: Int get() = rows.size
    /** 按分数排序的候选；completions 的第 i 位标记 candidates[i] 为补全上一个词。 */
    private class Row(val candidates: List<AssociationCandidate>, private val completions: Int) {
        fun completesWord(index: Int): Boolean = completions and (1 shl index) != 0
        val nextWordShare: Float = candidates.sumOf { it.score.toDouble() }.let { total ->
            if (total <= 0.0) 1f
            else (candidates.withIndex().filterNot { completesWord(it.index) }.sumOf { it.value.score.toDouble() } / total).toFloat()
        }
    }

    /**
     * [afterWholeWord]：文本以两字及以上的词/句整体上屏，其末字已结束一个词。
     * 此时跳过「延续该词」的行；当表只知道更长上下文的末字且该行几乎全是补词时，不给候选。
     */
    fun predict(context: String, topK: Int = 10, afterWholeWord: Boolean = false): List<AssociationCandidate> {
        if (topK <= 0) return emptyList()
        val tail = context.takeLastWhile { it in '一'..'鿿' }.takeLast(4)
        for (size in tail.length downTo 1) {
            val row = rows[tail.takeLast(size)] ?: continue
            if (!afterWholeWord) return row.candidates.take(topK)
            if (size == 1 && tail.length >= 2 && row.nextWordShare < MIN_NEXT_WORD_SHARE) return emptyList()
            return row.candidates.filterIndexed { index, _ -> !row.completesWord(index) }.take(topK)
        }
        return emptyList()
    }

    companion object {
        const val ASSET = "association/lccc-base-v1.bin"
        const val WORD_COMPLETIONS_ASSET = "association/lccc-base-v1.completions.gz"
        const val WORD_COMPLETIONS_HEADER = "# cyime-base-word-completions-v1"
        const val MAX_PER_CONTEXT = 16
        const val MAX_CONTEXTS = 60000
        /** 整词上屏后，单字行的「下一词」占比低于此值则不使用。 */
        const val MIN_NEXT_WORD_SHARE = 0.15f

        fun read(reader: Reader): BaseAssociationModel = build(reader, emptyMap())

        /** [wordCompletions] 来自同一表文件的 readWordCompletions。 */
        fun readWithWordCompletions(table: Reader, wordCompletions: Map<String, Int>): BaseAssociationModel =
            build(table, wordCompletions)

        private fun build(reader: Reader, masks: Map<String, Int>): BaseAssociationModel {
            val groups = linkedMapOf<String, MutableList<AssociationCandidate>>()
            reader.buffered().useLines { lines -> lines.filterNot { it.startsWith("#") || it.isBlank() }.forEach { line ->
                val fields = line.split('\t')
                require(fields.size == 4)
                val count = fields[2].toInt()
                val total = fields[3].toInt()
                require(fields[0].length in 1..4 && fields[1].length in 1..6 && count > 0 && total >= count)
                val list = groups.getOrPut(fields[0]) { mutableListOf() }
                require(list.size < MAX_PER_CONTEXT && groups.size <= MAX_CONTEXTS)
                list.add(AssociationCandidate(fields[1], count.toFloat() / total))
            } }
            return BaseAssociationModel(groups.mapValues { (context, list) ->
                val fileMask = masks[context] ?: 0
                require(fileMask ushr list.size == 0) { "联想补词标记超出 $context 的行数" }
                val order = list.indices.sortedByDescending { list[it].score }
                var mask = 0
                order.forEachIndexed { rank, fileIndex -> if (fileMask and (1 shl fileIndex) != 0) mask = mask or (1 shl rank) }
                Row(order.map { list[it] }, mask)
            })
        }

        /** 表头之后每行 `context\tMASK`；第 i 位 = 该 context 在表文件顺序的第 i 行。 */
        fun readWordCompletions(reader: Reader): Map<String, Int> {
            val masks = HashMap<String, Int>()
            reader.buffered().useLines { lines ->
                val iterator = lines.iterator()
                require(iterator.hasNext() && iterator.next().startsWith(WORD_COMPLETIONS_HEADER)) { "联想补词标记文件头不对" }
                iterator.forEach { line ->
                    if (line.isBlank()) return@forEach
                    val fields = line.split('\t')
                    require(fields.size == 2)
                    masks[fields[0]] = fields[1].toInt(16)
                }
            }
            return masks
        }
    }
}
