/*
 * 接化发 · 化学输入法
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 * 2026-12-10  新增吸顶栏模糊的性能分档：静态粗筛 + 结果缓存，强机 8 层、中端 5 层、弱机 4 层。
 */
package com.jhf.jiehuafa;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.DisplayMetrics;

/**
 * 吸顶栏渐变模糊的性能分档（2026-12-10）。
 *
 * 分档只用于决定初始层数与是否叠加 GPU 模糊：
 *   2 = 强：8 层 + RenderEffect 微调
 *   1 = 中：5 层 + RenderEffect 微调
 *   0 = 弱：4 层纯降采样（或 API < 31 无 RenderEffect）
 * 结果写入 SharedPreferences，避免每次打开弹层重复评估。
 */
final class BlurPerf {

    private static final String PREF = "blur_perf";
    private static final String KEY_TIER = "tier";

    private BlurPerf() {
    }

    /** 0 弱 / 1 中 / 2 强。 */
    static int tier(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        int cached = sp.getInt(KEY_TIER, -1);
        if (cached >= 0) return cached;
        int t = calc(c);
        sp.edit().putInt(KEY_TIER, t).apply();
        return t;
    }

    /** 层数：强 8、中 5、弱 1。 */
    static int layers(Context c) {
        int t = tier(c);
        return t == 2 ? 8 : t == 1 ? 5 : 1;
    }

    /** 是否叠加 GPU 模糊：RenderEffect 需要 API 31+，弱机直接走纯降采样。 */
    static boolean gpuBlur(Context c) {
        return Build.VERSION.SDK_INT >= 31 && tier(c) > 0;
    }

    /** GPU 模糊的最大半径（dp）：强机 2.9、中端 2.2、弱机 0。 */
    static float maxBlurDp(Context c) {
        int t = tier(c);
        return t == 2 ? 2.9f : t == 1 ? 2.2f : 0f;
    }

    private static int calc(Context c) {
        if (Build.VERSION.SDK_INT < 31) return 0;
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);

        long mem = 0;
        if (am != null) {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            mem = mi.totalMem;
        }
        int cores = Runtime.getRuntime().availableProcessors();
        DisplayMetrics dm = c.getResources().getDisplayMetrics();
        long px = (long) dm.widthPixels * dm.heightPixels;

        int score = 0;
        if (mem >= 8L << 30) score += 2;
        else if (mem >= 4L << 30) score += 1;
        if (cores >= 8) score += 2;
        else if (cores >= 6) score += 1;
        // 高分辨率屏的模糊开销更大，扣分；1080p 及以下属于轻负载
        if (px <= 1080L * 2400L) score += 1;
        else if (px > 1440L * 3200L) score -= 1;
        // 低内存标记只扣分，不直接归零：部分 ROM 对输入法进程会误报
        if (am != null && am.isLowRamDevice()) score -= 1;

        if (score >= 4) return 2;
        if (score >= 2) return 1;
        return 0;
    }
}
