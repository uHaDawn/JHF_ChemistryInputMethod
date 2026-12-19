/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.model

import android.content.Context
import java.io.File

/**
 * 模型本地存储管理。
 * 模型目录约定：context.filesDir/models/<modelId>/，含 vocab.json + model_int8_dynamic.onnx。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）存储管理
 */
object ModelStorage {
    private const val MODELS_DIR = "models"
    const val VOCAB_NAME = "vocab.json"
    const val MODEL_NAME = "model_int8_dynamic.onnx"

    fun getModelDir(context: Context, modelId: String): File =
        File(context.applicationContext.filesDir, "$MODELS_DIR/$modelId")

    /** 两文件齐全且非空才算就绪 */
    fun isModelReady(context: Context, modelId: String): Boolean {
        val dir = getModelDir(context, modelId)
        val model = File(dir, MODEL_NAME)
        val vocab = File(dir, VOCAB_NAME)
        return model.isFile && model.length() > 0 && vocab.isFile && vocab.length() > 0
    }

    fun getModelSize(context: Context, modelId: String): Long {
        val dir = getModelDir(context, modelId)
        return File(dir, MODEL_NAME).length() + File(dir, VOCAB_NAME).length()
    }

    fun deleteModel(context: Context, modelId: String): Boolean {
        val dir = getModelDir(context, modelId)
        return if (dir.exists()) dir.deleteRecursively() else true
    }

    /** 列出已安装（就绪）的模型 id */
    fun installedModels(context: Context): List<String> {
        val root = File(context.applicationContext.filesDir, MODELS_DIR)
        if (!root.isDirectory) return emptyList()
        return root.listFiles { f -> f.isDirectory }
            ?.mapNotNull { f -> f.name.takeIf { isModelReady(context, it) } }
            ?: emptyList()
    }
}
