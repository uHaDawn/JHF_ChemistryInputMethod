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
package com.jhf.jiehuafa.ime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import com.jhf.jiehuafa.R;

/**
 * 键盘尺寸与位置调节（2026-12-12，移植 CyIME KeyboardResizeOverlay / KeyboardResizeRect /
 * FloatingRotation 的交互规则，Compose 结构翻译为自绘 View，替换旧 AdjustOverlay）。
 *
 * 几何模型：以矩形四条边为唯一状态——拖哪条边只动哪条边（对边严格不动），
 * 角同时动两条边；框内空白 / 顶部「拖动移动」胶囊 / 悬浮底部移动条 = 整框平移。
 * 浮层铺满整个输入宿主，坐标即宿主本地坐标；实时重排只动卡片，浮层本身不动，
 * 因此手势直接用本地坐标增量，不再需要旧实现的 raw 坐标 workaround。
 *
 * 吸附（与 CyIME 一致）：
 *   整框水平移动 → 居中吸附 12dp（保留未吸附累积量，小幅拖动可以离开磁铁）；
 *   固定键盘拖左右边 → 边到屏幕中线吸附 12dp；悬浮移动额外吸附左右屏幕边缘；
 *   悬浮旋转 ±90°，0°/±90° 附近 4° 吸附；进入吸附点振动一次。
 *
 * 面板：整屏压暗 50%；强调色描边 + 四角 L 角标 + 四边短条（拖动中的把手放大 1.25）；
 * 框内控件区 = 重置 / 取消 / 完成三颗圆形无文字按钮（固定 dp，不随键盘尺寸缩放）
 * + 顶部「拖动移动」胶囊；悬浮框顶上方旋转手柄（放不下时收进框内顶部右侧）。
 *
 * 保存 / 取消语义与旧版一致：拖动全程实时预览，完成才持久化，取消恢复已保存状态。
 */
// 仅在代码里创建；触摸为自绘拖拽手势，不实现 performClick。
//
// 修改日志：
//   2026-12-14 键盘配色随方案：面板功能键 / 文字 / 卡片底色改走
//              ColorSchemePrefs.keyboardKeySpecial / keyboardLabel / keyboardPanel
//              （无色 = 定稿值不变）。
@android.annotation.SuppressLint({"ViewConstructor", "ClickableViewAccessibility"})
public class ResizeOverlay extends View {

    /** 布局模式直接复用键盘常量：0 平铺 1 分离 2 悬浮。 */
    public interface Host {
        /** 某模式下的默认矩形（重置用）。 */
        RectF defaultRect(int mode);

        /** 模式切换目标矩形；服务侧在此记录切换前现场（如分体前的宽度）。 */
        RectF rectForMode(int mode, RectF current);

        /**
         * 宿主全屏布局完成后，按全屏坐标重新取当前卡片矩形（2026-12-12 修复：
         * begin 同步阶段宿主尚未全屏，传入的 rect 基于旧高度，会导致首帧预览错位）。
         */
        RectF currentRect(int mode);

        float minWidth(int mode);

        /** 框的最小总高（含候选栏 / 抓手 / 底部留白）。 */
        float minHeight(int mode);

        /** 框的最大总高。 */
        float maxHeight(int mode);

        /** 实时预览：只改布局，不写偏好。 */
        void preview(RectF rect, int mode, float opacity, float rotation);

        /** 完成：持久化并退出编辑态。 */
        void save(RectF rect, int mode, float opacity, float rotation);

        /** 取消：恢复进入编辑态前的状态并退出。 */
        void cancel();
    }

    // ---- CyIME KeyboardResizeRect.kt 常量 ----
    private static final float EDGE_HIT_DP = 26f;
    private static final float CORNER_HIT_DP = 36f;
    private static final float HANDLE_ACTIVE_SCALE = 1.25f;
    private static final float SNAP_CENTER_DP = 12f;
    // ---- CyIME FloatingRotation.kt 常量 ----
    private static final float ROTATION_MAX = 90f;
    private static final float ROTATION_SNAP = 4f;
    private static final float ROTATE_HANDLE_SIZE_DP = 36f;
    private static final float ROTATE_HANDLE_GAP_DP = 10f;
    private static final float ROTATE_TOP_STRIP_DP = 44f;
    private static final float DRAG_INDICATOR_WIDTH_DP = 40f;

    // 把手：与 CyIME ResizeHandle 一致
    private static final int H_NONE = 0, H_TOP = 1, H_BOTTOM = 2, H_LEFT = 3, H_RIGHT = 4,
            H_TOP_LEFT = 5, H_TOP_RIGHT = 6, H_BOTTOM_LEFT = 7, H_BOTTOM_RIGHT = 8;
    // 手势捕获类型
    private static final int G_NONE = 0, G_RESIZE = 1, G_MOVE = 2,
            G_BUTTON = 4, G_ROTATE = 5;
    // 按钮序号：重置 / 取消 / 完成（2026-12-12 已删除分体、透明度滑杆、悬浮切换按钮）
    private static final int B_RESET = 0, B_CANCEL = 1, B_DONE = 2;

    private final Host host;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();       // 当前调节框（唯一几何状态）
    private final RectF rawRect = new RectF();    // 未吸附的累积矩形
    private final RectF startRect = new RectF();  // 按下瞬间的矩形
    private final RectF bounds = new RectF();     // 可拖范围 = 宿主全屏
    private final RectF controls = new RectF();
    private final RectF[] btnRects = {new RectF(), new RectF(), new RectF()};
    private final RectF movePill = new RectF();
    private final RectF moveBar = new RectF();
    private final RectF rotateHandle = new RectF();
    private final RectF tmp = new RectF();
    private Drawable iconReset, iconCancel, iconSave;

    private int mode = ChemKeyboardView.LAYOUT_FULL;
    private float opacity = 1f, rotation = 0f;
    private float d = 1f;                 // density
    private float frameScale = 1f;        // 框线/把手缩放（最短边 / 400，0.85~2）
    private boolean dark;
    private int accent = 0xFF2E73F3, functionColor, functionText, surfaceColor, onSurface;

    private int gesture = G_NONE;
    private int dragHandle = H_NONE;
    private int pressedBtn = -1;
    private float downX, downY, lastX, lastY;   // 未旋转坐标系
    private float pivotX, pivotY;               // 旋转轴（手势期间 = 按下时中心）
    private boolean gesturePivot;
    private float rotateStartPointer, rotateStartAngle;
    private String engagedSnap;                 // 已进入的吸附点（离开再进入才二次振动）

    public ResizeOverlay(Context ctx, Host host) {
        super(ctx);
        this.host = host;
        d = getResources().getDisplayMetrics().density;
        int smallest = getResources().getConfiguration().smallestScreenWidthDp;
        frameScale = Math.max(0.85f, Math.min(2f, smallest / 400f));
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        iconReset = ctx.getDrawable(R.drawable.ic_adj_reset);
        iconCancel = ctx.getDrawable(R.drawable.ic_adj_cancel);
        iconSave = ctx.getDrawable(R.drawable.ic_adj_save);
        setColors(false, accent);
    }

    /** 服务侧按深浅色下发面板配色（2026-12-14 结构色随键盘配色方案，无色 = 定稿值）。 */
    public void setColors(boolean dark, int accent) {
        this.dark = dark;
        this.accent = accent;
        com.jhf.jiehuafa.ui.ColorSchemePrefs p = com.jhf.jiehuafa.ui.ColorSchemePrefs.INSTANCE;
        functionColor = p.keyboardKeySpecial(getContext(), dark);
        functionText = p.keyboardLabel(getContext(), dark);
        surfaceColor = p.keyboardPanel(getContext(), dark);
        onSurface = functionText;
        invalidate();
    }

    private boolean pendingBegin;
    private int pendingMode;
    private final RectF pendingRect = new RectF();
    private float pendingOpacity, pendingRotation;

    /** 进入编辑态：rect 为当前卡片（固定模式为键盘内容横向 + 整卡纵向）在宿主中的矩形。 */
    public void begin(int mode, RectF initial, float opacity, float rotation) {
        pendingMode = mode;
        pendingRect.set(initial);
        pendingOpacity = opacity;
        pendingRotation = rotation;
        pendingBegin = true;
        setVisibility(VISIBLE);
        bringToFront();
        requestLayout();
        invalidate();
        // 等宿主完成全屏布局后再落框（onSizeChanged 先触发，post 兜底，幂等）
        post(this::applyBegin);
    }

    /** 宿主全屏布局完成后才真正落框；进入时先预览一次，让卡片位置与框对齐。 */
    private void applyBegin() {
        if (!pendingBegin || getWidth() <= 0 || getHeight() <= 0) return;
        pendingBegin = false;
        mode = pendingMode;
        // 优先用宿主全屏后重新取的矩形，避免 begin 同步阶段基于旧宿主高度算出来的错位坐标
        RectF fresh = host.currentRect(mode);
        rect.set(fresh != null ? fresh : pendingRect);
        opacity = clamp(pendingOpacity, 0.3f, 1f);
        rotation = mode == ChemKeyboardView.LAYOUT_FLOAT
                ? clamp(pendingRotation, -ROTATION_MAX, ROTATION_MAX) : 0f;
        gesture = G_NONE;
        dragHandle = H_NONE;
        pressedBtn = -1;
        engagedSnap = null;
        gesturePivot = false;
        bounds.set(0, 0, Math.max(1, getWidth()), Math.max(1, getHeight()));
        preview();
        invalidate();
    }

    public int getMode() {
        return mode;
    }

    private boolean floating() {
        return mode == ChemKeyboardView.LAYOUT_FLOAT;
    }

    private boolean rotated() {
        return Math.abs(rotation) >= 0.05f;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        bounds.set(0, 0, Math.max(1, w), Math.max(1, h));
        applyBegin();
    }

    // ---------------------------------------------------------------- 绘制

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        bounds.set(0, 0, getWidth(), getHeight());
        layoutControls();

        // 整屏压暗 50%（CyIME：Color.Black.copy(alpha = 0.5f)）
        dim(c);

        // 边框、把手、控件全部随悬浮键盘绕中心旋转；手势在未旋转坐标系里算
        c.save();
        float px = gesturePivot ? pivotX : rect.centerX();
        float py = gesturePivot ? pivotY : rect.centerY();
        if (floating() && rotated()) c.rotate(rotation, px, py);

        drawFrame(c);
        drawButtons(c);
        drawMovePill(c);
        if (floating()) drawRotateHandle(c);
        c.restore();
    }

    /** 整屏压暗 50%（CyIME：Color.Black.copy(alpha = 0.5f)）。 */
    private void dim(Canvas c) {
        fill.setShader(null);
        fill.setAlpha(255);
        fill.setColor(0x80000000);
        c.drawRect(0, 0, getWidth(), getHeight(), fill);
    }


    /** 框：整圈描边 + 四角 L 角标 + 四边中点短条；拖动中的把手放大 1.25。 */
    private void drawFrame(Canvas c) {
        float strokeW = 2f * frameScale * d;
        float pillT = 5f * frameScale * d;
        float bracketT = 4f * frameScale * d;
        float leg = Math.min(20f * frameScale * d, Math.min(rect.width(), rect.height()) / 4f);
        float pillL = Math.max(pillT, Math.min(36f * frameScale * d,
                rect.width() - 2f * (leg + 8 * d)));
        float sidePillL = Math.max(pillT, Math.min(36f * frameScale * d,
                rect.height() - 2f * (leg + 8 * d)));

        stroke.setColor(accent);
        stroke.setStrokeWidth(strokeW);
        c.drawRoundRect(rect, 0, 0, stroke);

        // 四角 L 角标（圆头），骑在框边上
        stroke.setStrokeWidth(bracketT);
        corner(c, rect.left, rect.top, 1, 1, leg, emphasis(H_TOP_LEFT, bracketT));
        corner(c, rect.right, rect.top, -1, 1, leg, emphasis(H_TOP_RIGHT, bracketT));
        corner(c, rect.left, rect.bottom, 1, -1, leg, emphasis(H_BOTTOM_LEFT, bracketT));
        corner(c, rect.right, rect.bottom, -1, -1, leg, emphasis(H_BOTTOM_RIGHT, bracketT));

        // 四边短条：以框边为中线，外沿与卡片外沿齐平
        fill.setColor(accent);
        pill(c, rect.centerX(), rect.top, true, pillL, emphasis(H_TOP, pillT));
        if (!floating()) {
            pill(c, rect.centerX(), rect.bottom, true, pillL, emphasis(H_BOTTOM, pillT));
        }
        pill(c, rect.left, rect.centerY(), false, sidePillL, emphasis(H_LEFT, pillT));
        pill(c, rect.right, rect.centerY(), false, sidePillL, emphasis(H_RIGHT, pillT));

        // 悬浮：框外四角再亮一圈位置角标（CyIME drawPositionCorners 的简化版）
        if (floating()) {
            float gap = 8 * d, arm = 14 * d;
            stroke.setStrokeWidth(3 * d);
            float l = rect.left - gap, t = rect.top - gap, r = rect.right + gap, b = rect.bottom + gap;
            corner(c, l, t, 1, 1, arm, 3 * d);
            corner(c, r, t, -1, 1, arm, 3 * d);
            corner(c, l, b, 1, -1, arm, 3 * d);
            corner(c, r, b, -1, -1, arm, 3 * d);
        }
    }

    private float emphasis(int handle, float base) {
        return gesture == G_RESIZE && dragHandle == handle ? base * HANDLE_ACTIVE_SCALE : base;
    }

    private void corner(Canvas c, float x, float y, int dx, int dy, float leg, float w) {
        stroke.setStrokeWidth(w);
        path.reset();
        path.moveTo(x + dx * leg, y);
        path.lineTo(x, y);
        path.lineTo(x, y + dy * leg);
        c.drawPath(path, stroke);
    }

    private void pill(Canvas c, float cx, float cy, boolean horizontal, float len, float t) {
        float hw = horizontal ? len / 2 : t / 2;
        float hh = horizontal ? t / 2 : len / 2;
        c.drawRoundRect(new RectF(cx - hw, cy - hh, cx + hw, cy + hh), t, t, fill);
    }

    /** 按钮排：重置 / 取消 / 完成，玻璃圆钮；完成用强调色玻璃 + 白色图标。 */
    private void drawButtons(Canvas c) {
        for (int i = 0; i < btnRects.length; i++) {
            RectF b = btnRects[i];
            boolean emphasized = i == B_DONE;
            int bg = emphasized ? accent : functionColor;
            float r = Math.min(b.width(), b.height()) / 2f;
            glassCircle(c, b.centerX(), b.centerY(), r, bg, i == pressedBtn);
            int content = emphasized ? Color.WHITE : functionText;
            float iconSize = r * 0.92f;
            drawBtnIcon(c, i, b.centerX(), b.centerY(), iconSize, content);
        }
    }

    /**
     * Miuix 玻璃质感：半透明主体 + 顶部反光渐变 + 1dp 亮边。
     * 浮层背后是压暗后的纯色，拿真实背景模糊没有意义，用这三层近似玻璃观感。
     */
    private void glassCircle(Canvas c, float cx, float cy, float r, int base, boolean pressed) {
        fill.setShader(null);
        fill.setAlpha(255);
        fill.setColor(withAlpha(base, pressed ? 0.58f : 0.78f));
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(new android.graphics.LinearGradient(0, cy - r, 0, cy + r * 0.25f,
                dark ? new int[]{0x3DFFFFFF, 0x00FFFFFF} : new int[]{0x7AFFFFFF, 0x00FFFFFF},
                null, android.graphics.Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, fill);
        fill.setShader(null);
        stroke.setColor(dark ? 0x30FFFFFF : 0x59FFFFFF);
        stroke.setStrokeWidth(1.1f * d);
        c.drawCircle(cx, cy, r - 0.55f * d, stroke);
    }

    /** 同 glassCircle，形状换成胶囊（顶部「拖动移动」）。 */
    private void glassPill(Canvas c, RectF rr, int base, boolean pressed) {
        float rad = rr.height() / 2f;
        fill.setShader(null);
        fill.setAlpha(255);
        fill.setColor(withAlpha(base, pressed ? 0.58f : 0.78f));
        c.drawRoundRect(rr, rad, rad, fill);
        fill.setShader(new android.graphics.LinearGradient(0, rr.top, 0,
                rr.top + rr.height() * 0.7f,
                dark ? new int[]{0x3DFFFFFF, 0x00FFFFFF} : new int[]{0x7AFFFFFF, 0x00FFFFFF},
                null, android.graphics.Shader.TileMode.CLAMP));
        c.drawRoundRect(rr, rad, rad, fill);
        fill.setShader(null);
        stroke.setColor(dark ? 0x30FFFFFF : 0x59FFFFFF);
        stroke.setStrokeWidth(1.1f * d);
        float inset = 0.55f * d;
        tmp.set(rr.left + inset, rr.top + inset, rr.right - inset, rr.bottom - inset);
        float ir = Math.max(0f, rad - inset);
        c.drawRoundRect(tmp, ir, ir, stroke);
    }

    private void drawBtnIcon(Canvas c, int i, float cx, float cy, float size, int color) {
        Drawable icon = i == B_RESET ? iconReset : i == B_CANCEL ? iconCancel : iconSave;
        icon.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
        float w = size, h = size;
        if (i == B_RESET) { w = size * 0.82f; h = size; }
        if (i == B_CANCEL) { w = size * 0.76f; h = size * 0.76f; }   // 关闭（X）图标缩小
        if (i == B_DONE) { w = size; h = size * 0.62f; }
        icon.setBounds((int) (cx - w / 2), (int) (cy - h / 2), (int) (cx + w / 2), (int) (cy + h / 2));
        icon.draw(c);
        icon.clearColorFilter();
    }

    /** 顶部「拖动移动」胶囊：仅居中文字（左侧四向箭头图标已删除，2026-12-12），按住整框移动。 */
    private void drawMovePill(Canvas c) {
        String label = "拖动移动";
        text.setTextSize(11 * d);
        text.setTextAlign(Paint.Align.CENTER);
        float tw = text.measureText(label);
        float h = 28 * d;
        float padX = 16 * d;
        float w = tw + padX * 2;
        float cx = rect.centerX();
        float top = rect.top + 28 * d;
        movePill.set(cx - w / 2, top, cx + w / 2, top + h);
        glassPill(c, movePill, functionColor, false);
        text.setColor(functionText);
        Paint.FontMetrics fm = text.getFontMetrics();
        c.drawText(label, cx, movePill.centerY() - (fm.ascent + fm.descent) / 2f, text);
    }

    /** 悬浮旋转手柄：框顶上方居中圆钮；上面放不下时收进框内顶部右侧。 */
    private void drawRotateHandle(Canvas c) {
        float size = ROTATE_HANDLE_SIZE_DP * d, gap = ROTATE_HANDLE_GAP_DP * d;
        boolean above = rect.top - gap - size >= 0f;
        float left = above ? rect.centerX() - size / 2 : rect.centerX() + 72 * d;
        float top = above ? rect.top - gap - size : rect.top + 42 * d - size / 2;
        rotateHandle.set(left, top, left + size, top + size);
        boolean active = gesture == G_ROTATE;
        fill.setColor(active || rotated() ? accent : functionColor);
        c.drawCircle(rotateHandle.centerX(), rotateHandle.centerY(), size / 2, fill);
        int content = active || rotated() ? readableOn(accent) : functionText;
        if (active || rotated()) {
            text.setColor(content);
            text.setTextSize(11 * d);
            Paint.FontMetrics fm = text.getFontMetrics();
            c.drawText(Math.round(rotation) + "°", rotateHandle.centerX(),
                    rotateHandle.centerY() - (fm.ascent + fm.descent) / 2f, text);
        } else {
            // 环形箭头
            stroke.setColor(content);
            stroke.setStrokeWidth(1.8f * d);
            float r = 8 * d;
            tmp.set(rotateHandle.centerX() - r, rotateHandle.centerY() - r,
                    rotateHandle.centerX() + r, rotateHandle.centerY() + r);
            c.drawArc(tmp, -60f, 280f, false, stroke);
            float ax = rotateHandle.centerX() + r * 0.5f, ay = rotateHandle.centerY() - r * 0.866f;
            c.drawLine(ax, ay, ax - 1 * d, ay - 5 * d, stroke);
            c.drawLine(ax, ay, ax + 4.5f * d, ay - 1.5f * d, stroke);
        }
    }

    // ---------------------------------------------------------------- 控件布局

    /** 控件区布局：按钮固定 dp 大小，不随键盘尺寸缩放（2026-12-12）。 */
    private void layoutControls() {
        float side = Math.min(20 * d, rect.width() / 8f);
        float top = Math.min((floating() ? CORNER_HIT_DP : 62f) * d, rect.height() / 4f);
        float bottom = Math.min(Math.max(CORNER_HIT_DP * d,
                        floating() ? 28 * d + 8 * d : 26 * d),
                floating() ? Math.max(0, rect.height() - top) : rect.height() / 4f);
        controls.set(rect.left + side, rect.top + top, rect.right - side, rect.bottom - bottom);
        float contentW = Math.max(d, Math.min(controls.width(), 560 * d) - 24 * d);
        float contentLeft = controls.centerX() - contentW / 2;
        float btnH = Math.min(52 * d, Math.max(controls.height(), 28 * d));
        float btnGap = 16 * d;
        float slot = (contentW - btnGap * (btnRects.length - 1)) / btnRects.length;
        float edge = Math.min(slot, btnH);   // 圆形按钮边长，保证 1:1
        float centerY = controls.centerY();
        for (int i = 0; i < btnRects.length; i++) {
            float cx = contentLeft + slot / 2 + i * (slot + btnGap);
            btnRects[i].set(cx - edge / 2, centerY - edge / 2, cx + edge / 2, centerY + edge / 2);
        }
        // 悬浮底部移动条（两端留给四角热区）
        if (floating()) {
            float barH = Math.min(36 * d, rect.height() / 4f);
            moveBar.set(rect.left + CORNER_HIT_DP * d, rect.bottom - barH,
                    rect.right - CORNER_HIT_DP * d, rect.bottom);
        } else {
            moveBar.setEmpty();
        }
    }

    // ---------------------------------------------------------------- 手势

    /** 屏幕点 → 未旋转坐标（旋转层内手势统一在此坐标系计算）。 */
    private float[] toLocal(float x, float y) {
        if (!floating() || !rotated()) return new float[]{x, y};
        float px = gesturePivot ? pivotX : rect.centerX();
        float py = gesturePivot ? pivotY : rect.centerY();
        return rotatePoint(x, y, px, py, -rotation);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        float rawX = ev.getX(), rawY = ev.getY();
        float[] p = toLocal(rawX, rawY);
        float x = p[0], y = p[1];
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                layoutControls();
                engagedSnap = null;
                gesturePivot = floating() && rotated();
                pivotX = rect.centerX();
                pivotY = rect.centerY();
                downX = lastX = x;
                downY = lastY = y;
                startRect.set(rect);
                rawRect.set(rect);
                pressedBtn = buttonAt(x, y);
                if (pressedBtn >= 0) {
                    gesture = G_BUTTON;
                } else if (floating() && rotateHandle.contains(x, y)) {
                    gesture = G_ROTATE;
                    rotateStartPointer = angleOf(rawX, rawY);
                    rotateStartAngle = rotation;
                } else if (movePill.contains(x, y) || (floating() && moveBar.contains(x, y))) {
                    gesture = G_MOVE;
                } else {
                    dragHandle = handleAt(x, y);
                    if (dragHandle != H_NONE) {
                        gesture = G_RESIZE;
                    } else if (rect.contains(x, y)) {
                        gesture = G_MOVE;   // 框内空白：整框移动
                    } else {
                        gesture = G_NONE;   // 框外：吞掉，不取消
                    }
                }
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                float dx = x - lastX, dy = y - lastY;
                lastX = x;
                lastY = y;
                switch (gesture) {
                    case G_RESIZE:
                        applyResize(dx, dy);
                        break;
                    case G_MOVE:
                        applyMove(dx, dy);
                        break;
                    case G_BUTTON:
                        int b = buttonAt(x, y);
                        if (b != pressedBtn) pressedBtn = -1;
                        break;
                    case G_ROTATE:
                        applyRotate(rawX, rawY);
                        break;
                }
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (gesture == G_BUTTON && pressedBtn >= 0 && buttonAt(x, y) == pressedBtn) {
                    int b = pressedBtn;
                    pressedBtn = -1;
                    gesture = G_NONE;
                    onButton(b);
                    return true;
                }
                endGesture();
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                endGesture();
                return true;
            default:
                return true;
        }
    }

    private void endGesture() {
        gesture = G_NONE;
        dragHandle = H_NONE;
        pressedBtn = -1;
        gesturePivot = false;
        engagedSnap = null;
        invalidate();
    }

    private void onButton(int b) {
        switch (b) {
            case B_RESET: {
                RectF def = host.defaultRect(mode);
                if (def != null) rect.set(def);
                rawRect.set(rect);
                opacity = 1f;
                rotation = 0f;
                preview();
                break;
            }
            case B_CANCEL:
                host.cancel();
                break;
            case B_DONE:
                host.save(new RectF(rect), mode, opacity, rotation);
                break;
        }
        invalidate();
    }

    private void preview() {
        host.preview(new RectF(rect), mode, opacity, rotation);
    }

    // ---- 四边/四角缩放：固定对边，只动被拖的边（CyIME ResizeRect.dragBy）----

    private void applyResize(float dx, float dy) {
        float minW = Math.min(host.minWidth(mode), startRect.width());
        float minH = Math.min(host.minHeight(mode), startRect.height());
        float maxH = host.maxHeight(mode);
        rawRect.set(dragBy(rawRect, dragHandle, dx, dy, bounds, minW, minH, bounds.width(), maxH));
        rect.set(rawRect);
        if (!floating()) {
            // 固定：被拖的左右边吸附屏幕中线
            snapFixedEdgeToCenter(dragHandle, minW);
        }
        preview();
    }

    private static RectF dragBy(RectF r, int handle, float dx, float dy, RectF bounds,
                                float minW, float minH, float maxW, float maxH) {
        minW = Math.max(1f, Math.min(minW, bounds.width()));
        minH = Math.max(1f, Math.min(minH, bounds.height()));
        maxW = clamp(maxW, minW, bounds.width());
        maxH = clamp(maxH, minH, bounds.height());
        float left = r.left, top = r.top, right = r.right, bottom = r.bottom;
        float leftMin = Math.max(bounds.left, right - maxW);
        float rightMax = Math.min(bounds.right, left + maxW);
        float topMin = Math.max(bounds.top, bottom - maxH);
        float bottomMax = Math.min(bounds.bottom, top + maxH);
        switch (handle) {
            case H_LEFT: left = clamp(left + dx, leftMin, right - minW); break;
            case H_RIGHT: right = clamp(right + dx, left + minW, rightMax); break;
            case H_TOP: top = clamp(top + dy, topMin, bottom - minH); break;
            case H_BOTTOM: bottom = clamp(bottom + dy, top + minH, bottomMax); break;
            case H_TOP_LEFT:
                left = clamp(left + dx, leftMin, right - minW);
                top = clamp(top + dy, topMin, bottom - minH);
                break;
            case H_TOP_RIGHT:
                right = clamp(right + dx, left + minW, rightMax);
                top = clamp(top + dy, topMin, bottom - minH);
                break;
            case H_BOTTOM_LEFT:
                left = clamp(left + dx, leftMin, right - minW);
                bottom = clamp(bottom + dy, top + minH, bottomMax);
                break;
            case H_BOTTOM_RIGHT:
                right = clamp(right + dx, left + minW, rightMax);
                bottom = clamp(bottom + dy, top + minH, bottomMax);
                break;
            default: break;
        }
        r.set(left, top, right, bottom);
        return r;
    }

    /** CyIME snapFixedEdgeToCenter：只吸附被拖的那条边；raw 仍保留未吸附值。 */
    private void snapFixedEdgeToCenter(int handle, float minW) {
        float center = bounds.centerX();
        float dist = SNAP_CENTER_DP * d;
        switch (handle) {
            case H_LEFT: case H_TOP_LEFT: case H_BOTTOM_LEFT:
                if (Math.abs(rect.left - center) <= dist && rect.right - center >= minW) {
                    rect.left = center;
                    snapFeedback("center");
                } else snapFeedback(null);
                break;
            case H_RIGHT: case H_TOP_RIGHT: case H_BOTTOM_RIGHT:
                if (Math.abs(rect.right - center) <= dist && center - rect.left >= minW) {
                    rect.right = center;
                    snapFeedback("center");
                } else snapFeedback(null);
                break;
            default:
                snapFeedback(null);
                break;
        }
    }

    // ---- 整框移动：raw 累积 + 居中/边缘吸附（CyIME FixedKeyboardMoveGesture 扩展）----

    private void applyMove(float dx, float dy) {
        // 2026-12-12：固定键盘也允许上下整框移动（= 调整底部留白），dy 不再清零
        float w = Math.min(rawRect.width(), bounds.width());
        float h = Math.min(rawRect.height(), bounds.height());
        float left = clamp(rawRect.left + dx, bounds.left, Math.max(bounds.left, bounds.right - w));
        float top = clamp(rawRect.top + dy, bounds.top, Math.max(bounds.top, bounds.bottom - h));
        rawRect.set(left, top, left + w, top + h);
        rect.set(rawRect);
        // 水平居中吸附（吸附带随可用行程收窄，近全宽也能拖回边缘）
        float snap = Math.min(SNAP_CENTER_DP * d, Math.max(0, bounds.width() - w) / 4f);
        float toCenter = bounds.centerX() - rect.centerX();
        String snapTarget = null;
        if (Math.abs(toCenter) <= snap) {
            rect.offset(toCenter, 0);
            if (Math.abs(toCenter) > 0.01f) snapTarget = "center";
        } else if (floating()) {
            // 悬浮额外吸附左右屏幕边缘
            if (Math.abs(rect.left - bounds.left) <= snap) {
                rect.offsetTo(bounds.left, rect.top);
                snapTarget = "edge";
            } else if (Math.abs(rect.right - bounds.right) <= snap) {
                rect.offsetTo(bounds.right - rect.width(), rect.top);
                snapTarget = "edge";
            }
        }
        snapFeedback(snapTarget);
        preview();
    }

    // ---- 悬浮旋转（CyIME RotateHandle + FloatingRotation.kt）----

    private float angleOf(float rawX, float rawY) {
        return (float) Math.toDegrees(Math.atan2(rawY - pivotY, rawX - pivotX));
    }

    private void applyRotate(float rawX, float rawY) {
        float pointer = angleOf(rawX, rawY);
        float target = snapRotation(rotateStartAngle + angleDelta(rotateStartPointer, pointer));
        float next = limitRotation(rotation, target);
        rotation = next;
        // 每次都从按下时的矩形推：转回去时键盘回到原处
        rect.set(startRect);
        if (rotated()) {
            float[] b = rotatedBounds(next, startRect.width(), startRect.height());
            float cx = bounds.width() / 2f + clamp(startRect.centerX() - bounds.width() / 2f, b[0], b[1]);
            float bottom = bounds.height() - clamp(bounds.height() - startRect.bottom, b[2], b[3]);
            rect.set(cx - startRect.width() / 2f, bottom - startRect.height(),
                    cx + startRect.width() / 2f, bottom);
        }
        preview();
    }

    private static float snapRotation(float deg) {
        float c = clamp(deg, -ROTATION_MAX, ROTATION_MAX);
        if (Math.abs(c) <= ROTATION_SNAP) return 0f;
        if (Math.abs(c - ROTATION_MAX) <= ROTATION_SNAP) return ROTATION_MAX;
        if (Math.abs(c + ROTATION_MAX) <= ROTATION_SNAP) return -ROTATION_MAX;
        return c;
    }

    private static float angleDelta(float from, float to) {
        float d = (to - from) % 360f;
        if (d > 180f) d -= 360f;
        if (d <= -180f) d += 360f;
        return d;
    }

    /**
     * 旋转后卡片中心可放范围（相对宿主中心的 X 偏移、距宿主底的 Y 距离）：
     * 顶部条四角与底部拖动按钮两端必须留在屏内（CyIME floatingRotatedOffsetBounds）。
     * 返回 {minCx, maxCx, minBottom, maxBottom}，相对未旋转矩形中心。
     */
    private float[] rotatedBounds(float deg, float cardW, float cardH) {
        return rotatedOffsetBounds(bounds.width(), bounds.height(), cardW, cardH, deg, d);
    }

    /** 静态版旋转限位，服务侧摆放 / 拖动悬浮卡片时复用同一套规则。 */
    static float[] rotatedOffsetBounds(float hostW, float hostH, float cardW, float cardH,
                                       float deg, float density) {
        float rad = (float) Math.toRadians(deg);
        float cos = (float) Math.cos(rad), sin = (float) Math.sin(rad);
        float halfW = cardW / 2f, halfH = cardH / 2f;
        float strip = Math.min(ROTATE_TOP_STRIP_DP * density, cardH);
        float pillY = halfH - Math.min(14 * density, halfH);
        float pillHalf = Math.min(DRAG_INDICATOR_WIDTH_DP * density / 2f, halfW);
        float[][] pts = {
                {-halfW, -halfH}, {halfW, -halfH},
                {-halfW, -halfH + strip}, {halfW, -halfH + strip},
                {-pillHalf, pillY}, {pillHalf, pillY},
        };
        float minQx = Float.MAX_VALUE, maxQx = -Float.MAX_VALUE;
        float minQy = Float.MAX_VALUE, maxQy = -Float.MAX_VALUE;
        for (float[] pt : pts) {
            float qx = pt[0] * cos - pt[1] * sin;
            float qy = pt[0] * sin + pt[1] * cos;
            minQx = Math.min(minQx, qx);
            maxQx = Math.max(maxQx, qx);
            minQy = Math.min(minQy, qy);
            maxQy = Math.max(maxQy, qy);
        }
        float minCx = -minQx, maxCx = hostW - maxQx;
        float minCy = -minQy, maxCy = hostH - maxQy;
        return new float[]{minCx - hostW / 2f, maxCx - hostW / 2f,
                hostH - cardH / 2f - maxCy, hostH - cardH / 2f - minCy};
    }

    /**
     * 旋转卡片的 IME 触摸区（CyIME floatingRotatedTouchStrips）：近似成 12 条横条，
     * 每条取该高度范围内卡片最左到最右（只会多不会少）；不能用 Region.setPath——
     * 斜边会被拆成上千个一像素矩形，系统每帧比对下发会卡。
     */
    static void unionTouchRegion(android.graphics.Region out, RectF card, float deg) {
        out.set(Math.round(card.left), Math.round(card.top),
                Math.round(card.right), Math.round(card.bottom));
        if (Math.abs(deg) < 0.05f) return;
        out.setEmpty();
        float[] q = {card.left, card.top, card.right, card.top,
                card.right, card.bottom, card.left, card.bottom};
        float top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float[] p = rotatePoint(q[i * 2], q[i * 2 + 1], card.centerX(), card.centerY(), deg);
            q[i * 2] = p[0];
            q[i * 2 + 1] = p[1];
            top = Math.min(top, p[1]);
            bottom = Math.max(bottom, p[1]);
        }
        int strips = 12;
        float step = (bottom - top) / strips;
        for (int i = 0; i < strips; i++) {
            float y0 = top + step * i;
            float y1 = i == strips - 1 ? bottom : y0 + step;
            float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
            for (int k = 0; k < 4; k++) {
                float ax = q[k * 2], ay = q[k * 2 + 1];
                float bx = q[(k + 1) % 4 * 2], by = q[(k + 1) % 4 * 2 + 1];
                if (ay >= y0 && ay <= y1) {
                    minX = Math.min(minX, ax);
                    maxX = Math.max(maxX, ax);
                }
                for (float yy : new float[]{y0, y1}) {
                    if ((ay - yy) * (by - yy) <= 0f && ay != by) {
                        float x = ax + (bx - ax) * (yy - ay) / (by - ay);
                        minX = Math.min(minX, x);
                        maxX = Math.max(maxX, x);
                    }
                }
            }
            if (minX <= maxX) {
                out.op(Math.round(minX), Math.round(y0), Math.round(maxX), Math.round(y1),
                        android.graphics.Region.Op.UNION);
            }
        }
    }

    /** 转不到目标角度时停在最后一个还守得住顶部条的角度（二分 16 次）。 */
    private float limitRotation(float from, float to) {
        if (feasible(to)) return to;
        if (!feasible(from)) return from;
        float ok = from, bad = to;
        for (int i = 0; i < 16; i++) {
            float mid = (ok + bad) / 2f;
            if (feasible(mid)) ok = mid;
            else bad = mid;
        }
        return ok;
    }

    private boolean feasible(float deg) {
        if (Math.abs(deg) < 0.05f) return true;
        float[] b = rotatedBounds(deg, startRect.width(), startRect.height());
        return b[0] <= b[1] && b[2] <= b[3];
    }

    // ---- 命中 ----

    private int buttonAt(float x, float y) {
        for (int i = 0; i < btnRects.length; i++) {
            if (btnRects[i].contains(x, y)) return i;
        }
        return -1;
    }

    /** CyIME resizeHandleAt：角优先（36dp，封顶短边 1/3），边 26dp；悬浮底边中央 = 移动。 */
    private int handleAt(float x, float y) {
        float hit = EDGE_HIT_DP * d;
        float corner = Math.min(Math.max(CORNER_HIT_DP * d, hit),
                Math.min(rect.width(), rect.height()) / 3f);
        boolean nl = Math.abs(x - rect.left) <= corner, nr = Math.abs(x - rect.right) <= corner;
        boolean nt = Math.abs(y - rect.top) <= corner, nb = Math.abs(y - rect.bottom) <= corner;
        if (nl && nt) return H_TOP_LEFT;
        if (nr && nt) return H_TOP_RIGHT;
        if (nl && nb) return H_BOTTOM_LEFT;
        if (nr && nb) return H_BOTTOM_RIGHT;
        if (x < rect.left - hit || x > rect.right + hit
                || y < rect.top - hit || y > rect.bottom + hit) return H_NONE;
        boolean top = y < rect.top + hit;
        boolean bottom = y > rect.bottom - hit;
        boolean left = x < rect.left + hit;
        boolean right = x > rect.right - hit;
        if (top && left) return H_TOP_LEFT;
        if (top && right) return H_TOP_RIGHT;
        if (top) return H_TOP;
        if (bottom && left) return H_BOTTOM_LEFT;
        if (bottom && right) return H_BOTTOM_RIGHT;
        if (floating() && bottom) return H_NONE;   // 悬浮底边中段 = 移动
        if (left) return H_LEFT;
        if (right) return H_RIGHT;
        if (bottom) return H_BOTTOM;
        return H_NONE;
    }

    private void snapFeedback(String target) {
        if (target != null && !target.equals(engagedSnap)) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
        engagedSnap = target;
    }

    // ---- 工具 ----

    static float[] rotatePoint(float x, float y, float px, float py, float deg) {
        float rad = (float) Math.toRadians(deg);
        float cos = (float) Math.cos(rad), sin = (float) Math.sin(rad);
        float vx = x - px, vy = y - py;
        return new float[]{px + vx * cos - vy * sin, py + vx * sin + vy * cos};
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.round(alpha * 255) << 24);
    }

    /** 黑、白里和底色反差更大的那个（CyIME readableOn）。 */
    private static int readableOn(int bg) {
        return luminance(bg) > 0.35f ? Color.BLACK : Color.WHITE;
    }

    private static float luminance(int c) {
        return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f;
    }
}
