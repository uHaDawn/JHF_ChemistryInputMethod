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
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * 返回 / 关闭圆钮（2026-12-10 抽成公用组件）。
 *
 * 圆底与径向阴影都在 onDraw 里自绘（阴影先画、圆底后画），不依赖
 * GradientDrawable 背景，避免背景 layer 被阴影子 View 覆盖后看起来发灰/发方：
 *   阴影按客户 SVG 212-116：黑色 19%、模糊 23.35dp，强度取 0.45；
 *   圆底圆形由 drawCircle 保证，半径恒为组件短边的一半。
 * 圆底与阴影透明度分别由 setCircleAlpha / setShadowAlpha 控制：
 *   关于软件页未吸顶时两者都是 0，只留箭头；吸顶过程中随滚动进度渐显。
 *   弹层里圆底恒为 1，只有阴影随吸顶栏进度淡入。
 * 图标始终不透明，尺寸由 setIconSize 指定（弹层 16×16、返回箭头 11×20）。
 */
final class BackButtonView extends FrameLayout {

    private static final float BLUR_DP = 23.35f;
    private static final float SHADOW_STRENGTH = 0.45f;

    private final float density;
    private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ImageView icon;
    private final int circleColor;

    private float circleAlpha = 1f;
    private float shadowAlpha = 0f;

    BackButtonView(Context c, int circleColor, int iconColor) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        this.circleColor = circleColor;
        setWillNotDraw(false);
        setClipChildren(false);
        setClickable(true);

        icon = new ImageView(c);
        icon.setColorFilter(iconColor);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(16), dp(16));
        ilp.gravity = Gravity.CENTER;
        addView(icon, ilp);
    }

    /** 内部图标，供按层级切换 ✕ / 返回箭头。 */
    ImageView icon() {
        return icon;
    }

    void setIcon(int resId) {
        icon.setImageResource(resId);
    }

    void setIconSize(int wDp, int hDp) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(wDp), dp(hDp));
        lp.gravity = Gravity.CENTER;
        icon.setLayoutParams(lp);
    }

    void setCircleAlpha(float a) {
        circleAlpha = clamp01(a);
        invalidate();
    }

    void setShadowAlpha(float a) {
        shadowAlpha = clamp01(a);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        // 组件边长 = 2×(圆半径 + 模糊)：阴影正好铺满自身 bounds，硬件 RenderNode 不会把它裁成方形
        float half = Math.min(getWidth(), getHeight()) / 2f;
        float blur = BLUR_DP * density;
        float r = half - blur;
        if (r <= 0f) return;

        if (shadowAlpha > 0f) {
            // 与 CircleShadow 同一套参数：圆心 0x30 黑、圆边 0x1A 黑、模糊 23.35dp 内淡出
            int center = ((int) (0x30 * SHADOW_STRENGTH * shadowAlpha)) << 24;
            int edge = ((int) (0x1A * SHADOW_STRENGTH * shadowAlpha)) << 24;
            shadowPaint.setShader(new RadialGradient(cx, cy, half,
                    new int[]{center, edge, 0x00000000},
                    new float[]{0f, Math.min(0.98f, r / half), 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, half, shadowPaint);
        }

        circlePaint.setColor(circleColor);
        circlePaint.setAlpha(Math.round(255f * circleAlpha));
        canvas.drawCircle(cx, cy, r, circlePaint);
    }

    /** 点击热区只认圆内，组件外圈的透明阴影不拦截触摸。 */
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float half = Math.min(getWidth(), getHeight()) / 2f;
        float dx = e.getX() - getWidth() / 2f;
        float dy = e.getY() - getHeight() / 2f;
        if (Math.hypot(dx, dy) > half - BLUR_DP * density) return false;
        return super.onTouchEvent(e);
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }
}
