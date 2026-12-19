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
 *   2026-12-14 新建：玻璃组件染色工具。底栏（GlassNavigationBar）与底部弹层
 *              （GlassBottomSheet）由 MiuixTheme(controller) 的 isDynamicColor=true
 *              自动激活官方染色路径；顶栏 / 对话框 / 下拉弹层等其余玻璃组件经
 *              tintedGlass 显式染材质——复刻官方 dynamicGlassMaterial 的实现
 *              （该函数是 internal）：只替换 third 颜色层，blurRadius/高光描边层/
 *              阴影层保留原样；低版本不透明回退 containerColor 同步染
 *              MiuixTheme.colorScheme.surfaceContainer（方案容器色）。
 *   2026-12-14 客户修正「玻璃的颜色配错了」：染层由方案主色改为与页面背景色同色
 *              （MiuixTheme.colorScheme.background，随方案色板自动深浅），透明度
 *              保持 60% 半透明玻璃质感（不做完全不透明色块）；去 dark 参数
 *              （深浅由主题色板自带）；ColorScreen 两个配色弹层补 visuals 染色。
 */
package com.jhf.jiehuafa.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupVisuals
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 染色叠层透明度：保持半透明玻璃质感（官方默认 0.6，不做成完全不透明色块）。 */
private const val GLASS_TINT_ALPHA = 0.6f

/**
 * 玻璃材质染色（2026-12-14 客户修正：之前用方案主色导致玻璃颜色配错）——
 * 改为与页面背景色同色（MiuixTheme.colorScheme.background，随方案色板），
 * 只替换 third 颜色层、保持半透明（不做成完全不透明），blurRadius /
 * 高光描边（first/second）/ 阴影全部保留。无色方案原样返回（现状玻璃）。
 */
@Composable
fun tintedGlass(base: GlassMaterial, index: Int): GlassMaterial {
    if (index == ColorSchemePrefs.IDX_NONE) return base
    val tint = MiuixTheme.colorScheme.background
    return remember(base, tint) {
        base.copy(
            third = GlassColorLayer(tint.copy(alpha = GLASS_TINT_ALPHA), GlassColorBlendMode.SrcOver),
        )
    }
}

/** 玻璃浮层低版本不透明回退容器色：取主题容器色（controller 模式下即方案色板）。 */
@Composable
fun tintedGlassContainer(): Color = MiuixTheme.colorScheme.surfaceContainer

// ---- 基础材质快捷入口（官方 Defaults 公开工厂；预设属性为 internal 不可直接取） ----

/** 顶栏带基础材质：取官方顶栏按钮玻璃（带材质 actionBarUnderlayMaterial 为 internal）。 */
@Composable
fun actionBarGlassFor(): GlassMaterial =
    top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults.buttonMaterial()

/** 对话框基础材质。 */
@Composable
fun dialogGlassFor(): GlassMaterial =
    top.yukonga.miuix.kmp.glass.GlassDialogDefaults.material()

/** 下拉弹层基础材质。 */
@Composable
fun popupGlassFor(): GlassMaterial =
    GlassPopupDefaults.material()

/** 下拉弹层视觉参数：官方默认视觉（样式/圆角/描边/阴影全默认）+ 染材质 + 染回退容器色。 */
@Composable
fun tintedPopupVisuals(index: Int): GlassPopupVisuals =
    GlassPopupDefaults.visuals(
        material = tintedGlass(popupGlassFor(), index),
        containerColor = tintedGlassContainer(),
    )
