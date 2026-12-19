/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-13 Miuix 迁移：改挂 SecondaryScreen.kt 的 Compose 笔记页（mountNote），
 *              删除对 Java 自绘 SecondaryPageActivity 骨架的继承；玻璃顶栏 +
 *              吸顶折叠 + 共享 WebSheet 由 Compose 侧提供。进入自动聚焦唤起软键盘。
 *   2026-12-14 配色方案接线：state 同步 appColorIndex（页面色板随所选方案）；
 *              底色改走 mainBackgroundColor(this, dark) 读所选方案 surface。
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
 * 空白笔记页：Miuix 二级页模板的输入演示，大标题「接化发输入法」。
 * 进入后正文输入框自动聚焦并唤起软键盘，供体验接化发键盘输入。
 * 内容仅存内存，退出不保存。
 */
public final class NoteActivity extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            SharedPreferences sp = getSharedPreferences("jhf_settings", MODE_PRIVATE);
            boolean dark = sp.getBoolean("follow", false)
                    ? ((getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES)
                    : sp.getBoolean("dark", false);
            int bg = com.jhf.jiehuafa.ui.MainSettingsScreenKt.mainBackgroundColor(this, dark);
            // 沉浸式系统栏：状态栏透明、导航栏铺页面底色（与关于页一致）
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

            com.jhf.jiehuafa.ui.SecondaryUiState state =
                    new com.jhf.jiehuafa.ui.SecondaryUiState();
            state.setDark(dark);
            // 2026-12-14 配色方案：页面色板随所选方案
            state.setAppColorIndex(Math.max(0, Math.min(8,
                    getSharedPreferences("jhf_settings", MODE_PRIVATE).getInt("color_app", 0))));
            androidx.compose.ui.platform.ComposeView compose =
                    new androidx.compose.ui.platform.ComposeView(this);
            compose.setBackgroundColor(bg);
            setContentView(compose);
            com.jhf.jiehuafa.ui.SecondaryScreenKt.mountNote(
                    compose, state, () -> { finish(); return kotlin.Unit.INSTANCE; });
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }
}
