package com.jhf.jiehuafa.association;

/**
 * 2026-12-15：匹配已直出的英文前缀，选词后留下一个词边界。
 *
 * 修改日志：
 *   2026-12-15 接线到智能联想候选点击（此前本类是死代码，全 source 内只被 EnglishPickTest 引用）。
 *              现象：英文「正在打词」时点前缀补全候选，已敲前缀不被替换，输入框已有 "hello Wo"
 *                   点候选 "world" 得到 "hello Woworld"。
 *              根因：英文字母是直出上屏（ic.commitText）、不在组合区，候选点击只做整词追加，
 *                   没有任何一环负责撤掉光标前那截已敲前缀；本类正是为此写的，却从未被调用。
 *              改法：新增 dropLength(text, word) —— 以 insertion 的「非 null = 该候选需要替换式上屏」
 *                   为信号，返回需先用 deleteSurroundingText 撤掉的已敲前缀长度（0 = 整词追加，
 *                   语义同原来），由 JhfImeService.commitSmartCand 调用。insertion 返回值尾部的空格
 *                   是上游滑行输入的遗留语义，候选点击不用它（与中文候选点击一致，不引入自动空格），
 *                   故 insertion / prefix / previous 三个既有方法与它们的断言全部原样保留。
 */
public final class EnglishPick {
    public static String prefix(String text) {
        int i = text.length();
        while (i > 0) {
            char c = text.charAt(i - 1);
            if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z')) break;
            i--;
        }
        return text.substring(i);
    }

    public static String previous(String text) {
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == ' ') end--;
        return end == text.length() ? "" : prefix(text.substring(0, end));
    }

    public static String insertion(String text, String word) {
        if (!previous(text).isEmpty()) return word + " ";
        String typed = prefix(text);
        if (typed.isEmpty() || !word.regionMatches(true, 0, typed, 0, typed.length())) return null;
        return word.substring(typed.length()) + " ";
    }

    /**
     * 2026-12-15 点候选时需要先撤掉的「已敲英文前缀」长度；0 表示直接整词追加。
     * insertion 为 null（前文末尾不是英文字母，或候选不以已敲前缀开头）→ 0：中文联想、
     * "good. " 这类标点后联想都落在这里，行为与原来一致；
     * insertion 非 null 且前文末尾是字母（正在打词）→ 已敲前缀长度，删掉它再上屏候选整词，
     * "hello Wo" + "world" 于是得到 "hello world"；
     * insertion 非 null 但前缀为空（"good " 这类整词敲完带空格）→ 0，bigram 下一词整词追加。
     */
    public static int dropLength(String text, String word) {
        if (text == null || word == null || word.isEmpty()) return 0;
        if (insertion(text, word) == null) return 0;
        return prefix(text).length();
    }
}
