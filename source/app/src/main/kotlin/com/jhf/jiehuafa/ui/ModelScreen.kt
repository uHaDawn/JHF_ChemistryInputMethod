/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 新建：智能联想（A 方案）模型管理二级页（功能 → 输入法模型管理）。
 *              总开关 / 模型 small·base 选择 / 下载状态与进度 / 下载·取消·删除；
 *              状态来自 ModelManager.state StateFlow，写入走 AssociationPrefs。
 *   2026-12-15 修复 P2：切换模型时释放已加载 Onnx session，下次触发懒加载新模型。
 *   2026-12-15 按设计图重排（页面／关于软件／浅色·圆润）：智能联想开关独立卡片；
 *              「模型管理」分组 = 当前模型行 + 两模型行（标题/副标题 + 右侧按钮）。
 *   2026-12-15 客户修正「不符合 Miuix 规范」：弃自绘 Row，改用官方组件——
 *              当前模型行 = OverlayDropdownPreference（选择气泡，DropdownItem
 *              逐项 enabled：未下载模型灰置不可选；整行 enabled=是否有已下载模型，
 *              无模型时显示「未下载」且不可点）；模型行 = BasicComponent 标准行高
 *              + endActions 官方 Button 胶囊（下载/取消/卸载/重试按状态切换）。
 *   2026-12-15 客户要求：按钮胶囊高度对齐 Switch 轨道（49×28dp → minHeight 28dp、
 *              垂直内边距归零、圆角 14dp 全圆）；模型说明文案精简。
 *   2026-12-15 客户要求：当前模型选择气泡改为与「深浅色模式」相同的官方玻璃下拉
 *              （GlassDropdownPreference + 页面采样层 + 方案染材质）。该组件 items
 *              仅接受字符串、无逐项禁用能力，故未下载项以「（未下载）」后缀标注，
 *              并在选择回调中拦截，避免选中未下载模型。
 *   2026-12-15 引擎自检卡片补一行英文 bigram 词对数（EnglishBigramEngine.pairCount），
 *              与既有「中文语料 N 条」「英文词库 N 节点」同样在加载失败时标注，
 *              便于把「英文整词后没有联想」直接归因到语料未加载。
 *   2026-12-16 删除调试用的「联想引擎-引擎状态」自检卡片：定位阶段已完成使命，
 *              页面只保留总开关与模型管理；相关引擎探测代码与 import 一并移除。
 *   2026-12-17 修复「卸载后重新下载，当前模型仍显示未下载」：选中 id 一直存 prefs，
 *              卸载/下载都不修正它——选中项悬空或指向没下过的那个模型时，行内渲染
 *              「未下载」，且 AssociationInjector 因选中项缺失静默降级。改法：
 *              ModelManager.ensureUsableSelection 在下载完成/删除/进页时自动切到就绪
 *              模型；UI 用 LaunchedEffect(modelState) 同步 prefs 修正结果；「当前模型」
 *              下拉以 key(anyInstalled, selectedModel) 重建，规避组件内部文案缓存。
 */
package com.jhf.jiehuafa.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.jhf.jiehuafa.association.AssociationPrefs
import com.jhf.jiehuafa.association.OnnxAssociationEngine
import com.jhf.jiehuafa.model.ModelManager
import com.jhf.jiehuafa.model.ModelStorage
import com.jhf.jiehuafa.model.PredictionModelCatalog
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 模型管理页内容：挂在 SecondaryScreen 骨架内（对齐设计图排版，全官方 Miuix 组件）。
 * 颜色全部取 MiuixTheme.colorScheme 语义色，不硬编码。
 */
@Composable
fun ModelScreen(state: SecondaryUiState, onBack: () -> Unit) {
    state.title = "输入法模型管理"
    val context = LocalContext.current
    val modelState by ModelManager.state.collectAsState()
    var enabled by remember { mutableStateOf(AssociationPrefs.isAssociationEnabled(context)) }
    var selectedModel by remember { mutableStateOf(AssociationPrefs.getSelectedModel(context)) }
    val scope = rememberCoroutineScope()

    // 选中项跟随 Manager 修正（2026-12-17）：下载完成 / 卸载时 ModelManager 会把 prefs
    // 选中 id 自动切到就绪模型，UI 同步回来，否则「当前模型」仍渲染旧的未下载项
    LaunchedEffect(modelState) {
        val fixed = AssociationPrefs.getSelectedModel(context)
        if (fixed != selectedModel) selectedModel = fixed
    }

    // 进入页或切换模型时按磁盘状态刷新显示（下载的是别的模型不打断当前显示）
    LaunchedEffect(selectedModel) {
        ModelManager.ensureUsableSelection(context)?.let { selectedModel = it }
        ModelManager.refreshState(context, selectedModel)
    }

    val models = PredictionModelCatalog.models
    val anyInstalled = models.any { ModelStorage.isModelReady(context, it.id) }

    SecondaryScreen(state = state, onBack = onBack) {
        // ---- 智能联想总开关（独立卡片） ----
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            SwitchPreference(
                title = "智能联想",
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    AssociationPrefs.setAssociationEnabled(context, it)
                },
            )
        }

        // ---- 模型管理 ----
        SmallTitle(text = "模型管理")

        // 当前模型：官方下拉选择气泡。未下载任何模型时整行禁用并显示「未下载」；
        // 有已下载模型时可点开气泡，气泡内未下载的模型灰置不可选。
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            // 与个性化页「深浅色模式」同款官方玻璃下拉：行内值 + 箭头，点按弹出玻璃气泡
            val pageBackdrop = checkNotNull(LocalSecondaryPageBackdrop.current) {
                "ModelScreen 必须在 SecondaryScreen 内组合（需要页面采样层）"
            }
            // key 随「有无就绪模型 / 选中项」重建组件：GlassDropdownPreference 可能缓存
            // 首组合的行内文案，单纯传新 summary/items 不保证刷新（2026-12-17 修复）
            key(anyInstalled, selectedModel) {
            GlassDropdownPreference(
                onSelectedIndexChange = { idx ->
                    val picked = models.getOrNull(idx)
                    if (picked != null && picked.id != selectedModel &&
                        ModelStorage.isModelReady(context, picked.id)
                    ) {
                        selectedModel = picked.id
                        AssociationPrefs.setSelectedModel(context, picked.id)
                        // 切换模型：释放旧 session，下次触发联想时懒加载新模型（P2）
                        scope.launch { OnnxAssociationEngine.releaseSuspending() }
                    }
                },
                items = models.map {
                    if (ModelStorage.isModelReady(context, it.id)) it.displayName
                    else "${it.displayName}（未下载）"
                },
                selectedIndex = models.indexOfFirst { it.id == selectedModel }.coerceAtLeast(0),
                title = "当前模型",
                backdrop = pageBackdrop,
                enabled = anyInstalled,
                summary = if (anyInstalled) null else "未下载",
                visuals = tintedPopupVisuals(state.appColorIndex),
            )
            }
        }

        // 两个模型行：BasicComponent 标准行高 + 右侧官方 Button 胶囊
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            for (m in models) {
                val downloading =
                    modelState is ModelManager.ModelState.Downloading &&
                        (modelState as ModelManager.ModelState.Downloading).modelId == m.id
                val failed =
                    modelState is ModelManager.ModelState.Error &&
                        (modelState as ModelManager.ModelState.Error).modelId == m.id
                val installed = ModelStorage.isModelReady(context, m.id)

                val summary = when {
                    downloading -> "下载中 ${(modelState as ModelManager.ModelState.Downloading).progress}%"
                    failed -> "下载失败：${(modelState as ModelManager.ModelState.Error).message}"
                    else -> m.description
                }
                val buttonText = when {
                    downloading -> "取消"
                    failed -> "重试"
                    installed -> "卸载"
                    else -> "下载"
                }
                val onButton = when {
                    downloading -> { { ModelManager.cancelDownload() } }
                    failed -> { { ModelManager.startDownload(context, m.id) } }
                    installed -> { { ModelManager.delete(context, m.id) } }
                    else -> { { ModelManager.startDownload(context, m.id) } }
                }
                // 主题无 error 语义色：下载/重试用 primary 胶囊，卸载/取消用灰胶囊（语义色）
                val gray = installed && !downloading && !failed
                BasicComponent(
                    title = m.displayName,
                    summary = summary,
                    endActions = {
                        Button(
                            onClick = onButton,
                            colors = ButtonDefaults.buttonColors(
                                color = if (gray) MiuixTheme.colorScheme.surfaceContainerHighest
                                else MiuixTheme.colorScheme.primary,
                                contentColor = if (gray) MiuixTheme.colorScheme.onSurfaceVariantActions
                                else MiuixTheme.colorScheme.onPrimary,
                            ),
                            cornerRadius = 14.dp,
                            // 高度与 Switch 胶囊一致（Miuix 开关轨道 49×28dp），垂直内边距归零
                            minHeight = 28.dp,
                            minWidth = 56.dp,
                            insideMargin = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        ) {
                            Text(text = buttonText, style = MiuixTheme.textStyles.body2)
                        }
                    },
                )
            }
        }

    }
}

/** Java 侧桥接：ComposeView 挂载模型管理页。 */
fun mountModelPage(
    view: androidx.compose.ui.platform.ComposeView,
    state: SecondaryUiState,
    onBack: () -> Unit,
) {
    view.setContent {
        val owner = rememberPopupNavigationOwner()
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner provides owner,
        ) {
            ModelScreen(state, onBack)
        }
    }
}
