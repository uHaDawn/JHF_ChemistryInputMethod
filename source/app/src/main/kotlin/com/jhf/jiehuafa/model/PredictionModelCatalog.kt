/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.model

/**
 * 智能联想模型下载清单（常量）。
 *
 * 数据移植自上游 rime BuiltinModelCatalog 的 predictive-text-{small,base} 条目：
 * 主源魔搭（国内可达），GitHub Release 作备选 mirror；含 sha256 与字节数用于下载后校验。
 * 两个模型共用同一份 vocab.json（sha256 / size 一致）。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）模型下载清单
 *  2026-12-15  展示文案对齐设计图（页面／关于软件／浅色·圆润）
 */
object PredictionModelCatalog {
    const val SMALL = "predictive-text-small"
    const val BASE = "predictive-text-base"

    private const val RELEASE = "https://github.com/Cyletix/CyIME/releases/download/models/"

    data class ModelFile(
        val name: String,
        val url: String,
        val sha256: String,
        val size: Long,
        val mirrors: List<String> = emptyList()
    )

    data class ModelInfo(
        val id: String,
        val displayName: String,
        val description: String,
        val sizeLabel: String,
        val files: List<ModelFile>
    ) {
        val totalSize: Long get() = files.sumOf { it.size }
    }

    val models: List<ModelInfo> = listOf(
        ModelInfo(
            id = SMALL,
            displayName = "轻量模型",
            description = "约 19 MB，存储占用低",
            sizeLabel = "18.9 MB",
            files = listOf(
                ModelFile(
                    name = "vocab.json",
                    url = "https://www.modelscope.cn/models/bikeand/predictive-text-small/resolve/master/vocab.json",
                    sha256 = "3f7a6aa773afe6dacf75701f7861257d36a46a26ac70c0f8ee6dd4032cc3b9c2",
                    size = 141139L,
                    mirrors = listOf(RELEASE + "predictive-text-vocab-v1.0.json")
                ),
                ModelFile(
                    name = "model_int8_dynamic.onnx",
                    url = "https://www.modelscope.cn/models/bikeand/predictive-text-small/resolve/master/model_int8_dynamic.onnx",
                    sha256 = "85b9e8915bd22a5ac1312146df37d77ee3453b9c836c89e666977e7c118a4225",
                    size = 19720256L,
                    mirrors = listOf(RELEASE + "predictive-text-small-v1.0-model_int8_dynamic.onnx")
                )
            )
        ),
        ModelInfo(
            id = BASE,
            displayName = "完整模型",
            description = "约 35 MB，大多数建议选用",
            sizeLabel = "34.8 MB",
            files = listOf(
                ModelFile(
                    name = "vocab.json",
                    url = "https://www.modelscope.cn/models/bikeand/predictive-text-base/resolve/master/onnx/vocab.json",
                    sha256 = "3f7a6aa773afe6dacf75701f7861257d36a46a26ac70c0f8ee6dd4032cc3b9c2",
                    size = 141139L,
                    mirrors = listOf(RELEASE + "predictive-text-vocab-v1.0.json")
                ),
                ModelFile(
                    name = "model_int8_dynamic.onnx",
                    url = "https://www.modelscope.cn/models/bikeand/predictive-text-base/resolve/master/onnx/model_int8_dynamic.onnx",
                    sha256 = "e15009c84d9702056ba8b5f6c04b27ae7d0400167647a5e94cb699f24f885a9d",
                    size = 36353598L,
                    mirrors = listOf(RELEASE + "predictive-text-base-v1.0-model_int8_dynamic.onnx")
                )
            )
        )
    )

    fun byId(id: String?): ModelInfo? = models.firstOrNull { it.id == id }
}
