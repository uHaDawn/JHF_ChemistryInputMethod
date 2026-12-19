/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.ime

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.jhf.jiehuafa.UiStyle
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/** 强调色与其它 Miuix 页面统一（UiStyle.ACCENT 标准蓝）。 */
private val Accent = Color(UiStyle.ACCENT)

/**
 * 化学键盘「发生反应」多解选择浮层（Miuix 规范组件，2026-12-15 三次重写）。
 *
 * 化学自动模式下同一组反应物匹配到多条方程式时调用。
 *
 * 为什么不用 Dialog / Miuix 对话框组件：
 * - IME 没有 Activity token，Dialog 窗口（TYPE_APPLICATION_ATTACHED_DIALOG）
 *   附着在键盘窗口上时焦点/触摸区域不可靠，前两轮实测均失败；
 * - Miuix `WindowDialog` 内部走 Compose Dialog 独立窗口，同样拿不到 token；
 * - Miuix `OverlayDialog` 打开时强制 `SoftwareKeyboardController.hide()`，
 *   在输入法进程里等于收起键盘自己，弹窗随 token 失效、全屏窗口拦截触摸致假死。
 *
 * 正确模式（与 ResizeOverlay / ClipPanel / KeyPopupView 一致）：
 * 本工厂只产出一个 [ComposeView]，由 Service 作为子 View 加到 inputHost
 * （键盘根 FrameLayout）上，铺满宿主、消费触摸、居中显示 Miuix Card。
 * 它是键盘窗口的一部分，不是独立窗口，没有 token / focus / dim 问题。
 *
 * Java 侧通过反射调用（build.cmd 手工链不编译 Kotlin），
 * 反射失败时调用方回退原 AlertDialog。
 */
object ReactionPicker {

    /**
     * 创建选择浮层 View（ComposeView + Miuix 组件），由调用方 addView 到 inputHost。
     *
     * @param onPick  选中某条方程式（index >= 0）；调用前浮层已被 [onDismiss] 移除
     * @param onDismiss 关闭浮层（点遮罩 / 选中后）；调用方负责 removeView + [destroyOverlay]
     */
    @JvmStatic
    fun createOverlay(
        context: Context,
        items: Array<String>,
        dark: Boolean,
        onPick: DialogInterface.OnClickListener,
        onDismiss: Runnable,
    ): View {
        val owner = OverlayLifecycleOwner()
        return ComposeView(context).apply {
            // ComposeView 依赖 ViewTree 生命周期；IME Service 不是 LifecycleOwner，
            // 挂一个仅服务本浮层的最小实现。tag 携带 owner 供 destroyOverlay 取用。
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            tag = owner
            setContent {
                val colors = if (dark) {
                    darkColorScheme(primary = Accent, primaryVariant = Accent)
                } else {
                    lightColorScheme(primary = Accent, primaryVariant = Accent)
                }
                MiuixTheme(colors = colors) {
                    PickerContent(items, onPick, onDismiss)
                }
            }
        }
    }

    /** 移除浮层后调用：置 DESTROYED，释放 Compose 组合与 SavedStateRegistry。 */
    @JvmStatic
    fun destroyOverlay(view: View) {
        (view.tag as? OverlayLifecycleOwner)?.destroy()
    }

    /** 遮罩（官方 windowDimming 色）+ 居中 Miuix Card（标题 + 方程式列表）。 */
    @Composable
    private fun PickerContent(
        items: Array<String>,
        onPick: DialogInterface.OnClickListener,
        onDismiss: Runnable,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.windowDimming)
                // 点遮罩即关；fillMaxSize 消费全部触摸，不穿透到下层键盘
                .clickable(onClick = { onDismiss.run() }),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .width(340.dp)
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = "选择反应",
                    style = MiuixTheme.textStyles.title4,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                items.forEachIndexed { index, equation ->
                    BasicComponent(
                        title = equation,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            // 先移除浮层再回调 Java（applyReactionPick 会 requestLayout）
                            onDismiss.run()
                            onPick.onClick(null, index)
                        },
                    )
                }
            }
        }
    }

    /** 仅服务本浮层的最简 Lifecycle + SavedStateRegistry 持有者。 */
    private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val controller = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry

        init {
            controller.performRestore(Bundle.EMPTY)
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun destroy() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }
}
