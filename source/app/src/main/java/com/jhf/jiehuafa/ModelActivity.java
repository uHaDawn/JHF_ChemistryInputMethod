/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 新建：智能联想模型管理二级页宿主 Activity（功能 → 输入法模型管理）。
 *              结构复用 ColorActivity 模板：沉浸式系统栏 + ComposeView 挂载
 *              ModelScreenKt.mountModelPage；开关/选择写 AssociationPrefs，下载状态
 *              来自 ModelManager.state。本页主题色不变，无需整树重建。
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
 * 模型管理二级页：智能联想总开关 / 模型 small·base 选择 / 下载状态与操作。
 * 页内结构与文案在 ModelScreen.kt；本类只负责宿主与沉浸式系统栏。
 */
public final class ModelActivity extends ComponentActivity {

    private androidx.compose.ui.platform.ComposeView compose;
    private com.jhf.jiehuafa.ui.SecondaryUiState state;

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

            state = new com.jhf.jiehuafa.ui.SecondaryUiState();
            state.setDark(dark);
            state.setTitle("输入法模型管理");
            state.setAppColorIndex(clampIdx(sp.getInt("color_app", 0)));
            compose = new androidx.compose.ui.platform.ComposeView(this);
            compose.setBackgroundColor(bg);
            setContentView(compose);
            com.jhf.jiehuafa.ui.ModelScreenKt.mountModelPage(
                    compose, state,
                    () -> { finish(); return kotlin.Unit.INSTANCE; });
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    private static int clampIdx(int v) {
        return Math.max(0, Math.min(8, v));
    }
}
