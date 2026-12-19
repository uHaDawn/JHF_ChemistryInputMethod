package com.jhf.jiehuafa.association;

/**
 * 2026-12-15：本地 JVM 回归，无 Android/JUnit 依赖。
 *
 * 修改日志：
 *   2026-12-15 补 EnglishPick.dropLength 的回归。dropLength 是本次「候选点击替换式上屏」接线
 *              （JhfImeService.commitSmartCand）新依赖的判定入口，picked() 复刻 IME 侧净效果
 *              ——删掉光标前 drop 个字符、再上屏候选整词，直接断言用户在输入框里看到的结果。
 *              原有 5 条 insertion 断言一条未改：insertion 的契约（无需替换式上屏时返回 null、
 *              返回值带滑行输入遗留的尾部空格）本次没有变，dropLength 只在它之上取前缀长度，
 *              尾部空格不上屏，故 picked() 的期望值里没有任何自动空格。
 *              "hello we" + "world" 只断言 dropLength 为 0（前缀不相容 → 维持既有整词追加），
 *              不断言其拼接结果，避免把不理想的既有行为固化成期望。
 *              计数由硬编码 "5 passed" 改为实际 checks 数，防止后续增删断言时数字对不上。
 */
public class EnglishPickTest {
    private static int checks;

    private static void check(String actual, String expected) {
        if (!java.util.Objects.equals(actual, expected)) throw new AssertionError(actual + " != " + expected);
        checks++;
    }

    private static void check(int actual, int expected) {
        if (actual != expected) throw new AssertionError(actual + " != " + expected);
        checks++;
    }

    /** 复刻 JhfImeService.commitSmartCand 的净效果：撤掉光标前 drop 个字符，再上屏候选整词。 */
    private static String picked(String before, String word) {
        int drop = EnglishPick.dropLength(before, word);
        return before.substring(0, before.length() - drop) + word;
    }

    public static void main(String[] args) {
        // insertion 原契约：返回「需追加的文本 + 词边界空格」，无需替换式上屏时返回 null
        check(EnglishPick.insertion("hello Wo", "world"), "rld ");
        check(EnglishPick.insertion("hello we", "world"), null);
        check(EnglishPick.insertion("good ", "morning"), "morning ");
        check(EnglishPick.insertion("good. ", "morning"), null);
        check(EnglishPick.insertion("GOOD", "good"), " ");

        // dropLength > 0：候选补全的是用户已敲英文前缀，需先撤掉这段前缀
        check(EnglishPick.dropLength("hello Wo", "world"), 2);
        check(EnglishPick.dropLength("the hel", "hell"), 3);
        check(EnglishPick.dropLength("Wo", "world"), 2);
        check(EnglishPick.dropLength("WO", "world"), 2);
        check(EnglishPick.dropLength("wo", "World"), 2);
        check(EnglishPick.dropLength("GOOD", "good"), 4);
        // dropLength = 0：整词追加，与修复前行为一致
        check(EnglishPick.dropLength("good ", "morning"), 0);
        check(EnglishPick.dropLength("good. ", "morning"), 0);
        check(EnglishPick.dropLength("广泛", "应用"), 0);
        check(EnglishPick.dropLength("", "world"), 0);
        check(EnglishPick.dropLength("hello we", "world"), 0);
        // 空值不炸
        check(EnglishPick.dropLength(null, "world"), 0);
        check(EnglishPick.dropLength("hello Wo", null), 0);
        check(EnglishPick.dropLength("hello Wo", ""), 0);

        // 端到端：点完候选后输入框里的文本
        check(picked("hello Wo", "world"), "hello world");
        check(picked("good ", "morning"), "good morning");
        check(picked("the hel", "hell"), "the hell");
        check(picked("广泛", "应用"), "广泛应用");
        check(picked("WO", "world"), "world");
        check(picked("wo", "World"), "World");
        check(picked("", "world"), "world");
        check(picked("good. ", "morning"), "good. morning");
        check(picked("hello 广泛", "广泛"), "hello 广泛广泛");

        System.out.println("EnglishPickTest: " + checks + " passed");
    }
}
