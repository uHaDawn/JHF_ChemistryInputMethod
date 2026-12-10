/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 * 2026-12-09  弹层默认露出高度由屏幕 75% 调整为 80%，展开吸附阈值同步上移。
 * 2026-12-09  深色弹层背景色改为与主页一致的纯黑（#000000）。
 * 2026-12-09  深色吸顶栏渐变实色同步改为 #000000，与弹层背景融合无接缝。
 * 2026-12-09  深色弹层描边改为 30% 白到 50% 高度渐隐的渐变，并随展开到全屏淡出、拉回时渐显。
 * 2026-12-10  吸顶栏渐变与模糊范围缩短到顶部 55%，与关于页保持一致。
 * 2026-12-10  自定义 overscroll：拖出边界时内容与模糊层同步平移，松手 240ms 弹性回弹。
 * 2026-12-10  吸顶栏返回按钮内层图标改为完全不透明的纯黑/纯白。
 * 2026-12-10  面板二级页（许可证 / 组件文档）进出动画改为只动内容层：吸顶栏不动、标题直接切换，
 *              内容从下方上移渐显、退页时下移渐隐；文档页不再整页铺底，拆成顶栏底板与内容底板，
 *              退页时顶栏立即隐藏、正文裁到吸顶栏下方，消除整页透明混合造成的掉帧。
 */
package com.jhf.jiehuafa;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 关于软件页的底部大弹层（Figma 212-121 顶部态 / 212-160 上滑后 / 209-144 / 209-185，2026-11-01）。
 *
 * 还原要点：
 *   遮罩 #00000080；面板 #F3F3F3、顶部圆角 40、显示在内容区下沿 40 处；
 *   吸顶栏高 171：把手 70×3 @10、标题 20sp 居中提示（34 高 @33）、
 *   48 白圆钮（✕，左 16、上 22，投影 20px #0000001A）；
 *   列表首卡顶部 81（标题底 67 + 14），卡片白底圆角 22、内边距 20/162/16/18，
 *   项目名 20sp、作者 17sp #B2B2B2、操作行 17sp #2E73F3。
 *
 * 交互：
 *   列表滚到吸顶栏下方时，吸顶栏从「纯渐变」过渡为「渐变 + 模糊」（BarBlurView），
 *   标题与 ✕ 固定不动；把手向下拖时整块面板跟手下移，超过阈值自动收起。
 *
 * 动效：出现与关闭都走 300ms / cubic-bezier(0.4, 0, 1, 1)，遮罩与背景模糊同步，
 *   二级页从右推入 320ms。出现动画在窗口首次绘制前就置到屏幕外，避免首帧闪一下再回弹。
 *
 * 修改日志：
 *   2026-11-03 吸顶栏标题 top 33 → 29，标题字形中心 46 与左侧 ✕ 圆钮中心对齐；
 *              弹层出现时状态栏/导航栏与遮罩同步压暗 50%（图标转白），
 *              关闭动画结束后还原打开前的系统栏颜色与图标明暗。
 *   2026-11-07 深色弹层配色（客户要求）：面板与卡片统一 #242424，吸顶栏渐变异步同色。
 *   2026-12-08 targetSdk 36 适配：系统栏压暗/还原改走 UiStyle；API 35+ 只切图标明暗，
 *              配色由弹层遮罩与页面底色承担。
 *              新增 previewBack / cancelBackPreview，供返回手势跟手预览与取消回弹；
 *              面板内全文页回退时预览当前页右移，与返回结果保持一致。
 *   2026-12-10 吸顶栏关闭/返回圆钮改用公用组件 BackButtonView（与关于软件页共用），
 *              尺寸、阴影与图标切换逻辑不变，只是把圆底/阴影透明度拆成独立接口。
 */
final class AboutSheet {

    private static final int HEAD_H_DP = 171;
    private static final int LIST_TOP_DP = 81;
    private static final int DOC_TOP_DP = 81;
    private static final int BLUR_DP = 14;
    private static final long MS = 380;
    private static final long PUSH_MS = 320;
    /** 顶栏标题 / 返回钮交叉淡化曲线：两端平滑，与内容推入曲线区分开。 */
    private static final PathInterpolator HEAD_FADE =
            new PathInterpolator(0.4f, 0f, 0.2f, 1f);
    /** 吸顶栏、标题、返回钮的定位标记：切页时只对标题与返回钮做交叉淡化。 */
    private static final String TAG_HEAD = "jhf:head";
    private static final String TAG_TITLE = "jhf:headTitle";
    private static final String TAG_BACK = "jhf:headBack";
    private static final String TAG_BODY = "jhf:docBody";

    private final Activity act;
    private final FrameLayout decor;
    private final boolean dark;
    private final int accent;

    private int cCard, cText, cSub, cPanel, cHandle, cCircle;
    private int radiusPx;

    /** 二级页正文缓存 + 后台读取线程：点开全文时不再同步解压 assets、也不再重复读。 */
    private final java.util.concurrent.ConcurrentHashMap<String, String> assetCache =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.concurrent.ExecutorService io =
            java.util.concurrent.Executors.newCachedThreadPool();

    private FrameLayout scrim;
    private View dim;
    private ImageView blurView;
    private SmoothDrawable panelBg;
    /** 深色弹层的渐变描边（foreground），随展开进度淡出。 */
    private InnerStrokeDrawable strokeFg;
    private ImageView closeIcon;
    /** 半屏时的面板顶部偏移（屏高 20%，即露出约 80%）。 */
    private int halfTop;
    /** 向上拖到露出约 80% 时的面板顶部（屏高 20%），越过即吸附为完整页面。 */
    private int expandTop;
    /** 面板顶部覆盖状态栏时，铺在面板顶边的色块（让吸顶栏白底连续延伸到状态栏下方）。 */
    private View statusFill;
    /** 吸顶栏渐显进度（0=未滚动、顶部仍是面板色，1=吸顶栏完全显出）。状态栏底色随之过渡。 */
    private float barTint;
    /** 已应用到窗口的状态栏底色与图标明暗（只在变化时调用 setStatusBarColor，避免逐帧抖动）。 */
    private int statusAppliedColor;
    private boolean statusAppliedLight;
    /** 状态栏高度：面板吸附到顶部后内容整体下移，避免与状态栏图标重叠。 */
    private int statusBarPx;
    /** 面板导航状态（页面栈深度 + 是否吸附成全屏）：关闭键图标与点击动作都由它推导。 */
    private final SheetNav nav = new SheetNav();
    /** 面板内页面栈（栈底为列表主页），与 nav 的深度保持同步。 */
    private final List<View> pageStack = new ArrayList<>();
    /** 各层页面对应的吸顶栏关闭图标，与 pageStack 同序；返回上一层后要切回下一层的图标。 */
    private final List<ImageView> pageIcons = new ArrayList<>();
    /** head() 刚创建的关闭图标，页面登记进栈时取走。 */
    private ImageView lastHeadIcon;
    /** 全文页推入 / 推出动画进行中：期间忽略导航操作，避免层级与图标错位。 */
    private boolean pageAnimating;
    private FrameLayout pages;
    private FrameLayout panel;
    private ValueAnimator anim;
    /** 2026-12-09 弹层动画统一交给 androidx.dynamicanimation 的 SpringAnimation。 */
    private SpringAnimation sheetSpring;
    private static final float STIFFNESS_SHEET = 600f;
    private static final float STIFFNESS_IN = 1500f;
    /** 面板统一位置（topMargin + translationY），供 SpringAnimation 驱动。 */
    private static final FloatPropertyCompat<AboutSheet> SHEET_POS =
            new FloatPropertyCompat<AboutSheet>("sheetPos") {
                @Override
                public float getValue(AboutSheet s) {
                    return s.sheetPos();
                }

                @Override
                public void setValue(AboutSheet s, float v) {
                    s.applySheetPos(v);
                }
            };
    private boolean open;
    private boolean closing;
    /** 弹层打开前的系统栏状态（2026-11-03：弹层压暗时系统栏同步压暗，关闭后还原）。 */
    private int savedStatusColor, savedNavColor;
    private int savedUiFlags = -1;
    /** 关闭动画结束后的回调（AboutActivity 用它把页面滚动位置复原）。 */
    Runnable onClosed;

    AboutSheet(Activity activity, boolean dark, int accent) {
        this.act = activity;
        this.dark = dark;
        this.accent = accent;
        this.decor = (FrameLayout) activity.getWindow().getDecorView();
        if (dark) {
            // 深色弹层背景与主页保持一致（纯黑），卡片仍用 #242424 形成层次
            cPanel = 0xFF000000;
            cCard = 0xFF242424;
            cText = 0xFFFFFFFF;
            cSub = 0xFF8C8C8C;
            cCircle = 0xFF242424;
            cHandle = 0xFF4D4D4D;
        } else {
            cPanel = 0xFFF3F3F3;
            cCard = 0xFFFFFFFF;
            cText = 0xFF000000;
            cSub = 0xFFB2B2B2;
            cCircle = 0xFFFFFFFF;
            cHandle = 0xFFD9D9D9;
        }
        radiusPx = dp(BLUR_DP);
    }

    boolean isOpen() {
        return open;
    }

    /**
     * 打开清单弹层。snapshot 为打开瞬间的整窗背景快照（由 AboutActivity 截取），
     * 用于「背景逐渐模糊」；传 null 则只做遮罩渐变。
     */
    void openList(List<ThirdParty.Item> items, String title, Bitmap snapshot) {
        if (open) return;
        open = true;
        saveAndDimSystemBars();

        scrim = new FrameLayout(act);
        scrim.setBackgroundColor(0x00000000);
        scrim.setClickable(true);
        scrim.setOnClickListener(v -> dismiss());
        scrim.addView(makeBlur(snapshot), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dim = new View(act);
        dim.setBackgroundColor(0xFF000000);
        dim.setAlpha(0f);
        scrim.addView(dim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new FrameLayout(act);
        SmoothDrawable bg = new SmoothDrawable();
        bg.setColor(cPanel);
        bg.setCornerRadii(new float[]{dp(40), dp(40), dp(40), dp(40), 0, 0, 0, 0});
        panelBg = bg;
        panel.setBackground(bg);
        // 深色模式：沿圆角内侧描一圈 30% 白色描边。用 foreground 绘制在子 View 之上，
        // 避免被页面不透明背景盖住；同时内缩半个描边宽度，避开 clipToOutline 裁掉外半圈。
        if (dark) {
            strokeFg = new InnerStrokeDrawable(dp(2), 0x4DFFFFFF, dp(40));
            panel.setForeground(strokeFg);
        }
        panel.setClipToOutline(true);
        panel.setClickable(true);
        FrameLayout.LayoutParams pl = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        // 平板 / 宽屏（2026-12-08）：面板限宽 600dp 并水平居中，手机仍铺满整屏
        int winW = decor.getWidth() > 0 ? decor.getWidth()
                : act.getResources().getDisplayMetrics().widthPixels;
        if (act.getResources().getConfiguration().smallestScreenWidthDp >= 600) {
            int panelW = Math.min(dp(600), winW - dp(32));
            pl.width = panelW;
            pl.leftMargin = (winW - panelW) / 2;
        }
        // 半屏态：面板露出约 80%（顶部落在屏高 20%），上方五分之一显示被模糊的底层页面；
        // 继续上拖到屏高 12% 以内吸附为全屏展开。
        int winH = decor.getHeight() > 0 ? decor.getHeight()
                : act.getResources().getDisplayMetrics().heightPixels;
        halfTop = (int) (winH * 0.20f);
        expandTop = (int) (winH * 0.12f);
        statusBarPx = statusBarHeight();
        nav.reset();
        pageStack.clear();
        pageIcons.clear();
        lastHeadIcon = null;
        pageAnimating = false;
        barTint = 0f;
        statusAppliedColor = 0;
        statusAppliedLight = false;
        closeIcon = null;
        pl.topMargin = halfTop;
        // 底部多留 32dp 到屏外：出现动画末端有 2% 回弹，面板往上冲时不会在底部露出缝。
        pl.bottomMargin = -dp(32);
        // 加进窗口前就放到屏幕外：否则首帧会在终点画一次再跳回底部，看起来像「卡一下」。
        panel.setTranslationY(dp(1000));
        scrim.addView(panel, pl);

        // 预置一次极小的模糊，让 RenderEffect 的图层在动画开始前就建好，避免第一帧掉帧。
        if (blurView != null && Build.VERSION.SDK_INT >= 31) {
            blurView.setRenderEffect(RenderEffect.createBlurEffect(0.5f, 0.5f, Shader.TileMode.CLAMP));
        }

        pages = new FrameLayout(act);
        panel.addView(pages, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View listPage = buildList(items, title);
        pages.addView(listPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        registerPage(listPage);

        // 完整页面时面板内容整体下移让出状态栏，状态栏下方会留下一条面板色顶边；
        // 用一个同高色块把这条填上（叠在内容之上），滚动时与吸顶栏一起渐变到同色，
        // 顶部才是一条连续的白（深色为 #242424）而不是「白状态栏 + 灰窄条 + 白吸顶栏」。
        statusFill = new View(act);
        statusFill.setBackgroundColor(cPanel);
        statusFill.setVisibility(View.GONE);
        panel.addView(statusFill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(0, statusBarPx)));

        decor.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        panel.post(this::animateIn);
    }

    /**
     * 返回手势预览（2026-12-08，API 34+）：手指拖动时面板跟手下移、遮罩同步变浅；
     * 松手由 dismiss() 从当前位置接着收，取消则由 cancelBackPreview() 弹回。
     */
    void previewBack(float progress) {
        if (!open || closing || pageAnimating || panel == null) return;
        if (anim != null && anim.isRunning()) anim.cancel();
        stopSpring();
        float p = Math.max(0f, Math.min(1f, progress));
        // 面板内还有全文页时，返回结果是「这一页向右退出」，预览要跟着一致
        if (nav.backAction() == SheetNav.ACT_POP) {
            View top = topPage();
            if (top == null) return;
            int w = pages != null && pages.getWidth() > 0 ? pages.getWidth()
                    : act.getResources().getDisplayMetrics().widthPixels;
            top.setTranslationX(w * 0.35f * p);
            top.setAlpha(1f - 0.3f * p);
            return;
        }
        int h = panel.getHeight() > 0 ? panel.getHeight() : panel.getMeasuredHeight();
        if (h <= 0) return;
        panel.setTranslationY(h * 0.6f * p);
        if (dim != null) dim.setAlpha(0.5f * (1f - 0.6f * p));
    }

    /** 手势取消：按当前层级把内部页或整块面板弹回原位。 */
    void cancelBackPreview() {
        if (!open || panel == null) return;
        android.view.animation.PathInterpolator ease =
                new android.view.animation.PathInterpolator(0.16f, 0.84f, 0.22f, 1f);
        if (nav.backAction() == SheetNav.ACT_POP) {
            View top = topPage();
            if (top != null) {
                top.animate().translationX(0f).alpha(1f)
                        .setDuration(220).setInterpolator(ease).start();
            }
            return;
        }
        panel.animate().translationY(0f).setDuration(220).setInterpolator(ease).start();
        if (dim != null) dim.animate().alpha(0.5f).setDuration(220).setInterpolator(ease).start();
    }

    /** 当前栈顶页面（全文页），没有则返回 null。 */
    private View topPage() {
        if (pages == null || pages.getChildCount() == 0) return null;
        return pages.getChildAt(pages.getChildCount() - 1);
    }

    void dismiss() {
        if (!open || closing) return;
        if (anim != null) anim.cancel();
        // 从当前位置（含返回手势预览的下移量）交给弹簧滑出，曲线与吸附动画一致
        springDismiss(0f, halfTop + panelHeight());
    }

    /** 关闭收尾：移除遮罩、清空面板引用并还原系统栏（滑出动画与拖动关闭共用）。 */
    private void finishDismiss() {
        closing = false;
        try { decor.removeView(scrim); } catch (Throwable ignored) { }
        scrim = null; panel = null; pages = null; blurView = null; dim = null;
        statusFill = null;
        closeIcon = null;
        lastHeadIcon = null;
        pageStack.clear();
        pageIcons.clear();
        nav.reset();
        pageAnimating = false;
        barTint = 0f;
        statusAppliedColor = 0;
        statusAppliedLight = false;
        restoreSystemBars();
        if (onClosed != null) onClosed.run();
    }

    /** 出现动画：380ms 弹簧（阻尼 0.75），末端 2% 轻微回弹，与关闭动画同一套手感。 */
    private void animateIn() {
        if (!open || panel == null) return;
        stopSpring();
        // 从屏幕外滑入：统一位置映射，弹簧曲线由 dynamicanimation 给出
        applySheetPos(halfTop + panelHeight());
        springTo(halfTop, 0f, STIFFNESS_IN, null);
    }

    private ImageView makeBlur(Bitmap snapshot) {
        blurView = new ImageView(act);
        blurView.setScaleType(ImageView.ScaleType.FIT_XY);
        if (snapshot != null) {
            blurView.setImageBitmap(snapshot);
        } else {
            blurView.setBackgroundColor(cPanel);
        }
        return blurView;
    }

    private void setBlur(float px) {
        if (blurView == null || Build.VERSION.SDK_INT < 31) return;
        blurView.setRenderEffect(px <= 0.4f ? null
                : RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP));
    }

    /** 记下原系统栏状态，并把状态栏/导航栏压到与遮罩同一档（50% 黑）。 */
    private void saveAndDimSystemBars() {
        try {
            android.view.Window w = act.getWindow();
            savedStatusColor = w.getStatusBarColor();
            savedNavColor = w.getNavigationBarColor();
            savedUiFlags = decor.getSystemUiVisibility();
            int dim = blendColor(cPanel, 0xFF000000, 0.5f);
            // 2026-12-08：API 35+ 配色无效，弹层遮罩本身铺满全屏会压暗系统栏，这里只切图标为白色
            UiStyle.setSystemBarColors(w, dim, dim);
            UiStyle.setSystemBarIcons(w, false, false);
        } catch (Throwable ignored) {
        }
    }

    /** 关闭弹层后还原原系统栏颜色与图标明暗。 */
    private void restoreSystemBars() {
        if (savedUiFlags < 0) return;
        try {
            android.view.Window w = act.getWindow();
            UiStyle.setSystemBarColors(w, savedStatusColor, savedNavColor);
            if (Build.VERSION.SDK_INT >= 30) UiStyle.setSystemBarIcons(w, !dark, !dark);
            else decor.setSystemUiVisibility(savedUiFlags);
        } catch (Throwable ignored) {
        }
    }

    /** 两个不透明颜色按 k (0..1) 混合。 */
    private static int blendColor(int from, int to, float k) {
        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * k);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * k);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * k);
        return (0xFF << 24) | ((int) r << 16) | ((int) g << 8) | (int) b;
    }

    // ---------------------------------------------------------------- 页面

    private View buildList(List<ThirdParty.Item> items, String titleText) {
        FrameLayout page = new FrameLayout(act);
        page.setBackgroundColor(cPanel);
        page.setClickable(true);

        ScrollView sv = new ScrollView(act);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        // 首卡顶部 81（标题底 67 + 14）：把 81 做成滚动区上内边距，上滑时内容从吸顶栏下面穿过。
        sv.setPadding(0, dp(LIST_TOP_DP), 0, 0);

        LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(12), 0, dp(12), dp(120));
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 后台预读所有正文：点开二级页时直接从内存取，不再阻塞主线程
        for (final ThirdParty.Item it : items) {
            if (assetCache.containsKey(it.asset)) continue;
            io.execute(() -> readAsset(it.asset));
        }
        for (int i = 0; i < items.size(); i++) {
            LinearLayout card = card(items.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(i == 0 ? 0 : 14);
            col.addView(card, lp);
        }

        page.addView(head(titleText, col, dp(LIST_TOP_DP), sv),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(HEAD_H_DP)));
        return page;
    }

    private LinearLayout card(ThirdParty.Item it) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        SmoothDrawable bg = new SmoothDrawable();
        bg.setColor(cCard);
        bg.setCornerRadius(dp(22));
        card.setBackground(bg);
        card.setPadding(dp(18), dp(20), dp(18), dp(16));

        TextView name = medium(it.title, 20);
        name.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(22)));

        TextView authors = medium(it.authors, 17);
        authors.setTextColor(cSub);
        authors.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams authorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(22));
        authorLp.topMargin = dp(6);
        card.addView(authors, authorLp);

        LinearLayout links = new LinearLayout(act);
        links.setOrientation(LinearLayout.HORIZONTAL);
        links.setGravity(Gravity.CENTER_VERTICAL);

        TextView action = medium(it.action, 17);
        action.setTextColor(accent);
        action.setGravity(Gravity.CENTER_VERTICAL);
        action.setOnClickListener(v -> openDoc(it));
        links.addView(action, new LinearLayout.LayoutParams(0, dp(22), 1f));

        // 许可卡（212-121）带「查看项目地址」，组件卡（209-144）只有「查看文档」。
        if (!it.url.isEmpty() && it.asset.startsWith("licenses/")) {
            TextView url = medium("查看项目地址", 17);
            url.setTextColor(accent);
            url.setGravity(Gravity.CENTER_VERTICAL);
            url.setPadding(dp(10), 0, 0, 0);
            url.setOnClickListener(v -> openUrl(it.title, it.url));
            links.addView(url, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(22)));
        }

        ImageView chevron = new ImageView(act);
        chevron.setImageResource(R.drawable.ic_chevron_12);
        chevron.setRotation(-90f);
        chevron.setColorFilter(cSub);
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(dp(12), dp(6));
        chevronLp.leftMargin = dp(8);
        links.addView(chevron, chevronLp);

        LinearLayout.LayoutParams linksLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(22));
        linksLp.topMargin = dp(9);
        card.addView(links, linksLp);
        return card;
    }

    private void openDoc(ThirdParty.Item it) {
        if (pages == null || pageAnimating) return;
        boolean isLicense = it.asset.startsWith("licenses/");
        // 先建空页立即显示，正文随后填充：避免点击时同步解压 assets + 长文本排版造成延迟
        FrameLayout doc = buildDoc(isLicense ? "许可证全文" : "组件文档", "");
        pages.addView(doc, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // 入栈：层级 +1，关闭键立刻切成箭头，点击与系统返回都只退这一层。
        nav.push();
        registerPage(doc);
        final TextView bodyView = doc.findViewWithTag(TAG_BODY);
        if (bodyView == null) return;
        final String cached = assetCache.get(it.asset);
        if (cached != null) {
            // 命中缓存：等页面先完成一帧布局再填正文，点击立即可见
            bodyView.post(() -> bodyView.setText(cached));
            return;
        }
        bodyView.setText("加载中…");
        final String asset = it.asset;
        io.execute(() -> {
            String body = readAsset(asset);
            act.runOnUiThread(() -> bodyView.setText(body));
        });
    }

    /** 吸顶栏里的标题与返回钮（切页时单独做透明度动画）。 */
    private View findHead(View page) {
        if (!(page instanceof ViewGroup)) return null;
        return ((ViewGroup) page).findViewWithTag(TAG_HEAD);
    }

    /**
     * 某页顶栏的标题 / 返回钮透明度动画（2026-12-10）：进页时新顶栏渐显、
     * 退页时旧顶栏渐隐，同一时长与曲线，两层叠在一起就是交叉淡化。
     */
    private void animateHeadText(View page, float from, float to) {
        View head = findHead(page);
        if (head == null) return;
        View title = head.findViewWithTag(TAG_TITLE);
        View back = head.findViewWithTag(TAG_BACK);
        if (title != null) {
            title.setAlpha(from);
            title.animate().alpha(to).setDuration(PUSH_MS).setInterpolator(HEAD_FADE).start();
        }
        if (back != null) {
            back.setAlpha(from);
            back.animate().alpha(to).setDuration(PUSH_MS).setInterpolator(HEAD_FADE).start();
        }
    }

    /** 退页时把顶栏里除标题 / 返回钮之外的部分（模糊、渐变、把手）立即隐藏，让下层标题露出来。 */
    private void hideHeadChrome(View page) {
        View head = findHead(page);
        if (!(head instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) head;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            Object tag = c.getTag();
            if (TAG_TITLE.equals(tag) || TAG_BACK.equals(tag)) continue;
            c.setVisibility(View.INVISIBLE);
        }
    }

    /** 进页时盖在新页顶栏上的旧顶栏前景副本：旧标题与关闭圆钮在纯色底板上渐隐。 */
    private View buildHeadGhost(String oldTitle) {
        FrameLayout ghost = new FrameLayout(act);
        ghost.setClipChildren(false);

        TextView title = medium(oldTitle, 20);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(dp(287), dp(34));
        titleLp.gravity = Gravity.CENTER_HORIZONTAL;
        titleLp.topMargin = dp(29);
        ghost.addView(title, titleLp);

        BackButtonView back = new BackButtonView(act, cCircle, dark ? 0xFFFFFFFF : 0xFF000000);
        back.setIcon(R.drawable.ic_close_16);
        back.setClickable(false);
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(94.7f), dp(94.7f));
        backLp.leftMargin = dp(-7.35f);
        backLp.topMargin = dp(-1.35f);
        ghost.addView(back, backLp);
        return ghost;
    }

    /** 页面登记进面板导航栈，并把关闭键指向这一层自己的图标。 */
    private void registerPage(View page) {
        pageStack.add(page);
        pageIcons.add(lastHeadIcon);
        lastHeadIcon = null;
        closeIcon = pageIcons.get(pageIcons.size() - 1);
        applyCloseIcon();
    }

    /**
     * 面板内返回上一层（如许可证全文 → 列表）。栈底主页不再退页；
     * 退页动画期间忽略后续导航操作，避免层级、图标与页面动画错位。
     */
    private void popPage() {
        if (pages == null || pageAnimating || pageStack.size() <= 1) return;
        if (!nav.pop()) return;
        final View top = pageStack.remove(pageStack.size() - 1);
        pageIcons.remove(pageIcons.size() - 1);
        closeIcon = pageIcons.get(pageIcons.size() - 1);
        applyCloseIcon();
        // 二级页进出不做动画，直接切换
        if (pages != null) pages.removeView(top);
    }

    /** 关闭键点击：非主页先退页；主页时全屏收回半屏、半屏关闭弹层。 */
    private void onCloseButton() {
        if (pageAnimating) return;
        switch (nav.closeButtonAction()) {
            case SheetNav.ACT_POP:
                popPage();
                break;
            case SheetNav.ACT_COLLAPSE:
                collapse();
                break;
            default:
                dismiss();
                break;
        }
    }

    /**
     * 系统返回键：面板内还有页面就先退一层，否则关闭整块面板。
     * 返回 true 表示这次返回由面板消费（动画期间同样消费，防止状态被连续打断）。
     */
    boolean handleBack() {
        if (!open || closing) return true;
        if (pageAnimating) return true;
        if (nav.backAction() == SheetNav.ACT_POP) {
            popPage();
            return true;
        }
        dismiss();
        return true;
    }

    private FrameLayout buildDoc(String titleText, String body) {
        FrameLayout page = new FrameLayout(act);
        // 页面自身不铺底色（2026-12-10）：退页时顶栏区域要立刻露出下层标题，
        // 底色拆成「顶栏底板」与「内容底板」两块，可分别控制显隐，避免整页透明混合。
        page.setClickable(true);

        // 顶栏底板：只铺到内容起始处（117），进页时挡住下层顶栏；退页时立即隐藏，标题直接切换。
        View topFill = new View(act);
        topFill.setBackgroundColor(cPanel);
        page.addView(topFill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(DOC_TOP_DP)));

        // 内容层：底板 + 滚动区打包成一个容器，退页时整层下移渐隐；
        // 底层不透明，渐显/渐隐过程中不会透出下层列表的内容。
        FrameLayout content = new FrameLayout(act);
        View bodyFill = new View(act);
        bodyFill.setBackgroundColor(cPanel);
        FrameLayout.LayoutParams bodyFillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        bodyFillLp.topMargin = dp(DOC_TOP_DP);
        content.addView(bodyFill, bodyFillLp);

        ScrollView sv = new ScrollView(act);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        // 文档卡顶部 81（与许可清单首卡一致：标题底 63 + 18），上滑时正文从吸顶栏下面穿过。
        sv.setPadding(0, dp(DOC_TOP_DP), 0, 0);

        LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(12), 0, dp(12), dp(120));
        sv.addView(col, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(act);
        SmoothDrawable bg = new SmoothDrawable();
        bg.setColor(cCard);
        bg.setCornerRadius(dp(22));
        card.setBackground(bg);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        TextView text = medium(body, 17);
        text.setTag(TAG_BODY);
        text.setTextColor(cText);
        text.setLineSpacing(0f, 1.45f);
        card.addView(text, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        page.addView(head(titleText, col, dp(DOC_TOP_DP), sv),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(HEAD_H_DP)));
        return page;
    }

    // ---------------------------------------------------------------- 吸顶栏

    /**
     * 吸顶栏（Figma 212-160 rectangle543）：高 171、顶部圆角 40、
     * 白色渐变到 17.73% 后淡出，底下压一层随滚动移动的模糊切片；
     * 把手 70×3 @10、标题 20sp @33、48 圆钮（✕）@ (16, 22)。
     */
    private View head(String titleText, View content, int originPx, ScrollView sv) {
        FrameLayout head = new FrameLayout(act);
        head.setTag(TAG_HEAD);
        // 返回键的径向阴影要画出 48dp 圆钮边界，这里不能把子 View 裁到自身 bounds
        head.setClipChildren(false);

        final BarBlurView blur = new BarBlurView(act);
        // 不能用 GONE：GONE 的 View 不参与布局，宽高一直是 0，模糊层建不出来
        blur.setAlpha(0f);
        head.addView(blur, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        final View shade = new View(act) {
            private final Paint p = new Paint();

            @Override
            protected void onDraw(Canvas c) {
                int solid = dark ? 0xFF000000 : 0xFFFFFFFF;
                int clear = dark ? 0x00000000 : 0x00FFFFFF;
                p.setShader(new LinearGradient(0, 0, 0, getHeight(),
                        new int[]{solid, solid, clear},
                        new float[]{0f, 0.1773f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, getWidth(), getHeight(), p);
            }
        };
        shade.setVisibility(View.GONE);
        head.addView(shade, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // 把手视觉只有 3dp，给一个 100×26 的透明热区（顶 4dp），手指好按住往下拖。
        FrameLayout grip = new FrameLayout(act);
        View handle = handle();
        FrameLayout.LayoutParams handleLp = new FrameLayout.LayoutParams(dp(70), dp(3));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = dp(6);
        grip.addView(handle, handleLp);
        FrameLayout.LayoutParams gripLp = new FrameLayout.LayoutParams(dp(100), dp(26));
        gripLp.gravity = Gravity.CENTER_HORIZONTAL;
        gripLp.topMargin = dp(4);
        head.addView(grip, gripLp);

        TextView title = medium(titleText, 20);
        title.setTag(TAG_TITLE);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(dp(287), dp(34));
        titleLp.gravity = Gravity.CENTER_HORIZONTAL;
        titleLp.topMargin = dp(29);         // 与左侧 ✕ 圆钮中心对齐（钮 22+48/2=46，标题 29+34/2=46）
        head.addView(title, titleLp);

        BackButtonView back = new BackButtonView(act, cCircle, dark ? 0xFFFFFFFF : 0xFF000000);
        back.setTag(TAG_BACK);
        // 每页各有一个图标，先给 ✕，页面登记进栈后由 applyCloseIcon() 按层级统一修正。
        back.setIcon(R.drawable.ic_close_16);
        // 圆钮：非主页层级先退页（与系统返回键一致）；主页时全屏收回半屏、半屏关闭弹层。
        back.setOnClickListener(v -> onCloseButton());
        // 未滚动（没触发吸顶栏）时阴影完全隐藏，滚动后随吸顶进度 t 渐显，不出现硬切。
        back.setShadowAlpha(0f);
        lastHeadIcon = back.icon();
        // 组件自身已包含阴影盒（2×(24+23.35)=94.7dp），负边距让圆心仍落在原 (16+24, 22+24)
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(94.7f), dp(94.7f));
        backLp.leftMargin = dp(-7.35f);
        backLp.topMargin = dp(-1.35f);
        head.addView(back, backLp);

        // 自定义 overscroll：系统拉伸不暴露位移量，自己把拖出边界的距离同步给内容与模糊层，
        // 这样惯性/回弹保留，模糊也不会在边缘处停住。
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        final float[] overY = {0f};
        final float[] lastY = {0f};
        final ValueAnimator[] bounce = {null};
        sv.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastY[0] = e.getRawY();
                    if (bounce[0] != null) bounce[0].cancel();
                    // 上一次回弹被打断时先归位，避免带着位移开始新的滑动
                    if (overY[0] != 0f) {
                        overY[0] = 0f;
                        applyOverscroll(sv, blur, 0f);
                    }
                    break;
                case MotionEvent.ACTION_MOVE: {
                    // 用屏幕坐标计算位移：scroll 自身会被平移，getY() 会跟着变，形成反馈抖动
                    float dy = e.getRawY() - lastY[0];
                    lastY[0] = e.getRawY();
                    if (Math.abs(dy) < 0.5f) break;
                    boolean atTop = !sv.canScrollVertically(-1);
                    boolean atBottom = !sv.canScrollVertically(1);
                    if ((dy > 0 && atTop) || (dy < 0 && atBottom)) {
                        // 渐近阻尼：越拉越吃力但不会突然停死
                        float max = dp(220);
                        float resist = 1f - Math.min(0.85f, Math.abs(overY[0]) / max);
                        overY[0] += dy * 0.4f * resist;
                        if (dy > 0) overY[0] = Math.max(0f, overY[0]);
                        else overY[0] = Math.min(0f, overY[0]);
                        applyOverscroll(sv, blur, overY[0]);
                    } else if (overY[0] != 0f) {
                        overY[0] = 0f;
                        applyOverscroll(sv, blur, 0f);
                    }
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (overY[0] != 0f) {
                        ValueAnimator a = ValueAnimator.ofFloat(overY[0], 0f);
                        a.setDuration(240);
                        a.setInterpolator(new PathInterpolator(0.16f, 0.84f, 0.22f, 1f));
                        a.addUpdateListener(an -> {
                            float val = (float) an.getAnimatedValue();
                            overY[0] = val;
                            applyOverscroll(sv, blur, val);
                        });
                        bounce[0] = a;
                        a.start();
                    }
                    break;
            }
            return false;
        });

        // 滚动：吸顶栏的渐变 + 模糊随 scrollY 淡入；标题与 ✕ 始终不动，关闭圆钮的阴影
        // 只在这个阶段出现（未触发吸顶栏时 alpha 为 0，完全隐藏）。
        sv.setOnScrollChangeListener((v, sx, sy, ox, oy) -> {
            float t = Math.min(1f, Math.max(0f, (sy - dp(4)) / (float) dp(40)));
            // 吸顶栏顶部的实色与面板背景一致（浅色 #FFFFFF、深色 #000000）；面板顶边色块与状态栏底色跟着同一个进度过渡。
            barTint = t;
            int barSolid = dark ? 0xFF000000 : 0xFFFFFFFF;
            if (statusFill != null) statusFill.setBackgroundColor(blendColor(cPanel, barSolid, t));
            syncSheetStatusBar();
            if (t <= 0f) {
                shade.setVisibility(View.GONE);
                blur.setAlpha(0f);
                back.setShadowAlpha(0f);
                return;
            }
            shade.setVisibility(View.VISIBLE);
            shade.setAlpha(t);
            blur.setAlpha(t);
            back.setShadowAlpha(t);
            blur.setScroll(sy);
        });

        // 滚动开始前先给内容拍一张缩小图，滚动时只切图不重绘。
        // 首次可能还没完成布局，拍图会失败；失败时在下一帧重试，最多 3 次。
        content.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                content.getViewTreeObserver().removeOnPreDrawListener(this);
                bindBlurLater(blur, content, originPx, 0);
                return true;
            }
        });

        attachDrag(grip);
        attachDrag(title);
        return head;
    }

    /** 自定义 overscroll：只平移内容子 View 与模糊层，保持 ScrollView 自身坐标不变，避免滚动被卡住。 */
    private void applyOverscroll(View scroll, BarBlurView blur, float y) {
        if (scroll instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) scroll;
            if (g.getChildCount() > 0) g.getChildAt(0).setTranslationY(y);
        }
        blur.setOverscroll(y);
    }

    /** 拍图失败时（首次布局未完成）在下一帧重试，最多 3 次。 */
    private void bindBlurLater(final BarBlurView blur, final View content,
                               final int origin, final int attempt) {
        Bitmap bmp = shrink(content, BarBlurView.K);
        if (bmp != null) {
            blur.setSource(bmp, BarBlurView.K, origin);
            return;
        }
        if (attempt < 3) {
            content.post(new Runnable() {
                @Override
                public void run() {
                    bindBlurLater(blur, content, origin, attempt + 1);
                }
            });
        }
    }

    /** 内容按 k 倍缩小的位图（供吸顶栏模糊），只拍一次。 */
    private Bitmap shrink(View v, float k) {        try {
            int w = v.getWidth(), h = v.getHeight();
            if (w <= 0 || h <= 0) return null;
            int bw = Math.max(1, (int) (w / k));
            int bh = Math.max(1, (int) (h / k));
            Bitmap b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.scale(1f / k, 1f / k);
            c.drawColor(cPanel);
            v.draw(c);
            return b;
        } catch (Throwable e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- 拖拽

    /**
     * 把手 / 标题拖拽（2026-12-08 换成越界回弹 + 惯性模型）：
     * 拖动时范围内 1:1 跟手，越过两端按 -expm1(-0.55·超出/面板高) 阻尼拉伸；
     * 松手后速度足够先做 0.998/ms 指数惯性，撞到吸附目标交给临界阻尼弹簧（ω=√150），
     * 速度不足则直接弹簧吸附，吸附阈值与原来一致。
     */
    private void attachDrag(View v) {
        v.setOnTouchListener(new View.OnTouchListener() {
            VelocityTracker vt;
            float downRaw;
            float downPos;
            float maxPos;
            boolean active;

            @Override
            public boolean onTouch(View view, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN: {
                        // 正在滑出关闭：不再接管拖动，否则会把收尾动画打断在半路
                        if (closing) return false;
                        if (anim != null) anim.cancel();
                        stopSpring();
                        downRaw = e.getRawY();
                        downPos = sheetPos();
                        maxPos = nav.isExpanded() ? halfTop : halfTop + panelHeight();
                        active = true;
                        if (vt == null) vt = VelocityTracker.obtain();
                        vt.clear();
                        vt.addMovement(e);
                        return true;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (!active) return false;
                        vt.addMovement(e);
                        applySheetPos(resistPos(downPos + (e.getRawY() - downRaw), maxPos));
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        if (!active) return false;
                        active = false;
                        vt.addMovement(e);
                        vt.computeCurrentVelocity(1000);
                        float vy = e.getActionMasked() == MotionEvent.ACTION_CANCEL ? 0f : vt.getYVelocity();
                        float pos = sheetPos();
                        // 半屏以下的位移量（>0 表示整块已经跟着手指往下走）
                        float dy = pos - halfTop;
                        if (nav.isExpanded()) {
                            if (pos > dp(110) || (pos > dp(24) && vy > dp(900))) {
                                nav.setExpanded(false);
                                settleTo(halfTop, vy);
                            } else {
                                settleTo(0, vy);
                            }
                        } else if (dy > dp(110) || (dy > dp(24) && vy > dp(900))) {
                            springDismiss(vy, halfTop + panelHeight());
                        } else if (pos <= expandTop || vy < -dp(900)) {
                            nav.setExpanded(true);
                            settleTo(0, vy);
                        } else {
                            settleTo(halfTop, vy);
                        }
                        return true;
                    }
                    default:
                        return false;
                }
            }
        });
    }

    /** 面板高度；未测量时退回屏高。 */
    private int panelHeight() {
        int h = panel != null ? panel.getHeight() : 0;
        if (h <= 0 && panel != null) h = panel.getMeasuredHeight();
        return h > 0 ? h : act.getResources().getDisplayMetrics().heightPixels;
    }

    /** 当前面板位置：顶部偏移 + 整块下移量，0 = 吸附到屏幕顶部，halfTop = 半屏态。 */
    private float sheetPos() {
        if (panel == null) return halfTop;
        return topMargin() + panel.getTranslationY();
    }

    /**
     * 按位置渲染面板：halfTop 以内移动顶部偏移（露出更多），超出后顶部停住、整块下移，
     * 遮罩与背景模糊随下移量同步变淡。
     */
    private void applySheetPos(float pos) {
        if (panel == null) return;
        if (pos <= halfTop) {
            panel.setTranslationY(0f);
            setPanelTop(Math.round(pos));
        } else {
            setPanelTop(halfTop);
            panel.setTranslationY(pos - halfTop);
        }
        float k = 1f;
        if (pos > halfTop) {
            int ph = panelHeight();
            k = 1f - Math.min(1f, (pos - halfTop) / Math.max(1f, ph));
        }
        dim.setAlpha(0.5f * k);
        setBlur(radiusPx * k);
        syncShellChrome();
        syncSheetStatusBar();
    }

    /** 吸附到目标位置：SpringAnimation 带松手速度，结束补同步图标与状态栏。 */
    private void settleTo(float target, float vy) {
        springTo(target, vy, STIFFNESS_SHEET, () -> {
            applyCloseIcon();
            syncSheetStatusBar();
        });
    }

    /** 下拖滑出关闭：弹簧把面板送出屏幕后执行收尾。 */
    private void springDismiss(float vy, float target) {
        if (!open || closing) return;
        open = false;
        closing = true;
        springTo(target, vy, STIFFNESS_SHEET, this::finishDismiss);
    }

    /** 用 androidx.dynamicanimation 驱动面板位置（临界阻尼，曲线由 SpringForce 统一给出）。 */
    private void springTo(float target, float velocity, float stiffness, Runnable end) {
        stopSpring();
        sheetSpring = new SpringAnimation(this, SHEET_POS);
        SpringForce force = new SpringForce(target);
        force.setStiffness(stiffness);
        force.setDampingRatio(SpringForce.DAMPING_RATIO_NO_BOUNCY);
        sheetSpring.setSpring(force);
        sheetSpring.setStartValue(sheetPos());
        sheetSpring.setStartVelocity(velocity);
        if (end != null) {
            sheetSpring.addEndListener(new DynamicAnimation.OnAnimationEndListener() {
                @Override
                public void onAnimationEnd(DynamicAnimation animation, boolean canceled,
                                           float value, float velocity) {
                    if (!canceled) end.run();
                }
            });
        }
        sheetSpring.start();
    }

    private void stopSpring() {
        if (sheetSpring != null) {
            sheetSpring.cancel();
            sheetSpring = null;
        }
    }

    /** 越界部分按 -expm1(-0.55·超出/面板高) 压缩，形成橡皮筋拉伸。 */
    private float resistPos(float pos, float maxPos) {
        float vp = Math.max(1f, panelHeight());
        if (pos < 0f) {
            float compress = (float) (-Math.expm1(-0.55f * (-pos) / vp)) * vp;
            return -compress;
        }
        if (pos > maxPos) {
            float compress = (float) (-Math.expm1(-0.55f * (pos - maxPos) / vp)) * vp;
            return maxPos + compress;
        }
        return pos;
    }

    /** 吸附到屏幕顶部，变成完整页面（顶部圆角收起、内容让出状态栏、关闭钮变返回箭头）。 */
    private void expand() {
        if (nav.isExpanded() || panel == null) return;
        nav.setExpanded(true);
        animateShell(true);
    }

    /** 从完整页面收回半屏（恢复圆角、内容位置；非主页层级仍保持返回箭头）。 */
    private void collapse() {
        if (!nav.isExpanded() || panel == null) return;
        nav.setExpanded(false);
        animateShell(false);
    }

    /** 展开 / 收回动画：面板顶部偏移、顶部圆角、内容上沿与图标一起过渡。 */
    private void animateShell(final boolean full) {
        if (panel == null || pages == null) return;
        if (anim != null) anim.cancel();
        springTo(full ? 0f : halfTop, 0f, STIFFNESS_SHEET, () -> {
            applyCloseIcon();
            syncSheetStatusBar();
        });
    }

    /** 把面板顶部偏移与下移量平滑回到目标值（未达吸附阈值的回弹也走这里）。 */
    private void settleShell(int targetTop) {
        if (panel == null) return;
        if (anim != null) anim.cancel();
        springTo(targetTop, 0f, STIFFNESS_SHEET, () -> {
            applyCloseIcon();
            syncSheetStatusBar();
        });
    }

    /** 按当前顶部偏移同步顶部圆角与内容让位：顶部 0 = 直角 + 让出状态栏，半屏 = 40dp 圆角 + 内容归位。 */
    private void syncShellChrome() {
        float p = halfTop > 0 ? Math.min(1f, topMargin() / (float) halfTop) : 0f;
        // 圆角用三次缓出：刚离开顶部就快速给出可感知的圆角，避免全屏向下拖动初段看起来仍是直角。
        float q = 1f - (float) Math.pow(1f - p, 3);
        setPanelRadius(dp(40) * q);
        float pad = statusBarPx * (1f - p);
        if (pages != null) pages.setTranslationY(pad);
        if (statusFill != null) {
            // 顶边色块的高度跟着内容让位收缩：内容上移到哪里，色块就只铺到哪里，不会盖住列表。
            int h = Math.max(0, Math.round(pad));
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) statusFill.getLayoutParams();
            if (flp != null && flp.height != h) {
                flp.height = h;
                statusFill.setLayoutParams(flp);
            }
            statusFill.setVisibility(h > 0 ? View.VISIBLE : View.GONE);
        }
    }

    private int topMargin() {
        if (panel == null) return 0;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
        return lp == null ? 0 : lp.topMargin;
    }

    private void setPanelTop(int top) {
        if (panel == null) return;
        top = Math.max(0, top);   // 弹簧回弹不越过屏幕顶部
        updateStrokeAlpha(top);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
        if (lp == null || lp.topMargin == top) return;
        lp.topMargin = top;
        panel.setLayoutParams(lp);
    }

    /** 深色描边随展开进度渐隐：半屏完全显示，向上拉直到全屏时消失，拉回时重新渐显。 */
    private void updateStrokeAlpha(int top) {
        if (strokeFg == null || halfTop <= 0) return;
        // top: halfTop = 半屏（描边全显），top = 0 = 全屏（描边消失）
        float k = Math.min(1f, Math.max(0f, top / (float) halfTop));
        strokeFg.setAlpha(Math.round(255 * k));
    }

    /** 顶部两角圆角（px）：半屏 40dp，完整页面为直角。 */
    private void setPanelRadius(float px) {
        if (panelBg == null) return;
        panelBg.setCornerRadii(new float[]{px, px, px, px, 0f, 0f, 0f, 0f});
        panelBg.invalidateSelf();
        // clipToOutline 用的是 View 缓存的 outline，圆角变化后必须让它重建，否则内容仍按旧轮廓裁剪。
        if (panel != null) panel.invalidateOutline();
    }

    /**
     * 关闭键图标与当前层级同步：非主页层级一律是左指箭头，主页仅在吸附成全屏时是箭头，
     * 收回半屏并回到主页后自动切回 ✕。
     */
    private void applyCloseIcon() {
        if (closeIcon == null) return;
        closeIcon.setImageResource(nav.closeGlyphIsArrow()
                ? R.drawable.ic_back_chevron : R.drawable.ic_close_16);
    }

    /**
     * 状态栏实时自适应（拖动、展开动画与列表滚动时调用）：
     * 面板顶部覆盖大半状态栏时，状态栏底色跟随吸顶栏渐显进度从面板色过渡到吸顶栏实色
     * （浅色 #FFFFFF、深色 #000000），图标按面板深浅反色——浅色用深色图标、深色用白色图标；
     * 否则状态栏在遮罩下，保持压暗底色 + 白色图标。
     * 切换点取状态栏高度的一半：面板从全屏向下拖出时，状态栏先露出底部一半背景，
     * 此时立刻换成压暗色，顶部圆角缺口才不会被同色状态栏填平（看起来像没有圆角）。
     */
    private void syncSheetStatusBar() {
        if (panel == null) return;
        boolean covered = topMargin() <= statusBarPx * 0.5f;
        int barColor;
        boolean lightIcons;
        if (covered) {
            int solid = dark ? 0xFF000000 : 0xFFFFFFFF;
            barColor = barTint > 0f ? blendColor(cPanel, solid, barTint) : cPanel;
            lightIcons = !dark;
        } else {
            barColor = blendColor(cPanel, 0xFF000000, 0.5f);
            lightIcons = false;
        }
        // 只在颜色/图标真正变化时才调窗口方法：滚动渐变只有十几级色阶，不会逐帧触发重绘。
        if (barColor == statusAppliedColor && lightIcons == statusAppliedLight) return;
        statusAppliedColor = barColor;
        statusAppliedLight = lightIcons;
        try {
            android.view.Window w = act.getWindow();
            UiStyle.setStatusBarColor(w, barColor);
            UiStyle.setStatusBarIconLight(w, lightIcons);
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------- 组件

    /**
     * iOS 弹簧曲线（阻尼谐振子）：x(t) = 1 - e^(-ζωt) · [cos(ω_d t) + (ζω/ω_d) sin(ω_d t)]。
     * 起点/终点速度为 0，中间先快后慢，阻尼比略小于 1 时末端有 2% 左右的回弹，
     * 比三次贝塞尔「一上来就匀速冲」更接近 iOS 弹层的体感。
     * ζ→1 时退化为临界阻尼（单调减速、不回弹），适合收起方向。
     */
    private static final class Spring implements android.view.animation.Interpolator {
        private final float zeta, omega, wd;

        Spring(float zeta, float omega) {
            this.zeta = zeta;
            this.omega = omega;
            this.wd = omega * (float) Math.sqrt(1f - zeta * zeta);
        }

        @Override public float getInterpolation(float t) {
            if (t <= 0f) return 0f;
            if (t >= 1f) return 1f;
            return 1f - (float) (Math.exp(-zeta * omega * t)
                    * (Math.cos(wd * t) + (zeta * omega / wd) * Math.sin(wd * t)));
        }
    }

    private View handle() {
        View v = new View(act);
        SmoothDrawable g = new SmoothDrawable();
        g.setColor(cHandle);
        g.setCornerRadius(dp(2));
        v.setBackground(g);
        return v;
    }

    private TextView medium(String s, int size) {
        TextView tv = new TextView(act);
        tv.setText(s);
        tv.setTextSize(size);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(cText);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private void openUrl(String title, String url) {
        // 2026-12-10 改用嵌套 WebView（系统内核）在弹层上方展示项目地址，不再跳系统浏览器
        new WebSheetDialog(act, title, url, dark).show();
    }

    private String readAsset(String path) {
        String cached = assetCache.get(path);
        if (cached != null) return cached;
        String result;
        try (InputStream in = act.getAssets().open(path)) {
            byte[] buf = new byte[in.available()];
            int n = in.read(buf);
            result = new String(buf, 0, Math.max(n, 0), "UTF-8");
        } catch (Throwable e) {
            result = "文件读取失败：" + path;
        }
        assetCache.put(path, result);
        return result;
    }

    /** 状态栏高度：面板吸附到顶部后，页面内容整体让出这段高度。 */
    private int statusBarHeight() {
        int id = act.getResources().getIdentifier("status_bar_height", "dimen", "android");
        int h = id > 0 ? act.getResources().getDimensionPixelSize(id) : dp(24);
        return Math.max(1, h);
    }

    private int dp(float v) {
        return (int) (v * act.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** 沿圆角轮廓内侧绘制的描边（作为 foreground）。描边整体落在轮廓内，不会被圆角裁剪掉外半圈。 */
    private static final class InnerStrokeDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private final float width;
        private final float radius;
        private final int color;
        private float shaderHeight = -1f;

        InnerStrokeDrawable(float width, int color, float radius) {
            this.width = width;
            this.radius = radius;
            this.color = color;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(width);
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float inset = width / 2f;
            rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            if (rect.width() <= 0f || rect.height() <= 0f) return;
            float r = Math.max(0f, radius - inset);
            // 顶部 30% 白 → 面板 50% 高度处完全透明，下半段保持透明
            float h = rect.height();
            if (h != shaderHeight) {
                shaderHeight = h;
                paint.setShader(new LinearGradient(0f, rect.top, 0f, rect.top + h * 0.5f,
                        color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
            }
            // 面板只有顶部两个圆角，底部与屏幕贴边
            SmoothCorners.build(path, rect, r, r, 0f, 0f);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) { paint.setAlpha(alpha); }

        @Override
        public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }

        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
