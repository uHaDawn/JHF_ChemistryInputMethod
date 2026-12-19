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
 */
package com.jhf.jiehuafa.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.jhf.jiehuafa.UiStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.SchemeTonalSpot
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * 配色方案中枢（2026-12-14）。
 *
 * 九种配色方案（个性化 → 显示 → 配色 二级页选择）：
 *   0 无色      = 现有默认方案（强调色固定 #2E73F3，页面走 light/darkColorScheme 直调，
 *                 键面走既有键面配色规范，不参与 MD3 生成——保持「无色=当前默认」语义）
 *   1 莫奈取色  = Material You 壁纸取色（仅 Android 12+ 可选；页面走 ThemeController
 *                 MonetLight/MonetDark，键面复用 ChemKeyboardView 壁纸种子管线）
 *   2..8 红橙黄绿青蓝紫 = 固定色相种子，走 MD3（Material You color utilities）
 *                 TonalSpot / Spec2021 规范生成整套色板（页面 ThemeController，键面
 *                 SchemeTonalSpot.primary——同一管线同一对比度规范）
 *
 * 应用配色改 Compose 页面整套 Miuix 主题色；键盘配色改 Java 自绘键面的强调色系
 * （accent 派生色：回车键帽、选中元素、气泡描边、下描边等；键面结构色
 * kbBg/键帽/操作键维持客户定稿的键面配色规范不变）。
 *
 * prefs 键（jhf_settings）：color_app（应用方案下标）、color_key（键盘方案下标）、
 * color_sync（键盘是否跟随应用，默认 true）、color_compat（兼容性壁纸取色，
 * 未设置时按系统版本给默认：Android 12 以前 true / 12 及以上 false）。
 *
 * 2026-12-15 兼容性壁纸取色实装：Android 12 以前没有官方 dynamic color，开启该开关后
 * 「莫奈取色」方案改为从系统壁纸静态提取种子色（ChemKeyboardView 的 WallpaperColors
 * → 壁纸位图量化兜底管线）；Android 12 及以上默认关闭，走官方 system_accent1_500 种子。
 * 种子来源统一收口在 monetSeed(context)，页面 / 键面 / 预览全部经它取色。
 *
 * 2026-12-15 官方莫奈种子修正：原先用 android.R.color.system_accent1_500 当官方种子，
 * 实测 HyperOS 上该资源是系统主题强调色、并不等于壁纸色（关掉兼容开关后配色不匹配
 * 壁纸）。改为调用系统原生壁纸取色 API——ChemKeyboardView.systemWallpaperSeed
 * （WallpaperManager#getWallpaperColors，Android 8.1+），只有它不可得时才退
 * system_accent1_500，再退兼容管线。
 *
 * 注意：Miuix 的 colorsFromSeed / monetSystemColors 是 internal，因此页面端统一走
 * public 的 ThemeController（colorSchemeMode + keyColor + currentColors()）。
 *
 * 2026-12-15 「发生反应」键配色修正：原先用 accent 二次派生容器（tone90/tone25）并把
 * accent 本身当字色，莫奈方案下强调色是壁纸原始鲜艳中间调（v≈0.78），浅色模式字底对比
 * 不足、观感不协调。改为 reactKeyColors()：无色给客户定稿两色，其余方案取同一 MD3
 * TonalSpot scheme 的 primaryContainer（键帽）与 primary（字色）。
 */
object ColorSchemePrefs {

    const val IDX_NONE = 0   // 无色（默认 #2E73F3）
    const val IDX_MONET = 1  // 莫奈取色（壁纸，API 31+）
    const val IDX_RED = 2
    const val IDX_ORANGE = 3
    const val IDX_YELLOW = 4
    const val IDX_GREEN = 5
    const val IDX_CYAN = 6
    const val IDX_BLUE = 7
    const val IDX_PURPLE = 8

    const val KEY_APP = "color_app"
    const val KEY_KEY = "color_key"
    const val KEY_SYNC = "color_sync"
    /** 兼容性壁纸取色开关（2026-12-15，默认值按系统版本，见 compatEnabled）。 */
    const val KEY_COMPAT = "color_compat"

    /** 方案显示名（与下标一一对应）。 */
    val NAMES = listOf("无色", "莫奈取色", "红", "橙", "黄", "绿", "青", "蓝", "紫")

    /**
     * 固定色相 MD3 种子色（Material You color utilities 的 HCT 源色，TonalSpot 生成）。
     * 0/1 位置无种子：无色不走生成管线，莫奈走系统壁纸。蓝用项目强调色 #2E73F3 做种子，
     * 与「无色」的视觉基因保持同源。
     */
    val SEEDS: List<Long?> = listOf(
        null,                       // 0 无色
        null,                       // 1 莫奈取色
        0xFFE03B32,                 // 2 红
        0xFFE8710A,                 // 3 橙
        0xFFF0B526,                 // 4 黄
        0xFF43A047,                 // 5 绿
        0xFF0BA5BE,                 // 6 青
        0xFF2E73F3,                 // 7 蓝
        0xFF8E4CD1,                 // 8 紫
    )

    /** 莫奈取色仅 Android 12+（dynamic color 壁纸取色）可用。 */
    /**
     * 兼容性壁纸取色（2026-12-15 实装）：为不支持官方莫奈取色的系统从壁纸中静态提取配色。
     * 未设置过时按系统版本给默认值——Android 12 以前没有官方 dynamic color，
     * 默认开启兼容取色；Android 12 及以上默认关闭（优先走官方 system_accent 取色）。
     */
    @JvmStatic
    fun compatEnabled(context: Context): Boolean {
        val sp = context.getSharedPreferences("jhf_settings", Context.MODE_PRIVATE)
        if (!sp.contains(KEY_COMPAT)) return Build.VERSION.SDK_INT < 31
        return sp.getBoolean(KEY_COMPAT, false)
    }

    /**
     * 「莫奈取色」方案是否可用：Android 12+ 官方支持；
     * 低版本仅在兼容性壁纸取色开启时可用（用静态取色替代）。
     */
    @JvmStatic
    fun monetAvailable(context: Context): Boolean =
        Build.VERSION.SDK_INT >= 31 || compatEnabled(context)

    /**
     * 莫奈壁纸种子色统一入口（页面色板 / 键面 / 预览共用）：
     * - 兼容性取色关闭（Android 12 及以上默认）→ **谷歌原生壁纸取色**：系统 API
     *   WallpaperManager#getWallpaperColors（Android 8.1+）拿系统基于壁纸算好的
     *   主/次/三级色挑最鲜艳的一个，不做自研量化；系统壁纸色不可得时退系统
     *   dynamic color 强调色 system_accent1_500。
     * - 兼容性取色开启（Android 12 以前默认，或用户手动开启）→ 自研静态取色管线
     *   （WallpaperColors → 壁纸位图量化兜底），补偿系统不支持莫奈的机型。
     */
    @JvmStatic
    fun monetSeed(context: Context): Int {
        if (!compatEnabled(context)) {
            val seed = com.jhf.jiehuafa.ime.ChemKeyboardView.systemWallpaperSeed(context)
            if (seed != 0) return seed
            try {
                return context.getResources()
                    .getColor(android.R.color.system_accent1_500, context.getTheme())
            } catch (t: Throwable) {
                // 部分 ROM 未提供 system_accent1_500，落到兼容管线
            }
        }
        return com.jhf.jiehuafa.ime.ChemKeyboardView.monetAccent(context)
    }

    @JvmStatic
    fun appIndex(sp: SharedPreferences): Int = sp.getInt(KEY_APP, 0).coerceIn(0, NAMES.size - 1)

    @JvmStatic
    fun keyIndex(sp: SharedPreferences): Int = sp.getInt(KEY_KEY, 0).coerceIn(0, NAMES.size - 1)

    @JvmStatic
    fun syncEnabled(sp: SharedPreferences): Boolean = sp.getBoolean(KEY_SYNC, true)

    /** 键盘实际生效方案：统一时跟随应用。 */
    @JvmStatic
    fun effectiveKeyIndex(sp: SharedPreferences): Int =
        if (syncEnabled(sp)) appIndex(sp) else keyIndex(sp)

    /**
     * 应用配色 → ThemeController（MiuixTheme(controller) 模式）。
     * Monet 系模式会让 MiuixTheme.isDynamicColor=true，激活官方玻璃染色路径
     * （底栏 / 底部弹层内部 dynamicGlassMaterial 自动以方案 surfaceContainerHigh 染色）；
     * 无色返回 null（调用方走 colors= 直调路径，不染色 = 现状玻璃）。
     *
     * 2026-12-14 客户反馈修正：黄色壁纸下应用变红——Miuix 的 monetSystemColors
     * 实为固定种子 #674744（棕红，与壁纸无关）。莫奈方案改传壁纸种子
     * （ChemKeyboardView.monetAccent，与键面同一管线，键面配色客户已确认正确）。
     */
    fun appController(index: Int, dark: Boolean, context: Context): ThemeController? = when (index) {
        IDX_NONE -> null
        else -> {
            val mode = if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
            if (index == IDX_MONET) {
                val seed = monetSeed(context)
                val seedLong = if (seed == 0) UiStyle.ACCENT.toLong() and 0xFFFFFFFFL else seed.toLong() and 0xFFFFFFFFL
                ThemeController(mode, keyColor = Color(seedLong))
            } else {
                ThemeController(mode, keyColor = Color(SEEDS[index] ?: 0xFF2E73F3))
            }
        }
    }

    /** 应用配色 → 整套 Miuix 色板（非 controller 模式 / 无色路径用，或需显式 Colors 的场合）。 */
    @Composable
    fun appColors(index: Int, dark: Boolean): Colors = when {
        index == IDX_NONE ->
            if (dark) darkColorScheme(primary = Accent, primaryVariant = Accent)
            else lightColorScheme(primary = Accent, primaryVariant = Accent)
        else -> appController(index, dark, LocalContext.current)!!.currentColors()
    }

    /**
     * 键面强调色（Java 自绘键面入口）。读 jhf_settings：统一开关开 → 应用方案，
     * 否则键盘方案；莫奈取壁纸种子（monetSeed，由 ChemKeyboardView 壁纸管线提供，
     * 取不到时兜底无色）；低版本残留的莫奈方案同样兜底无色。
     */
    @JvmStatic
    fun keyboardAccent(context: Context, dark: Boolean, seedArg: Int): Int {
        val sp = context.getSharedPreferences("jhf_settings", Context.MODE_PRIVATE)
        val idx = effectiveKeyIndex(sp)
        if (idx == IDX_MONET) return if (seedArg != 0) seedArg else UiStyle.ACCENT
        return accentFor(idx, dark)
    }

    /** 指定方案的键面强调色（ARGB int，MD3 TonalSpot / Spec2021 primary）。 */
    @JvmStatic
    fun accentFor(index: Int, dark: Boolean): Int = when (index) {
        IDX_NONE -> UiStyle.ACCENT
        IDX_MONET -> UiStyle.ACCENT // 无壁纸种子时兜底；正常路径走 keyboardAccent(monetSeed)
        else -> md3Primary((SEEDS[index] ?: 0xFF2E73F3).toInt(), dark)
    }

    /** MD3 TonalSpot / Spec2021 的 scheme（primary/secondary/tertiary 等取色统一入口）。 */
    private fun md3Scheme(seed: Int, dark: Boolean): SchemeTonalSpot = SchemeTonalSpot(
        Hct.fromInt(seed),
        dark,
        0.0,
        ColorSpec.SpecVersion.SPEC_2021,
        DynamicScheme.Platform.PHONE,
    )

    /** MD3 TonalSpot / Spec2021 的 primary（浅色 tone40 / 深色 tone80 由 scheme 规范决定）。 */
    private fun md3Primary(seed: Int, dark: Boolean): Int = md3Scheme(seed, dark).primary

    /**
     * MD3 三主色（primary / secondary / tertiary，配色预览「饼状图」用，2026-12-14）。
     * 无色方案：主色保持定稿 #2E73F3，配两色由同种子 MD3 生成（保持同色系家族）。
     * 莫奈：壁纸种子走同一 TonalSpot 管线，取不到兜底无色三色。
     */
    @JvmStatic
    fun schemeColors(context: Context, index: Int, dark: Boolean): IntArray {
        val seed = if (index == IDX_MONET) monetSeed(context) else (SEEDS[index] ?: 0xFF2E73F3).toInt()
        if (index == IDX_NONE || seed == 0) {
            // 2026-12-14 客户要求：无色方案图标为纯蓝（#2E73F3），不做三色拼接
            return intArrayOf(UiStyle.ACCENT, UiStyle.ACCENT, UiStyle.ACCENT)
        }
        val scheme = md3Scheme(seed, dark)
        return intArrayOf(scheme.primary, scheme.secondary, scheme.tertiary)
    }

    /**
     * 页面底色（Java 系统栏沉浸用，非 Composable）：读 color_app 取所选方案的 surface。
     * 无色 = 现状 light/darkColorScheme().surface；固定色相 = MD3 scheme.surface；
     * 莫奈 = 壁纸种子喂同一管线（与页面 ThemeController 的 neutral 口径同源）。
     */
    @JvmStatic
    fun surfaceFor(context: Context, dark: Boolean): Int {
        val sp = context.getSharedPreferences("jhf_settings", Context.MODE_PRIVATE)
        val idx = appIndex(sp)
        return when {
            idx == IDX_NONE ->
                (if (dark) darkColorScheme() else lightColorScheme()).surface.toArgb()
            else -> {
                val seed = if (idx == IDX_MONET) {
                    monetSeed(context)
                } else {
                    (SEEDS[idx] ?: 0xFF2E73F3).toInt()
                }
                SchemeTonalSpot(
                    Hct.fromInt(seed),
                    dark,
                    0.0,
                    ColorSpec.SpecVersion.SPEC_2021,
                    DynamicScheme.Platform.PHONE,
                ).surface
            }
        }
    }

    /**
     * 回车键下描边（键面 accent 同色系压暗变体）。
     * 无色保持客户定稿原值；其他方案用 MD3 主色板同色相低 tone 派生。
     */
    @JvmStatic
    fun accentShadow(accent: Int, dark: Boolean): Int {
        if (accent == UiStyle.ACCENT) return if (dark) 0xFF00142F.toInt() else 0xFF003376.toInt()
        val tone = TonalPalette.fromInt(accent).tone(if (dark) 10 else 22)
        return 0xFF000000.toInt() or (tone and 0x00FFFFFF)
    }

    /**
     * 「发生反应」键两色（2026-12-15）：[键帽, 字色]（键帽下阴影已按客户要求删除，
     * 与其他键帽统一）。
     * 无色 = 客户定稿（浅 #D5E3FF 底 + #2E73F3 字；深 #183B7A 底 + #2E73F3 字）。
     * 其他方案（含莫奈）与整套色板同源：同一个 MD3 TonalSpot scheme 取 primaryContainer
     * （键帽）与 primary（字色），不再从强调色二次派生。
     * 二次派生为什么不行：莫奈强调色是壁纸原始鲜艳中间调（normalize 后 v≈0.78），把它
     * 当字色压在同色相 tone90 上，浅色模式字底对比不足（浅色字糊在浅色底上）、深色模式
     * 容器 tone25 又偏暗，观感与整套 MD3 色板不协调；MD3 规范里容器与主色必须同出一个
     * scheme，才能保证层级（容器 90/30、主色 40/80）与对比度。
     */
    @JvmStatic
    fun reactKeyColors(context: Context, index: Int, dark: Boolean): IntArray {
        if (index == IDX_NONE) return reactFixedColors(dark)
        val seed = if (index == IDX_MONET) monetSeed(context) else (SEEDS[index] ?: 0xFF2E73F3).toInt()
        if (seed == 0) return reactFixedColors(dark)
        val s = md3Scheme(seed, dark)
        return intArrayOf(s.primaryContainer, s.primary)
    }

    /** 「发生反应」键的无色定稿配色（与 273_218 / 267_316 设计稿一致）。 */
    private fun reactFixedColors(dark: Boolean): IntArray = if (dark) {
        intArrayOf(0xFF183B7A.toInt(), UiStyle.ACCENT)
    } else {
        intArrayOf(0xFFD5E3FF.toInt(), UiStyle.ACCENT)
    }

    // ---- 键面结构色（2026-12-14 键盘配色随方案，GBoard 式 MD3 映射） ----
    // 键盘配色不只改强调色：底板 / 键帽 / 操作键 / 文字 / 按下态整套随方案色相
    // （MD3 neutral palette 低 chroma 12 的 tone 映射，层级关系与定稿键面配色一致）。
    // 无色方案返回定稿值数组，与既有键面配色规范完全相同。
    const val SURF_BG = 0       // 键盘底板 / 候选栏 / 剪切板 / 浮窗卡片背景
    const val SURF_KEY = 1      // 字符键键帽 / 长按气泡 / 弹出气泡 / 剪切卡 / 滑块胶囊
    const val SURF_SPECIAL = 2  // 操作键键帽 / 胶囊芯片 / 收起滑块底板
    const val SURF_LABEL = 3    // 主字 / 图标着色（深白浅黑）
    const val SURF_PRESSED = 4  // 按下态
    const val SURF_TABSEL = 5   // 分类选中块
    const val SURF_BUBBLE = 6   // 长按气泡键帽（= 字符键帽）
    const val SURF_LIGHT = 7    // bgLight（浅灰特殊键）
    const val SURF_CHIP = 8     // 浮起圆底 / 卡片（候选栏工具栏图标圆底、首个候选块、剪切卡——浅色白圆底、深色比键帽亮的灰）
    const val SURF_PANEL = 9    // 浮窗面板卡（键盘调节面板、浮窗卡片——浮起一档）
    const val SURF_SIZE = 10

    @JvmStatic
    fun keyboardSurfaces(index: Int, dark: Boolean, seedArg: Int): IntArray {
        val seed = if (index == IDX_MONET) seedArg else (SEEDS[index] ?: 0xFF2E73F3).toInt()
        if (index == IDX_NONE || seed == 0) {
            return if (dark) intArrayOf(
                0xFF252525.toInt(), 0xFF606060.toInt(), 0xFF414141.toInt(), 0xFFFFFFFF.toInt(),
                0xFF5A5A5A.toInt(), 0xFF5A5A5A.toInt(), 0xFF606060.toInt(), 0xFFCACACA.toInt(),
                0xFF4A4A4A.toInt(), 0xFF2C2C2C.toInt(),
            ) else intArrayOf(
                0xFFE5E6E8.toInt(), 0xFFFFFFFF.toInt(), 0xFFCECFD1.toInt(), 0xFF000000.toInt(),
                0xFFD6D6D6.toInt(), 0xFFEAEAEA.toInt(), 0xFFFFFFFF.toInt(), 0xFFCACACA.toInt(),
                0xFFD9D9D9.toInt(), 0xFFFFFFFF.toInt(),
            )
        }
        // GBoard 精确还原（alpha bug 修复后的正确 tone 表，客户确认回退此版）：
        // 不同表面不同 chroma——键帽/圆底/文字近中性（chroma 8）、底板淡带色（16）、
        // 功能键容器色（30）。浅色：底板 92 / 键帽 100 / 功能键 87 / 按下 82 / 圆底 97；
        // 深色：底板 12 / 键帽 20 / 功能键 28（比键帽亮，反转浅色关系）/ 按下 25 / 圆底 24。
        val h = Hct.fromInt(seed).hue
        val cap = TonalPalette.fromHueAndChroma(h, 4.0)    // 键帽 / 圆底 / 文字（近中性，GBoard 键帽几乎无色）
        val bg = TonalPalette.fromHueAndChroma(h, 8.0)     // 键盘底板（GBoard 底板极淡带色）
        val fn = TonalPalette.fromHueAndChroma(h, 14.0)    // 功能键容器（GBoard 功能键柔和带色）
        fun tone(p: TonalPalette, t: Int): Int = 0xFF000000.toInt() or (p.tone(t).toInt() and 0x00FFFFFF)
        return if (dark) intArrayOf(
            tone(bg, 12), tone(cap, 20), tone(fn, 28), tone(cap, 96),
            tone(cap, 25), tone(fn, 26), tone(cap, 20), tone(cap, 55), tone(cap, 24), tone(cap, 22),
        ) else intArrayOf(
            tone(bg, 92), tone(cap, 100), tone(fn, 87), tone(cap, 10),
            tone(cap, 82), tone(fn, 88), tone(cap, 100), tone(cap, 80), tone(cap, 97), tone(cap, 100),
        )
    }

    /** 便捷入口（Java 侧）：按 context 读 prefs → 指定结构色。 */
    private fun surfaceFor(context: Context, dark: Boolean, which: Int): Int {
        val sp = context.getSharedPreferences("jhf_settings", Context.MODE_PRIVATE)
        val idx = effectiveKeyIndex(sp)
        val seed = if (idx == IDX_MONET) monetSeed(context) else 0
        return keyboardSurfaces(idx, dark, seed)[which]
    }

    /** 键盘底板色（候选栏 / 剪切板 / 浮窗卡片与键盘同底色，无色 = 定稿值）。 */
    @JvmStatic
    fun keyboardBackground(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_BG)

    /** 字符键键帽色（长按气泡 / 剪切卡 / 滑块胶囊，无色 = 定稿值）。 */
    @JvmStatic
    fun keyboardKeyCap(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_KEY)

    /** 操作键键帽色（芯片 / 收起滑块底板，无色 = 定稿值）。 */
    @JvmStatic
    fun keyboardKeySpecial(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_SPECIAL)

    /** 键面主字 / 图标着色（深白浅黑，无色 = 定稿值）。 */
    @JvmStatic
    fun keyboardLabel(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_LABEL)

    /** 候选栏首个候选 / 翻页格灰块（无色 = 定稿 #D9D9D9 / #4A4A4A）。 */
    @JvmStatic
    fun keyboardChip(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_CHIP)

    /** 键盘调节面板卡片色（比底板浅一档，无色 = 定稿 #FFFFFF / #2C2C2C）。 */
    @JvmStatic
    fun keyboardPanel(context: Context, dark: Boolean): Int =
        surfaceFor(context, dark, SURF_PANEL)

    /**
     * 「莫奈取色」预览 / 键面壁纸主色（Compose UI 与 Java 键面共用同一管线，
     * 取不到壁纸时兜底无色 #2E73F3）。
     */
    @JvmStatic
    fun monetSwatch(context: Context, dark: Boolean): Int =
        monetSeed(context)
}
