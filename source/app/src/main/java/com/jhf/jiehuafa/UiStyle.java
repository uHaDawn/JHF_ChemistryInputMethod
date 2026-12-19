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
package com.jhf.jiehuafa;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;

/**
 * 界面风格（2026-11-03）：全应用固定为圆润风格，旧版存下的界面风格偏好不再生效。
 *
 * 修改日志：
 * 2026-12-08 系统栏迁移（targetSdk 36）：新增 WindowInsetsController 统一入口，
 *            替换直接写 SYSTEM_UI_FLAG 的调用；系统栏配色在 API 35+ 已废弃且无效，
 *            改为只在低版本设置，高版本由页面自绘背景（edge-to-edge）。
 * 2026-12-14 修复空白笔记/界面模板启动崩溃：API 30+ 分支取 InsetsController 前先
 *            getDecorView() 强制安装窗口内容——vivo Android 15 的
 *            PhoneWindow.getInsetsController() 不解引用判空，setContentView 之前
 *            调用直接 NPE（NoteActivity/TemplatePreviewActivity 均命中）。
 */
public final class UiStyle {

    /** 圆润风格统一强调色（设计稿实测 #2E73F3）。 */
    public static final int ACCENT = 0xFF2E73F3;

    private UiStyle() {
    }

    /**
     * 系统栏图标明暗：浅色背景用深色图标。
     * API 30+ 走 WindowInsetsController；低版本保留旧标志位（状态栏 API 23+、导航栏 API 26+）。
     */
    public static void setSystemBarIcons(Window w, boolean lightStatus, boolean lightNav) {
        setStatusBarIconLight(w, lightStatus);
        setNavigationBarIconLight(w, lightNav);
    }

    /** 只改状态栏图标明暗（弹层滚动渐变时用，不影响导航栏）。 */
    @SuppressWarnings("deprecation")
    public static void setStatusBarIconLight(Window w, boolean light) {
        if (w == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            // 12-14 修复：部分 ROM（vivo Android 15）的 PhoneWindow.getInsetsController()
            // 直接解引用 mDecor，setContentView 之前调用即 NPE（空白笔记/界面模板崩溃）。
            // 先 getDecorView() 强制安装窗口内容，既防崩又保证设置生效。
            w.getDecorView();
            WindowInsetsController c = w.getInsetsController();
            if (c == null) return;
            c.setSystemBarsAppearance(
                    light ? WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS : 0,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            return;
        }
        View decor = w.getDecorView();
        if (decor == null) return;
        int flags = decor.getSystemUiVisibility();
        if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decor.setSystemUiVisibility(flags);
    }

    /** 只改导航栏图标明暗。 */
    @SuppressWarnings("deprecation")
    public static void setNavigationBarIconLight(Window w, boolean light) {
        if (w == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            // 同 setStatusBarIconLight：先确保 DecorView 已安装，防 setContentView 前取控制器 NPE。
            w.getDecorView();
            WindowInsetsController c = w.getInsetsController();
            if (c == null) return;
            c.setSystemBarsAppearance(
                    light ? WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS : 0,
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            return;
        }
        if (Build.VERSION.SDK_INT < 26) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        int flags = decor.getSystemUiVisibility();
        if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(flags);
    }

    /**
     * 系统栏配色：API 35+ 已废弃且不再生效，只在低版本设置。
     * 高版本（targetSdk 36 强制 edge-to-edge）由页面背景铺满系统栏区域达到同样效果。
     */
    @SuppressWarnings("deprecation")
    public static void setSystemBarColors(Window w, int statusColor, int navColor) {
        if (w == null || Build.VERSION.SDK_INT >= 35) return;
        w.setStatusBarColor(statusColor);
        w.setNavigationBarColor(navColor);
        if (Build.VERSION.SDK_INT >= 28) w.setNavigationBarDividerColor(navColor);
        if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(false);
    }

    /** 只改状态栏配色（弹层滚动渐变用，API 35+ 无效）。 */
    @SuppressWarnings("deprecation")
    public static void setStatusBarColor(Window w, int color) {
        if (w == null || Build.VERSION.SDK_INT >= 35) return;
        w.setStatusBarColor(color);
    }

    /**
     * 只改导航栏配色（输入法窗口用）。
     * 输入法窗口不是 Activity，不参与强制 edge-to-edge，支持的系统上继续上色；
     * API 35+ 若不生效也不会异常，由键盘背景兜底。
     */
    @SuppressWarnings("deprecation")
    public static void setNavigationBarColor(Window w, int color) {
        if (w == null) return;
        w.setNavigationBarColor(color);
        if (Build.VERSION.SDK_INT >= 28) w.setNavigationBarDividerColor(color);
        if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(false);
    }

    /** 状态栏高度（edge-to-edge 下给内容让位用）。
     *  系统没有公开状态栏高度的 API，只能按资源名取；取不到时回退 24dp。 */
    @android.annotation.SuppressLint({"InternalInsetResource", "DiscouragedApi"})
    public static int statusBarHeight(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        int h = id > 0 ? c.getResources().getDimensionPixelSize(id) : 0;
        return h > 0 ? h : dp(c, 24);
    }

    /** 导航栏高度（edge-to-edge 下给内容让位用）。
     *  同上，系统无公开 API，按资源名取；取不到时回退 48dp。 */
    @android.annotation.SuppressLint({"InternalInsetResource", "DiscouragedApi"})
    public static int navigationBarHeight(Context c) {
        int id = c.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        int h = id > 0 ? c.getResources().getDimensionPixelSize(id) : 0;
        return h > 0 ? h : dp(c, 48);
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /**
     * 当前应用版本名（2026-12-08）：API 33+ 走 PackageInfoFlags，消除 getPackageInfo(String,int) 废弃调用。
     * 取不到时返回 null。
     */
    @SuppressWarnings("deprecation")
    public static String appVersion(Context c) {
        try {
            PackageManager pm = c.getPackageManager();
            if (Build.VERSION.SDK_INT >= 33) {
                return pm.getPackageInfo(c.getPackageName(), PackageManager.PackageInfoFlags.of(0)).versionName;
            }
            return pm.getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable e) {
            return null;
        }
    }

    /** 指定包是否已安装（Android 11+ 需在 Manifest 声明 &lt;queries&gt;）。 */
    @SuppressWarnings("deprecation")
    public static boolean isPackageInstalled(Context c, String pkg) {
        try {
            PackageManager pm = c.getPackageManager();
            if (Build.VERSION.SDK_INT >= 33) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0));
            } else {
                pm.getPackageInfo(pkg, 0);
            }
            return true;
        } catch (Throwable e) {
            return false;
        }
    }
}
