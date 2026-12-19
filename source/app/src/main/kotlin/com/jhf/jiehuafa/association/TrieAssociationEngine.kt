package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
/**
 * 英文前缀补全 Trie 引擎：从 assets 根的 english_trie.bin 加载（无则从 english.txt 构建）。
 * 移植自上游 CyIME（com.kingzcheung.xime.association.TrieAssociationEngine），
 * 仅改包名；无外部依赖。
 *
 * 修改日志：
 *  2026-12-15  移植到 JHF（智能联想 A 方案，英文 Trie 补全）
 *  2026-12-15  collectWords 增加遍历节点上限 MAX_COLLECT_VISIT_NODES：短前缀子树上万节点时
 *              全量递归返回过慢，结果因 generation 递增被丢弃、候选栏空白；达到上限即停止
 *              递归，排序与 topK 语义、二进制加载格式均不变。
 */
data class TrieNodeData(
    val children: ByteArray = ByteArray(0),
    val childIndices: IntArray = IntArray(0),
    val word: String? = null,
    val frequency: Int = 0
)

class TrieAssociationEngine {
    private var nodes: Array<TrieNodeData>? = null
    private var isInitialized = false

    companion object {
        private const val TAG = "TrieAssociationEngine"
        private const val BINARY_FILE = "english_trie.bin"
        private const val TEXT_FILE = "english.txt"

        /**
         * collectWords 单次遍历的节点数上限（2026-12-15）。短前缀（如 "w"）子树可达上万节点，
         * 全量递归会让 predict 返回过慢，等结果出来时 AssociationInjector 的 generation 已因
         * 用户继续输入而递增、候选被丢弃，候选栏空白。达到上限即停止递归，保证毫秒级返回
         * 若干补全；排序与 topK 语义不变。
         */
        private const val MAX_COLLECT_VISIT_NODES = 4096
        private var instance: TrieAssociationEngine? = null

        fun getInstance(): TrieAssociationEngine {
            if (instance == null) {
                instance = TrieAssociationEngine()
            }
            return instance!!
        }
    }

    suspend fun initialize(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (isInitialized) {
            return@withContext true
        }

        try {
            val startTime = System.currentTimeMillis()

            val binaryExists = try {
                context.assets.list("")?.contains(BINARY_FILE) ?: false
            } catch (e: Exception) {
                false
            }

            if (binaryExists) {
                loadBinaryTrie(context)
            } else {
                Log.w(TAG, "Binary trie not found, building from text")
                buildTrieFromText(context)
            }

            isInitialized = true
            val elapsed = System.currentTimeMillis() - startTime
            Log.i(TAG, "Trie engine initialized in $elapsed ms (${nodes?.size ?: 0} nodes)")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize trie engine", e)
            false
        }
    }

    private fun loadBinaryTrie(context: Context) {
        val bytes = context.assets.open(BINARY_FILE).readBytes()
        val buffer = ByteBuffer.wrap(bytes)
        buffer.order(ByteOrder.LITTLE_ENDIAN)

        val magic = ByteArray(4)
        buffer.get(magic)
        require(magic.contentEquals("TRIE".toByteArray())) { "Invalid trie file" }

        val version = buffer.get()
        require(version.toInt() == 1) { "Unsupported trie version: $version" }

        val nodeCount = buffer.getInt()
        nodes = Array(nodeCount) { TrieNodeData() }

        for (i in 0 until nodeCount) {
            val childCount = buffer.get().toInt()
            val children = ByteArray(childCount)
            val childIndices = IntArray(childCount)

            for (j in 0 until childCount) {
                children[j] = buffer.get()
                childIndices[j] = buffer.getInt()
            }

            val hasWord = buffer.get().toInt()
            var word: String? = null
            var freq = 0

            if (hasWord == 1) {
                val wordLen = buffer.get().toInt()
                val wordBytes = ByteArray(wordLen)
                buffer.get(wordBytes)
                word = String(wordBytes, Charsets.UTF_8)
                freq = buffer.getInt()
            }

            nodes!![i] = TrieNodeData(children, childIndices, word, freq)
        }
    }

    private fun buildTrieFromText(context: Context) {
        val tempChildren = mutableListOf<ByteArray>()
        val tempIndices = mutableListOf<IntArray>()
        val tempWords = mutableListOf<String?>()
        val tempFreqs = mutableListOf<Int>()

        tempChildren.add(ByteArray(0))
        tempIndices.add(IntArray(0))
        tempWords.add(null)
        tempFreqs.add(0)

        fun getOrCreateChild(parentIdx: Int, char: Char): Int {
            val pChildren = tempChildren[parentIdx]
            val pIndices = tempIndices[parentIdx]
            val charByte = char.code.toByte()

            for (i in pChildren.indices) {
                if (pChildren[i] == charByte.toByte()) return pIndices[i]
            }

            val newIdx = tempChildren.size
            tempChildren.add(ByteArray(0))
            tempIndices.add(IntArray(0))
            tempWords.add(null)
            tempFreqs.add(0)

            val newChildren = ByteArray(pChildren.size + 1)
            val newIndices = IntArray(pIndices.size + 1)
            pChildren.copyInto(newChildren)
            pIndices.copyInto(newIndices)
            newChildren[pChildren.size] = charByte
            newIndices[pIndices.size] = newIdx

            tempChildren[parentIdx] = newChildren
            tempIndices[parentIdx] = newIndices
            return newIdx
        }

        context.assets.open(TEXT_FILE).bufferedReader().use { reader ->
            var lineNum = 0
            reader.lineSequence().forEach { line ->
                lineNum++
                val word = line.trim().lowercase()
                if (word.isNotEmpty()) {
                    var current = 0
                    for (char in word) {
                        current = getOrCreateChild(current, char)
                    }
                    if (tempWords[current] == null) {
                        tempWords[current] = word
                        tempFreqs[current] = lineNum
                    }
                }
            }
        }

        nodes = Array(tempChildren.size) { i ->
            TrieNodeData(tempChildren[i], tempIndices[i], tempWords[i], tempFreqs[i])
        }
    }

    suspend fun predict(prefix: String, topK: Int = 5): List<AssociationCandidate> = withContext(Dispatchers.Default) {
        if (!isInitialized || prefix.isEmpty() || nodes == null) {
            return@withContext emptyList()
        }

        val normalizedPrefix = prefix.lowercase()
        val startIdx = findNode(normalizedPrefix)

        if (startIdx < 0) return@withContext emptyList()

        val candidates = mutableListOf<AssociationCandidate>()
        val visitBudget = intArrayOf(MAX_COLLECT_VISIT_NODES)
        collectWords(startIdx, candidates, visitBudget)

        candidates.sortedBy { it.score }.take(topK)
    }

    private fun findNode(prefix: String): Int {
        var current = 0
        for (char in prefix) {
            val node = nodes!![current]
            val charByte = char.code.toByte()
            var found = -1
            for (i in node.children.indices) {
                if (node.children[i] == charByte.toByte()) {
                    found = node.childIndices[i]
                    break
                }
            }
            if (found < 0) return -1
            current = found
        }
        return current
    }

    /** 深度优先收集子树内的词；visitBudget[0] 是剩余可访问节点数，耗尽即停止递归。 */
    private fun collectWords(
        nodeIdx: Int,
        candidates: MutableList<AssociationCandidate>,
        visitBudget: IntArray
    ) {
        if (visitBudget[0] <= 0) return
        visitBudget[0]--
        val node = nodes!![nodeIdx]

        if (node.word != null) {
            candidates.add(AssociationCandidate(node.word!!, node.frequency.toFloat()))
        }

        for (childIdx in node.childIndices) {
            if (visitBudget[0] <= 0) return
            collectWords(childIdx, candidates, visitBudget)
        }
    }

    fun isInitialized(): Boolean = isInitialized

    /** 已加载节点数（管理页自检用；0 表示未加载/加载失败）。 */
    fun nodeCount(): Int = nodes?.size ?: 0

    fun release() {
        nodes = null
        isInitialized = false
    }
}
