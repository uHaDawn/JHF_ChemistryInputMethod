package com.jhf.jiehuafa.association;

/**
 * 2026-12-15：「英文单词后补全空格」开关的本地 JVM 回归，无 Android/JUnit 依赖。
 *
 * 修改日志：
 *   2026-12-15 新建：覆盖开关关闭不加空格、开关开启+英文模式+英文候选加一个空格、
 *              开关开启+中文模式不加、开关开启+化学模式不加、已敲前缀撤销后拼接不产生
 *              双空格、加空格后前文末尾形态可触发下一轮 bigram（endsWithWholeEnglishWord）。
 *              判定逻辑复刻 JhfImeService.makeSmartCand onClick 内的门控条件与
 *              isEnglishWord / 防双空格检查，纯函数层面断言，不起真机。
 */
public class EnglishSpaceTest {
    private static int checks;

    /** 与 ChemKeyboardView 常量一致。 */
    private static final int MODE_CHEM = 0, MODE_NORMAL = 1;

    private static void check(boolean actual, boolean expected, String msg) {
        if (actual != expected) throw new AssertionError(msg + ": " + actual + " != " + expected);
        checks++;
    }

    private static void check(String actual, String expected, String msg) {
        if (!java.util.Objects.equals(actual, expected)) {
            throw new AssertionError(msg + ": '" + actual + "' != '" + expected + "'");
        }
        checks++;
    }

    /** 复刻 JhfImeService.isEnglishWord：纯 ASCII 字母与撇号才算英文词。 */
    private static boolean isEnglishWord(String word) {
        if (word == null || word.isEmpty()) return false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '\'')) {
                return false;
            }
        }
        return true;
    }

    /**
     * 复刻 JhfImeService.makeSmartCand onClick 内的空格门控：
     * englishSpace && !pinyinMode && kbMode == MODE_NORMAL && isEnglishWord(word)
     */
    private static boolean shouldAddSpace(boolean englishSpace, boolean pinyinMode,
                                          int kbMode, String word) {
        return englishSpace && !pinyinMode && kbMode == MODE_NORMAL && isEnglishWord(word);
    }

    /**
     * 复刻点击候选后的净效果：撤掉已敲前缀 → 上屏整词 → （门控通过且前文末尾非空格时）补一个空格。
     * 返回输入框最终文本。
     */
    private static String pickedWithSpace(String before, String word,
                                          boolean englishSpace, boolean pinyinMode, int kbMode) {
        int drop = EnglishPick.dropLength(before, word);
        String afterWord = before.substring(0, before.length() - drop) + word;
        if (!shouldAddSpace(englishSpace, pinyinMode, kbMode, word)) {
            return afterWord;
        }
        // 防双空格：前文末尾已是空格时不再补
        if (afterWord.isEmpty() || afterWord.charAt(afterWord.length() - 1) != ' ') {
            return afterWord + " ";
        }
        return afterWord;
    }

    /**
     * 复刻 JhfImeService.endsWithWholeEnglishWord：末尾是分隔符但紧邻其前是完整英文词。
     * 加空格后的前文应满足此条件，从而触发下一轮 bigram 联想。
     */
    private static boolean endsWithWholeEnglishWord(String s) {
        if (s == null || s.isEmpty()) return false;
        int i = s.length();
        if (isAsciiWordChar(s.charAt(i - 1))) return false;
        while (i > 0 && !isAsciiWordChar(s.charAt(i - 1))) i--;
        int end = i;
        while (i > 0 && isAsciiWordChar(s.charAt(i - 1))) i--;
        return end > i;
    }

    private static boolean isAsciiWordChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '\'';
    }

    public static void main(String[] args) {
        // ---- isEnglishWord 门控 ----
        check(isEnglishWord("world"), true, "isEnglishWord(world)");
        check(isEnglishWord("World"), true, "isEnglishWord(World)");
        check(isEnglishWord("don't"), true, "isEnglishWord(don't)");
        check(isEnglishWord("hello world"), false, "isEnglishWord(hello world) 含空格");
        check(isEnglishWord("广泛"), false, "isEnglishWord(广泛) 中文");
        check(isEnglishWord("CuSO4"), false, "isEnglishWord(CuSO4) 含数字");
        check(isEnglishWord(""), false, "isEnglishWord(空串)");
        check(isEnglishWord(null), false, "isEnglishWord(null)");

        // ---- 场景1：开关关闭时不加空格（英文模式、英文候选） ----
        check(pickedWithSpace("hello ", "world", false, false, MODE_NORMAL),
                "hello world", "开关关闭不加空格");
        check(pickedWithSpace("hello Wo", "world", false, false, MODE_NORMAL),
                "hello world", "开关关闭+前缀撤销不加空格");

        // ---- 场景2：开关开启 + 英文模式 + 英文候选 → 加一个空格 ----
        check(pickedWithSpace("hello ", "world", true, false, MODE_NORMAL),
                "hello world ", "开关开启英文模式加一个空格");
        check(shouldAddSpace(true, false, MODE_NORMAL, "world"),
                true, "门控通过：开关开+英文模式+普通键盘+英文词");

        // ---- 场景3：开关开启 + 中文模式 → 不加空格 ----
        check(pickedWithSpace("广泛", "应用", true, true, MODE_NORMAL),
                "广泛应用", "中文模式不加空格");
        check(shouldAddSpace(true, true, MODE_NORMAL, "应用"),
                false, "门控拒绝：中文模式");

        // ---- 场景4：开关开启 + 化学模式 → 不加空格 ----
        check(pickedWithSpace("Cu", "SO4", true, false, MODE_CHEM),
                "CuSO4", "化学模式不加空格");
        check(shouldAddSpace(true, false, MODE_CHEM, "world"),
                false, "门控拒绝：化学模式");

        // ---- 场景5：已敲前缀撤销后拼接不产生双空格 ----
        // "hello Wo" + "world"：dropLength=2 撤掉 "Wo"，得 "hello world"，再补一个空格 → "hello world "
        check(pickedWithSpace("hello Wo", "world", true, false, MODE_NORMAL),
                "hello world ", "前缀撤销后只加一个空格");
        // 前文含多个空格时仍只补一个（afterWord 末尾是字母 'd'，非空格，正常补）
        check(pickedWithSpace("hello  ", "world", true, false, MODE_NORMAL),
                "hello  world ", "前文多空格仍只补一个");
        // 候选本身不是英文词时不补空格
        check(pickedWithSpace("hello ", "广泛", true, false, MODE_NORMAL),
                "hello 广泛", "非英文候选不加空格");
        check(shouldAddSpace(true, false, MODE_NORMAL, "广泛"),
                false, "门控拒绝：非英文词");

        // ---- 场景6：加空格后前文末尾形态可触发下一轮 bigram ----
        // "hello world " 末尾是空格、紧邻其前是完整英文词 "world" → endsWithWholeEnglishWord = true
        String afterSpace = pickedWithSpace("hello ", "world", true, false, MODE_NORMAL);
        check(endsWithWholeEnglishWord(afterSpace), true,
                "加空格后前文满足 bigram 触发条件");
        // 对照：不加空格时 "hello world" 末尾是字母，走 endsWithAsciiLetter 分支（也能触发，
        // 但语义是「正在打词」的 Trie 前缀补全，而非「整词敲完」的 bigram 下一词预测）
        String noSpace = pickedWithSpace("hello ", "world", false, false, MODE_NORMAL);
        check(endsWithWholeEnglishWord(noSpace), false,
                "不加空格时末尾是字母，非 bigram 触发形态");

        System.out.println("EnglishSpaceTest: " + checks + " passed");
    }
}
