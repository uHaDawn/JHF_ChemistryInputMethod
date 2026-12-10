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

/**
 * 反应栏的横向越界回弹 + 指数惯性（2026-12-08）。
 *
 * 观感按 Cirro Overscroll 的公开示例重写为 Java 自绘实现，未引入 Compose，也不依赖
 * OverScroller：
 *   越界阻力：resistance = -expm1(-0.55 × 剩余位移 / 视口宽)，拉得越远越沉；
 *   惯性衰减：v(t) = v0 × e^(-λt)，λ = -1000 × ln(0.998) ≈ 2.002（与平台 0.998/ms 一致）；
 *   回弹：临界阻尼弹簧 ω = √150 ≈ 12.25，从松手速度继续；
 *   交接：惯性撞到边界时把越界量交给弹簧，弹簧越过边界时把速度还给内容继续惯性，
 *         两段共用同一条时间线，观感不断点。
 *
 * 坐标约定：pos 是内容位移（正 = 内容向末尾方向移动），over 是越界位移
 * （正 = 内容被拉向起点方向），绘制位移 = pos - over。
 */
final class KineticScroll {

    /** 每毫秒速度衰减系数（平台 normal）。 */
    private static final float DECELERATION_RATE = 0.998f;
    /** 衰减常数 λ，单位 1/s。 */
    private static final float LAMBDA = (float) (-1000.0 * Math.log(DECELERATION_RATE));
    /** 低于该速度直接停下（px/s）。 */
    private static final float STOP_VELOCITY = 50f;
    /** 低于该速度不启动惯性（px/s）。 */
    private static final float MIN_VELOCITY = 500f;
    /** 越界阻力系数。 */
    private static final float EDGE_RESPONSE = 0.55f;
    /** 临界阻尼弹簧角频率 √150，与示例的 stiffness=150 对应。 */
    private static final float OMEGA = (float) Math.sqrt(150.0);
    /** 单帧最大步长，掉帧时不至于一次跳很远。 */
    private static final float MAX_STEP = 0.032f;
    /** 弹簧子步长，保证数值稳定。 */
    private static final float SUB_STEP = 1f / 240f;

    private static final int IDLE = 0;
    private static final int DRAG = 1;
    private static final int FLING = 2;
    private static final int SPRING = 3;

    private int mode = IDLE;
    private float pos;
    private float over;
    private float velocity;
    private float overVelocity;

    private float maxScroll;
    private float viewport = 1f;
    private long lastNanos;

    void setViewport(float width) {
        viewport = Math.max(1f, width);
    }

    void setMaxScroll(float max) {
        float m = Math.max(0f, max);
        if (m != maxScroll) {
            maxScroll = m;
            // 内容变短（删芯片 / 切换配平态）时把静止位置收回新的可滚范围
            if (!isActive() && over == 0f) pos = clamp(pos, 0f, maxScroll);
        }
    }

    /** 内容实际位移（不含越界），用于反算可滚动范围。 */
    float pos() {
        return pos;
    }

    /** 绘制用位移：越界拉伸时把内容整体推出边界。 */
    float visualScroll() {
        return pos - over;
    }

    boolean isActive() {
        return mode == FLING || mode == SPRING;
    }

    void reset() {
        mode = IDLE;
        pos = 0f;
        over = 0f;
        velocity = 0f;
        overVelocity = 0f;
        maxScroll = 0f;
        lastNanos = 0L;
    }

    /** 按下：动画立刻停在当前视觉位置，等手指接管。 */
    void stop() {
        mode = IDLE;
        velocity = 0f;
        overVelocity = 0f;
        lastNanos = 0L;
    }

    /** 开始拖动。 */
    void begin() {
        mode = DRAG;
        velocity = 0f;
        overVelocity = 0f;
        lastNanos = 0L;
    }

    /**
     * 拖动一段手指位移（正 = 手指向右）。
     * 先以 1:1 收回已有越界，再滚动内容，滚到边界后余量按阻力变成越界拉伸。
     */
    void drag(float fingerDx) {
        if (mode != DRAG) begin();
        // 手指右移（正）= 内容右移，即内容位移 pos 减小
        float delta = -fingerDx;
        // over 是视觉偏移、delta 是内容位移，同号说明正在收回越界量：先以 1:1 抵消
        if (over != 0f && Math.signum(over) == Math.signum(delta)) {
            float consume = Math.min(Math.abs(delta), Math.abs(over)) * Math.signum(delta);
            over -= consume;
            delta -= consume;
        }
        if (delta != 0f) {
            float before = pos;
            pos = clamp(pos + delta, 0f, maxScroll);
            float leftover = delta - (pos - before);
            if (leftover != 0f) {
                float available = Math.max(0f, viewport - Math.abs(over));
                float resistance = (float) -Math.expm1(-EDGE_RESPONSE * Math.abs(leftover) / viewport);
                over -= available * resistance * Math.signum(leftover);
            }
        }
    }

    /**
     * 松手：有越界时先进回弹弹簧，否则按速度进惯性；速度过小直接静止。
     *
     * @param contentVelocity 内容速度（px/s，正 = 内容继续向末尾方向移动）
     */
    void release(float contentVelocity) {
        velocity = contentVelocity;
        lastNanos = 0L;
        if (over != 0f) {
            mode = SPRING;
            overVelocity = -contentVelocity;
        } else if (Math.abs(contentVelocity) >= MIN_VELOCITY) {
            mode = FLING;
        } else {
            mode = IDLE;
            velocity = 0f;
        }
    }

    /** 无速度归位（取消手势时用）。 */
    void settle() {
        release(0f);
    }

    /**
     * 推进一步动画。
     *
     * @return 是否还在动
     */
    boolean step(long nowNanos) {
        if (!isActive()) return false;
        if (lastNanos == 0L) {
            lastNanos = nowNanos;
            return true;
        }
        float dt = (nowNanos - lastNanos) / 1e9f;
        lastNanos = nowNanos;
        if (dt <= 0f) return true;
        if (dt > MAX_STEP) dt = MAX_STEP;
        if (mode == FLING) stepFling(dt);
        else stepSpring(dt);
        return isActive();
    }

    private void stepFling(float dt) {
        float decay = (float) Math.exp(-LAMBDA * dt);
        pos += velocity * (1f - decay) / LAMBDA;
        velocity *= decay;
        if (pos < 0f) {
            over -= pos;
            pos = 0f;
            mode = SPRING;
            overVelocity = -velocity;
        } else if (pos > maxScroll) {
            over -= pos - maxScroll;
            pos = maxScroll;
            mode = SPRING;
            overVelocity = -velocity;
        } else if (Math.abs(velocity) < STOP_VELOCITY) {
            mode = IDLE;
            velocity = 0f;
        }
    }

    private void stepSpring(float dt) {
        float remain = dt;
        while (remain > 0f && mode == SPRING) {
            float h = Math.min(remain, SUB_STEP);
            remain -= h;
            float decay = (float) Math.exp(-OMEGA * h);
            float nx = (over + (overVelocity + OMEGA * over) * h) * decay;
            float nv = (overVelocity - OMEGA * (overVelocity + OMEGA * over) * h) * decay;
            boolean crossed = (over > 0f && nx <= 0f) || (over < 0f && nx >= 0f);
            over = nx;
            overVelocity = nv;
            if (crossed) {
                over = 0f;
                if (Math.abs(overVelocity) > STOP_VELOCITY) {
                    // 回弹越过边界：把速度还给内容，接着做惯性
                    mode = FLING;
                    velocity = -overVelocity;
                } else {
                    mode = IDLE;
                    velocity = 0f;
                    overVelocity = 0f;
                }
            }
        }
        if (mode == SPRING && Math.abs(over) < 0.05f && Math.abs(overVelocity) < STOP_VELOCITY) {
            over = 0f;
            overVelocity = 0f;
            velocity = 0f;
            mode = IDLE;
        }
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }
}
