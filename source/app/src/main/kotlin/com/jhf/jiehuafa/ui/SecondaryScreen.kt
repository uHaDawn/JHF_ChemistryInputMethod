/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-13 新建（Miuix 迁移）：替代 Java 自绘 SecondaryPageActivity 模板基类。
 *              玻璃顶栏 + 吸顶折叠 + 页面级 backdrop 采样，网页弹层直接复用
 *              AboutScreen 的 WebSheet（WebSheetUiState 抽为共享基类）；
 *              NotePage（笔记演示）与 TemplatePreviewPage（界面模板演示）内容
 *              一并 Compose 化，对应旧 NoteActivity / TemplatePreviewActivity。
 *   2026-12-14 配色方案接线：SecondaryScreen 主题色改走 ColorSchemePrefs.appColors
 *              （appColorIndex 挂 WebSheetUiState 基类）；新增 LocalSecondaryPageBackdrop
 *              把骨架采样层提供给 content 内的玻璃浮层（配色页下拉用）。
 *   2026-12-14 玻璃染色：非无色方案主题切换为 MiuixTheme(controller) 模式
 *              （isDynamicColor=true）；二级页玻璃顶栏带显式染材质（GlassTint.tintedGlass
 *              方案主色叠层，高光描边与阴影保留）。无色方案玻璃保持现状不染色。
 *   2026-12-15 客户反馈短内容二级页（配色页等）无法滚动触发吸顶栏：骨架内容 Column
 *              增加动态最小高 = 视口 + 200dp 可滚余量（固定底部留白不够）。
 *   2026-12-19 空白笔记页 NotePageContent 页面标题由「接化发输入法」改为「试用键盘」。
 */
package com.jhf.jiehuafa.ui

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.jhf.jiehuafa.UiStyle
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 二级页模板状态：标题 + 共享网页弹层字段（WebSheetUiState）。
 * 子类页面直接复用同一实例驱动内容。
 */
open class SecondaryUiState : WebSheetUiState() {
    /** 页面标题（大标题与吸顶栏共用）。 */
    var title by mutableStateOf("")
    /** 笔记页正文（仅存内存，退出不保存，与旧 NoteActivity 一致）。 */
    var noteText by mutableStateOf("")
}

/**
 * 二级页玻璃浮层采样层（2026-12-14）：SecondaryScreen 骨架内部组合时通过本
 * CompositionLocal 提供给 content，content 内的 GlassDropdownPreference 等玻璃
 * 浮层用同一层采样（与骨架顶栏同层），避免 content 拿不到骨架内部 backdrop。
 */
val LocalSecondaryPageBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * Miuix 玻璃二级页骨架（与关于页同一套规范）：
 * 外层 Scaffold(Transparent) + pageBackdrop 记录整页供弹层采样；
 * GlassTopAppBar 吸顶折叠（滚动触发）；内容 = 调用方 composable，
 * 左右 12dp、底部大留白保证顶栏可完整折叠。
 */
@Composable
fun SecondaryScreen(
    state: SecondaryUiState,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 2026-12-14 配色方案：页面整套 Miuix 色板随所选方案（无色=默认蓝，其余走 MD3 生成）。
    // 2026-12-14 玻璃染色：非无色方案走 MiuixTheme(controller) 模式（isDynamicColor=true）；
    // 无色保持 colors= 直调（不染色）。themeContent 见函数尾的主题选择。
    val colorController = ColorSchemePrefs.appController(state.appColorIndex, state.dark, LocalContext.current)
    val fallbackColors = ColorSchemePrefs.appColors(state.appColorIndex, state.dark)
    val themeContent: @Composable () -> Unit = {
        val pageBackdrop = rememberLayerBackdrop()
        val scrollState = rememberScrollState()
        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        Scaffold(containerColor = Color.Transparent) { _ ->
            // 纯容器（不录制）：顶栏与内容录制层、弹层均为其子级。
            // 单一 pageBackdrop：录制层放在 Scaffold content 槽内（只录内容），
            // 顶栏在 topBar 槽是其叔侄节点——不自采样；录制层祖先链无 layerBackdrop，
            // 不触发「采样源被祖先捕获则跳过采样」——旧双层 backdrop（外层 pageBackdrop
            // 包整页 + contentBackdrop 录内容）正踩此规则，顶栏吸顶模糊被静默跳过。
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    topBar = {
                        GlassTopAppBar(
                            title = state.title,
                            isContentScrolled = scrollState.value > 0,
                            backdrop = pageBackdrop,
                            // 2026-12-14 配色染色玻璃：方案主色叠染顶栏带（无色=原材质）
                            material = tintedGlass(actionBarGlassFor(), state.appColorIndex),
                            // 渐进模糊带（同弹层 GlassBottomSheet 默认行为）：
                            // GlassTopAppBar 默认 false 只画纯色渐变遮罩，无模糊。
                            progressiveBlur = true,
                            scrollBehavior = scrollBehavior,
                            navigationIcon = {
                                // 同 AboutScreen：继承顶栏玻璃材质，箭头 tint=onBackground
                                GlassIconButton(onClick = onBack) {
                                    Icon(
                                        imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                                        contentDescription = "返回",
                                        tint = MiuixTheme.colorScheme.onBackground,
                                    )
                                }
                            },
                        )
                    },
                ) { paddingValues ->
                    // 2026-12-15 客户反馈配色页等内容偏短的二级页无法上下拖动/触发吸顶栏：
                    // 固定 200dp 底部留白不够（内容+留白仍 < 视口）。改为动态最小内容高度
                    // = 视口高度 + 200dp 可滚余量，任何内容长度都可完整滚动折叠顶栏。
                    val viewportDp = with(LocalDensity.current) {
                        LocalWindowInfo.current.containerSize.height.toDp()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(pageBackdrop)
                            .background(MiuixTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .nestedScroll(scrollBehavior.nestedScrollConnection)
                                .verticalScroll(scrollState)
                                .heightIn(min = viewportDp + 200.dp)
                                .padding(top = paddingValues.calculateTopPadding() + 12.dp)
                                // 底部留白：保证内容偏短也能滚动触发吸顶栏折叠（与关于页一致）
                                .padding(bottom = paddingValues.calculateBottomPadding() + 200.dp),
                            // 2026-12-14 content 内玻璃浮层（GlassDropdownPreference 等）
                            // 经 LocalSecondaryPageBackdrop 取骨架采样层。
                            content = {
                                CompositionLocalProvider(LocalSecondaryPageBackdrop provides pageBackdrop) {
                                    content()
                                }
                            },
                        )
                    }
                }
                // 共享玻璃网页弹层（同关于页：等高、标题单行可拖、同心圆角）
                WebSheet(state, pageBackdrop)
            }
        }
    }
    // 2026-12-14 玻璃染色主题接线：非无色方案走 MiuixTheme(controller) 模式
    // （isDynamicColor=true，玻璃自动激活官方染色路径）；无色走 colors= 直调。
    if (colorController != null) {
        MiuixTheme(controller = colorController, content = themeContent)
    } else {
        MiuixTheme(colors = fallbackColors, content = themeContent)
    }
}

/** Java 侧桥接（同 mountAbout）：ComposeView 挂载 + 浮层返回事件 owner。 */
fun mountSecondary(
    view: ComposeView,
    state: SecondaryUiState,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    view.setContent {
        val owner = rememberPopupNavigationOwner()
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
            SecondaryScreen(state, onBack, content)
        }
    }
}

/** Java 入口：空白笔记页（旧 NoteActivity）。 */
fun mountNote(view: ComposeView, state: SecondaryUiState, onBack: () -> Unit) =
    mountSecondary(view, state, onBack) { NotePageContent(state) }

/** Java 入口：界面模板演示页（旧 TemplatePreviewActivity）。 */
fun mountTemplatePreview(view: ComposeView, state: SecondaryUiState, onBack: () -> Unit) =
    mountSecondary(view, state, onBack) { TemplatePreviewContent(state) }

// ------------------------------------------------------------------
// 示例内容页（对应旧 NoteActivity / TemplatePreviewActivity）
// ------------------------------------------------------------------

/**
 * 空白笔记页内容（旧 NoteActivity）：大标题 + 输入卡，进入自动聚焦唤起软键盘。
 * 内容仅存内存，退出不保存。
 */
@Composable
fun NotePageContent(state: SecondaryUiState) {
    state.title = "试用键盘"
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val view = LocalView.current
    // 进入页面即聚焦并唤起软键盘（旧 NoteActivity 行为）
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        val imm = view.context
            .getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
            as? android.view.inputmethod.InputMethodManager
        imm?.showSoftInput(view, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
    }
    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(top = 22.dp)) {
        BasicTextField(
            value = state.noteText,
            onValueChange = { state.noteText = it },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp)
                .padding(16.dp)
                .focusRequester(focusRequester),
            textStyle = MiuixTheme.textStyles.body1
                .copy(color = MiuixTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
            decorationBox = { inner ->
                Box {
                    if (state.noteText.isEmpty()) {
                        Text(
                            text = "在此输入…",
                            style = MiuixTheme.textStyles.body1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

/**
 * 界面模板演示页内容（旧 TemplatePreviewActivity）：
 * 链接行 / 开关行 / 分组卡示例，网页行打开共享 WebSheet。
 */
@Composable
fun TemplatePreviewContent(state: SecondaryUiState) {
    state.title = "界面模板"
    var swA by remember { mutableStateOf(true) }
    var swB by remember { mutableStateOf(false) }

    SmallTitle(text = "示例信息")
    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        ArrowPreference(
            title = "示例网页",
            endActions = {
                Text(text = "打开", color = MiuixTheme.colorScheme.onSurfaceVariantActions)
            },
            onClick = { state.openWeb("示例网页", "https://example.com") },
        )
        BasicComponent(title = "版本号", summary = "1.2.0")
        BasicComponent(title = "构建时间", summary = "2026-12-19")
    }

    SmallTitle(text = "示例设置")
    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        SwitchPreference(
            title = "示例开关 A",
            checked = swA,
            onCheckedChange = { swA = it },
        )
        SwitchPreference(
            title = "示例开关 B",
            checked = swB,
            onCheckedChange = { swB = it },
        )
        ArrowPreference(
            title = "示例链接行",
            endActions = {
                Text(text = "查看", color = MiuixTheme.colorScheme.onSurfaceVariantActions)
            },
            onClick = { },
        )
    }

    // 更多示例组：保证内容超一屏，可滚动预览吸顶栏折叠
    for (g in listOf("A", "B", "C")) {
        SmallTitle(text = "示例分组 $g")
        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            for (i in 1..4) {
                ArrowPreference(
                    title = "链接行 $i",
                    endActions = {
                        Text(text = "进入", color = MiuixTheme.colorScheme.onSurfaceVariantActions)
                    },
                    onClick = { },
                )
            }
        }
    }
}
