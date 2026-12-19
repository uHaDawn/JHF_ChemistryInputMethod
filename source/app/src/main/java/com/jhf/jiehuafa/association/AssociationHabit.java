/*
 * 接化发 · 化学输入法 — 智能联想（A 方案）
 * Copyright (C) 2026 哈潚
 *
 * 本程序是自由软件：你可以依据自由软件基金会发布的 GNU 通用公共许可证
 * （第 3 版，或你选择的任何更高版本）的条款重新分发和/或修改它。
 *
 * 修改日志：
 *   2026-12-16 新建：联想习惯学习核心（移植 Rime 用户词典的调频思想到自研联想引擎）。
 *              记录「联想上下文 → 用户点选的联想词」频次；AssociationInjector 拿到候选池后
 *              按习惯表重排（命中的前置、按频次降序，其余保持原序），让「越用越准」。
 *              本类是纯 Java 无 Android 依赖（可本地 JVM 测试）：数据表 / 记录 / 加权 /
 *              上下文 key 计算 / 行式序列化都在这里；落盘防抖与文件 IO 在 Kotlin 侧
 *              AssociationHabitStore。上下文 key 语义与 AssociationInjector 的分支一致：
 *              末字是中文 → "zh:<该字>"；末尾是英文完整词（词打完 / 打一半皆可）→
 *              "en:<小写去撇号整词>"；其余（空串、纯标点等）→ null，不记录也不加权。
 */
package com.jhf.jiehuafa.association;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class AssociationHabit {

    /** 上下文 key 数量上限：超出淘汰累计频次最小的 key，避免无限增长。 */
    static final int MAX_KEYS = 512;
    /** 单个上下文 key 下记录的词数上限：超出淘汰频次最小的词。 */
    static final int MAX_WORDS_PER_KEY = 32;

    /** key → (词 → 频次)；synchronized 保护（记录在主线程、加权在后台协程）。 */
    private final Map<String, Map<String, Integer>> table = new HashMap<>();

    /**
     * 联想上下文 key（2026-12-16）：末字中文取该字，末尾英文取最后一个完整词（末尾还是
     * 词内字符时跳过未打完的词再往前找，与 AssociationInjector 原规则的语义一致）；
     * 撇号算词内字符，归一化去撇号小写；其余返回 null。
     */
    public static String contextKey(String text) {
        if (text == null || text.isEmpty()) return null;
        char last = text.charAt(text.length() - 1);
        if (last >= 0x4E00 && last <= 0x9FFF) return "zh:" + last;
        String word = lastWholeWord(text);
        return word == null ? null : "en:" + word;
    }

    /**
     * 前文末尾的最后一个完整英文词（小写、去撇号）；没有则 null。
     * 规则与 AssociationInjector 原私有实现一致（ASCII 字母与撇号算词内字符，
     * 末尾是字母时该词尚未打完，跳过它再往前找一个完整词；末尾是空格 / 标点时
     * 即刚敲完的那个词）。收口到本类供 Kotlin 侧复用，避免两处规则漂移。
     */
    public static String lastWholeWord(String text) {
        if (text == null || text.isEmpty()) return null;
        int i = text.length();
        if (isWordChar(text.charAt(i - 1))) {
            while (i > 0 && isWordChar(text.charAt(i - 1))) i--;
        }
        while (i > 0 && !isWordChar(text.charAt(i - 1))) i--;
        int end = i;
        while (i > 0 && isWordChar(text.charAt(i - 1))) i--;
        String word = text.substring(i, end).replace("'", "");
        return word.isEmpty() ? null : word.toLowerCase(Locale.ROOT);
    }

    /** ASCII 字母与撇号算英文词内字符（语料去撇号归一化，i'm 记作 im）。 */
    private static boolean isWordChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '\'';
    }

    /** 记录一次「该上下文下用户点了这个词」。key 为 null（无可学上下文）或 word 空时忽略。 */
    public synchronized void record(String key, String word) {
        if (key == null || key.isEmpty() || word == null || word.isEmpty()) return;
        Map<String, Integer> words = table.get(key);
        if (words == null) {
            words = new HashMap<>();
            table.put(key, words);
            evictKeysIfNeeded();
        }
        Integer old = words.get(word);
        words.put(word, (old == null ? 0 : old) + 1);
        evictWordsIfNeeded(key);
    }

    /** key 数量超限时淘汰累计频次最小的 key。 */
    private void evictKeysIfNeeded() {
        while (table.size() > MAX_KEYS) {
            String minKey = null;
            long minSum = Long.MAX_VALUE;
            for (Map.Entry<String, Map<String, Integer>> e : table.entrySet()) {
                long sum = 0;
                for (Integer v : e.getValue().values()) sum += v;
                if (sum < minSum) {
                    minSum = sum;
                    minKey = e.getKey();
                }
            }
            if (minKey == null) break;
            table.remove(minKey);
        }
    }

    /** 单 key 下词数超限时淘汰频次最小的词。 */
    private void evictWordsIfNeeded(String key) {
        Map<String, Integer> words = table.get(key);
        if (words == null || words.size() <= MAX_WORDS_PER_KEY) return;
        while (words.size() > MAX_WORDS_PER_KEY) {
            String minWord = null;
            int minCount = Integer.MAX_VALUE;
            for (Map.Entry<String, Integer> e : words.entrySet()) {
                if (e.getValue() < minCount) {
                    minCount = e.getValue();
                    minWord = e.getKey();
                }
            }
            if (minWord == null) break;
            words.remove(minWord);
        }
    }

    /**
     * 按习惯表重排候选池：命中记录的词前置（频次降序，同频保持原相对顺序），其余保持原序在后。
     * key 为 null / 表中无该上下文 / 池为空时原样返回。返回的新列表不影响传入列表。
     */
    public synchronized List<String> boost(String key, List<String> cands) {
        if (key == null || cands == null || cands.isEmpty()) return cands;
        Map<String, Integer> words = table.get(key);
        if (words == null || words.isEmpty()) return cands;
        List<String> hit = new ArrayList<>();
        List<String> rest = new ArrayList<>();
        for (String w : cands) {
            if (words.containsKey(w)) hit.add(w);
            else rest.add(w);
        }
        if (hit.isEmpty()) return cands;
        // 频次降序；TreeMap 不适用（要保留同频原序），用稳定排序：hit 本身按原序收集，
        // Collections.sort 稳定，同频次元素相对顺序不变
        hit.sort(Comparator.comparingInt((String w) -> words.get(w)).reversed());
        List<String> out = new ArrayList<>(hit.size() + rest.size());
        out.addAll(hit);
        out.addAll(rest);
        return out;
    }

    /** 调试/测试用：当前记录的上下文 key 数。 */
    public synchronized int keyCount() {
        return table.size();
    }

    /** 调试/测试用：某上下文下某词的频次；无记录返回 0。 */
    public synchronized int count(String key, String word) {
        Map<String, Integer> words = table.get(key);
        Integer v = words == null ? null : words.get(word);
        return v == null ? 0 : v;
    }

    // ---- 行式序列化：每行 "key \t word \t count"；key/word 内的 \t \n \\ 转义 ----

    /** 导出全部记录；空表返回空串。 */
    public synchronized String serialize() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Map<String, Integer>> e : table.entrySet()) {
            for (Map.Entry<String, Integer> w : e.getValue().entrySet()) {
                sb.append(escape(e.getKey())).append('\t')
                        .append(escape(w.getKey())).append('\t')
                        .append(w.getValue()).append('\n');
            }
        }
        return sb.toString();
    }

    /** 从序列化文本载入（合并进当前表，同名计数相加）；坏行跳过，null / 空串不动表。 */
    public synchronized void load(String data) {
        if (data == null || data.isEmpty()) return;
        for (String line : data.split("\n")) {
            if (line.isEmpty()) continue;
            String[] parts = line.split("\t");
            if (parts.length != 3) continue;
            try {
                String key = unescape(parts[0]);
                String word = unescape(parts[1]);
                int count = Integer.parseInt(parts[2]);
                if (key.isEmpty() || word.isEmpty() || count <= 0) continue;
                Map<String, Integer> words = table.get(key);
                if (words == null) {
                    words = new HashMap<>();
                    table.put(key, words);
                }
                Integer old = words.get(word);
                words.put(word, (old == null ? 0 : old) + count);
            } catch (RuntimeException ignored) {
                // 坏行（数字溢出等）跳过，不致命
            }
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 't') sb.append('\t');
                else if (n == 'n') sb.append('\n');
                else if (n == '\\') sb.append('\\');
                else sb.append(n); // 未知转义原样保留
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
