/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.model

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * 模型文件下载器（纯 HttpURLConnection，不引入 OkHttp 等第三方库）。
 *
 * 特性：主源失败自动回退 mirror；下载到 .part 临时文件，完成后校验 sha256 + size 再原子重命名；
 * 已存在且校验通过的文件跳过；任一文件失败回滚整个模型目录；协程取消即停止下载并清理半成品。
 * 进度回调 (downloadedBytes, totalBytes)。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）下载器
 */
object ModelDownloader {
    private const val TAG = "ModelDownloader"
    private const val CONNECT_TIMEOUT_MS = 30_000
    private const val READ_TIMEOUT_MS = 60_000
    private const val BUFFER_SIZE = 8 * 1024

    /**
     * 下载指定模型的全部文件到 filesDir/models/<modelId>/。
     * @param onProgress 回调 (已下载字节, 总字节)
     * @throws CancellationException 协程被取消
     * @throws Exception 下载/校验失败（调用方捕获后状态回退）
     */
    suspend fun download(
        context: android.content.Context,
        modelId: String,
        files: List<PredictionModelCatalog.ModelFile>,
        onProgress: (downloaded: Long, total: Long) -> Unit
    ) {
        val targetDir = ModelStorage.getModelDir(context, modelId)
        targetDir.mkdirs()
        val totalBytes = files.sumOf { it.size }
        var completedBytes = 0L

        for (f in files) {
            val dest = File(targetDir, f.name)
            // 断点续传简化：已完整且校验通过则跳过
            if (dest.isFile && dest.length() == f.size && sha256Hex(dest) == f.sha256) {
                completedBytes += f.size
                onProgress(completedBytes, totalBytes)
                continue
            }
            val tmp = File(targetDir, f.name + ".part")
            var ok = false
            val urls = listOf(f.url) + f.mirrors
            for (url in urls) {
                try {
                    downloadSingle(url, tmp, f.size) { downloaded ->
                        onProgress((completedBytes + downloaded).coerceAtMost(totalBytes), totalBytes)
                    }
                    if (tmp.length() != f.size) {
                        throw IllegalStateException("size mismatch: expect ${f.size}, got ${tmp.length()}")
                    }
                    if (sha256Hex(tmp) != f.sha256) {
                        throw IllegalStateException("sha256 mismatch for ${f.name}")
                    }
                    if (!tmp.renameTo(dest)) {
                        // rename 失败兜底：复制后删
                        tmp.copyTo(dest, overwrite = true)
                        tmp.delete()
                    }
                    ok = true
                    Log.i(TAG, "downloaded ${f.name} ($url)")
                    break
                } catch (e: CancellationException) {
                    tmp.delete()
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "download failed for ${f.name} from $url: ${e.message}")
                    tmp.delete()
                    // 继续试下一个 mirror
                }
            }
            if (!ok) {
                targetDir.deleteRecursively()
                throw IllegalStateException("all mirrors failed for ${f.name}")
            }
            completedBytes += f.size
            onProgress(completedBytes.coerceAtMost(totalBytes), totalBytes)
        }
    }

    private suspend fun downloadSingle(
        urlStr: String,
        dest: File,
        @Suppress("UNUSED_PARAMETER") expectedSize: Long,
        onProgress: (Long) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("Accept-Encoding", "identity")
            }
            try {
                val code = conn.responseCode
                if (code != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException("HTTP $code for $urlStr")
                }
                conn.inputStream.use { input ->
                    FileOutputStream(dest).use { out ->
                        val buf = ByteArray(BUFFER_SIZE)
                        var read: Int
                        var downloaded = 0L
                        while (input.read(buf).also { read = it } != -1) {
                            out.write(buf, 0, read)
                            downloaded += read
                            onProgress(downloaded)
                            ensureActive() // 响应协程取消
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun sha256Hex(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(BUFFER_SIZE)
            var read: Int
            while (input.read(buf).also { read = it } != -1) {
                md.update(buf, 0, read)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
