package com.jhf.jiehuafa.ime;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 符号面板数据源（2026-12-19 按 CyIME SymbolData 重写）：
 * 「常用 → 最近(LRU) → 化学四分类 → CyIME 通用分类」的固定顺序分类表，
 * 手机符号页与平板数字+符号合并页共用；化学与普通两种模式共用同一套
 * （本项目是化学输入法定制，通用分类同样需要）。
 *
 * - {@link #build(List)} 把「最近使用」列表注入固定分类表；
 * - {@link #toHalfWidth(String)} 提供 En（半角）开关下全角标点的换算；
 * - {@link #loadRecent}/{@link #recordRecent} 是 LRU 持久化（SharedPreferences，
 *   对齐 CyIME RecentUsageStore：点击符号置顶记录、去重、封顶 {@link #RECENT_CAP}）。
 */
public final class SymbolCategories {

    /** 一个分类：显示名 + 符号序列。 */
    public static final class Cat {
        public final String name;
        public final List<String> symbols;

        Cat(String name, List<String> symbols) {
            this.name = name;
            this.symbols = symbols;
        }
    }

    /** 「最近使用」分类的固定下标（在「常用」之后，与 CyIME 页面顺序一致）。 */
    public static final int RECENT_INDEX = 1;
    /** LRU 容量：一整屏 4 列 × 6 行，超出挤掉最旧。 */
    public static final int RECENT_CAP = 24;

    public static final String CAT_COMMON = "常用";
    public static final String CAT_RECENT = "最近";

    private static final String PREFS = "jhf_symbol_recent";
    private static final String KEY_RECENT = "recent";
    private static final char SEP = '\u0001';

    private SymbolCategories() {
    }

    // ------------------------------------------------------------- 分类表

    /** 常用：中英标点混排一屏（CyIME「常用」语义，含化学输入高频符号）。 */
    private static final String[] COMMON = {
            "，", "。", "？", "！", "、", "：", "；", "“", "”", "（", "）", "…", "—", "～", "·",
            ",", ".", "?", "!", ";", ":", "'", "\"", "(", ")", "-", "_", "/", "\\", "@", "#",
            "$", "%", "&", "*", "+", "=", "|", "~", "^", "°", "±", "×", "÷", "≈", "≡", "→", "⇌",
    };

    /** 度量（原「度量」扩充：化学量纲与希腊字母高频项）。 */
    private static final String[] UNITS = {
            "°C", "°F", "K", "mol", "μ", "Ω", "pH", "ρ", "ε", "σ", "τ", "Δ", "∝", "∆",
            "±", "≈", "～", "×", "·", "−", "′", "″", "℃", "℉", "Å", "‰", "‱", "%", "⁄", "∑",
    };

    /** 物质（原「物质」保留 + 希腊字母全表，化学热力学符号）。 */
    private static final String[] MATTER = {
            "H°", "G°", "S°", "Ĥ", "α", "β", "γ", "δ", "ε", "ζ", "η", "θ", "ι", "κ", "λ", "μ",
            "ν", "ξ", "ο", "π", "ρ", "σ", "τ", "υ", "φ", "χ", "ψ", "ω",
            "Γ", "Δ", "Θ", "Λ", "Ξ", "Π", "Σ", "Φ", "Ψ", "Ω",
    };

    /** 反应（原「反应」+ CyIME「⇌」箭头分类精选）。 */
    private static final String[] REACTION = {
            "‡", "∵", "∴", "⋮", "≡", "×", "⬡", "⬢", "⇅", "⇌", "↺", "↻",
            "→", "←", "↑", "↓", "↗", "↘", "↙", "↖", "↔", "⇄", "⇆", "⇒", "⇐",
            "⇑", "⇓", "⇔", "⟹", "⟸", "⇌", "⇋", "⇊", "⇉", "⇇", "➝", "⟶", "⟵",
    };

    /** 其他（原「其他」+ 客户 2026-10-27 要求的「角标由符号页补齐」+ 单位字符）。 */
    private static final String[] OTHER = {
            "a", "β", "⊕", "⊖", "λ", "%", "−", "=", "≡", "⊓", "(", ")", "[", "]", "{", "}",
            "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩",
            "Ⅰ", "Ⅱ", "Ⅲ", "Ⅳ", "Ⅴ", "Ⅵ", "Ⅶ", "Ⅷ", "Ⅸ", "Ⅹ",
            "½", "⅓", "⅔", "¼", "¾", "℅", "№", "™", "©", "®",
            "㎡", "㎥", "㎜", "㎝", "㎞", "㎎", "㎏", "㏒", "㏑", "§",
    };

    /** 中文标点（CyIME「中」精选）。 */
    private static final String[] CN_PUNCT = {
            "。", "，", "、", "：", "；", "‘", "’", "“", "”", "〝", "〞", "﹕", "︰", "﹔", "﹖",
            "﹑", "？", "！", "～", "—", "｜", "‖", "＂", "〃", "｀", "﹏", "﹋", "︴", "々", "﹟",
            "﹩", "﹠", "﹪", "﹡", "﹢", "﹦", "‐", "￣", "―", "﹨", "＿", "（", "）", "〈", "〉",
            "『", "』", "〖", "〗", "［", "］", "《", "》", "〔", "〕", "「", "」", "【", "】",
            "︵", "︶", "︷", "︸", "︿", "﹀", "︹", "︺", "︽", "︾", "▲", "●", "□",
    };

    /** 英文标点（CyIME「英」）。 */
    private static final String[] EN_SYMS = {
            ".", ",", ";", ":", "!", "?", "'", "\"", "@", "#", "$", "%", "^", "&", "*", "-",
            "_", "=", "+", "~", "`", "|", "\\", "/", "(", ")", "[", "]", "{", "}", "<", ">",
            "·", "•", "…", "′", "″", "‴", "°", "§", "¶", "¦", "¬", "†", "‡", "‰", "‱", "©",
            "®", "™", "№", "ª", "º", "ˆ", "ˇ", "¨", "¸", "´", "¯", "˜", "ˉ", "¡", "¿", "‹", "›",
    };

    /** 数学（CyIME「数」精选去重）。 */
    private static final String[] MATH = {
            "≥", "≤", "≠", "≡", "≈", "∽", "≌", "＜", "＞", "⩾", "⩽", "⋘", "⋙", "=", "∶", "∷",
            "∠", "∥", "⊥", "∥", "∝", "∞", "∫", "∮", "∬", "∭", "∑", "∏", "∐", "√", "∛", "∜",
            "+", "−", "×", "÷", "±", "∓", "/", "%", "‰", "℅", "∅", "∈", "∉", "∋", "⊂", "⊃",
            "⊆", "⊇", "⊄", "⊅", "∩", "∪", "∧", "∨", "¬", "∀", "∃", "∴", "∵", "∆", "∇", "Ω",
            "∏", "∟", "⊿", "≝", "≞", "≢", "≮", "≯", "⌒", "㏑", "㏒", "⊙", "‖",
    };

    /** 序号（CyIME「①」精选）。 */
    private static final String[] ORDINAL = {
            "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩", "⑪", "⑫", "⑬", "⑭", "⑮",
            "⑯", "⑰", "⑱", "⑲", "⑳", "⓿", "❶", "❷", "❸", "❹", "❺", "❻", "❼", "❽", "❾", "❿",
            "⑴", "⑵", "⑶", "⑷", "⑸", "⑹", "⑺", "⑻", "⑼", "⑽", "⑾", "⑿", "⒀", "⒁", "⒂",
            "⒃", "⒄", "⒅", "⒆", "⒇", "⒈", "⒉", "⒊", "⒋", "⒌", "⒍", "⒎", "⒏", "⒐",
            "〇", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "百", "千", "万",
            "亿", "零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖", "拾", "佰", "仟",
            "Ⅰ", "Ⅱ", "Ⅲ", "Ⅳ", "Ⅴ", "Ⅵ", "Ⅶ", "Ⅷ", "Ⅸ", "Ⅹ", "Ⅺ", "Ⅻ",
            "ⅰ", "ⅱ", "ⅲ", "ⅳ", "ⅴ", "ⅵ", "ⅶ", "ⅷ", "ⅸ", "ⅹ",
    };

    /** 上下标（CyIME「Xⁿ」全表——化学方程式刚需）。 */
    private static final String[] SUPSUB = {
            "ⁿ", "ⁱ", "⁰", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷", "⁸", "⁹", "⁺", "⁻", "⁼", "⁽",
            "⁾", "₊", "₋", "₌", "₍", "₎", "₀", "₁", "₂", "₃", "₄", "₅", "₆", "₇", "₈", "₉",
            "ₐ", "ₑ", "ₒ", "ₓ", "ₔ", "ᴬ", "ᴮ", "ᴰ", "ᴱ", "ᴳ", "ᴴ", "ᴵ", "ᴶ", "ᴷ", "ᴸ", "ᴹ",
            "ᴺ", "ᴼ", "ᴾ", "ᴿ", "ᵃ", "ᵇ", "ᶜ", "ᵈ", "ᵉ", "ᶠ", "ᵍ", "ʰ", "ᶦ", "ʲ", "ᵏ", "ˡ",
    };

    /** 图形（CyIME「◓」精选）。 */
    private static final String[] SHAPES = {
            "☼", "☀", "☁", "⛅", "☂", "☔", "☃", "★", "☆", "☇", "☈", "♠", "♣", "♥", "♦", "♤",
            "♧", "♡", "❤", "❥", "☑", "✔", "☓", "✗", "✘", "☠", "☢", "☣", "♨", "✿", "❀", "❁",
            "❂", "✌", "☯", "☪", "☫", "☬", "☭", "☮", "✐", "✎", "✍", "✏", "◤", "◥", "◣", "◢",
            "◄", "►", "▲", "▼", "△", "▽", "◇", "◈", "□", "■", "▪", "▫", "◻", "◼", "◽", "◾",
            "○", "●", "◌", "◍", "◎", "◢", "◯", "❍", "⊗", "⊙", "⊕", "⊖", "⊘", "⊚", "⊛", "⊜",
    };

    /** 箭头（CyIME「⇌」精选）。 */
    private static final String[] ARROWS = {
            "←", "↑", "→", "↓", "↕", "↔", "↖", "↗", "↘", "↙", "↤", "↥", "↦", "↧", "↩", "↪",
            "↫", "↬", "↮", "↯", "↰", "↱", "↲", "↳", "↴", "↵", "↶", "↷", "↸", "↹", "↺", "↻",
            "⇄", "⇅", "⇆", "⇇", "⇈", "⇉", "⇊", "⇋", "⇌", "⇍", "⇎", "⇏", "⇐", "⇑", "⇒", "⇓",
            "⇔", "⇕", "⇖", "⇗", "⇘", "⇙", "⇚", "⇛", "⇦", "⇧", "⇨", "⇩", "⇪", "➝", "➞", "➟",
    };

    /** 货币（CyIME「¥」）。 */
    private static final String[] CURRENCY = {
            "$", "€", "ƒ", "£", "₤", "¥", "₵", "¢", "฿", "₮", "৲", "৳", "௹", "៛", "₠", "₡",
            "₢", "₣", "₥", "₦", "₧", "₨", "₩", "₪", "₫", "₭", "₯", "₰", "₱", "₲", "₳", "₴",
            "﷼", "¤",
    };

    /** 单位符号（CyIME「㎠」精选）。 */
    private static final String[] UNIT_CHAR = {
            "㎀", "㎁", "㎂", "㎃", "㎄", "㎅", "㎉", "㎈", "㎆", "㎇", "㎊", "㎋", "㎌", "㎍",
            "㎎", "㎏", "㎐", "㎑", "㎒", "㎓", "㎔", "㎕", "㎖", "㎗", "㎘", "㎙", "㎚", "㎛",
            "㎜", "㎝", "㎞", "㎟", "㎠", "㎡", "㎢", "㎣", "㎤", "㎥", "㎦", "㎧", "㎨", "㎩",
            "㎪", "㎫", "㎬", "㎭", "㎮", "㎯",
    };

    /** 字母角标（CyIME「🆎」精选）。 */
    private static final String[] LETTERS = {
            "🅐", "🅑", "🅒", "🅓", "🅔", "🅕", "🅖", "🅗", "🅘", "🅙", "🅚", "🅛", "🅜", "🅝",
            "🅞", "🅟", "🅠", "🅡", "🅢", "🅣", "🅤", "🅥", "🅦", "🅧", "🅨", "🅩",
            "🅰", "🅱", "🅲", "🅳", "🅴", "🅵", "🅶", "🅷", "🅸", "🅹", "🅺", "🅻", "🅼", "🅽",
            "🅾", "🅿", "🆀", "🆁", "🆂", "🆃", "🆄", "🆅", "🆆", "🆇", "🆈", "🆉", "🆎",
    };

    /** 固定分类表（不含「最近」，由 {@link #build(List)} 在 1 号位注入）。 */
    private static final String[][] FIXED = {
            {CAT_COMMON, join(COMMON)},
            {"度量", join(UNITS)},
            {"物质", join(MATTER)},
            {"反应", join(REACTION)},
            {"其他", join(OTHER)},
            {"中文", join(CN_PUNCT)},
            {"英文", join(EN_SYMS)},
            {"数学", join(MATH)},
            {"序号", join(ORDINAL)},
            {"上下标", join(SUPSUB)},
            {"图形", join(SHAPES)},
            {"箭头", join(ARROWS)},
            {"货币", join(CURRENCY)},
            {"单位", join(UNIT_CHAR)},
            {"字母", join(LETTERS)},
    };

    private static String join(String[] a) {
        StringBuilder sb = new StringBuilder();
        for (String s : a) sb.append(s).append(SEP);
        return sb.toString();
    }

    private static List<String> split(String joined) {
        List<String> out = new ArrayList<>();
        if (joined == null || joined.isEmpty()) return out;
        for (String s : joined.split(String.valueOf(SEP))) {
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    /**
     * 组装面板分类表：常用 → 最近 → 其余固定分类。
     * 「最近」为空时保留占位分类（渲染层按 CyIME 显示空态提示）。
     */
    public static List<Cat> build(List<String> recent) {
        List<Cat> cats = new ArrayList<>();
        cats.add(new Cat(CAT_COMMON, split(FIXED[0][1])));
        cats.add(new Cat(CAT_RECENT, recent == null ? new ArrayList<>() : new ArrayList<>(recent)));
        for (int i = 1; i < FIXED.length; i++) {
            cats.add(new Cat(FIXED[i][0], split(FIXED[i][1])));
        }
        return cats;
    }

    // ------------------------------------------------------- 全角→半角（En）

    private static final Map<String, String> HALF = new HashMap<>();

    static {
        String[][] pairs = {
                {"，", ","}, {"。", "."}, {"、", ","}, {"：", ":"}, {"；", ";"},
                {"？", "?"}, {"！", "!"}, {"（", "("}, {"）", ")"}, {"［", "["},
                {"］", "]"}, {"｛", "{"}, {"｝", "}"}, {"～", "~"}, {"—", "-"},
                {"＿", "_"}, {"＂", "\""}, {"＇", "'"}, {"｜", "|"}, {"‖", "||"},
                {"《", "<"}, {"》", ">"}, {"〈", "<"}, {"〉", ">"}, {"「", "["},
                {"」", "]"}, {"『", "["}, {"』", "]"}, {"【", "["}, {"】", "]"},
                {"〔", "["}, {"〕", "]"}, {"｀", "`"}, {"´", "'"}, {"″", "\""},
                {"′", "'"}, {"￥", "¥"}, {"＄", "$"}, {"＃", "#"}, {"＆", "&"},
                {"＊", "*"}, {"＋", "+"}, {"－", "-"}, {"＠", "@"}, {"％", "%"},
        };
        for (String[] p : pairs) HALF.put(p[0], p[1]);
    }

    /** En（半角）模式下的换算：命中映射返回半角，否则原样返回。 */
    public static String toHalfWidth(String s) {
        String h = HALF.get(s);
        return h != null ? h : s;
    }

    /** 半角模式下该符号是否有半角替换（决定键面要不要重排展示）。 */
    public static boolean hasHalfWidth(String s) {
        return HALF.containsKey(s);
    }

    // -------------------------------------------------------- 最近使用 LRU

    /** 读取最近使用列表（无记录时为空表）。 */
    public static List<String> loadRecent(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return split(sp.getString(KEY_RECENT, ""));
    }

    /**
     * 记录一次符号使用（LRU 置顶去重、封顶截断）并持久化，返回新列表。
     * 与 CyIME RecentUsageStore.record 语义一致。
     */
    public static List<String> recordRecent(Context ctx, String symbol) {
        List<String> cur = loadRecent(ctx);
        cur.remove(symbol);
        cur.add(0, symbol);
        while (cur.size() > RECENT_CAP) cur.remove(cur.size() - 1);
        if (ctx != null) {
            StringBuilder sb = new StringBuilder();
            for (String s : cur) sb.append(s).append(SEP);
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_RECENT, sb.toString()).apply();
        }
        return cur;
    }

    /** 供测试与调试：分类名列表。 */
    public static List<String> catNames(List<Cat> cats) {
        List<String> names = new ArrayList<>();
        for (Cat c : cats) names.add(c.name);
        return names;
    }

    static {
        // 防止静态初始化被裁剪：join/split 的往返一致性
        assert Arrays.asList("a").equals(split(join(new String[]{"a"})));
    }
}
