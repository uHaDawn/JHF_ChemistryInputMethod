/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 智能联想（A 方案）：MainSettingsState 加 modelPromptVisible；功能页新增
 *              「输入法模型管理」入口卡片；新增 ModelPromptDialog（GlassDialog 首次引导）；
 *              mountMainSettings 桥接加 onModelSettings / onModelPromptDownload /
 *              onModelPromptDismiss 三个回调。
 *   2026-12-15 功能页新增「英文单词后补全空格」开关（SwitchPreference，prefs 键
 *              english_space_after_word，默认关闭）：开启后英文模式点击候选词自动补
 *              一个空格并触发下一轮 bigram 联想，无需手动按空格。
 */
package com.jhf.jiehuafa.ui

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackInvokedDefaultInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.jhf.jiehuafa.UiStyle
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.GridView
import top.yukonga.miuix.kmp.icon.symbol.HomeButton
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 阶段3 第一步：主设置首页静态设置区（Miuix 标准 HyperOS 风格）。
 *
 * 由 Java 侧 MainActivity 通过 ComposeView 挂载，与保留的 Java 气泡浮层混跑。
 * 状态由 Activity 持有并更新（restyleAll），本界面只读状态 + 通过回调触发
 * Activity 的浮层/导航/键盘唤起，不自行管理主题取色与系统集成。
 *
 * 修改日志：
 *   2026-12-13 按官方玻璃规范（docs/zh_CN/guide/glass.md「背景采样」）重构采样结构：
 *              外层 Scaffold(containerColor=Transparent) 承载弹窗宿主，pageBackdrop 记录
 *              整个内层页面（顶栏 + 内容），玻璃浮层因此采样到卡片/文字等丰富内容，
 *              模糊 + 描边 + 投影才可见；旧结构只记录 LazyColumn 且浮层后方是白卡纯色，
 *              导致「只有动画没有玻璃效果」。GlassTopAppBar 单独采样 contentBackdrop
 *              （内容层）避免自采样。
 *              操作引导从 Java 自绘 GuidePanel 迁移为 Miuix GlassDialog 玻璃弹窗；
 *              「关于软件」右侧版本号改行值灰 onSurfaceVariantActions；
 *              顶栏副标题「你的化学学习利器」按客户要求删除。
 *   2026-12-13 删除「应用信息」组（关于软件卡片入口），主页底部新增 Miuix 官方玻璃悬浮
 *              底栏 GlassNavigationBar（主页 / 关于两档，胶囊采样 pageBackdrop、指示跟手）；
 *              点「关于」整页（含各自顶栏）水平平移切换（AnimatedContent 320ms
 *              FastOutSlowIn），关于页复用 AboutScreen 内嵌，内容底部加 82dp 底栏避让。
 *   2026-12-13 「通用」组新增「悬浮底栏」开关（prefs 键 glass_nav，Java 持久化）：
 *              开 = GlassNavigationBar 玻璃悬浮岛（220dp），关 = 澎湃OS3 风格普通底栏
 *              （官方 Miuix NavigationBar + NavigationBarItem，全宽贴底带顶部分割线）。
 *   2026-12-14 底栏改四档「主页 / 功能 / 个性化 / 关于」并拆分页面：主页保留键盘试用
 *              输入框；新增功能页（占位空页，仅顶栏标题，后续填充功能入口）；原设置页
 *              改名个性化页（顶栏「个性化」，内容为通用组：深浅色模式 / 触感反馈 /
 *              悬浮底栏）；关于页不变。「悬浮底栏」开关与旧样式底栏均保留，两种底栏
 *              同步四档（功能 GridView / 个性化 Theme 图标）。
 *              悬浮玻璃底栏改全尺寸宽度：fillMaxWidth + 左右 24dp（官方 demo 全宽用法），
 *              与组件底部悬浮距离 max(导航条高度, 24dp) 在手势导航下严格等距
 *              （rc06 字节码取证：NavigationBarInsetsKt.NavigationBarMinimumBottomPadding=24dp）。
 *   2026-12-14 底栏首档「主页」改名「开始」（标签文字改动，图标与页面内容不变），
 *              开始页顶栏标题同步由「接化发输入法」改为「开始」。
 *   2026-12-14 个性化页分栏为「显示 / 布局 / 按键效果」三个卡片：深浅色模式归显示，
 *              悬浮底栏归布局，触感反馈归按键效果；删除悬浮底栏开关的解释副标题。
 *   2026-12-14 配色方案接线：MainSettingsState 新增 appColorIndex；主题色改走
 *              ColorSchemePrefs.appColors（整套 Miuix 色板随所选方案，无色=默认蓝，
 *              其余走 MD3 TonalSpot / 壁纸莫奈生成）；显示卡片新增「配色」行入口
 *              （onColorSettings 回调跳 ColorActivity 二级页）；mainBackgroundColor
 *              改带 Context 读 prefs，保证 Java 侧系统栏底色与页面 surface 同源。
 *   2026-12-14 玻璃染色：非无色方案主题切换为 MiuixTheme(controller) 模式
 *              （isDynamicColor=true，激活官方染色路径——悬浮玻璃底栏自动染方案色）；
 *              三页玻璃顶栏带 / 深浅色下拉弹层 / 操作引导对话框显式染材质
 *              （GlassTint.tintedGlass 复刻官方 dynamicGlassMaterial：方案主色叠层，
 *              高光描边与阴影保留；低版本不透明回退容器染 MiuixTheme.colorScheme
 *              .surfaceContainer）。无色方案玻璃保持现状不染色。
 *   2026-12-14 玻璃染色统一（客户反馈弹层与页面配色不一致）：悬浮玻璃底栏显式传
 *              material（GlassNavigationBarDefaults.material() 基础 + 背景同色染层，
 *              覆盖内部 surfaceContainerHigh 默认染层），与页面/弹层同口径。
 *   2026-12-15 客户要求所有完整页可滚动触发吸顶栏：开始 / 功能 / 个性化三档由不滚动
 *              普通 Column 改为可滚动（verticalScroll + nestedScroll + 最小内容高 =
 *              视口 + 200dp 留白），顶栏 isContentScrolled 随滚动联动折叠；各页
 *              scrollBehavior 独立声明（AnimatedContent 过渡期两页并存防折叠态互污）。
 */
class MainSettingsState {
    /** 深色模式（Activity.darkMode 同步）。 */
    var dark by mutableStateOf(false)
    /** 触感反馈开关（Activity.haptic 同步，与输入法共用 prefs 键 haptic）。 */
    var haptic by mutableStateOf(true)
    /** 深浅色当前值显示名（浅色 / 深色 / 跟随系统）。 */
    var modeName by mutableStateOf("浅色")
    /** 深浅色浮层下标（Figma 131-4550 顺序：0 深色 / 1 浅色 / 2 跟随系统），供玻璃下拉选中态。 */
    var modeIndex by mutableStateOf(1)
    /** 版本号（关于软件行右侧）。 */
    var version by mutableStateOf("")
    /** 「深浅色模式」行窗口 Y 坐标（px），供 Java 气泡浮层对齐（Compose 行无法 getLocationInWindow）。 */
    var modeRowWindowY by mutableStateOf(0)
    /** 品牌 logo（Java 侧 AppIcon.logo 提供，随深浅色更新；首页大标题模式不展示，保留供后续使用）。 */
    var logo by mutableStateOf<Drawable?>(null)
    /** 操作引导玻璃底部抽屉显隐（MainActivity.refreshGuide 驱动；抽屉收起时经回调写回）。 */
    var guideVisible by mutableStateOf(false)
    /** 悬浮底栏当前页（2026-12-14 四档：0 开始 / 1 功能 / 2 个性化 / 3 关于，同级平移切换）。 */
    var tab by mutableStateOf(0)
    /** 底栏风格（2026-12-13 通用组开关）：true 玻璃悬浮岛 / false 澎湃OS3 普通底栏，prefs 键 glass_nav。 */
    var navGlass by mutableStateOf(true)
    /** 应用配色方案下标（0 无色 / 1 莫奈 / 2-8 红橙黄绿青蓝紫，2026-12-14 配色方案，MainActivity 同步）。 */
    var appColorIndex by mutableStateOf(0)
    /** 引导行「启用 接化发输入法」完成态（ImeStatusHelper.isEnabled 同步）。 */
    var guideEnabled by mutableStateOf(false)
    /** 引导行「切换到 接化发输入法」完成态（ImeStatusHelper.isCurrent 同步）。 */
    var guideCurrent by mutableStateOf(false)
    /** 首次/升级后「下载启用智能联想」引导弹层显隐（MainActivity 检测 shouldPromptDownload 驱动）。 */
    var modelPromptVisible by mutableStateOf(false)
    /** 英文单词后补全空格开关（2026-12-15，prefs 键 english_space_after_word，默认关闭）。 */
    var englishSpace by mutableStateOf(false)
}

/** 首页强调色：圆润风格统一蓝（UiStyle.ACCENT，与 AboutScreen/SecondaryScreen 共享同一声明）。 */

/** 深浅色玻璃下拉选项（与 Java ROUND_MODE_NAMES 同序：0 深色 / 1 浅色 / 2 跟随系统）。 */
private val ModeItems = listOf("深色模式", "浅色模式", "跟随系统")

/**
 * 页面背景色（ARGB），供 Activity 设置系统栏沉浸与 wrap 底色用。
 * 2026-12-14 配色方案：读 jhf_settings 的 color_app 取所选方案的 surface
 * （Java 侧需非 Composable 取色，走 ColorSchemePrefs.surfaceFor 的 MD3 管线），
 * 与 Compose 页面（MiuixTheme containerColor）保持同源；深浅色继续由 dark 决定。
 */
fun mainBackgroundColor(context: android.content.Context, dark: Boolean): Int {
    return ColorSchemePrefs.surfaceFor(context, dark)
}

@Composable
fun MainSettingsScreen(
    state: MainSettingsState,
    aboutState: AboutUiState,
    onModeSelected: (Int) -> Unit,
    onColorSettings: () -> Unit,
    onHapticToggle: (Boolean) -> Unit,
    onNavStyleToggle: (Boolean) -> Unit,
    onTrial: () -> Unit,
    onQqGroup: () -> Unit,
    onDoc: () -> Unit,
    onAuthor: () -> Unit,
    onStudioTap: () -> Unit,
    onStudioLongPress: () -> Unit,
    onLicenses: () -> Unit,
    onComponents: () -> Unit,
    onGithub: () -> Unit,
    onGuideEnable: () -> Unit,
    onGuideSwitch: () -> Unit,
    onGuideDismiss: () -> Unit,
    onGuideDismissed: () -> Unit,
    onModelSettings: () -> Unit,
    onModelPromptDownload: () -> Unit,
    onModelPromptDismiss: () -> Unit,
    onEnglishSpaceToggle: (Boolean) -> Unit,
) {
    // 2026-12-14 玻璃染色：非无色方案走 MiuixTheme(controller) 模式（isDynamicColor=true，
    // 激活官方玻璃染色路径——底栏等玻璃自动以方案色染层）；无色保持 colors= 直调（不染色）。
    val controller = ColorSchemePrefs.appController(
        state.appColorIndex, state.dark, LocalContext.current,
    )
    val themeContent: @Composable () -> Unit = {
        // 官方玻璃规范的双采样层结构：
        // - pageBackdrop：记录整个内层页面（GlassTopAppBar + 内容），供玻璃浮层采样。
        //   浮层宿主在最外层 Scaffold，不在记录范围内，无自采样；采样内容是卡片、文字、
        //   顶栏等真实页面，模糊 / 折射 / 高光描边才有可见的玻璃质感。
        // - contentBackdrop：只记录内容列表，供 GlassTopAppBar 吸顶采样（顶栏自身在
        //   pageBackdrop 内，若共用同一层会自采样）。
        val pageBackdrop = rememberLayerBackdrop()
        val contentBackdrop = rememberLayerBackdrop()
        // 2026-12-14 个性化页独立内容采样层：AnimatedContent 切换期间各页短暂并存，
        // 共用采样层会双记录互相污染采样，故每页一层（关于页在 AboutScreen 内自建）。
        val settingsBackdrop = rememberLayerBackdrop()
        // 功能页独立内容采样层（占位空页，结构与个性化页一致，后续填充功能入口无需改采样）。
        val funBackdrop = rememberLayerBackdrop()
        // 2026-12-15 客户要求所有完整页可滚动触发吸顶栏：各页 scrollBehavior 随页独立声明
        // （AnimatedContent 过渡期两页并存，共用同一 topAppBarState 会互相污染折叠态）。
        // 视口高度（px→dp）：短内容页最小内容高 = 视口 + 200dp 可滚余量。
        val viewportDp = with(LocalDensity.current) {
            LocalWindowInfo.current.containerSize.height.toDp()
        }
        Scaffold(containerColor = Color.Transparent) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(pageBackdrop)
                    .background(MiuixTheme.colorScheme.surface),
            ) {
                // 2026-12-14 开始 / 功能 / 个性化 / 关于四档同级平移切换（配合底栏）：每页
                // 自带完整顶栏、整页水平滑动；关于页直接复用 AboutScreen（含玻璃弹层与自身主题）。
                AnimatedContent(
                    targetState = state.tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        val slide = tween<IntOffset>(320, easing = FastOutSlowInEasing)
                        (slideInHorizontally(slide) { w -> w * dir } + fadeIn(tween(320)))
                            .togetherWith(
                                slideOutHorizontally(slide) { w -> -w * dir } + fadeOut(tween(200)),
                            )
                    },
                    label = "pageSwitch",
                ) { tab ->
                    when (tab) {
                    0 -> {
                        // 2026-12-15 客户要求：内容偏短的完整页也要可滚动触发吸顶栏——
                        // 开始页改可滚动 Column（原 2026-12-13「一屏放得下不滚动」要求作废）。
                        val startScroll = rememberScrollState()
                        val startBehavior = MiuixScrollBehavior(rememberTopAppBarState())
                        Scaffold(
                            topBar = {
                                GlassTopAppBar(
                                    title = "开始",
                                    isContentScrolled = startScroll.value > 0,
                                    backdrop = contentBackdrop,
                                    // 2026-12-14 配色染色玻璃：方案主色叠染顶栏带（无色=原材质）
                                    material = tintedGlass(actionBarGlassFor(), state.appColorIndex),
                                    // 渐进模糊带：滚动后顶栏折叠显示玻璃模糊。
                                    progressiveBlur = true,
                                    scrollBehavior = startBehavior,
                                )
                            },
                        ) { paddingValues ->
                            // 2026-12-14 四档拆分后开始页只保留键盘试用输入框（设置项迁入个性化页）。
                            // 排版规范不变（Card horizontal 12dp、SmallTitle 默认边距、顶栏→首组 12dp）。
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // 顶栏采样层：记录内容自身，需自带不透明背景
                                    .layerBackdrop(contentBackdrop)
                                    .background(MiuixTheme.colorScheme.surface)
                                    .nestedScroll(startBehavior.nestedScrollConnection)
                                    .verticalScroll(startScroll)
                                    // 最小内容高 = 视口 + 200dp：短内容也能滚动折叠顶栏
                                    .heightIn(min = viewportDp + 200.dp)
                                    .padding(
                                        top = paddingValues.calculateTopPadding() + 12.dp,
                                        // 2026-12-13 悬浮玻璃底栏避让（胶囊 54dp + 底部边距）
                                        bottom = paddingValues.calculateBottomPadding() + 82.dp,
                                    ),
                            ) {
                                // ---- 键盘试用输入框 ----
                                SmallTitle(text = "键盘试用输入框")
                                Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                    ArrowPreference(
                                        title = "点击唤起键盘",
                                        onClick = onTrial,
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // 2026-12-15 同开始页：空占位页也改可滚动触发吸顶栏（结构对齐个性化页）。
                        val funScroll = rememberScrollState()
                        val funBehavior = MiuixScrollBehavior(rememberTopAppBarState())
                        Scaffold(
                            topBar = {
                                GlassTopAppBar(
                                    title = "功能",
                                    isContentScrolled = funScroll.value > 0,
                                    backdrop = funBackdrop,
                                    // 2026-12-14 配色染色玻璃：方案主色叠染顶栏带（无色=原材质）
                                    material = tintedGlass(actionBarGlassFor(), state.appColorIndex),
                                    progressiveBlur = true,
                                    scrollBehavior = funBehavior,
                                )
                            },
                        ) { paddingValues ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // 功能页顶栏采样层：记录内容自身，需自带不透明背景
                                    .layerBackdrop(funBackdrop)
                                    .background(MiuixTheme.colorScheme.surface)
                                    .nestedScroll(funBehavior.nestedScrollConnection)
                                    .verticalScroll(funScroll)
                                    .heightIn(min = viewportDp + 200.dp)
                                    .padding(top = paddingValues.calculateTopPadding() + 12.dp),
                            ) {
                                SmallTitle(text = "智能")
                                Card(
                                    modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp),
                                ) {
                                    ArrowPreference(
                                        title = "输入法模型管理",
                                        onClick = onModelSettings,
                                    )
                                    // 2026-12-15 英文单词后补全空格：开启后英文模式点击候选词
                                    // 自动补一个空格并触发下一轮 bigram 联想，无需手动按空格。
                                    SwitchPreference(
                                        checked = state.englishSpace,
                                        onCheckedChange = onEnglishSpaceToggle,
                                        title = "英文单词后补全空格",
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        // 2026-12-15 同开始页：个性化页改可滚动触发吸顶栏。
                        val settingsScroll = rememberScrollState()
                        val settingsBehavior = MiuixScrollBehavior(rememberTopAppBarState())
                        Scaffold(
                            topBar = {
                                GlassTopAppBar(
                                    title = "个性化",
                                    isContentScrolled = settingsScroll.value > 0,
                                    backdrop = settingsBackdrop,
                                    // 2026-12-14 配色染色玻璃：方案主色叠染顶栏带（无色=原材质）
                                    material = tintedGlass(actionBarGlassFor(), state.appColorIndex),
                                    progressiveBlur = true,
                                    scrollBehavior = settingsBehavior,
                                )
                            },
                        ) { paddingValues ->
                            // 2026-12-14 个性化页（原设置页改名）：通用组（深浅色模式 / 触感反馈 /
                            // 悬浮底栏）从主页迁入。排版规范与主页一致。
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // 个性化页顶栏采样层：记录内容自身，需自带不透明背景
                                    .layerBackdrop(settingsBackdrop)
                                    .background(MiuixTheme.colorScheme.surface)
                                    .nestedScroll(settingsBehavior.nestedScrollConnection)
                                    .verticalScroll(settingsScroll)
                                    .heightIn(min = viewportDp + 200.dp)
                                    .padding(
                                        top = paddingValues.calculateTopPadding() + 12.dp,
                                        bottom = paddingValues.calculateBottomPadding() + 82.dp,
                                    ),
                            ) {
                                // ---- 显示 ----（2026-12-14 个性化页分栏：深浅色模式归显示组）
                                SmallTitle(text = "显示")
                                Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                    // 深浅色选择用 Miuix 玻璃下拉浮层（GlassDropdownPreference）：
                                    // 行内自带当前值 + 箭头，点按弹出玻璃材质气泡，采样整个页面
                                    // （pageBackdrop），选中回调交 Java 应用模式。
                                    GlassDropdownPreference(
                                        onSelectedIndexChange = onModeSelected,
                                        items = ModeItems,
                                        selectedIndex = state.modeIndex,
                                        title = "深浅色模式",
                                        backdrop = pageBackdrop,
                                        // 2026-12-14 配色染色玻璃：下拉弹层染材质 + 回退容器色
                                        visuals = tintedPopupVisuals(state.appColorIndex),
                                    )
                                    // 2026-12-14 配色方案入口：二级页选应用/键盘配色（9 方案 +
                                    // 键盘统一开关），页面本体 ColorActivity + ColorPageContent。
                                    ArrowPreference(
                                        title = "配色",
                                        onClick = onColorSettings,
                                    )
                                }

                                // ---- 布局 ----（2026-12-14 个性化页分栏：悬浮底栏归布局组，
                                // 按客户要求删除解释副标题）
                                SmallTitle(text = "布局")
                                Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                    // 底栏风格：开 = Miuix 玻璃悬浮底栏（GlassNavigationBar 全宽悬浮胶囊），
                                    // 关 = 澎湃OS3 风格普通底栏（Miuix NavigationBar 全宽贴底）。
                                    SwitchPreference(
                                        checked = state.navGlass,
                                        onCheckedChange = onNavStyleToggle,
                                        title = "悬浮底栏",
                                    )
                                }

                                // ---- 按键效果 ----（2026-12-14 个性化页分栏：触感反馈归按键效果组）
                                SmallTitle(text = "按键效果")
                                Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                    SwitchPreference(
                                        checked = state.haptic,
                                        onCheckedChange = onHapticToggle,
                                        title = "触感反馈",
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        AboutScreen(
                            state = aboutState,
                            onQqGroup = onQqGroup,
                            onDoc = onDoc,
                            onAuthor = onAuthor,
                            onStudioTap = onStudioTap,
                            onStudioLongPress = onStudioLongPress,
                            onLicenses = onLicenses,
                            onComponents = onComponents,
                            onGithub = onGithub,
                            bottomExtra = 82.dp,
                        )
                    }
                    }
                }
            }
            // Miuix 官方玻璃悬浮底栏（GlassNavigationBar）。按官方 demo / 文档规范：
            // 必须放在背景采样层（layerBackdrop(pageBackdrop) 的 Box）之外，否则自采样、
            // 玻璃模糊不可见；defaultWindowInsetsPadding 保留默认 true，自带悬浮底距
            // （max(导航条高度, 24dp)，rc06 字节码取证 NavigationBarMinimumBottomPadding=24dp）
            // 与横向刘海避让。2026-12-14 按用户要求改全尺寸宽度悬浮胶囊：fillMaxWidth +
            // 左右 24dp（官方 demo 全宽用法），胶囊圆角到两侧边的距离与底部悬浮距离
            // 在手势导航下严格等距（24dp）；四档主页 / 功能 / 个性化 / 关于。
            if (state.navGlass) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    GlassNavigationBar(
                        items = listOf(
                            GlassNavigationItem(
                                icon = MiuixIcons.Symbol.HomeButton.toImageVector(),
                                label = "开始",
                            ),
                            GlassNavigationItem(
                                icon = MiuixIcons.Symbol.GridView.toImageVector(),
                                label = "功能",
                            ),
                            GlassNavigationItem(
                                icon = MiuixIcons.Symbol.Theme.toImageVector(),
                                label = "个性化",
                            ),
                            GlassNavigationItem(
                                icon = MiuixIcons.Symbol.Info.toImageVector(),
                                label = "关于",
                            ),
                        ),
                        selectedIndex = state.tab,
                        onSelect = { state.tab = it },
                        backdrop = pageBackdrop,
                        // 2026-12-14 玻璃染色统一：显式染背景同色（覆盖内部 isDynamicColor
                        // 的 surfaceContainerHigh 默认染层，与页面弹层同口径）
                        material = tintedGlass(
                            top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults.material(),
                            state.appColorIndex,
                        ),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    )
                }
            } else {
                // 澎湃OS3 风格普通底栏：官方 Miuix NavigationBar（全宽贴底、surface 底色、
                // 顶部分割线、图标+文字四档等宽，NavigationBarItem 为 RowScope 项）。
                // 外层 Scaffold content 默认顶部对齐，同样需 Box 底部对齐包裹。
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    NavigationBar(modifier = Modifier.fillMaxWidth()) {
                        NavigationBarItem(
                            selected = state.tab == 0,
                            onClick = { state.tab = 0 },
                            icon = MiuixIcons.Symbol.HomeButton.toImageVector(),
                            label = "开始",
                        )
                        NavigationBarItem(
                            selected = state.tab == 1,
                            onClick = { state.tab = 1 },
                            icon = MiuixIcons.Symbol.GridView.toImageVector(),
                            label = "功能",
                        )
                        NavigationBarItem(
                            selected = state.tab == 2,
                            onClick = { state.tab = 2 },
                            icon = MiuixIcons.Symbol.Theme.toImageVector(),
                            label = "个性化",
                        )
                        NavigationBarItem(
                            selected = state.tab == 3,
                            onClick = { state.tab = 3 },
                            icon = MiuixIcons.Symbol.Info.toImageVector(),
                            label = "关于",
                        )
                    }
                }
            }
            // 操作引导：Miuix 玻璃弹窗，采样同一 pageBackdrop（官方 GlassDialog 规范）。
            GuideDialog(state, pageBackdrop, onGuideEnable, onGuideSwitch, onGuideDismiss, onGuideDismissed)
            // 智能联想：首次/升级后下载引导弹层。
            ModelPromptDialog(state, pageBackdrop, onModelPromptDownload, onModelPromptDismiss)
        }
    }
    // 2026-12-14 玻璃染色主题接线：非无色方案走 MiuixTheme(controller) 模式
    // （isDynamicColor=true，底栏等玻璃自动激活官方染色路径）；无色走 colors= 直调。
    val fallbackColors = ColorSchemePrefs.appColors(state.appColorIndex, state.dark)
    if (controller != null) {
        MiuixTheme(controller = controller, content = themeContent)
    } else {
        MiuixTheme(colors = fallbackColors, content = themeContent)
    }
}

/**
 * 操作引导玻璃弹窗（替代旧 Java GuidePanel 自绘贴底卡）。
 * 一比一对齐官方 GlassDialog 规范（DialogContentLayout.kt + 官方 demo）：
 * - title 由组件渲染：居中、title4 字号 Medium、与内容间距 12dp；
 * - 面板尺寸走 DialogDefaults 默认：maxWidth 420dp、insideMargin 24dp、圆角 32dp；
 * - 正文按客户要求居左（官方 summary 为居中，故改在 content 内 body1 左对齐）；
 * - 动作区用官方 GlassDialogButton（minHeight 50dp、圆角 16dp），两按钮
 *   Row(spacedBy 12dp) + weight(1f) 平分宽度（官方 demo 标准布局）。
 * 注意：关闭时不能 if (show) 包裹调用，需保留组合直到离场动画播完。
 */
@Composable
private fun GuideDialog(
    state: MainSettingsState,
    backdrop: LayerBackdrop,
    onEnable: () -> Unit,
    onSwitch: () -> Unit,
    onDismiss: () -> Unit,
    onDismissed: () -> Unit,
) {
    GlassDialog(
        show = state.guideVisible,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissed,
        backdrop = backdrop,
        // 2026-12-14 配色染色玻璃：对话框染材质（无色=原材质）+ 低版本回退容器染方案容器色
        material = tintedGlass(dialogGlassFor(), state.appColorIndex),
        containerColor = tintedGlassContainer(),
        title = "操作引导",
    ) {
        // 正文不用 summary 插槽（官方渲染为居中），改在 content 内居左排版；
        // 标题→正文、正文→按钮行统一取官方 DialogContentLayout 的 12dp 间距节奏。
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = when {
                    !state.guideEnabled -> "在「其他输入法」中找到并启用「接化发输入法」"
                    !state.guideCurrent -> "在「其他输入法」中选择「接化发输入法」"
                    else -> "全部步骤已完成，现在可以使用化学输入键盘了。"
                },
                style = MiuixTheme.textStyles.body1,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassDialogButton(
                    onClick = onEnable,
                    enabled = !state.guideEnabled,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (state.guideEnabled) "已启用" else "前往启用",
                        style = MiuixTheme.textStyles.button,
                    )
                }
                GlassDialogButton(
                    onClick = onSwitch,
                    enabled = !state.guideCurrent,
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (state.guideCurrent) "已切换" else "前往切换",
                        style = MiuixTheme.textStyles.button,
                    )
                }
            }
        }
    }
}

/**
 * 智能联想：首次安装及版本升级后首次打开时的下载引导弹层（仿 GuideDialog 玻璃规范）。
 * 「下载启用」跳模型管理页；「暂不」或点外部关闭后记当前版本已提示，同版本不再弹。
 */
@Composable
private fun ModelPromptDialog(
    state: MainSettingsState,
    backdrop: LayerBackdrop,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
) {
    GlassDialog(
        show = state.modelPromptVisible,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismiss,
        backdrop = backdrop,
        material = tintedGlass(dialogGlassFor(), state.appColorIndex),
        containerColor = tintedGlassContainer(),
        title = "智能联想",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "可下载本地神经模型，在上屏文字后预测下一个词，让输入更顺手。模型约 19 MB，不会内置进安装包。",
                style = MiuixTheme.textStyles.body1,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassDialogButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "暂不", style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = onDownload,
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "下载启用", style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/**
 * Java 侧桥接：MainActivity 是 Java Activity，无法直接调用 @Composable 函数，
 * 由本函数包裹 setContent。回调由 Java 以 kotlin.jvm.functions.Function0/Function1 传入。
 */
fun mountMainSettings(
    view: ComposeView,
    state: MainSettingsState,
    aboutState: com.jhf.jiehuafa.ui.AboutUiState,
    onModeSelected: (Int) -> Unit,
    onColorSettings: () -> Unit,
    onHapticToggle: (Boolean) -> Unit,
    onNavStyleToggle: (Boolean) -> Unit,
    onTrial: () -> Unit,
    onQqGroup: () -> Unit,
    onDoc: () -> Unit,
    onAuthor: () -> Unit,
    onStudioTap: () -> Unit,
    onStudioLongPress: () -> Unit,
    onLicenses: () -> Unit,
    onComponents: () -> Unit,
    onGithub: () -> Unit,
    onGuideEnable: () -> Unit,
    onGuideSwitch: () -> Unit,
    onGuideDismiss: () -> Unit,
    onGuideDismissed: () -> Unit,
    onModelSettings: () -> Unit,
    onModelPromptDownload: () -> Unit,
    onModelPromptDismiss: () -> Unit,
    onEnglishSpaceToggle: (Boolean) -> Unit,
) {
    view.setContent {
        // Miuix 玻璃浮层（GlassDropdownPreference / GlassBottomSheet）内部用 NavigationBackHandler
        // 拦截返回，需要 LocalNavigationEventDispatcherOwner。普通 ComposeView.setContent 不像
        // activity-compose 那样自动提供它，这里手动建一个根 dispatcher 并桥接系统返回。
        val owner = rememberPopupNavigationOwner()
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
            MainSettingsScreen(
                state, aboutState, onModeSelected, onColorSettings, onHapticToggle, onNavStyleToggle, onTrial,
                onQqGroup, onDoc, onAuthor, onStudioTap, onStudioLongPress,
                onLicenses, onComponents, onGithub,
                onGuideEnable, onGuideSwitch, onGuideDismiss, onGuideDismissed,
                onModelSettings, onModelPromptDownload, onModelPromptDismiss,
                onEnglishSpaceToggle,
            )
        }
    }
}

/**
 * 创建并桥接导航事件 dispatcher：根 dispatcher 由 rememberNavigationEventDispatcherOwner 管理生命周期，
 * API 33+ 用 OnBackInvokedDefaultInput 接到 Activity 的 OnBackInvokedDispatcher，玻璃浮层打开时
 * 返回键先收浮层；低版本无系统预测性返回接口，浮层仍可用点按空白收起（返回交还 Activity 处理）。
 */
@Composable
internal fun rememberPopupNavigationOwner(): NavigationEventDispatcherOwner {
    val owner = rememberNavigationEventDispatcherOwner(parent = null)
    val activity = LocalContext.current as? ComponentActivity
    DisposableEffect(owner, activity) {
        if (Build.VERSION.SDK_INT >= 33 && activity != null) {
            owner.navigationEventDispatcher.addInput(
                OnBackInvokedDefaultInput(activity.onBackInvokedDispatcher)
            )
        }
        onDispose { }
    }
    return owner
}
