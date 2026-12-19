/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-15 新建：联想候选词 data class，移植自上游 CyIME。
 */
package com.jhf.jiehuafa.association

/**
 * 联想候选词。
 * 移植自 rime: com.kingzcheung.xime.association.AssociationCandidate
 */
data class AssociationCandidate(
    val text: String,
    val score: Float
)
