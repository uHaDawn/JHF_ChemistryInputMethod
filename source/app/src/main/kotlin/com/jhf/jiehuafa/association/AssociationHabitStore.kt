/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-16 新建：联想习惯学习的 Android 落盘包装。核心数据与加权逻辑在纯 Java 的
 *              AssociationHabit（可本地 JVM 测试），本类只负责：启动懒加载
 *              filesDir/association_habit.txt（损坏/读失败静默清空重来）、记录后
 *              500ms 防抖合并落盘（单线程 executor，全量覆盖写）。全部方法
 *              @JvmStatic 供 JhfImeService（Java）直接调用；任何 IO 异常静默降级，
 *              绝不影响键盘主链路。
 */
package com.jhf.jiehuafa.association

import android.content.Context
import android.util.Log
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import kotlin.jvm.JvmStatic

object AssociationHabitStore {
    private const val TAG = "AssociationHabit"
    private const val FILE_NAME = "association_habit.txt"
    private const val FLUSH_DELAY_MS = 500L

    private val habit = AssociationHabit()
    private val io: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "habit-store").apply { isDaemon = true }
    }

    @Volatile
    private var file: File? = null

    @Volatile
    private var loaded = false

    @Volatile
    private var pendingFlush: ScheduledFuture<*>? = null

    /** 启动懒加载（重复调用只生效一次）；坏文件静默清空重来。 */
    @JvmStatic
    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            try {
                val f = File(context.applicationContext.filesDir, FILE_NAME)
                file = f
                if (f.exists()) {
                    habit.load(f.readText(Charsets.UTF_8))
                }
            } catch (t: Throwable) {
                Log.w(TAG, "load failed: ${t.message}")
            }
            loaded = true
        }
    }

    /** 记录一次选择（内存即时生效，随后防抖落盘）；key 为 null / word 空时忽略。 */
    @JvmStatic
    fun record(contextKey: String?, word: String) {
        if (contextKey == null || word.isEmpty()) return
        habit.record(contextKey, word)
        scheduleFlush()
    }

    /** 上下文 key 计算（透传 AssociationHabit.contextKey，供 Java 侧一行调用）。 */
    @JvmStatic
    fun contextKey(text: String?): String? = AssociationHabit.contextKey(text)

    /** 加权重排（透传，AssociationInjector 在后台协程调用）。 */
    @JvmStatic
    fun boost(key: String?, cands: List<String>): List<String> =
        habit.boost(key, cands)

    /** 500ms 防抖：连点候选只落盘最后一次。 */
    private fun scheduleFlush() {
        pendingFlush?.cancel(false)
        pendingFlush = io.schedule({
            try {
                val f = file ?: return@schedule
                val text = habit.serialize()
                val tmp = File(f.parentFile, "$FILE_NAME.tmp")
                tmp.writeText(text, Charsets.UTF_8)
                if (!tmp.renameTo(f)) {
                    // 个别文件系统 rename 覆盖失败：退回直接覆盖写
                    f.writeText(text, Charsets.UTF_8)
                    tmp.delete()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "flush failed: ${t.message}")
            }
        }, FLUSH_DELAY_MS, TimeUnit.MILLISECONDS)
    }
}
