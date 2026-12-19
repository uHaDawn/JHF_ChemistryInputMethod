package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.zip.GZIPInputStream

/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
/**
 * lccc 内置语料联想引擎：懒加载 BaseAssociationModel（TSV 表 + gzip 补词标记）。
 * 加载失败静默返回 false，predict 返回空，不影响主链路。
 *
 * 修改日志：
 *  2026-12-15  新建（智能联想 A 方案，内置语料加载门面）
 *  2026-12-15  修复中文联想恒空：lccc-base-v1.bin 实际是 gzip 压缩的 TSV
 *              （头 1F 8B，解压即 "# cyime-base-associations-v1" + "我\t们\t…"），
 *              原按纯文本读取必然解析失败；改为嗅探 gzip 魔数后解压读取。
 */
object CorpusAssociationEngine {
    private const val TAG = "CorpusAssociationEngine"
    private val mutex = Mutex()

    @Volatile
    private var model: BaseAssociationModel? = null

    suspend fun ensureLoaded(context: Context): Boolean {
        if (model != null) return true
        return mutex.withLock {
            if (model != null) return@withLock true
            withContext(Dispatchers.IO) {
                try {
                    val masks = try {
                        loadCompletions(context)
                    } catch (t: Throwable) {
                        Log.w(TAG, "completions load failed, use empty masks: ${t.message}")
                        emptyMap()
                    }
                    context.assets.open(BaseAssociationModel.ASSET).use { stream ->
                        openMaybeGzip(stream).bufferedReader().use { reader ->
                            model = BaseAssociationModel.readWithWordCompletions(reader, masks)
                        }
                    }
                    true
                } catch (t: Throwable) {
                    Log.w(TAG, "corpus load failed: ${t.message}")
                    false
                }
            }
        }
    }

    /** lccc 资源可能是 gzip 压缩的 TSV（当前即如此）：按魔数 1F 8B 嗅探后透明解压。 */
    private fun openMaybeGzip(raw: java.io.InputStream): java.io.InputStream {
        val buffered = java.io.BufferedInputStream(raw)
        buffered.mark(2)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()
        return if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(buffered) else buffered
    }

    /**
     * 读取补词标记表。注意：AGP 打包 assets 时会把 `.gz` 结尾的文件自动解压并去掉
     * `.gz` 后缀（APK 内实际为 lccc-base-v1.completions），故两个名字都要尝试。
     */
    private fun loadCompletions(context: Context): Map<String, Int> {
        val names = listOf(
            BaseAssociationModel.WORD_COMPLETIONS_ASSET,
            BaseAssociationModel.WORD_COMPLETIONS_ASSET.removeSuffix(".gz"),
        )
        var lastError: Throwable? = null
        for (name in names) {
            try {
                context.assets.open(name).use { stream ->
                    return openMaybeGzip(stream).bufferedReader().use { reader ->
                        BaseAssociationModel.readWordCompletions(reader)
                    }
                }
            } catch (e: java.io.FileNotFoundException) {
                lastError = e
            }
        }
        throw lastError ?: java.io.FileNotFoundException(BaseAssociationModel.WORD_COMPLETIONS_ASSET)
    }

    fun predict(context: String, topK: Int, afterWholeWord: Boolean = false): List<AssociationCandidate> =
        model?.predict(context, topK, afterWholeWord) ?: emptyList()

    /** 已加载的上下文条数（管理页自检用；0 表示未加载/加载失败）。 */
    fun contextCount(): Int = model?.contextCount ?: 0
}
