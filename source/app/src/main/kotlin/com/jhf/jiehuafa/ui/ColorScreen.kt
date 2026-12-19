/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 本程序分发时希望它有用，但不提供任何担保，甚至不含适销性或特定用途
 * 适用性的默示担保。详见 GNU 通用公共许可证。
 *
 * 你应已随本程序收到一份 GNU 通用公共许可证副本；如果没有，请见
 * <https://www.gnu.org/licenses/>。
 *
 * 修改日志：
 *   2026-12-14 新建：配色二级页（个性化 → 显示 → 配色），应用/键盘两个配色选择行
 *              +「键盘配色跟随应用」开关（默认开，开时键盘行灰置禁用）；莫奈仅
 *              Android 12+ 可选。
 *   2026-12-14 客户要求调整卡片分栏：应用 / 键盘两个配色选择行合并同一卡片，
 *              跟随开关单独一张卡，两卡均无分组标题。
 *   2026-12-14 真机修复：GlassDropdownPopup 宿主 Box 处于 verticalScroll Column
 *              （高度约束无限）时触发 "Size(x x 2147483647) is out of range" 崩溃；
 *              GlassPopupVisuals.containerColor 覆盖会关闭玻璃采样路径；
 *              GlassPopupItem 的 icon 槽按文字语义色 tint（彩色圆点变黑）。
 *   2026-12-14 选色交互重构（客户要求）：放弃下拉气泡，改用与网页弹层（WebSheet）
 *              同款的官方 GlassBottomSheet 玻璃弹层；弹层内为 GBoard 式三列色块
 *              网格——每格「方案真实主色圆块（accentFor / 壁纸莫奈）+ 名称 +
 *              选中描边环」，莫奈在 Android 12 以下整格灰置；选择行保留
 *              「值槽色点 + 名称」预览（自绘行不受 GlassPopupItem tint 限制）。
 *   2026-12-14 选中描边调整（客户要求）：浅色用白色、深色沿用 onBackground 白，
 *              且画在色块外侧（58dp 外圈环 + 52dp 色块居中，描边不遮盖色块）。
 *   2026-12-14 色块升级为 MD3 三主色饼状图（客户要求）：primary 占左半圆、
 *              secondary 右上四分之一、tertiary 右下四分之一（Canvas drawArc）；
 *              ColorSchemePrefs.schemeColors(context, index, dark) 暴露 MD3 三主色
 *              （无色方案主色保持定稿 #2E73F3，配两色由同种子 MD3 生成；莫奈走壁纸
 *              种子同一 TonalSpot 管线）；选择行值槽 16dp 圆点同步换饼图。
 *   2026-12-15 新增「兼容性壁纸取色」开关（客户要求）：单独卡片，默认值按系统版本
 *              （Android 12 以前默认开，12 及以上默认关），持久化 jhf_settings 的
 *              color_compat 键；实装：开启后低版本「莫奈取色」方案不再置灰（用壁纸
 *              静态取色替代官方 dynamic color），见 ColorSchemePrefs.compatEnabled /
 *              monetAvailable(context) / monetSeed(context)。
 *   2026-12-15 开关动画修复：切换兼容开关时原实现立即整树重建，销毁 Compose 树导致
 *              Switch 滑动动画被打断；改为只有「应用配色=莫奈」时才延后 300ms 重建，
 *              其余方案只存 prefs（莫奈项灰置状态由 monetOk 依赖 state.compatWallpaper
 *              增量重组刷新）。副标题精简为「从壁纸中静态提取配色的兼容性功能」。
 */
package com.jhf.jiehuafa.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.jhf.jiehuafa.ime.ChemKeyboardView
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 配色二级页状态：应用 / 键盘方案下标 + 统一开关（值由 ColorActivity 同步与持久化）。
 */
class ColorUiState : SecondaryUiState() {
    /** 应用配色方案下标（页内显示；主题接线同 WebSheetUiState.appColorIndex）。 */
    var appIndex by mutableStateOf(0)
    /** 键盘配色方案下标（页内显示；实际生效 = sync ? appIndex : keyIndex）。 */
    var keyIndex by mutableStateOf(0)
    /** 键盘配色是否跟随应用（默认 true）。 */
    var sync by mutableStateOf(true)
    /** 兼容性壁纸取色（2026-12-15 占位开关，默认关；功能后续接入）。 */
    var compatWallpaper by mutableStateOf(false)
}

/** Java 侧桥接：ComposeView 挂载配色二级页（骨架 + 内容），回调由 Function1 传入。 */
fun mountColorPage(
    view: ComposeView,
    state: ColorUiState,
    onBack: () -> Unit,
    onAppSelected: (Int) -> Unit,
    onKeySelected: (Int) -> Unit,
    onSyncToggle: (Boolean) -> Unit,
    onCompatToggle: (Boolean) -> Unit,
) {
    view.setContent {
        val owner = rememberPopupNavigationOwner()
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
            SecondaryScreen(state, onBack) {
                ColorPageContent(state, onAppSelected, onKeySelected, onSyncToggle, onCompatToggle)
            }
        }
    }
}

/** 指定方案的 MD3 三主色（primary / secondary / tertiary，饼状图预览用）。 */
@Composable
private fun schemeColors(index: Int, dark: Boolean): List<Color> {
    val context = LocalContext.current
    return remember(index, dark) {
        ColorSchemePrefs.schemeColors(context, index, dark).map { Color(it) }
    }
}

/**
 * 三色饼状圆（MD3 主色拼接，2026-12-14 客户要求）：
 * 最主要强调色（primary）占左半圆，secondary 右上四分之一，tertiary 右下四分之一。
 */
@Composable
private fun ColorPieSwatch(sizeDp: Dp, colors: List<Color>) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        // Compose 角度：0°=3 点方向顺时针；左半圆 = 6 点经 9 点到 12 点
        drawArc(colors[0], startAngle = 90f, sweepAngle = 180f, useCenter = true)
        drawArc(colors[1], startAngle = 270f, sweepAngle = 90f, useCenter = true)
        drawArc(colors[2], startAngle = 0f, sweepAngle = 90f, useCenter = true)
    }
}

/**
 * 选择行：左标题，右侧「当前方案主色圆点 + 名称」值槽（自绘行，色点为方案真实主色）。
 * 点击打开对应配色弹层；enabled=false（键盘跟随应用）时整行 38% 灰置且不可点。
 */
@Composable
private fun ColorSchemeRow(
    title: String,
    selectedIndex: Int,
    enabled: Boolean,
    displayItems: List<String>,
    colors: List<Color>,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onOpen() }
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MiuixTheme.textStyles.body1.copy(color = MiuixTheme.colorScheme.onBackground),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            ColorPieSwatch(16.dp, colors)
            Spacer(Modifier.width(8.dp))
            Text(
                text = displayItems[selectedIndex],
                style = MiuixTheme.textStyles.body1.copy(
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                ),
            )
        }
    }
}

/**
 * 弹层单个色块格（GBoard 式）：圆形方案真实主色块 + 名称；选中格加主色描边环。
 * enabled=false（莫奈低版本）整格 38% 灰置且点选无效。
 */
@Composable
private fun RowScope.ColorSwatchCell(
    name: String,
    colors: List<Color>,
    selected: Boolean,
    enabled: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 选中描边画在色块外侧（外描边）：58dp 外圈环 + 52dp 饼状色块居中，描边不遮盖色块
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center,
        ) {
            ColorPieSwatch(52.dp, colors)
            if (selected) {
                // 2026-12-14 客户要求：选中描边浅色用白色（深色沿用 onBackground 白），
                // 且画在色块外侧（外描边）
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .border(
                            width = 3.dp,
                            color = if (dark) MiuixTheme.colorScheme.onBackground else Color.White,
                            shape = CircleShape,
                        ),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = name,
            style = MiuixTheme.textStyles.body2.copy(
                color = if (selected) MiuixTheme.colorScheme.onBackground
                else MiuixTheme.colorScheme.onSurfaceVariantActions,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 配色选择弹层（GlassBottomSheet，与网页弹层同款官方玻璃组件）：
 * 标题 + GBoard 式三列色块网格（9 方案），点选即回调并关闭。
 */
@Composable
private fun ColorSheet(
    title: String,
    selectedIndex: Int,
    displayItems: List<String>,
    dark: Boolean,
    monetOk: Boolean,
    backdrop: top.yukonga.miuix.kmp.blur.Backdrop,
    show: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    GlassBottomSheet(
        show = show,
        onDismissRequest = onDismiss,
        backdrop = backdrop,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 24.dp),
        ) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.title3.copy(
                    color = MiuixTheme.colorScheme.onBackground,
                ),
            )
            Spacer(Modifier.height(12.dp))
            ColorSchemePrefs.NAMES.chunked(3).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEachIndexed { col, name ->
                        val index = ColorSchemePrefs.NAMES.indexOf(name)
                        ColorSwatchCell(
                            name = displayItems[index],
                            colors = schemeColors(index, dark),
                            selected = selectedIndex == index,
                            enabled = index != ColorSchemePrefs.IDX_MONET || monetOk,
                            dark = dark,
                        ) {
                            onDismiss()
                            onSelect(index)
                        }
                    }
                    // 补齐空位（9 恰好 3x3，防御性行高不塌陷）
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/**
 * 配色页内容：应用 / 键盘配色选择行合并一卡（无分组标题），跟随开关单独一卡。
 * 行点击打开 GlassBottomSheet 配色弹层（与网页弹层同款官方玻璃组件）。
 */
@Composable
fun ColorPageContent(
    state: ColorUiState,
    onAppSelected: (Int) -> Unit,
    onKeySelected: (Int) -> Unit,
    onSyncToggle: (Boolean) -> Unit,
    onCompatToggle: (Boolean) -> Unit,
) {
    val pageBackdrop = checkNotNull(LocalSecondaryPageBackdrop.current) {
        "ColorPageContent 必须在 SecondaryScreen 内组合（需要页面采样层）"
    }
    val dark = state.dark
    // 2026-12-15 莫奈可用性随兼容性壁纸取色：Android 12 以前开启兼容后同样可选。
    // 依赖 state.compatWallpaper 以便开关切换后立即重算（否则莫奈项灰置状态不刷新）。
    val context = LocalContext.current
    val monetOk = remember(state.compatWallpaper) {
        ColorSchemePrefs.monetAvailable(context)
    }
    // 莫奈不可用时选项文案改为不可用提示；索引不变（0-8 与 NAMES 一一对应）。
    val displayItems = remember(monetOk) {
        if (monetOk) ColorSchemePrefs.NAMES
        else ColorSchemePrefs.NAMES.mapIndexed { i, n ->
            if (i == ColorSchemePrefs.IDX_MONET) "莫奈取色（需 Android 12+）" else n
        }
    }

    var showAppSheet by remember { mutableStateOf(false) }
    var showKeySheet by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                ColorSchemeRow(
                    title = "应用配色",
                    selectedIndex = state.appIndex,
                    enabled = true,
                    displayItems = displayItems,
                    colors = schemeColors(state.appIndex, dark),
                    onOpen = { showAppSheet = true },
                )
                ColorSchemeRow(
                    title = "键盘配色",
                    // 打开期间行内当前值显示为应用方案（与生效值一致）
                    selectedIndex = if (state.sync) state.appIndex else state.keyIndex,
                    enabled = !state.sync,
                    displayItems = displayItems,
                    colors = schemeColors(if (state.sync) state.appIndex else state.keyIndex, dark),
                    onOpen = { showKeySheet = true },
                )
            }
            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                SwitchPreference(
                    checked = state.sync,
                    onCheckedChange = onSyncToggle,
                    title = "键盘配色跟随应用",
                )
            }
            // 2026-12-15 兼容性壁纸取色：单独卡片，功能占位（开关持久化，行为后续接入）
            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                SwitchPreference(
                    checked = state.compatWallpaper,
                    onCheckedChange = onCompatToggle,
                    title = "兼容性壁纸取色",
                    summary = "从壁纸中静态提取配色的兼容性功能",
                )
            }
        }

        // 应用配色弹层（与网页弹层同款官方玻璃弹层）
        ColorSheet(
            title = "应用配色",
            selectedIndex = state.appIndex,
            displayItems = displayItems,
            dark = dark,
            monetOk = monetOk,
            backdrop = pageBackdrop,
            show = showAppSheet,
            onDismiss = { showAppSheet = false },
            onSelect = onAppSelected,
        )

        // 键盘配色弹层
        ColorSheet(
            title = "键盘配色",
            selectedIndex = if (state.sync) state.appIndex else state.keyIndex,
            displayItems = displayItems,
            dark = dark,
            monetOk = monetOk,
            backdrop = pageBackdrop,
            show = showKeySheet,
            onDismiss = { showKeySheet = false },
            onSelect = onKeySelected,
        )
    }
}
