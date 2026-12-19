/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.model

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.jhf.jiehuafa.association.AssociationInjector
import com.jhf.jiehuafa.association.AssociationPrefs
import com.jhf.jiehuafa.association.OnnxAssociationEngine

/**
 * 模型下载状态机（单例），供 UI 以 StateFlow 观察。
 *
 * 状态：Idle（未下载/空闲）→ Downloading(progress 0..100) → Ready / Error。
 * 取消下载置回 Idle；删除模型置回 Idle。
 *
 * 修改日志：
 *  2026-12-15  新建，智能联想（A 方案）下载状态管理
 *  2026-12-15  修复 P2：删除时释放 Onnx session + 取消在途联想；修复 P3：下载中切换按 modelId 区分
 *  2026-12-17  修复「卸载后重新下载，当前模型仍显示未下载」：卸载/下载都不修正 prefs
 *              选中 id，选中项悬空（或指向没下过的那个）时设置页显示未下载、
 *              AssociationInjector 静默降级到内置语料。新增 ensureUsableSelection，
 *              下载完成 / 删除后自动把选中项切到就绪模型。
 */
object ModelManager {
    private const val TAG = "ModelManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    @Volatile private var downloadingModelId: String? = null

    private val _state = MutableStateFlow<ModelState>(ModelState.Idle)
    val state: StateFlow<ModelState> = _state.asStateFlow()

    sealed class ModelState {
        object Idle : ModelState()
        data class Downloading(val modelId: String, val progress: Int) : ModelState()
        data class Ready(val modelId: String) : ModelState()
        data class Error(val modelId: String, val message: String) : ModelState()
    }

    fun startDownload(context: Context, modelId: String) {
        if (job?.isActive == true) {
            // 正在下载同一模型：忽略；正在下载别的模型：先取消再下新的（P3）
            if (downloadingModelId == modelId) return
            cancelDownload()
        }
        val info = PredictionModelCatalog.byId(modelId)
        if (info == null) {
            _state.value = ModelState.Error(modelId, "未知模型")
            return
        }
        downloadingModelId = modelId
        _state.value = ModelState.Downloading(modelId, 0)
        job = scope.launch {
            try {
                ModelDownloader.download(context, modelId, info.files) { downloaded, total ->
                    val pct = if (total > 0) (downloaded * 100 / total).toInt() else 0
                    _state.value = ModelState.Downloading(modelId, pct.coerceIn(0, 100))
                }
                _state.value = ModelState.Ready(modelId)
                ensureUsableSelection(context, modelId)
                Log.i(TAG, "download complete: $modelId")
            } catch (e: CancellationException) {
                _state.value = ModelState.Idle
            } catch (e: Exception) {
                Log.e(TAG, "download failed: $modelId", e)
                _state.value = ModelState.Error(modelId, e.message ?: "下载失败")
            } finally {
                downloadingModelId = null
            }
        }
    }

    fun cancelDownload() {
        job?.cancel()
        job = null
    }

    fun delete(context: Context, modelId: String) {
        cancelDownload()
        AssociationInjector.cancel() // 清在途联想请求，避免回填已删模型的候选
        ModelStorage.deleteModel(context, modelId)
        ensureUsableSelection(context, null)
        _state.value = ModelState.Idle
        // 释放已加载的 Onnx session（约 20~36MB native 内存），异步不阻塞 UI（P2）
        scope.launch { OnnxAssociationEngine.releaseSuspending() }
    }

    fun isInstalled(context: Context, modelId: String): Boolean =
        ModelStorage.isModelReady(context, modelId)

    /**
     * 保证「选中模型」指向已下载模型（2026-12-17）。当前选中已就绪 → 不动；
     * 否则优先切到 [preferredId]（如刚下载完成的），再兜底取任一已下载模型。
     * 返回修正后的 id；无需修正或无可选项返回 null。
     */
    fun ensureUsableSelection(context: Context, preferredId: String? = null): String? {
        val current = AssociationPrefs.getSelectedModel(context)
        if (ModelStorage.isModelReady(context, current)) return null
        val pick = preferredId?.takeIf { ModelStorage.isModelReady(context, it) }
            ?: ModelStorage.installedModels(context).firstOrNull()
        if (pick == null || pick == current) return null
        AssociationPrefs.setSelectedModel(context, pick)
        return pick
    }

    /** 页面打开时按磁盘状态同步（下载中不打断） */
    fun refreshState(context: Context, modelId: String) {
        val cur = _state.value
        // 正在下载的就是当前模型：保持下载中不打断；下载的是别的模型则刷新当前模型状态（P3）
        if (cur is ModelState.Downloading && cur.modelId == modelId) return
        _state.value = if (ModelStorage.isModelReady(context, modelId)) {
            ModelState.Ready(modelId)
        } else {
            ModelState.Idle
        }
    }
}
