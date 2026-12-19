/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.ui

import android.graphics.drawable.Drawable
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.jhf.jiehuafa.R
import com.jhf.jiehuafa.ThirdParty
import com.jhf.jiehuafa.UiStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「关于软件」页（Miuix 玻璃规范版，2026-12-13 迁移自 Java 自绘 AboutActivity 版面）。
 *
 * 布局结构与首页 MainSettingsScreen 同一套官方规范：
 * 外层 Scaffold(Transparent) + 单一 pageBackdrop 录制内容层，GlassTopAppBar 吸顶与
 * 玻璃弹层均与其同级采样同一 backdrop（避免采样源被祖先捕获而跳过模糊）；内容 = 软件卡（logo + 版本 +
 * 交流群/文档两行）→ 作者信息组 → 许可与鸣谢组，全部走 Card + ArrowPreference。
 * 交互（QQ 深链、HAGO 6 连击彩蛋、作者主页外链）仍由 Java 侧回调承担。
 *
 * 修改日志：
 *   2026-12-13 客户要求标题区调整（同日两次纠正后定稿：静态态页面不要任何文字大标题，
 *              图片标题居上对齐顶栏标题文字位置；「关于软件」只作为滚动后玻璃吸顶栏标题）：
 *              顶栏移出 Scaffold topBar 槽改为 Box 顶部叠放（topBar 槽会把内容顶到栏下），
 *              title 随 canScrollBackward 动态取「关于软件」/空串；内容顶部 = 状态栏 + 12dp。
 *              ①「JHFcime / 接化发 化学输入法」文字改为设计稿静态 SVG 渲染图
 *              ic_about_title（drawable-nodpi，295:75 透明底），深色态按项目惯例代码选
 *              ic_about_title_dark（内嵌位图黑色像素经 PIL 改白、蓝色 c 保留）；
 *              ②版本号字号改为卡片组头（SmallTitle）同款 textStyles.subtitle。
 *   2026-12-13 按 Figma 349-172（页面／关于软件／浅色·圆润）重排版面：
 *              顶部大标题区 = 「JHFcime」（c 取强调色）+「接化发 化学输入法」+ 版本灰字，
 *              下方大留白；作者卡改为头像 + 「哈潚 uHaDawn」/「这也是乐趣啊」整行点击；
 *              原「软件信息」卡与「作者信息」组头取消，出品工作室（HAGo）/ 软件交流群 /
 *              应用文档并入一张卡；「许可与鸣谢」组头与三行许可卡保持。
 *              作者头像接入客户提供的 ic_author_avatar（drawable-nodpi）。
 *   2026-12-13 清单弹层与网页弹层从 Java 自绘（AboutSheet / WebSheetDialog）迁移为
 *              Miuix 玻璃弹层，严格对照官方 GlassBottomSheetDemo / GlassHalfBottomSheetDemo：
 *              清单 = progressiveBlur 大弹层（高度随内容自适应、GlassCard + BasicComponent 行、
 *              ✕ 在 startAction）+ AnimatedContent 列表↔全文横向推入二级页；
 *              网页 = 半屏弹层 + AndroidView(WebView)，行为对齐旧 WebSheetDialog
 *              （历史回退、在浏览器中打开、加载绕圈、加载失败提示、forceDark）。
 *   2026-12-14 配色方案接线：WebSheetUiState 新增 appColorIndex（Java 侧同步），
 *              AboutScreen 主题色改走 ColorSchemePrefs.appColors——整套 Miuix 色板
 *              随所选配色方案（无色=默认 #2E73F3，其余走 MD3 TonalSpot / 壁纸莫奈生成）。
 *   2026-12-14 玻璃染色：非无色方案主题切换为 MiuixTheme(controller) 模式
 *              （isDynamicColor=true，底部弹层 WebSheet 自动激活官方染色路径）；
 *              关于页玻璃顶栏带显式染材质（GlassTint.tintedGlass 方案主色叠层，
 *              高光描边与阴影保留）。无色方案玻璃保持现状不染色。
 *   2026-12-14 玻璃染色统一（客户反馈弹层与页面配色不一致）：清单/网页两个底部弹层
 *              显式传 material（GlassBottomSheetDefaults.material() 基础 + 背景同色
 *              染层，覆盖内部 surfaceContainerHigh 默认染层）与 containerColor
 *              （方案容器色回退），与普通页面同口径。
 *   2026-12-14 清单弹层卡片颜色对齐完整页（客户反馈卡片色不一致）：弹层内 GlassCard
 *              （半透明玻璃材质，透出弹层染色层导致色不实）换为页面同款实色 Card。
 *   2026-12-14 弹层链接色随配色方案（客户反馈「项目地址」仍是固定蓝）：固定 Accent
 *              常量改主题 primary（无色方案下 primary 仍为同一蓝，视觉不变）。
 */
/**
 * 网页弹层共享状态（2026-12-13 抽出）：关于页与二级页模板（SecondaryScreen）
 * 共用同一个 GlassBottomSheet 网页弹层组件 WebSheet。
 */
open class WebSheetUiState {
    /** 深色模式（Activity 读取 prefs 同步）。 */
    var dark by mutableStateOf(false)
    /** 应用配色方案下标（0 无色 / 1 莫奈 / 2-8 红橙黄绿青蓝紫，2026-12-14 配色方案）。 */
    var appColorIndex by mutableStateOf(0)
    /** 网页弹层是否显示。 */
    var webShown by mutableStateOf(false)
    /** 网页弹层初始标题（收到网页 title 后替换）。 */
    var webTitle by mutableStateOf("")
    /** 网页弹层加载地址。 */
    var webUrl by mutableStateOf("")
    /** 网页弹层会话号：每次打开 +1，强制重建 WebView 与标题/加载状态。 */
    var webSession by mutableStateOf(0)

    /** 打开网页弹层（应用文档 / GitHub / 项目地址）。 */
    fun openWeb(title: String, url: String) {
        webTitle = title
        webUrl = url
        webSession++
        webShown = true
    }
}

class AboutUiState : WebSheetUiState() {
    /** 版本号（标题区「版本 x.y.z」行）。 */
    var version by mutableStateOf("")
    /** 应用 logo（AppIcon.logo，随深浅色更新，含 G2 描边）。 */
    var logo by mutableStateOf<Drawable?>(null)
    /** 作者头像（2026-12-13：ic_author_avatar，作者卡左侧 56dp 圆角图）。 */
    var avatar by mutableStateOf<Drawable?>(null)
    /** HAGO 工作室图标（ic_studio / ic_studio_dark，6 连击进调试页）。 */
    var studio by mutableStateOf<Drawable?>(null)

    // ---- 玻璃弹层状态（2026-12-13 迁移自 Java AboutSheet / WebSheetDialog） ----
    /** 清单弹层是否显示。 */
    var listShown by mutableStateOf(false)
    /** 清单弹层标题（「第三方许可清单」/「第三方组件」）。 */
    var listTitle by mutableStateOf("")
    /** 清单条目（ThirdParty.licenses() / components()）。 */
    var listItems by mutableStateOf<List<ThirdParty.Item>>(emptyList())
    /** 非空 = 清单弹层当前显示该条目的全文二级页。 */
    var docItem by mutableStateOf<ThirdParty.Item?>(null)
    /** 全文正文；null = 加载中。 */
    var docText by mutableStateOf<String?>(null)

    /** 打开清单弹层（许可 / 组件）。 */
    fun openList(items: List<ThirdParty.Item>, title: String) {
        listItems = items
        listTitle = title
        docItem = null
        docText = null
        listShown = true
    }
}

/** 强调色与首页统一（UiStyle.ACCENT 标准蓝，SecondaryScreen 共用）。 */
internal val Accent = Color(UiStyle.ACCENT)

@Composable
fun AboutScreen(
    state: AboutUiState,
    onQqGroup: () -> Unit,
    onDoc: () -> Unit,
    onAuthor: () -> Unit,
    onStudioTap: () -> Unit,
    onStudioLongPress: () -> Unit,
    onLicenses: () -> Unit,
    onComponents: () -> Unit,
    onGithub: () -> Unit,
    // 2026-12-13 内嵌主页（悬浮底栏同级切换）时传入底栏避让高度；独立 AboutActivity 用默认 0。
    bottomExtra: Dp = 0.dp,
) {
    // 2026-12-14 配色方案：页面整套 Miuix 色板随所选方案（无色=默认蓝，其余走 MD3 生成）。
    // 2026-12-14 玻璃染色：非无色方案走 MiuixTheme(controller) 模式（isDynamicColor=true，
    // 底部弹层等玻璃自动激活官方染色路径）；无色保持 colors= 直调（不染色）。
    val colorController = ColorSchemePrefs.appController(state.appColorIndex, state.dark, LocalContext.current)
    val fallbackColors = ColorSchemePrefs.appColors(state.appColorIndex, state.dark)
    val themeContent: @Composable () -> Unit = {
        val pageBackdrop = rememberLayerBackdrop()
        val listState = rememberLazyListState()
        // 小人渐隐：随列表上滑透明度从 1 降到 0（与吸顶栏渐显对称、方向相反）。
        // 以标题 item 的滚动偏移为滚动距离；标题 item 滚出（firstVisibleItemIndex>0）后恒为 0。
        val density = LocalDensity.current
        val personAlpha by remember {
            derivedStateOf {
                if (listState.firstVisibleItemIndex > 0) {
                    0f
                } else {
                    val dy = listState.firstVisibleItemScrollOffset.toFloat()
                    val fade = with(density) { 160.dp.toPx() }
                    (1f - dy / fade).coerceIn(0f, 1f)
                }
            }
        }
        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        Scaffold(containerColor = Color.Transparent) { _ ->
            // 容器层：内容录制层与玻璃表面（顶栏/弹层）同级叠放。
            // 不能用双层 backdrop——顶栏若采样 contentBackdrop，其录制层 LazyColumn 正被
            // 祖先 pageBackdrop 捕获，命中 Miuix「采样源由祖先捕获则跳过该次采样」规则，
            // 导致完整页顶栏渐变模糊失效（弹层采样未被祖先捕获的 pageBackdrop 故正常）。
            Box(modifier = Modifier.fillMaxSize()) {
                // 内容录制层：pageBackdrop 仅录 LazyColumn，玻璃表面在其外，不自采样。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(pageBackdrop)
                        .background(MiuixTheme.colorScheme.surface),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .background(MiuixTheme.colorScheme.surface),
                        // 2026-12-13 阻力回弹由 MiuixTheme 注入的 LocalOverscrollFactory 提供，
                        // 不显式加 overScrollVertical()（会与顶栏 nestedScroll 连接冲突，吸顶回不去）。
                        contentPadding = PaddingValues(
                            // 2026-12-13 客户要求逐步微调：12 → +30 → +20 → -8 → -4 = 状态栏 + 50dp；
                            // 静态态顶栏空标题透明，滚动后图片从玻璃栏下穿过。
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 50.dp,
                            // 2026-12-13 客户要求：内容偏短、滚不动就触发不了玻璃吸顶栏折叠，
                            // 底部补一段空白可滚长度（滑到底会留白，属预期），保证顶栏可完整折叠。
                            bottom = 280.dp + bottomExtra,
                        ),
                    ) {
                        // ---- 标题区（Figma 349-172）：SVG 渲染图 JHFcime + 接化发 化学输入法 ----
                        item {
                            Column(
                                modifier = Modifier.padding(
                                    start = 27.dp,
                                    end = 25.dp,
                                    // 设计稿标题下方留大片空白再进作者卡；留白≈小人高度(167dp)，
                                    // 让小人完整落在留白区内、作者卡下移到设计位置（原 96dp 偏上）。
                                    bottom = 166.dp,
                                ),
                            ) {
                                // 2026-12-13 客户要求：文字标题改为设计稿静态 SVG 渲染图
                                // （ic_about_title，4x 透明位图，295:75 原始比例）。
                                // 深浅色走代码选资源（项目惯例，同 _dark 图标对）：
                                // 深色版把内嵌位图与 path 的黑色像素改为白色，蓝色 c 保留。
                                // 2026-12-13 客户要求缩小一点且中心坐标不变：
                                // 宽取内容区 85%、Column 内水平居中（中心仍落在内容区中线上）。
                                Image(
                                    painter = painterResource(
                                        if (state.dark) R.drawable.ic_about_title_dark
                                        else R.drawable.ic_about_title
                                    ),
                                    contentDescription = "接化发 化学输入法",
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .align(Alignment.CenterHorizontally)
                                        .aspectRatio(295f / 75f),
                                )
                                Text(
                                    text = "版本 " + state.version,
                                    // 与「许可与鸣谢」组头（SmallTitle）同字号：textStyles.subtitle
                                    style = MiuixTheme.textStyles.subtitle,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        }

                        // ---- 作者卡：头像 + 哈潚 uHaDawn / 这也是乐趣啊（整行点击进作者主页）----
                        item {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                // 小人装饰图标（Figma 349-172）：112×167dp 原始比例，
                                // 右缘距屏幕右 24dp，底缘贴作者卡顶缘（向上溢入标题留白区）。
                                // 浅色 #E4E9F3 / 深色 #0F1D3A；先于 Card 声明，保证卡片盖在其上。
                                // 小人装饰图标（Figma 349-172）：112×167dp 原始比例，右缘距屏 24dp，
                                // 底缘贴作者卡顶缘，向上溢入标题留白区；浅色 #E4E9F3 / 深色 #0F1D3A。
                                // 用显式 Modifier.layout 控制：测量报告 0×0（绝不撑高作者卡，
                                // 卡片与下方卡间距保持规范 12dp），放置坐标写死 placeRelative(0, -h)，
                                // 使底缘精确等于卡顶——不依赖任何隐式对齐，杜绝落点漂移。
                                // 先于 Card 声明，保证卡片盖在其上（最底图层）。
                                Icon(
                                    painter = painterResource(R.drawable.ic_person),
                                    contentDescription = null,
                                    tint = if (state.dark) Color(0xFF0F1D3A) else Color(0xFFE4E9F3),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(end = 24.dp)
                                        .layout { measurable, constraints ->
                                            // 给子项无限高约束测原尺寸，父侧只报 0×0
                                            val placeable = measurable.measure(
                                                constraints.copy(
                                                    minWidth = 0,
                                                    minHeight = 0,
                                                    maxHeight = Constraints.Infinity,
                                                ),
                                            )
                                            layout(0, 0) {
                                                // 左移一个自身宽度使右缘落在 padding 后位置（距屏 24dp），
                                                // 上移一个自身高度使底缘 y=0 = 作者卡顶缘。
                                                placeable.placeRelative(
                                                    -placeable.width,
                                                    -placeable.height,
                                                )
                                            }
                                        }
                                        .width(112.dp)
                                        .height(167.dp)
                                        // 随上滑渐隐（绘制阶段读取 personAlpha，避免触发重组）
                                        .graphicsLayer { alpha = personAlpha },
                                )
                                Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onAuthor)
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                ) {
                                    // 2026-12-13 作者头像改为独立资源 ic_author_avatar（客户提供），
                                    // state.avatar 缺失时回退 AppIcon.logo（state.logo）兜底。
                                    (state.avatar ?: state.logo)?.let { d ->
                                        Image(
                                            bitmap = d.toComposeBitmap(56.dp).asImageBitmap(),
                                            contentDescription = "作者头像",
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "哈潚 uHaDawn",
                                            style = MiuixTheme.textStyles.title4,
                                        )
                                        Text(
                                            text = "这也是乐趣啊",
                                            style = MiuixTheme.textStyles.body2,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                    Icon(
                                        imageVector = MiuixIcons.Symbol.ChevronForward.toImageVector(),
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                    )
                                }
                                }
                            }
                        }

                        // ---- 工作室与入口：出品工作室（HAGo）/ 软件交流群 / 应用文档 ----
                        item {
                            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                // 点击 → 网页弹层；长按 5 秒 → 开发调试页。
                                // 长按触发后松手时 clickable 仍会回调 onClick，用标志位吞掉这一次点击。
                                var studioLongPressHandled by remember { mutableStateOf(false) }
                                ArrowPreference(
                                    title = "出品工作室",
                                    modifier = Modifier.longPress5s {
                                        studioLongPressHandled = true
                                        onStudioLongPress()
                                    },
                                    endActions = {
                                        state.studio?.let { d ->
                                            // 高度 14dp，宽度按原图比例自适应；不再硬写 116dp 宽，
                                            // 避免强制拉伸变形，同时比原 20dp 更小巧。
                                            Image(
                                                bitmap = d.toComposeBitmap(14.dp).asImageBitmap(),
                                                contentDescription = "HAGo Studio",
                                                modifier = Modifier.height(14.dp),
                                            )
                                        }
                                    },
                                    onClick = {
                                        if (studioLongPressHandled) {
                                            studioLongPressHandled = false
                                        } else {
                                            onStudioTap()
                                        }
                                    },
                                )
                                ArrowPreference(
                                    title = "软件交流群",
                                    endActions = {
                                        Text(
                                            text = "加入",
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = onQqGroup,
                                )
                                ArrowPreference(
                                    title = "应用文档",
                                    endActions = {
                                        Text(
                                            text = "访问",
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = onDoc,
                                )
                            }
                        }

                        // ---- 许可与鸣谢 ----
                        item { SmallTitle(text = "许可与鸣谢") }
                        item {
                            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                ArrowPreference(
                                    title = "第三方许可清单",
                                    endActions = {
                                        Text(
                                            text = "查看",
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = onLicenses,
                                )
                                ArrowPreference(
                                    title = "第三方组件",
                                    endActions = {
                                        Text(
                                            text = "查看",
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = onComponents,
                                )
                                ArrowPreference(
                                    title = "前往 GitHub",
                                    endActions = {
                                        Text(
                                            text = "访问",
                                            color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        )
                                    },
                                    onClick = onGithub,
                                )
                            }
                        }
                    }
                }
                // 吸顶栏叠放顶部：静态态空标题让位图片标题（不渲染任何文字），
                // 滚动后 isContentScrolled 开玻璃并显示「关于软件」（吸顶栏标题）。
                // 与内容录制层同级、采样 pageBackdrop：玻璃表面不在录制范围内，
                // 采样源也不被祖先 backdrop 捕获。
                // progressiveBlur = true：GlassTopAppBar 默认 false 只画 bandBrush 纯色
                // 渐变遮罩、无模糊；开启后才像弹层（GlassBottomSheet）一样画渐进模糊带。
                GlassTopAppBar(
                    title = if (listState.canScrollBackward) "关于软件" else "",
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = pageBackdrop,
                    // 2026-12-14 配色染色玻璃：方案主色叠染顶栏带（无色=原材质）
                    material = tintedGlass(actionBarGlassFor(), state.appColorIndex),
                    progressiveBlur = true,
                    scrollBehavior = scrollBehavior,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    // 2026-12-13 客户要求删除返回键：页面切换由主页悬浮底栏承担，
                    // 独立 AboutActivity 路径交系统返回手势退出。
                )
            }

            // 玻璃弹层：清单（许可/组件 + 全文二级页）与网页（2026-12-13 迁移自 Java 自绘弹层）。
            ListSheet(state, pageBackdrop)
            WebSheet(state, pageBackdrop)
        }
    }
    // 2026-12-14 玻璃染色主题接线：非无色方案走 MiuixTheme(controller) 模式
    // （isDynamicColor=true，底部弹层等玻璃自动激活官方染色路径）；无色走 colors= 直调。
    if (colorController != null) {
        MiuixTheme(controller = colorController, content = themeContent)
    } else {
        MiuixTheme(colors = fallbackColors, content = themeContent)
    }
}

// ===========================================================================
// 玻璃弹层（2026-12-13 迁移自 AboutSheet.java / WebSheetDialog.java）
// ===========================================================================

/** 全文资产缓存（路径 → 正文）：与旧 AboutSheet.assetCache 等价，重开不再解压 assets。 */
private val assetCache = HashMap<String, String>()

/** 全文页标题：licenses/ 路径为「许可证全文」，其余为「组件文档」（与旧 AboutSheet.openDoc 一致）。 */
private fun docTitleOf(item: ThirdParty.Item): String =
    if (item.asset.startsWith("licenses/")) "许可证全文" else "组件文档"

/**
 * 清单弹层：按官方 GlassBottomSheetDemo 规范实现——progressiveBlur 标题栏悬浮并随滚动
 * 绘制渐进模糊带、insideMargin 归零由内容自带水平 12dp、关闭钮在 startAction（左侧，
 * tint=onSurface）、内容为 verticalScroll Column + GlassCard + BasicComponent 行；
 * 弹层高度随内容自适应（组件封顶），不设固定屏高比例。
 * 列表↔全文横向推入二级页保留（返回手势先退一层，与旧交互一致）。
 */
@Composable
private fun ListSheet(state: AboutUiState, backdrop: Backdrop) {
    val listScroll = rememberScrollState()
    val docScroll = rememberScrollState()
    val doc = state.docItem
    val ctx = LocalContext.current
    // 正文异步读取（带缓存），与旧 readAsset 行为一致；读失败显示错误行。
    LaunchedEffect(doc) {
        if (doc == null) return@LaunchedEffect
        val cached = assetCache[doc.asset]
        if (cached != null) {
            state.docText = cached
            return@LaunchedEffect
        }
        state.docText = null
        val text = withContext(Dispatchers.IO) {
            try {
                ctx.assets.open(doc.asset).use { input ->
                    val buf = ByteArray(input.available())
                    val n = input.read(buf)
                    String(buf, 0, maxOf(n, 0), Charsets.UTF_8)
                }
            } catch (e: Throwable) {
                "文件读取失败：${doc.asset}"
            }
        }
        assetCache[doc.asset] = text
        if (state.docItem === doc) state.docText = text
    }
    GlassBottomSheet(
        show = state.listShown,
        // 返回手势：全文页先退回列表，列表主页才关闭整块弹层（与旧 AboutSheet.handleBack 一致）。
        onDismissRequest = {
            if (state.docItem != null) {
                state.docItem = null
                state.docText = null
            } else {
                state.listShown = false
            }
        },
        backdrop = backdrop,
        // 2026-12-14 玻璃染色统一（客户要求弹层与普通页面配色一致）：显式染背景同色
        // （覆盖内部 isDynamicColor 的 surfaceContainerHigh 默认染层），回退容器同口径
        material = tintedGlass(top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults.material(), state.appColorIndex),
        containerColor = tintedGlassContainer(),
        insideMargin = DpSize.Zero,
        progressiveBlur = true,
        scrollOffset = { (if (state.docItem != null) docScroll else listScroll).value.toFloat() },
        title = doc?.let { docTitleOf(it) } ?: state.listTitle,
        startAction = {
            // 官方规范：关闭/返回圆钮放 startAction（左侧）。
            GlassIconButton(
                onClick = {
                    if (state.docItem != null) {
                        state.docItem = null
                        state.docText = null
                    } else {
                        state.listShown = false
                    }
                },
                modifier = Modifier.padding(start = 12.dp),
            ) {
                if (state.docItem != null) {
                    Icon(
                        imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                        contentDescription = "返回",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                } else {
                    Icon(
                        imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                        contentDescription = "关闭",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        endAction = if (doc != null) {
            {
                // 全文页右侧补 ✕：返回手势只退列表，这里一键关整个弹层。
                GlassIconButton(
                    onClick = { state.listShown = false; state.docItem = null },
                    modifier = Modifier.padding(end = 12.dp),
                ) {
                    Icon(
                        imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                        contentDescription = "关闭",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        } else null,
    ) { innerPadding ->
        AnimatedContent(
            targetState = doc,
            transitionSpec = {
                // 进全文页：新页从右推入、旧页左移淡出；返回方向相反（旧二级页推入动画对齐）。
                val dir = if (targetState != null) 1 else -1
                (slideInHorizontally(tween(320)) { it * dir * 2 / 3 } + fadeIn(tween(320)))
                    .togetherWith(slideOutHorizontally(tween(320)) { -it * dir * 2 / 3 } + fadeOut(tween(200)))
            },
            label = "aboutSheetPage",
        ) { pageDoc ->
            if (pageDoc == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(listScroll)
                        .padding(innerPadding)
                        .padding(horizontal = 12.dp)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.listItems.forEach { item ->
                        // 2026-12-14 客户反馈：弹层卡片色要与完整页一致——GlassCard 是玻璃
                        // 半透明材质（透出弹层染色层，色不实），换页面同款实色 Card。
                        Card(modifier = Modifier.fillMaxWidth()) {
                            BasicComponent(
                                title = item.title,
                                summary = item.authors,
                                onClick = { state.docItem = item },
                                endActions = {
                                    // 许可卡带外链时给「项目地址」操作（旧 card() 行为），页内网页弹层打开。
                                    if (item.url.isNotEmpty() && item.asset.startsWith("licenses/")) {
                                        Text(
                                            text = "项目地址",
                                            style = MiuixTheme.textStyles.body2,
                                            // 2026-12-14 链接色随配色方案：固定蓝 Accent 改主题 primary
                                            color = MiuixTheme.colorScheme.primary,
                                            // BasicComponent 的 endActions 内部 Row 未设 verticalAlignment（默认顶对齐），
                                            // 文字比 24dp 箭头矮，会被顶对齐而偏上；显式垂直居中，与卡片中线对齐。
                                            modifier = Modifier
                                                .align(Alignment.CenterVertically)
                                                .clickable {
                                                    state.openWeb(item.title, item.url)
                                                },
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Icon(
                                        imageVector = MiuixIcons.Symbol.ChevronForward.toImageVector(),
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        modifier = Modifier.align(Alignment.CenterVertically),
                                    )
                                },
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(docScroll)
                        .padding(innerPadding)
                        .padding(horizontal = 12.dp)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                ) {
                    Text(
                        text = state.docText ?: "加载中…",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/**
 * 网页弹层：按官方半屏 GlassBottomSheetDemo（GlassHalfBottomSheetDemo）规范——
 * 默认 progressiveBlur、insideMargin 水平 12dp，弹层不传 title/startAction/endAction
 * （组件标题行是纯居中 Text，长标题换行且无遮罩），顶栏整行在内容区自绘；
 * 高度与清单弹层一致：清单 13 张卡超出组件封顶（窗口高 − 顶部内缩，见
 * BottomSheetContentLayout contentMaxH），网页弹层直接请求同一封顶值，被组件夹取后总高相同。
 * 行为对齐旧 WebSheetDialog：http(s) 内部加载、其它 scheme 交系统、主文档失败提示页、
 * 加载绕圈、标题随网页更新、forceDark 跟随深浅色；深色下宿主 Context 强制 uiMode=NIGHT_YES，
 * 让飞书文档等支持 prefers-color-scheme 的网页（外观设为跟随系统时）原生切深色；
 * 历史回退钮可回退时出现在左侧；
 * 顶栏为内容区自绘一行（组件标题行不支持长标题遮罩）：圆钮与标题同行垂直居中，
 * 标题单行可横向拖动 + 左右 24dp 面板色渐变遮罩；高度补偿后与清单弹层总高一致。
 */
// 网页弹层只加载应用内置的许可证/项目主页等固定 URL，不接收外部输入，故开启 JS 无 XSS 风险。
@android.annotation.SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun WebSheet(state: WebSheetUiState, backdrop: Backdrop) {
    // 与清单弹层等高：请求组件封顶值（窗口高 − 状态栏内缩），不足部分由组件按标题栏裁剪。
    val density = LocalDensity.current
    val winHpx = LocalWindowInfo.current.containerSize.height
    val topInsetPx = WindowInsets.statusBars.getTop(density)
    val webH = if (winHpx > 0)
        with(density) { (winHpx - topInsetPx).coerceAtLeast(0).toDp() } - 90.dp
    else LocalConfiguration.current.screenHeightDp.dp
    val cardColor = if (state.dark) Color(0xFF242424) else Color(0xFFFFFFFF)
    var liveTitle by remember(state.webSession) { mutableStateOf("") }
    var canGoBack by remember(state.webSession) { mutableStateOf(false) }
    var loading by remember(state.webSession) { mutableStateOf(true) }
    var web by remember(state.webSession) { mutableStateOf<WebView?>(null) }
    val ctx = LocalContext.current
    GlassBottomSheet(
        show = state.webShown,
        onDismissRequest = { state.webShown = false },
        backdrop = backdrop,
        // 2026-12-14 玻璃染色统一：网页弹层同背景色染层（与页面一致）
        material = tintedGlass(top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults.material(), state.appColorIndex),
        containerColor = tintedGlassContainer(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                // 2026-12-13 与屏幕圆角同心（旧 WebSheetDialog.applyBottomCorners 同款）：
                // 卡片左右（insideMargin 12dp）与底部边距一致为 12dp，且不再被导航栏内缩
                // 顶起——卡片底边真正贴近屏幕底，底角圆角才能与屏幕物理圆角同心。
                .padding(bottom = 12.dp),
        ) {
            // 顶栏自绘（不用组件标题行，其纯 Text 无法处理长标题）：
            // 圆钮与标题同一行、垂直居中，版面同旧 WebSheetDialog。
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
            ) {
                GlassIconButton(
                    onClick = { if (canGoBack) web?.goBack() else state.webShown = false },
                    modifier = Modifier.align(Alignment.CenterStart),
                ) {
                    if (canGoBack) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                            contentDescription = "返回上一页",
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    } else {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                            contentDescription = "关闭",
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
                Row(modifier = Modifier.align(Alignment.CenterEnd)) {
                    if (canGoBack) {
                        // 可回退时左侧变返回钮，✕ 移到右侧，保证任何时候都能直接关弹层。
                        GlassIconButton(onClick = { state.webShown = false }) {
                            Icon(
                                imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                                contentDescription = "关闭",
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    GlassIconButton(onClick = {
                        val u = web?.url ?: state.webUrl
                        try {
                            val i = android.content.Intent(
                                android.content.Intent.ACTION_VIEW, android.net.Uri.parse(u))
                            i.addCategory(android.content.Intent.CATEGORY_BROWSABLE)
                            ctx.startActivity(i)
                        } catch (ignored: Throwable) {
                        }
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_open_in_browser),
                            contentDescription = "在浏览器中打开",
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }
                // 标题盒：左右让出 44dp 圆钮 + 12dp 间距；单行可横向拖动。
                // （2026-12-13 客户要求删除左右渐变遮罩。）
                key(state.webSession) {
                    val titleScroll = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .height(44.dp)
                            .padding(horizontal = 56.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .horizontalScroll(titleScroll),
                        ) {
                            Text(
                                text = liveTitle.ifEmpty { state.webTitle },
                                fontSize = MiuixTheme.textStyles.title4.fontSize,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                maxLines = 1,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // 左下 / 右下圆角与屏幕圆角同心：屏幕圆角半径 R（API 31+ WindowInsets
            // .getRoundedCorner）时卡片底角取 R−12dp，与 12dp 边距配合两圆心重合；
            // 取不到（旧系统 / 无圆角屏）回退 22dp（旧 applyBottomCorners 同款）。
            val view = LocalView.current
            val bottomRadius = remember(state.webSession) {
                var cr = 22.dp
                if (android.os.Build.VERSION.SDK_INT >= 31) {
                    try {
                        val ins = view.rootWindowInsets
                        var r = 0f
                        for (pos in intArrayOf(
                            android.view.RoundedCorner.POSITION_BOTTOM_LEFT,
                            android.view.RoundedCorner.POSITION_BOTTOM_RIGHT,
                        )) {
                            val c = ins?.getRoundedCorner(pos)
                            if (c != null) r = kotlin.math.max(r, c.radius.toFloat())
                        }
                        if (r > 0f) {
                            cr = with(density) {
                                (r - 12f * density.density).coerceAtLeast(0f).toDp()
                            }
                        }                    } catch (ignored: Throwable) {
                    }
                }
                cr
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(webH)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            topEnd = 22.dp,
                            bottomStart = bottomRadius,
                            bottomEnd = bottomRadius,
                        )
                    )
                    .background(cardColor),
            ) {
            key(state.webSession) {
                AndroidView(
                    factory = { c ->
                        // 深色支持：飞书文档等现代网页按 prefers-color-scheme 原生切换深色
                        // （飞书外观设为「跟随系统」时生效）。WebView 上报该值取自宿主 Context
                        // 的 uiMode 夜间标志，而应用深色是手动设置、Activity 不跟随系统夜间，
                        // 因此深色下给 WebView 包一层 uiMode=NIGHT_YES 的配置 Context。
                        val webCtx = if (state.dark) {
                            val cfg = android.content.res.Configuration(c.resources.configuration)
                            cfg.uiMode = (cfg.uiMode and
                                    android.content.res.Configuration.UI_MODE_NIGHT_MASK.inv()) or
                                    android.content.res.Configuration.UI_MODE_NIGHT_YES
                            c.createConfigurationContext(cfg)
                        } else c
                        WebView(webCtx).apply {
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            val s: WebSettings = settings
                            s.javaScriptEnabled = true
                            s.domStorageEnabled = true
                            s.setSupportZoom(true)
                            s.builtInZoomControls = true
                            s.displayZoomControls = false
                            s.loadWithOverviewMode = true
                            s.useWideViewPort = true
                            s.allowFileAccess = false
                            s.allowContentAccess = false
                            if (android.os.Build.VERSION.SDK_INT >= 29) {
                                @Suppress("DEPRECATION")
                                s.forceDark =
                                    if (state.dark) WebSettings.FORCE_DARK_ON else WebSettings.FORCE_DARK_OFF
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView, req: WebResourceRequest,
                                ): Boolean {
                                    val u = req.url
                                    val scheme = u.scheme
                                    if ("http" == scheme || "https" == scheme) return false
                                    try {
                                        view.context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW, u))
                                    } catch (ignored: Throwable) {
                                    }
                                    return true
                                }

                                override fun onReceivedError(
                                    view: WebView, req: WebResourceRequest, err: WebResourceError,
                                ) {
                                    if (!req.isForMainFrame) return
                                    val fg = if (state.dark) "#EDEDED" else "#1A1A1A"
                                    val bg = if (state.dark) "#242424" else "#FFFFFF"
                                    view.loadDataWithBaseURL(
                                        null,
                                        "<html><body style='margin:0;background:$bg;color:$fg;" +
                                                "font:16px sans-serif;text-align:center;padding-top:30%'>" +
                                                "网页加载失败<br><br>请检查网络连接后重新打开</body></html>",
                                        "text/html", "utf-8", null,
                                    )
                                }

                                override fun onPageStarted(
                                    view: WebView, url: String?, favicon: android.graphics.Bitmap?,
                                ) {
                                    canGoBack = view.canGoBack()
                                }

                                override fun onPageFinished(view: WebView, url: String?) {
                                    canGoBack = view.canGoBack()
                                }

                                override fun doUpdateVisitedHistory(
                                    view: WebView, url: String?, isReload: Boolean,
                                ) {
                                    canGoBack = view.canGoBack()
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView, p: Int) {
                                    loading = p < 100
                                }

                                override fun onReceivedTitle(view: WebView, t: String?) {
                                    if (!t.isNullOrEmpty()) liveTitle = t
                                }
                            }
                            loadUrl(state.webUrl)
                            web = this
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp),
                )
            }
            }
        }
    }
    // 关闭 / 换页会话后释放 WebView（旧 realDismiss 同款：停加载、清页面、销毁）。
    DisposableEffect(state.webSession) {
        onDispose {
            web?.let { w ->
                w.stopLoading()
                w.loadUrl("about:blank")
                w.destroy()
            }
            web = null
        }
    }
}

/** 按给定高度 rasterize Drawable 为 Bitmap（宽按原始比例，density 取当前环境）。 */
@Composable
private fun Drawable.toComposeBitmap(heightDp: androidx.compose.ui.unit.Dp): android.graphics.Bitmap {
    val d = this
    val px = with(LocalDensity.current) { heightDp.roundToPx() }
    val w = if (d.intrinsicHeight > 0 && d.intrinsicWidth > 0)
        (px.toFloat() * d.intrinsicWidth / d.intrinsicHeight).toInt() else px
    val bmp = android.graphics.Bitmap.createBitmap(w.coerceAtLeast(1), px,
        android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    d.setBounds(0, 0, w, px)
    d.draw(canvas)
    return bmp
}

/**
 * Java 侧桥接（同 mountMainSettings）：AboutActivity 用 ComposeView 挂载本页。
 * 玻璃浮层（清单 / 网页弹层）内部 NavigationBackHandler 拦截返回，依赖本页
 * 桥接的 LocalNavigationEventDispatcherOwner（rememberPopupNavigationOwner）。
 */
fun mountAbout(
    view: ComposeView,
    state: AboutUiState,
    onQqGroup: () -> Unit,
    onDoc: () -> Unit,
    onAuthor: () -> Unit,
    onStudioTap: () -> Unit,
    onStudioLongPress: () -> Unit,
    onLicenses: () -> Unit,
    onComponents: () -> Unit,
    onGithub: () -> Unit,
) {
    view.setContent {
        val owner = rememberPopupNavigationOwner()
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
            AboutScreen(
                state, onQqGroup, onDoc, onAuthor,
                onStudioTap, onStudioLongPress, onLicenses, onComponents, onGithub,
            )
        }
    }
}

/**
 * 5 秒长按检测：只观察手势、不消费事件，因此不影响内部 clickable 的正常点击与按压态。
 * 按满 5 秒仍未松手时回调 onLongPress；提前松手或滑出取消都不触发。
 */
private fun Modifier.longPress5s(onLongPress: () -> Unit): Modifier = this.pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(pass = PointerEventPass.Initial)
        // 在 5 秒内等待松手或取消；超时说明手指一直按着，判定为长按。
        // waitForUpOrCancellation 无论正常松手还是被取消都会让本块返回，只有超时才是长按。
        val releasedOrCancelled = withTimeoutOrNull(5000L) {
            waitForUpOrCancellation(pass = PointerEventPass.Initial)
            true
        } != null
        if (!releasedOrCancelled) {
            onLongPress()
        }
    }
}
