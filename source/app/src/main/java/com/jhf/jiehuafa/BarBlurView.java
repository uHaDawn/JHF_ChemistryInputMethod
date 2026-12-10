/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 * 2026-12-01  吸顶栏改为 GPU 真高斯 + 垂直 alpha 渐变。
 * 2026-12-10  参考 nearcade 分层渐变模糊：多层降采样 + 每层横带遮罩 + 小半径 RenderEffect。
 * 2026-12-10  回退到已验证可显示的绘制方式（降采样 + DST_IN 横带 + 全高渐变），
 *             不再压缩渐变范围，避免再次出现整层不可见。
 */
package com.jhf.jiehuafa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * 吸顶栏的「渐变毛玻璃」层。
 *
 * 已验证可显示的方案：
 *   1. 每层把内容快照按不同倍率降采样（顶部最多 1/4），放大绘制时本身就是低通模糊；
 *   2. 每层再叠加一个小半径 RenderEffect（约 2.9dp → 0.4dp），把降采样台阶磨平；
 *   3. 每层用一条覆盖全高的横带遮罩（saveLayer + DST_IN）做交叉淡入淡出，
 *      顶部层最清晰度最低、向下逐层变清晰。
 *
 * 层数由 {@link BlurPerf} 决定：强机 8、中端 5、弱机 1。
 * 滚动只改绘制矩阵，不重新拍图、不重建位图。
 */
final class BarBlurView extends FrameLayout {

    /** 内容快照缩小倍数（外部调用方用它拍图）。 */
    static final float K = 2f;

    /** 降采样最大倍率指数：顶部最多缩到 1/4。 */
    private static final int MAX_SHIFT = 2;

    private final List<LayerView> layers = new ArrayList<>();
    private Bitmap source;
    private float sourceScale = K;
    private int originPx;
    private int scrollPx;
    private float overscrollPx;
    private int builtW, builtH, builtCount = -1;
    private boolean builtGpu;
    private boolean rebuildPosted;

    BarBlurView(Context c) {
        super(c);
        setClipChildren(true);
    }

    /** 模糊源：内容按 scale 倍缩小后的位图；origin 为内容 0 点在栏坐标里的偏移。 */
    void setSource(Bitmap base, float scale, int origin) {
        if (base == null) return;
        source = base;
        sourceScale = scale;
        originPx = origin;
        rebuild();
    }

    void setScroll(int scrollY) {
        if (scrollPx == scrollY) return;
        scrollPx = scrollY;
        for (LayerView v : layers) v.reposition(scrollY);
    }

    /** 自定义 overscroll 的额外位移：内容被拖出边界时同步平移模糊层，避免模糊停住。 */
    void setOverscroll(float px) {
        if (overscrollPx == px) return;
        overscrollPx = px;
        for (LayerView v : layers) v.invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuild();
    }

    private void rebuild() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0 || source == null) {
            // 首次 setSource 时视图可能还是 GONE、还没布局，尺寸为 0；
            // 等下一帧布局完成后再建一次，否则要等用户滚动触发可见才出现。
            if (source != null && !rebuildPosted) {
                rebuildPosted = true;
                post(new Runnable() {
                    @Override
                    public void run() {
                        rebuildPosted = false;
                        rebuild();
                    }
                });
            }
            return;
        }
        int count = BlurPerf.layers(getContext());
        boolean gpu = BlurPerf.gpuBlur(getContext());
        float maxDp = BlurPerf.maxBlurDp(getContext());
        if (count == builtCount && w == builtW && h == builtH && gpu == builtGpu
                && layers.size() == count) {
            return;
        }
        builtCount = count;
        builtW = w;
        builtH = h;
        builtGpu = gpu;

        for (LayerView v : layers) v.release();
        layers.clear();
        removeAllViews();

        for (int i = 0; i < count; i++) {
            LayerView v = new LayerView(i, count, gpu, maxDp);
            v.bind(source, sourceScale, originPx, scrollPx);
            addView(v, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            layers.add(v);
        }
    }

    /** 单层：降采样位图 + 小半径 RenderEffect + 覆盖全高的横带遮罩。 */
    private final class LayerView extends View {

        private final int index;
        private final int count;
        private final boolean gpu;
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final Paint maskPaint = new Paint();
        private final Matrix matrix = new Matrix();
        private Bitmap bitmap;
        private boolean owned;
        private float scale = 1f;
        private int origin;
        private int scroll;
        private LinearGradient band;

        LayerView(int index, int count, boolean gpu, float maxDp) {
            super(BarBlurView.this.getContext());
            this.index = index;
            this.count = count;
            this.gpu = gpu;
            maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            if (gpu && Build.VERSION.SDK_INT >= 31) {
                float r = radiusDp(index, count, maxDp)
                        * getResources().getDisplayMetrics().density;
                setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
            }
        }

        void bind(Bitmap base, float s, int originPx, int scrollPx) {
            origin = originPx;
            scroll = scrollPx;
            int k = gpu ? downsample(index, count) : 4;
            int bw = Math.max(1, base.getWidth() / k);
            int bh = Math.max(1, base.getHeight() / k);
            bitmap = Bitmap.createScaledBitmap(base, bw, bh, true);
            owned = true;
            scale = s * k;
            invalidate();
        }

        void reposition(int y) {
            scroll = y;
            invalidate();
        }

        void release() {
            if (owned && bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            bitmap = null;
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            band = buildBand(index, count, h);
        }

        @Override
        protected void onDraw(Canvas c) {
            if (bitmap == null || bitmap.isRecycled()
                    || getWidth() <= 0 || getHeight() <= 0 || band == null) return;
            int w = getWidth(), h = getHeight();
            // 内容与 alpha 遮罩必须在同一层里，DST_IN 才能把横带渐变乘到内容上
            int save = c.saveLayer(0f, 0f, w, h, null);
            matrix.setScale(scale, scale);
            matrix.postTranslate(0f, origin - scroll + BarBlurView.this.overscrollPx);
            c.drawBitmap(bitmap, matrix, bitmapPaint);
            maskPaint.setShader(band);
            c.drawRect(0f, 0f, w, h, maskPaint);
            c.restoreToCount(save);
        }
    }

    /** 第 index 层的降采样倍率：顶部最大（1/4），向下递减到 1。 */
    private static int downsample(int index, int count) {
        if (count <= 1) return 1;
        double exp = (count - 1 - index) * (double) MAX_SHIFT / (count - 1);
        int shift = Math.min(MAX_SHIFT, (int) Math.round(exp));
        return 1 << shift;
    }

    /** 小半径：顶部 2.9dp → 底部 0.4dp，只负责磨平降采样台阶。 */
    private static float radiusDp(int index, int count, float maxDp) {
        if (count <= 1 || maxDp <= 0f) return 0f;
        float t = index / (float) (count - 1);
        return maxDp * (1f - t) + 0.4f;
    }

    /**
     * 每层一条覆盖全高的横带：实心区间 [i/N, (i+1)/N]，上下各留 1/N 做交叉过渡。
     * 第一层顶部直接实心，最后一层底部直接实心，与已验证效果一致。
     */
    private static LinearGradient buildBand(int index, int count, int h) {
        float n = count;
        float solidStart = index / n;
        float solidEnd = (index + 1f) / n;
        if (index == 0) {
            return new LinearGradient(0f, 0f, 0f, h,
                    new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0x00000000},
                    new float[]{0f, solidEnd, Math.min(1f, solidEnd + 1f / n)},
                    Shader.TileMode.CLAMP);
        }
        if (index == count - 1) {
            return new LinearGradient(0f, 0f, 0f, h,
                    new int[]{0x00000000, 0xFFFFFFFF, 0xFFFFFFFF},
                    new float[]{Math.max(0f, solidStart - 1f / n), solidStart, 1f},
                    Shader.TileMode.CLAMP);
        }
        return new LinearGradient(0f, 0f, 0f, h,
                new int[]{0x00000000, 0xFFFFFFFF, 0xFFFFFFFF, 0x00000000},
                new float[]{Math.max(0f, solidStart - 1f / n), solidStart, solidEnd,
                        Math.min(1f, solidEnd + 1f / n)},
                Shader.TileMode.CLAMP);
    }
}
