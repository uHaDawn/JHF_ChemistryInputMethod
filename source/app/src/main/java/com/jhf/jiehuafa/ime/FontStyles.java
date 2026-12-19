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
 *
 * 修改日志：
 *   2026-12-17 新建：候选栏字体选择胶囊的拉丁字母样式映射。仅转换 ASCII 字母 A-Z / a-z
 *              （Unicode 数学字母数字符号区），数字、标点、中文一律原样返回。
 *   2026-12-17 追加 toAscii / rawTailLength（反向归一化）：样式字母上屏后，联想取词、
 *              前缀撤除与词表匹配都必须先回到 ASCII，否则 endsWithAsciiLetter、
 *              EnglishPick.dropLength 一类判定全部失效（样式字母在 UTF-16 里占代理对 2 char，
 *              长度语义也随之翻倍，故再给出尾部长度换算）。
 */
package com.jhf.jiehuafa.ime;

/**
 * 上屏文本的拉丁字母样式（2026-12-17，Figma 370-14 / 370-15 字体胶囊）。
 * 通过 Unicode「数学字母数字符号」区把 ASCII 字母替换为对应字形：
 * 0 默认 / 1 无衬线粗体 𝗔𝗯𝗰 / 2 粗花体 𝓐𝓫𝓬 / 3 粗斜体 𝑨𝒃𝒄 / 4 斜体 𝐴𝑏𝑐。
 */
final class FontStyles {

    /** 样式数量（胶囊选项数），索引即 prefs 键 font_style 的值。 */
    static final int COUNT = 5;

    static final int DEFAULT = 0;

    private FontStyles() {
    }

    /** 胶囊里每个选项的样本字样（"Abc" 按对应样式渲染）。 */
    static String sample(int style) {
        return apply(style, "Abc");
    }

    /** 按样式转换文本：仅 ASCII 字母参与，其余字符原样；默认样式直接返回原文。 */
    static String apply(int style, String text) {
        if (style == DEFAULT || text == null || text.isEmpty()) return text;
        StringBuilder sb = new StringBuilder(text.length() + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int cp = mapCodePoint(style, c);
            if (cp < 0) sb.append(c);
            else sb.appendCodePoint(cp);
        }
        return sb.toString();
    }

    /** 返回映射后的码点；不在映射表 / 该样式无对应字形时返回 -1（保留原字符）。 */
    private static int mapCodePoint(int style, char c) {
        boolean upper = c >= 'A' && c <= 'Z';
        boolean lower = c >= 'a' && c <= 'z';
        if (!upper && !lower) return -1;
        int off = c - (upper ? 'A' : 'a');
        switch (style) {
            case 1: // 无衬线粗体 𝗔𝗯𝗰：大小写各自连续，无例外
                return (upper ? 0x1D5D4 : 0x1D5EE) + off;
            case 2: // 粗花体 𝓐𝓫𝓬：连续无例外
                return (upper ? 0x1D4D0 : 0x1D4EA) + off;
            case 3: // 粗斜体 𝑨𝒃𝒄：小写 h 落在 Letterlike 区 ℏ（U+210F），其余连续
                if (lower && c == 'h') return 0x210F;
                return (upper ? 0x1D468 : 0x1D482) + off;
            case 4: // 斜体 𝐴𝑏𝑐：小写 h 落在 Letterlike 区 ℎ（U+210E），其余连续
                if (lower && c == 'h') return 0x210E;
                return (upper ? 0x1D434 : 0x1D44E) + off;
            default:
                return -1;
        }
    }

    /**
     * 反向归一化（2026-12-17）：把样式字母还原成 ASCII，其余字符原样。
     * 联想 / 词表 / 前缀判定全部按 ASCII 写，上屏后的样式文本必须先过这里才能命中既有逻辑。
     */
    static String toAscii(String text) {
        if (text == null || text.isEmpty()) return text;
        // 快路径：既无代理对（样式字母）也无 ℎ/ℏ（BMP 里的斜体 h）时整串原样返回，
        // 中文、纯 ASCII 英文与化学下标都走这条，不产生额外字符串分配
        boolean need = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isHighSurrogate(c) || c == 0x210E || c == 0x210F) { need = true; break; }
        }
        if (!need) return text;
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (Character.isHighSurrogate(c) && i + 1 < text.length()
                    && Character.isLowSurrogate(text.charAt(i + 1))) {
                char back = asciiOf(Character.toCodePoint(c, text.charAt(i + 1)));
                if (back != 0) sb.append(back);
                else sb.append(c).append(text.charAt(i + 1));   // 其它补充平面字符原样保留
                i += 2;
            } else {
                char back = asciiOf(c);   // ℎ / ℏ 也是 BMP 码点，走这里还原
                sb.append(back != 0 ? back : c);
                i++;
            }
        }
        return sb.toString();
    }

    /**
     * 归一化空间的尾部长度 → 原始文本末尾实际占用的 UTF-16 长度（2026-12-17）。
     * 样式字母在原文里是代理对（2 char），按归一化长度 deleteSurroundingText 会少删一半，
     * 故从 raw 末尾按码点回退 asciiChars 个字符求真实长度。
     */
    static int rawTailLength(String raw, int asciiChars) {
        if (raw == null || asciiChars <= 0) return 0;
        int seen = 0, i = raw.length();
        while (i > 0 && seen < asciiChars) {
            char low = raw.charAt(--i);
            if (Character.isLowSurrogate(low) && i > 0
                    && Character.isHighSurrogate(raw.charAt(i - 1))) i--;
            seen++;
        }
        return raw.length() - i;
    }

    /** 样式码点 → ASCII 字母；未命中返回 0（调用处保留原字符）。 */
    private static char asciiOf(int cp) {
        if (cp == 0x210E || cp == 0x210F) return 'h';   // 斜体 ℎ / 粗斜体 ℏ 落在 Letterlike 区
        if (cp < 0x1D400 || cp > 0x1D6A3) return 0;
        int inPair = (cp - 0x1D400) % 52;         // 每样式一组 52 槽：大写 26 + 小写 26
        return (char) ((inPair < 26 ? 'A' : 'a') + (inPair % 26));
    }
}
