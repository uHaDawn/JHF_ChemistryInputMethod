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

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.RoundedCorner;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

/**
 * 嵌套网页弹层（2026-12-10）。
 *
 * 「第三方许可清单」卡片里的「查看项目地址」与关于软件页的「前往 GitHub」改用
 * 系统 WebView（内核由系统 WebView 组件提供，APK 不内置浏览器内核），
 * 以 Dialog 覆盖在弹层 / 页面上方：返回键先回退网页历史，再关闭弹层；
 * http/https 在内部加载，mailto / intent 等其它 scheme 交系统处理。
 *
 * 布局与「查看许可证全文」二级页一致：面板底部 80%、顶部圆角 40、头部高 117
 * （把手 / 标题 / 返回圆钮取同一套参数），网页装进 22 圆角卡片里（左右 12、
 * 顶部 117、底部 12），卡片用 clipToOutline 裁出圆角；入场用同一组弹簧。
 */
final class WebSheetDialog extends Dialog {

    private WebView web;
    private LinearLayout panel;
    private int panelHeight;
    private FrameLayout card;
    private GradientDrawable cardBg;
    private float density;
    private final String startUrl;
    private Bitmap bgSnapshot;

    WebSheetDialog(Activity act, String title, String url, boolean dark) {
        super(act, android.R.style.Theme_Translucent_NoTitleBar);
        Context c = act;
        density = c.getResources().getDisplayMetrics().density;
        startUrl = url;
        // 与 AboutSheet 同一套色板：面板 / 卡片 / 文字 / 圆钮 / 把手
        int panelColor = dark ? 0xFF000000 : 0xFFF3F3F3;
        int cardColor = dark ? 0xFF242424 : 0xFFFFFFFF;
        int textColor = dark ? 0xFFFFFFFF : 0xFF000000;
        int circleColor = dark ? 0xFF242424 : 0xFFFFFFFF;
        int iconColor = dark ? 0xFFFFFFFF : 0xFF000000;
        int handleColor = dark ? 0xFF4D4D4D : 0xFFD9D9D9;
        int headHeight = dp(density, 171);
        int cardTop = dp(density, 81);      // 与许可清单首卡一致（LIST_TOP_DP = 81）

        // 根层：背景快照模糊 + 半透明遮罩，点空白关闭（带弹簧退出）
        FrameLayout root = new FrameLayout(c);
        bgSnapshot = captureWindow(act);
        if (bgSnapshot != null) {
            ImageView bg = new ImageView(c);
            bg.setScaleType(ImageView.ScaleType.FIT_XY);
            bg.setImageBitmap(bgSnapshot);
            if (Build.VERSION.SDK_INT >= 31) {
                bg.setRenderEffect(RenderEffect.createBlurEffect(60f, 60f, Shader.TileMode.CLAMP));
            }
            root.addView(bg, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        View dim = new View(c);
        dim.setBackgroundColor(0x66000000);
        root.addView(dim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnClickListener(v -> closeAnimated());

        // 面板：底部 80% 高（AboutSheet 半屏态 halfTop = 20%），顶部圆角 40
        panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(panelColor);
        bg.setCornerRadii(new float[]{dp(density, 40), dp(density, 40),
                dp(density, 40), dp(density, 40), 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        // 内容容器：卡片 + 覆盖其上的头部（头部透明，只占 0..117 的视觉区）
        FrameLayout contentWrap = new FrameLayout(c);
        contentWrap.setClipChildren(false);

        card = new FrameLayout(c);
        cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(density, 22));
        card.setBackground(cardBg);
        card.setClipToOutline(true);        // 把网页裁进 22 圆角卡片
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        cardLp.setMargins(dp(density, 12), cardTop, dp(density, 12), dp(density, 12));
        contentWrap.addView(card, cardLp);

        web = new WebView(c);
        web.setBackgroundColor(cardColor);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        if (Build.VERSION.SDK_INT >= 29) {
            s.setForceDark(dark ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF);
        }
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                Uri u = req.getUrl();
                String scheme = u.getScheme();
                if ("http".equals(scheme) || "https".equals(scheme)) return false;
                try {
                    v.getContext().startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Throwable ignored) {
                }
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest req,
                                        android.webkit.WebResourceError err) {
                if (req.isForMainFrame()) {
                    String fg = dark ? "#EDEDED" : "#1A1A1A";
                    String bgc = dark ? "#242424" : "#FFFFFF";
                    v.loadDataWithBaseURL(null,
                            "<html><body style='margin:0;background:" + bgc + ";color:" + fg
                                    + ";font:16px sans-serif;text-align:center;padding-top:30%'>"
                                    + "网页加载失败<br><br>请检查网络连接后重新打开"
                                    + "</body></html>",
                            "text/html", "utf-8", null);
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int p) {
                // 加载中卡片是空白的，先显示居中绕圈，进度到 100 再收起
                loading.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onReceivedTitle(WebView v, String t) {
                if (t != null && !t.isEmpty()) titleRef.setText(t);
            }
        });
        card.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 加载绕圈：卡片空白时居中显示，进度到 100 由 onProgressChanged 收起
        loading = new ProgressBar(c);
        loading.setIndeterminateTintList(ColorStateList.valueOf(dark ? 0xFF4C8DF8 : 0xFF2E73F3));
        FrameLayout.LayoutParams loadingLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        loadingLp.gravity = Gravity.CENTER;
        card.addView(loading, loadingLp);

        // 细进度条：贴在卡片内顶部，加载完成后隐藏
        ProgressBar progress = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        FrameLayout.LayoutParams progressLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(density, 2));
        progressLp.gravity = Gravity.TOP;
        card.addView(progress, progressLp);

        // 头部：把手 + 居中标题 + 左侧返回圆钮，尺寸与 AboutSheet 一致
        FrameLayout head = new FrameLayout(c);
        head.setClipChildren(false);

        FrameLayout grip = new FrameLayout(c);
        View handle = new View(c);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(handleColor);
        handleBg.setCornerRadius(dp(density, 2));
        handle.setBackground(handleBg);
        FrameLayout.LayoutParams handleLp = new FrameLayout.LayoutParams(
                dp(density, 70), dp(density, 3));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = dp(density, 10);
        grip.addView(handle, handleLp);
        FrameLayout.LayoutParams gripLp = new FrameLayout.LayoutParams(
                dp(density, 100), dp(density, 26));
        gripLp.gravity = Gravity.CENTER_HORIZONTAL;
        gripLp.topMargin = dp(density, 4);
        head.addView(grip, gripLp);
        // 把手可下拉关闭：跟手位移，松手超过 110dp 弹簧滑出，否则弹回
        final float[] dragStart = {0f};
        grip.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    dragStart[0] = e.getRawY();
                    if (spring != null) {
                        spring.cancel();
                        spring = null;
                    }
                    return true;
                case android.view.MotionEvent.ACTION_MOVE:
                    panel.setTranslationY(Math.max(0f, e.getRawY() - dragStart[0]));
                    return true;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    float dy = Math.max(0f, e.getRawY() - dragStart[0]);
                    if (dy > dp(density, 110)) closeAnimated();
                    else springBack();
                    return true;
                default:
                    return false;
            }
        });

        // 标题盒：左右让出两个 48dp 圆钮（左 80 / 右 80），整块作为蒙版裁掉滑出按钮之间的内容；
        // 文字默认居左，可左右拖动查看长标题；左右各压一层 24dp 面板色渐变遮罩。
        FrameLayout titleBox = new FrameLayout(c);
        titleBox.setClipChildren(true);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(density, 34));
        titleLp.leftMargin = dp(density, 80);
        titleLp.rightMargin = dp(density, 80);
        titleLp.topMargin = dp(density, 29);
        head.addView(titleBox, titleLp);

        final TextView titleView = new TextView(c);
        titleRef = titleView;
        titleView.setText(title);
        titleView.setTextSize(20f);
        titleView.setTextColor(textColor);
        titleView.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        titleView.setSingleLine(true);
        // 默认居左留 14dp，避免一打开就被左侧渐变遮罩压住首字
        titleView.setPadding(dp(density, 14), 0, 0, 0);
        HorizontalScrollView titleScroll = new HorizontalScrollView(c);
        titleScroll.setHorizontalScrollBarEnabled(false);
        titleScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        titleScroll.setFillViewport(false);
        titleScroll.addView(titleView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        titleBox.addView(titleScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout.LayoutParams fadeLp = new FrameLayout.LayoutParams(
                dp(density, 24), ViewGroup.LayoutParams.MATCH_PARENT);
        fadeLp.gravity = Gravity.START;
        titleBox.addView(fadeMask(c, panelColor, true), fadeLp);
        fadeLp = new FrameLayout.LayoutParams(
                dp(density, 24), ViewGroup.LayoutParams.MATCH_PARENT);
        fadeLp.gravity = Gravity.END;
        titleBox.addView(fadeMask(c, panelColor, false), fadeLp);

        BackButtonView back = new BackButtonView(c, circleColor, iconColor);
        back.setIcon(R.drawable.ic_close_16);
        back.setIconSize(16, 16);
        back.setCircleAlpha(1f);
        back.setShadowAlpha(0f);   // 网页弹层顶栏不显示返回键阴影
        back.setOnClickListener(v -> closeAnimated());
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(
                dp(density, 94.7f), dp(density, 94.7f));
        backLp.leftMargin = dp(density, -7.35f);
        backLp.topMargin = dp(density, -1.35f);
        head.addView(back, backLp);

        // 右侧「在浏览器中打开」：外观与左侧关闭钮一致，图标为托盘 + 向上箭头
        BackButtonView open = new BackButtonView(c, circleColor, iconColor);
        open.setIcon(R.drawable.ic_open_in_browser);
        open.setIconSize(16, 18);
        open.setCircleAlpha(1f);
        open.setShadowAlpha(0f);
        open.setOnClickListener(v -> openInBrowser());
        FrameLayout.LayoutParams openLp = new FrameLayout.LayoutParams(
                dp(density, 94.7f), dp(density, 94.7f));
        openLp.gravity = Gravity.TOP | Gravity.END;
        openLp.rightMargin = dp(density, -7.35f);
        openLp.topMargin = dp(density, -1.35f);
        head.addView(open, openLp);

        // 头部覆盖在卡片上方：卡片从 117 起，顶栏视觉只露 117，不再有 171 的厚空白
        FrameLayout.LayoutParams headLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, headHeight);
        contentWrap.addView(head, headLp);

        panel.addView(contentWrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        panelHeight = (int) (screenH(c) * 0.80f);
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, panelHeight);
        panelLp.gravity = Gravity.BOTTOM;
        root.addView(panel, panelLp);
        setContentView(root);

        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            w.setDimAmount(0f);
            w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            // 延伸到导航栏下方，卡片底边才真正贴近屏幕底，圆角才能与屏幕圆角同心
            if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
        }

        // 返回键：网页可回退时先回退；退无可退时弹簧滑出，不再走无动画的默认 dismiss
        setOnKeyListener((d, keyCode, e) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK
                    && e.getAction() == android.view.KeyEvent.ACTION_UP) {
                if (web != null && web.canGoBack()) {
                    web.goBack();
                } else {
                    closeAnimated();
                }
                return true;
            }
            return false;
        });

        web.loadUrl(url);
    }

    private TextView titleRef;
    private ProgressBar loading;
    private SpringAnimation spring;

    @Override
    public void show() {
        super.show();
        // 与 AboutSheet 相同的入场弹簧：从面板外滑入到位，临界阻尼不弹跳
        panel.setTranslationY(panelHeight);
        spring = new SpringAnimation(panel, DynamicAnimation.TRANSLATION_Y, 0f);
        spring.getSpring().setStiffness(1500f)
                .setDampingRatio(SpringForce.DAMPING_RATIO_NO_BOUNCY);
        spring.start();
        card.post(this::applyBottomCorners);
    }

    /** 把当前网页交给系统浏览器打开，随后收起弹层。 */
    private void openInBrowser() {
        String u = web != null && web.getUrl() != null ? web.getUrl() : startUrl;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(u));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            getContext().startActivity(i);
        } catch (Throwable ignored) {
            return;
        }
        closeAnimated();
    }

    /**
     * 卡片左下 / 右下圆角与屏幕圆角同心：卡片左右与底部边距都是 12dp，
     * 屏幕圆角半径 R 时卡片圆角取 R−12dp，两圆心自然重合；
     * 取不到（旧系统 / 无圆角屏）时保持 22dp。
     */
    private void applyBottomCorners() {
        if (Build.VERSION.SDK_INT < 31 || cardBg == null || getWindow() == null) return;
        try {
            WindowInsets ins = getWindow().getDecorView().getRootWindowInsets();
            if (ins == null) return;
            float r = 0f;
            RoundedCorner bl = ins.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT);
            RoundedCorner br = ins.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT);
            if (bl != null) r = Math.max(r, bl.getRadius());
            if (br != null) r = Math.max(r, br.getRadius());
            if (r <= 0f) return;
            float cr = Math.max(0f, r - 12f * density);
            float top = 22f * density;
            cardBg.setCornerRadii(new float[]{top, top, top, top, cr, cr, cr, cr});
            card.invalidate();
        } catch (Throwable ignored) {
        }
    }

    /** 弹簧滑出屏外后真正关闭；用于返回键、遮罩、返回圆钮与把手下拉。 */
    private void closeAnimated() {
        if (spring != null) spring.cancel();
        spring = new SpringAnimation(panel, DynamicAnimation.TRANSLATION_Y, panelHeight);
        spring.getSpring().setStiffness(600f)
                .setDampingRatio(SpringForce.DAMPING_RATIO_NO_BOUNCY);
        spring.addEndListener((a, canceled, value, velocity) -> {
            if (!canceled) realDismiss();
        });
        spring.start();
    }

    /** 把手松手未过阈值：弹回原位。 */
    private void springBack() {
        if (spring != null) spring.cancel();
        spring = new SpringAnimation(panel, DynamicAnimation.TRANSLATION_Y, 0f);
        spring.getSpring().setStiffness(600f)
                .setDampingRatio(SpringForce.DAMPING_RATIO_NO_BOUNCY);
        spring.start();
    }

    private void realDismiss() {
        if (web != null) {
            web.stopLoading();
            web.loadUrl("about:blank");
            web.destroy();
            web = null;
        }
        if (bgSnapshot != null) {
            bgSnapshot.recycle();
            bgSnapshot = null;
        }
        super.dismiss();
    }

    /** 截取打开瞬间的窗口画面，作为遮罩层的模糊底图。 */
    private static Bitmap captureWindow(Activity act) {
        try {
            View decor = act.getWindow().getDecorView();
            int w = decor.getWidth();
            int h = decor.getHeight();
            if (w <= 0 || h <= 0) return null;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            decor.draw(new Canvas(bmp));
            return bmp;
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 系统返回键 / 点窗口外默认走 cancel()：这里改成弹簧滑出，
     * 否则 Android 13+ 开启预测性返回后 setOnKeyListener 收不到返回键，会无动画直接消失。
     */
    @Override
    public void cancel() {
        if (isShowing()) closeAnimated();
        else realDismiss();
    }

    @Override
    public void dismiss() {
        realDismiss();
    }

    private static int dp(float density, float v) {
        return Math.round(v * density);
    }

    /** 标题两侧的横向渐变遮罩：从面板色渐变到透明，让滚出边缘的文字淡出（浅色即白色）。 */
    private static View fadeMask(Context c, int color, boolean fromLeft) {
        return new View(c) {
            private final Paint paint = new Paint();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth();
                paint.setShader(new LinearGradient(
                        fromLeft ? 0f : w, 0f,
                        fromLeft ? w : 0f, 0f,
                        color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
                canvas.drawRect(0f, 0f, w, getHeight(), paint);
            }
        };
    }

    private static int screenH(Context c) {
        return c.getResources().getDisplayMetrics().heightPixels;
    }
}
