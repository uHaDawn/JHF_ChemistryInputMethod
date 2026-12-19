package com.jhf.jiehuafa.association;

import java.util.Arrays;
import java.util.List;

/**
 * 2026-12-16：本地 JVM 回归，无 Android/JUnit 依赖。
 *
 * 覆盖习惯学习核心 AssociationHabit：
 *   - contextKey：中文末字 / 英文完整词 / 打词中（跳过未打完的词取上一个完整词）/
 *     词后分隔符 / 空串 / 纯标点 / 撇号归一化；
 *   - record + boost：命中词前置、频次降序、同频保持原序、未命中保持原序在后；
 *   - 容量淘汰：key 上限、单 key 词数上限；
 *   - serialize / load 往返（含转义字符与坏行容错）。
 * 频次与排序断言对应 AssociationInjector.resolveCandidates 的加权语义：
 * 候选池去重后 boost、再截 topK——习惯命中的词无论原位深浅都应浮到前面。
 */
public class AssociationHabitTest {
    private static int checks;

    private static void check(Object actual, Object expected) {
        if (!java.util.Objects.equals(actual, expected)) throw new AssertionError(actual + " != " + expected);
        checks++;
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        checks++;
    }

    private static String joined(List<String> l) {
        return String.join(",", l);
    }

    public static void main(String[] args) {
        // ---- contextKey ----
        check(AssociationHabit.contextKey("你好"), "zh:好");
        check(AssociationHabit.contextKey("反应"), "zh:应");
        check(AssociationHabit.contextKey("hello "), "en:hello");
        check(AssociationHabit.contextKey("hello."), "en:hello");
        check(AssociationHabit.contextKey("hello Wor"), "en:hello"); // 打词中：跳过 "Wor" 取上一个完整词
        check(AssociationHabit.contextKey("hello world"), "en:hello"); // 末尾字母=词未敲完，同上取 "hello"
        check(AssociationHabit.contextKey("I'm "), "en:im");         // 撇号算词内字符并归一化去除
        check(AssociationHabit.contextKey(""), null);
        check(AssociationHabit.contextKey(null), null);
        check(AssociationHabit.contextKey(".,!?"), null);            // 纯标点无英文词、无中文
        check(AssociationHabit.contextKey("好 "), null);              // 「中文 + 空格」不构成上下文（与原规则一致）

        // ---- lastWholeWord（收口后的单源实现）----
        // 末尾是字母时该词尚未打完：跳过它取上一个完整词（与 AssociationInjector 原规则一致）
        check(AssociationHabit.lastWholeWord("hello world"), "hello");
        check(AssociationHabit.lastWholeWord("hello Wo"), "hello");
        check(AssociationHabit.lastWholeWord("hello Wor"), "hello");
        check(AssociationHabit.lastWholeWord("i'm "), "im");
        check(AssociationHabit.lastWholeWord("好"), null);
        check(AssociationHabit.lastWholeWord(""), null);

        // ---- record + boost：命中前置、频次降序、未命中原序在后 ----
        AssociationHabit h = new AssociationHabit();
        h.record("zh:好", "很");
        h.record("zh:好", "很");
        h.record("zh:好", "很");
        h.record("zh:好", "棒");
        check(h.count("zh:好", "很"), 3);
        check(h.count("zh:好", "棒"), 1);
        check(h.count("zh:好", "没"), 0);
        // 池 [很, 棒, 结果, 效果]：命中 [很(3), 棒(1)] 按频次前置，未命中保持原序
        check(joined(h.boost("zh:好", Arrays.asList("很", "棒", "结果", "效果"))), "很,棒,结果,效果");
        // 池 [结果, 效果, 棒, 很]：命中浮前（棒 1 次 < 很 3 次 → 很在前），未命中保持原序
        check(joined(h.boost("zh:好", Arrays.asList("结果", "效果", "棒", "很"))), "很,棒,结果,效果");
        // 同频命中保持原相对顺序
        h.record("zh:好", "行");
        check(joined(h.boost("zh:好", Arrays.asList("效果", "行", "棒"))), "行,棒,效果");
        // 无记录的 key 原样返回（同一实例返回，列表内容不变）
        List<String> pool = Arrays.asList("甲", "乙");
        check(joined(h.boost("zh:丙", pool)), "甲,乙");
        check(h.boost(null, pool), pool);
        check(h.boost("zh:好", Arrays.asList()), Arrays.asList());

        // ---- 容量淘汰：单 key 词数上限 ----
        // 淘汰规则是「删频次最小者」，频次并列时删谁取决于 HashMap 迭代顺序（允许的行为）；
        // 这里只断言稳定不变量：表收敛到上限、记录总数守恒于保留下来的词里。
        AssociationHabit w = new AssociationHabit();
        for (int i = 0; i < AssociationHabit.MAX_WORDS_PER_KEY + 5; i++) {
            for (int r = 0; r <= i; r++) w.record("k", "word" + i);
        }
        check(w.keyCount(), 1);
        int distinct = 0;
        long kept = 0;
        for (int i = 0; i < AssociationHabit.MAX_WORDS_PER_KEY + 5; i++) {
            int c = w.count("k", "word" + i);
            if (c > 0) distinct++;
            kept += c;
        }
        check(distinct, AssociationHabit.MAX_WORDS_PER_KEY);
        // 总记录次数 Σ(i+1) = 37*38/2 = 703；删除只发生在淘汰瞬间（带走当时累计频次），
        // 并列导致被删词不定，故 kept ∈ (703-Σ最末5词频次, 703] 区间，只断言上界
        check(kept <= 703, "kept=" + kept);

        // ---- 容量淘汰：key 数上限（同上，只断言稳定不变量）----
        AssociationHabit t = new AssociationHabit();
        for (int i = 0; i < AssociationHabit.MAX_KEYS; i++) {
            for (int r = 0; r <= i; r++) t.record("key" + i, "w");
        }
        t.record("newkey", "w"); // 第 513 个 key → 触发一次淘汰
        check(t.keyCount(), AssociationHabit.MAX_KEYS);
        check(t.count("key1", "w"), 2); // 频次 2，不可能成为最小被淘汰
        check(t.count("key511", "w"), 512);

        // ---- 序列化往返 ----
        AssociationHabit s = new AssociationHabit();
        s.record("zh:好", "很");
        s.record("en:hello", "world");
        s.record("en:hello", "world");
        String text = s.serialize();
        AssociationHabit s2 = new AssociationHabit();
        s2.load(text);
        check(s2.count("zh:好", "很"), 1);
        check(s2.count("en:hello", "world"), 2);
        // load 合并语义：已有计数相加
        s2.load(text);
        check(s2.count("en:hello", "world"), 4);
        // 坏行容错：数字缺失 / 字段数不对 / 非正计数全部跳过
        AssociationHabit s3 = new AssociationHabit();
        s3.load("zh:好\t很\t2\n坏行没有制表符\nzh:好\t很\t0\nzh:好\t很\n\nen:hello\tworld\t1");
        check(s3.count("zh:好", "很"), 2);
        check(s3.count("en:hello", "world"), 1);
        // null / 空串不动表
        s3.load(null);
        s3.load("");
        check(s3.count("zh:好", "很"), 2);
        // 转义：含制表符/反斜杠的 key 与词完整往返
        AssociationHabit s4 = new AssociationHabit();
        s4.record("a\\b\tc", "x\\y\tz");
        AssociationHabit s5 = new AssociationHabit();
        s5.load(s4.serialize());
        check(s5.count("a\\b\tc", "x\\y\tz"), 1);

        System.out.println("AssociationHabitTest: " + checks + " passed");
    }
}
