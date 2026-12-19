/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 新建：智能联想偏好（总开关 / 选中模型 / 提示版本）；方法加 @JvmStatic
 *              供 Java 侧（MainActivity / JhfImeService）直接调用。
 *   2026-12-15 新增「英文单词后补全空格」开关（english_space_after_word，默认关闭）：
 *              开启后英文模式点击候选词自动补一个空格并触发下一轮 bigram 联想。
 */
package com.jhf.jiehuafa.association

import android.content.Context
import kotlin.jvm.JvmStatic
import com.jhf.jiehuafa.UiStyle
import com.jhf.jiehuafa.model.PredictionModelCatalog

/**
 * 智能联想相关偏好（统一写入 "jhf_settings"，与项目现有 SharedPreferences 一致）。
 *
 * key：
 *  - smart_prediction_enabled：总开关，默认 false（模型默认未下载）
 *  - prediction_selected_model：选中模型 id，默认 predictive-text-small
 *  - prediction_prompted_version：已提示过下载的版本号，用于首次/升级检测
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）偏好与升级检测
 */
object AssociationPrefs {
    private const val PREFS = "jhf_settings"
    private const val KEY_ENABLED = "smart_prediction_enabled"
    private const val KEY_SELECTED = "prediction_selected_model"
    private const val KEY_PROMPTED_VERSION = "prediction_prompted_version"
    /** 英文单词后补全空格开关（2026-12-15）：开启后英文模式点击候选词自动补空格并触发下一轮联想。 */
    private const val KEY_ENGLISH_SPACE = "english_space_after_word"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @JvmStatic
    fun isAssociationEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, false)

    @JvmStatic
    fun setAssociationEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    @JvmStatic
    fun getSelectedModel(context: Context): String =
        prefs(context).getString(KEY_SELECTED, PredictionModelCatalog.SMALL)
            ?: PredictionModelCatalog.SMALL

    @JvmStatic
    fun setSelectedModel(context: Context, modelId: String) {
        prefs(context).edit().putString(KEY_SELECTED, modelId).apply()
    }

    /** 已提示过下载的版本号；无记录返回 null */
    @JvmStatic
    fun getPromptedVersion(context: Context): String? =
        prefs(context).getString(KEY_PROMPTED_VERSION, null)

    /** 标记当前版本已提示（用户选择下载或暂不后调用） */
    @JvmStatic
    fun markPrompted(context: Context) {
        val v = UiStyle.appVersion(context) ?: return
        prefs(context).edit().putString(KEY_PROMPTED_VERSION, v).apply()
    }

    /**
     * 是否应弹出下载提示：首次安装（无记录）或版本号变化时返回 true。
     */
    @JvmStatic
    fun shouldPromptDownload(context: Context): Boolean {
        val current = UiStyle.appVersion(context) ?: return false
        return prefs(context).getString(KEY_PROMPTED_VERSION, null) != current
    }

    /** 英文单词后补全空格开关（2026-12-15）：默认关闭，不改变既有行为。 */
    @JvmStatic
    fun isEnglishSpaceEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENGLISH_SPACE, false)

    @JvmStatic
    fun setEnglishSpaceEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENGLISH_SPACE, enabled).apply()
    }
}
