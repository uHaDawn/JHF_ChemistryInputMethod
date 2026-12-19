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
 *   2026-12-14 新建：配色二级页宿主 Activity（个性化 → 显示 → 配色入口进入）。
 *              结构复用 NoteActivity 模板：沉浸式系统栏 + ComposeView 挂载
 *              ColorScreenKt.mountColorPage；配色写入 jhf_settings（color_app /
 *              color_key / color_sync），应用配色变化走 disposeComposition 整树
 *              重建（与 MainActivity 深浅色切换同款规避玻璃渲染层增量重组闪退）。
 *   2026-12-15 兼容性壁纸取色开关实装：默认值按系统版本（Android 12 以前默认开，
 *              12 及以上默认关，见 ColorSchemePrefs.compatEnabled）；切换后莫奈种子
 *              来源变化（官方 dynamic color ↔ 静态壁纸取色）。为不打断开关滑动动画，
 *              仅当应用配色为莫奈时延后 300ms 再整树重建，其余方案只存 prefs。
 */
package com.jhf.jiehuafa;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.ComponentActivity;

/**
 * 配色二级页：应用配色 / 键盘配色两个下拉（9 方案）+「键盘配色跟随应用」开关。
 * 方案持久化与 Compose 整树重建在本类，页内结构与文案在 ColorScreen.kt。
 */
public final class ColorActivity extends ComponentActivity {

    /** Compose 宿主与状态（rebuildCompose 整树重建用）。 */
    private androidx.compose.ui.platform.ComposeView compose;
    private com.jhf.jiehuafa.ui.ColorUiState state;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            SharedPreferences sp = getSharedPreferences("jhf_settings", MODE_PRIVATE);
            boolean dark = sp.getBoolean("follow", false)
                    ? ((getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES)
                    : sp.getBoolean("dark", false);
            // 2026-12-14 配色方案：底色取所选方案的 Miuix surface（与页面同源）
            int bg = com.jhf.jiehuafa.ui.MainSettingsScreenKt.mainBackgroundColor(this, dark);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            UiStyle.setSystemBarColors(getWindow(), Color.TRANSPARENT, bg);
            if (Build.VERSION.SDK_INT < 35) {
                View decor = getWindow().getDecorView();
                decor.setSystemUiVisibility(decor.getSystemUiVisibility()
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
            }
            UiStyle.setSystemBarIcons(getWindow(), !dark, !dark);
            if (Build.VERSION.SDK_INT >= 28) {
                getWindow().getAttributes().layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }

            state = new com.jhf.jiehuafa.ui.ColorUiState();
            state.setDark(dark);
            state.setTitle("配色");
            compose = new androidx.compose.ui.platform.ComposeView(this);
            compose.setBackgroundColor(bg);
            setContentView(compose);
            mountPage();
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    /** 挂载（或整树重建）配色页 Compose 内容。 */
    private void mountPage() {
        SharedPreferences sp = getSharedPreferences("jhf_settings", MODE_PRIVATE);
        int appIdx = clampIdx(sp.getInt("color_app", 0));
        int keyIdx = clampIdx(sp.getInt("color_key", 0));
        state.setAppColorIndex(appIdx);   // SecondaryScreen 主题接线读该字段
        state.setAppIndex(appIdx);
        state.setKeyIndex(keyIdx);
        state.setSync(sp.getBoolean("color_sync", true));
        // 2026-12-15 兼容性壁纸取色：未设置过时按系统版本取默认（Android 12 以前默认开）
        state.setCompatWallpaper(com.jhf.jiehuafa.ui.ColorSchemePrefs.compatEnabled(this));
        com.jhf.jiehuafa.ui.ColorScreenKt.mountColorPage(
                compose, state,
                () -> { finish(); return kotlin.Unit.INSTANCE; },
                // 应用配色：写 prefs → 更新状态 → 整树重建（新色板全新玻璃采样层）
                (idx) -> {
                    sp.edit().putInt("color_app", idx).apply();
                    state.setAppColorIndex(idx);
                    state.setAppIndex(idx);
                    rebuildCompose();
                    return kotlin.Unit.INSTANCE;
                },
                // 键盘配色：只写 prefs + 更新显示；键面在下次呼出时读取生效
                (idx) -> {
                    sp.edit().putInt("color_key", idx).apply();
                    state.setKeyIndex(idx);
                    return kotlin.Unit.INSTANCE;
                },
                // 键盘跟随应用开关：默认开；打开期间键盘栏灰置（Compose 内部处理）
                (b) -> {
                    sp.edit().putBoolean("color_sync", b).apply();
                    state.setSync(b);
                    return kotlin.Unit.INSTANCE;
                },
                // 兼容性壁纸取色（2026-12-15 实装）：切换莫奈种子来源（官方 dynamic color
                // ↔ 壁纸静态取色）。注意不能立即整树重建——会打断开关的滑动动画；
                // 且只有「应用配色=莫奈」时色板才需要重算，其余方案只存 prefs 即可
                // （莫奈项灰置状态由 Compose 读 state.compatWallpaper 增量重组刷新）。
                (b) -> {
                    sp.edit().putBoolean("color_compat", b).apply();
                    state.setCompatWallpaper(b);
                    if (state.getAppIndex()
                            == com.jhf.jiehuafa.ui.ColorSchemePrefs.IDX_MONET) {
                        // 等开关动画播完（约 300ms）再重建，避免动画被销毁打断
                        compose.postDelayed(() -> {
                            if (!isFinishing() && !isDestroyed()) rebuildCompose();
                        }, 300L);
                    }
                    return kotlin.Unit.INSTANCE;
                });
    }

    /** 配色变化整树重建：清空 ComposeView 后重挂，玻璃采样层全部全新创建。 */
    private void rebuildCompose() {
        try {
            compose.disposeComposition();
            mountPage();
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    /** 方案下标夹取到合法范围（0-8）。 */
    private static int clampIdx(int v) {
        return Math.max(0, Math.min(8, v));
    }
}
