/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 */
package com.jhf.jiehuafa.debug

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jhf.jiehuafa.NoteActivity
import com.jhf.jiehuafa.TemplatePreviewActivity
import com.jhf.jiehuafa.UiStyle
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import top.yukonga.miuix.kmp.window.WindowDialog

/** 强调色与首页 / 关于页统一（UiStyle.ACCENT 标准蓝）。 */
private val Accent = Color(UiStyle.ACCENT)

/**
 * 开发调试页（2026-12-13 Miuix 重做）：原「界面模板 / 开发调试」TemplateActivity
 * 与「Miuix 验证页」MiuixDemoActivity 合并而来的单一页面。
 *
 * 内容 = 入口（空白笔记 / 界面模板预览）+ Miuix 组件演示（开关 / 弹窗 / 交互）
 * + 设备、键盘、版本调试信息。整页用 Miuix Compose 实现，玻璃顶栏随滚动吸顶。
 *
 * 仅由 Gradle 链构建；build.cmd 手工链产物不含本类，
 * Java 侧通过反射入口跳转（见 AboutActivity.onStudioLongPress）。
 */
class DebugActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 深色跟随应用设置（与 AboutActivity 一致）：follow=跟随系统，否则读手动 dark 开关
        val sp = getSharedPreferences("jhf_settings", MODE_PRIVATE)
        val dark = if (sp.getBoolean("follow", false)) {
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
        } else {
            sp.getBoolean("dark", false)
        }
        val composeView = ComposeView(this)
        composeView.setContent {
            val colors = if (dark) {
                darkColorScheme(primary = Accent, primaryVariant = Accent)
            } else {
                lightColorScheme(primary = Accent, primaryVariant = Accent)
            }
            // Miuix 浮层（WindowDialog 等）内部 NavigationBackHandler 需要宿主桥接
            // LocalNavigationEventDispatcherOwner，否则抛 IllegalStateException
            // （与主页 / 关于页 mount 桥接同一套，2026-12-13 修复唤起弹窗报错）。
            val owner = com.jhf.jiehuafa.ui.rememberPopupNavigationOwner()
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner provides owner
            ) {
                MiuixTheme(colors = colors) {
                    DebugContent()
                }
            }
        }
        setContentView(composeView)
    }

    @Composable
    private fun DebugContent() {
        val context = LocalContext.current
        var notify by remember { mutableStateOf(true) }
        var compact by remember { mutableStateOf(false) }
        var clicks by remember { mutableStateOf(0) }
        var showDialog by remember { mutableStateOf(false) }
        // OS4 玻璃顶栏：backdrop 记录内容层背景供玻璃采样；isContentScrolled 驱动渐变遮罩与气泡按钮悬浮过渡
        val backdrop = rememberLayerBackdrop()
        val listState = rememberLazyListState()
        val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
        Scaffold(
            topBar = {
                GlassTopAppBar(
                    title = "开发调试",
                    isContentScrolled = listState.canScrollBackward,
                    backdrop = backdrop,
                    // 渐进模糊带（2026-12-14 统一补齐）：默认 false 只画纯色渐变遮罩、无模糊。
                    progressiveBlur = true,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = { BackNavigationIcon(onClick = { finish() }) },
                )
            },
        ) { paddingValues ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.surface),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                ),
            ) {
                // ---- 入口 ----
                item { SmallTitle(text = "入口") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(
                            title = "空白笔记",
                            summary = "进入自动唤起键盘的空白笔记页",
                            onClick = { context.startActivity(Intent(context, NoteActivity::class.java)) },
                        )
                        BasicComponent(
                            title = "界面模板",
                            summary = "预览原模板示例界面",
                            onClick = { context.startActivity(Intent(context, TemplatePreviewActivity::class.java)) },
                        )
                    }
                }

                // ---- Miuix 组件演示 ----
                item { SmallTitle(text = "Preference 组件") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        SwitchPreference(
                            checked = notify,
                            onCheckedChange = { notify = it },
                            title = "部署完成通知",
                            summary = "SwitchPreference 状态：${if (notify) "开" else "关"}",
                        )
                        SwitchPreference(
                            checked = compact,
                            onCheckedChange = { compact = it },
                            title = "紧凑键盘布局",
                        )
                    }
                }
                item { SmallTitle(text = "弹窗") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(
                            title = "唤起弹窗示例",
                            summary = "WindowDialog：标题 + 摘要 + 取消 / 确定按钮",
                            onClick = { showDialog = true },
                        )
                    }
                }
                item { SmallTitle(text = "交互") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(
                            title = "点击计数",
                            summary = "已点击 $clicks 次",
                            onClick = { clicks++ },
                        )
                        BasicComponent(
                            title = "返回",
                            summary = "关闭本页",
                            onClick = { finish() },
                        )
                    }
                }

                // ---- 设备信息 ----
                item { SmallTitle(text = "设备信息") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(title = "设备型号", summary = shortDevice())
                        BasicComponent(title = "系统版本", summary = "API ${Build.VERSION.SDK_INT}")
                        BasicComponent(title = "屏幕", summary = screenSize(context))
                        BasicComponent(title = "CPU", summary = primaryAbi())
                    }
                }

                // ---- 键盘调节参数（prefs 键与 JhfImeService.applyPrefs 一致）----
                item { SmallTitle(text = "键盘调节参数") }
                item {
                    val sp = remember {
                        context.getSharedPreferences("jhf_settings", Context.MODE_PRIVATE)
                    }
                    // 兜底默认值与 JhfImeService.DEF_KB_* / 竖屏悬浮底距一致（2026-12-14 定稿）
                    val kbHeight = sp.getFloat("kb_height", sp.getFloat("kb_scale_h", 0.994f))
                    val kbGap = sp.getFloat("kb_gap", 48f)
                    val kbWidth = sp.getFloat("kb_width", sp.getFloat("kb_scale_w", 1f))
                    val kbLeft = sp.getFloat("kb_left", (1f - kbWidth) / 2f)
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(
                            title = "高度比例 kb_height",
                            summary = "%.3f（范围 0.65 ~ 1.35）".format(kbHeight),
                        )
                        BasicComponent(
                            title = "抬高 kb_gap",
                            summary = "%.1f dp（底部间隙，0 = 贴底）".format(kbGap),
                        )
                        BasicComponent(
                            title = "宽度 kb_width",
                            summary = "%.3f（范围 0.3 ~ 1.0）".format(kbWidth),
                        )
                        BasicComponent(
                            title = "左边界 kb_left",
                            summary = "%.3f（占屏宽比例）".format(kbLeft),
                        )
                        BasicComponent(
                            title = "悬浮宽度 kb_f_w_dp",
                            summary = "%.1f dp（0 = 按比例）".format(sp.getFloat("kb_f_w_dp", 0f)),
                        )
                        BasicComponent(
                            title = "悬浮高度比 kb_f_h",
                            summary = "%.3f".format(sp.getFloat("kb_f_h", 1f)),
                        )
                        BasicComponent(
                            title = "悬浮底距 kb_f_b_dp",
                            summary = "%.1f dp（竖屏默认 163.4 / 横屏 24）".format(sp.getFloat("kb_f_b_dp", 163.4f)),
                        )
                        BasicComponent(
                            title = "悬浮透明度 kb_f_alpha",
                            summary = "%.2f".format(sp.getFloat("kb_f_alpha", 1f)),
                        )
                    }
                }

                // ---- 键盘状态 ----
                item { SmallTitle(text = "键盘状态") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(title = "当前输入法", summary = currentIme(context))
                        BasicComponent(title = "接化发已启用", summary = if (jhfEnabled(context)) "是" else "否")
                    }
                }

                // ---- 版本信息 ----
                item { SmallTitle(text = "版本信息") }
                item {
                    Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        BasicComponent(title = "版本号", summary = appVersion(context))
                        BasicComponent(title = "版本代码", summary = appVersionCode(context).toString())
                        BasicComponent(title = "构建标识", summary = "v${appVersion(context)} · debug")
                    }
                }
            }
        }

        // 弹窗示例：WindowDialog 独立窗口弹窗（居中弹出，非底部弹层）
        WindowDialog(
            show = showDialog,
            title = "弹窗示例",
            summary = "这是 Miuix 的 WindowDialog，以独立窗口弹出，可承载任意内容与按钮。",
            onDismissRequest = { showDialog = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = "取消",
                    onClick = { showDialog = false },
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = "确定",
                    onClick = { showDialog = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }

    /** 顶栏返回键：OS4 悬浮气泡样式（GlassIconButton，44dp 圆形玻璃按钮）。 */
    @Composable
    private fun BackNavigationIcon(onClick: () -> Unit) {
        val layoutDirection = LocalLayoutDirection.current
        GlassIconButton(onClick = onClick) {
            // Symbol 默认色不随主题，深色下箭头仍是黑色；改用 Icon + tint=onBackground（浅黑深白）
            Icon(
                imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                contentDescription = "返回",
                tint = MiuixTheme.colorScheme.onBackground,
                modifier = Modifier.graphicsLayer {
                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                },
            )
        }
    }
}

// ---- 调试信息读取（与原 TemplateActivity 一致） ----

private fun shortDevice(): String {
    val m = Build.MODEL
    return if (m.isNullOrEmpty()) Build.MANUFACTURER else m
}

private fun screenSize(context: Context): String {
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val dm = DisplayMetrics()
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRealMetrics(dm)
        "${dm.widthPixels}×${dm.heightPixels}"
    } catch (e: Throwable) {
        "unknown"
    }
}

private fun primaryAbi(): String {
    val abis = Build.SUPPORTED_ABIS
    return if (!abis.isNullOrEmpty()) abis[0] else "unknown"
}

private fun currentIme(context: Context): String {
    return try {
        val id = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD,
        ) ?: return "无"
        if (id.contains("com.jhf.jiehuafa")) return "接化发"
        val slash = id.indexOf('/')
        if (slash > 0) id.substring(0, slash) else id
    } catch (e: Throwable) {
        "unknown"
    }
}

private fun jhfEnabled(context: Context): Boolean {
    return try {
        val ids = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_INPUT_METHODS,
        )
        ids != null && ids.contains("com.jhf.jiehuafa")
    } catch (e: Throwable) {
        false
    }
}

private fun appVersion(context: Context): String {
    return try {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        pi.versionName ?: "unknown"
    } catch (e: Throwable) {
        "unknown"
    }
}

private fun appVersionCode(context: Context): Long {
    return try {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        // longVersionCode 需 API 28；低版本回退到已废弃但仍可用的 versionCode
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else pi.versionCode.toLong()
    } catch (e: Throwable) {
        -1L
    }
}
