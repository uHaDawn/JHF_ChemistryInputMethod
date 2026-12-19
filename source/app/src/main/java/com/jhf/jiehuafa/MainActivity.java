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
 *   2026-12-17 首页「点击唤起键盘」改为跳转空白笔记页 NoteActivity（页面进入即聚焦
 *              输入框并自动唤起键盘），不再在首页聚焦隐藏输入框弹键盘；删除配套的
 *              trialInput / addTrialInput / showSystemKeyboard 死代码与 EditText import。
 *   2026-12-15 功能页新增「英文单词后补全空格」开关：MainSettingsState 加 englishSpace 字段；
 *              mountHomeCompose 透传 onEnglishSpaceToggle 回调；loadPrefs / savePrefs 读写
 *              prefs 键 english_space_after_word（默认关闭）；buildRoundUi 同步 uiState。
 *   2026-12-15 智能联想（A 方案）：mountHomeCompose 透传 onModelSettings /
 *              onModelPromptDownload / onModelPromptDismiss 回调；buildRoundUi 末尾
 *              首次安装/升级检测 AssociationPrefs.shouldPromptDownload → 弹引导弹层。
 */
package com.jhf.jiehuafa;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;

import com.jhf.jiehuafa.ime.ChemKeyboardView;
import com.jhf.jiehuafa.ui.MainSettingsScreenKt;
import com.jhf.jiehuafa.ui.MainSettingsState;

import androidx.activity.ComponentActivity;
import androidx.compose.ui.platform.ComposeView;

import kotlin.Unit;

import java.util.ArrayList;
import java.util.List;

/**
 * 接化发主界面（Figma 402 画板，px=dp 一比一还原）：
 * 顶栏卡 381×146 @(10,11)（logo 56×50 卡内(24,24)、标题 32sp 卡内(24,82)、关于 78×33 卡内上11右10）→
 * ◥通用（卡底下8）→ 主题条 381×51（下距5）→ 芯片行 → 模式卡 381×51（上距8）
 * → 触感反馈卡 381×51（上距8，右侧 78×33 开关）→
 * 弹性间隔（设计稿 y309→y504 空白，自适应）→ ◥键盘预览（下距10）→ 候选栏 402×52 + 键盘全宽贴底。
 *
 * 修改日志（之后每次改动都在这里追加一条：日期 + 改动内容）：
 *   2026-10-25 「自动」主题接入莫奈壁纸取色（WallpaperColors → 壁纸位图量化 → accent 兜底）；
 *              预览区收起箭头由文字 ⌄ 改为 ImageView，统一使用 ic_chevron_down 矢量图并随主题色着色；
 *              注册壁纸变更广播，壁纸更换后重新计算主题色并刷新界面。
 *   2026-10-26 板块标题「外观和显示」改为「通用」；新增「触感反馈」卡（78×33 自绘开关，
 *              prefs 键 haptic，默认开启），关闭后键盘按键不再震动（键盘侧 setHapticEnabled）；
 *              开关去掉全部圆角（轨道/滑块均直角，drawRect 绘制），震动实现改走 Vibrator 服务。
 *   2026-10-27 新增「键盘布局」卡（位于触感反馈下方，prefs 键 kb_layout）：点按循环切换
 *              手机默认 / 限宽居中 / 横屏分体 / 悬浮小键盘，右侧实时显示当前模式并弹出提示。
 *   2026-10-28 布局收敛为 铺满 / 左右断开 / 浮窗 三种（删除限宽居中），点按循环这三项。
 *   2026-10-28 「键盘布局」改为与「当前主题」一致的气泡框选择：点卡片弹出靠右对齐的浮层
 *              （头部主题色 + ✕、三行布局、当前项填主题色并打勾），选完即保存；不再点按循环。
 *   2026-10-28 「键盘布局」卡右侧按钮改为与其它卡片一致的 78×33 带边框值框（文字居中），
 *              三个模式显示名改为 平铺 / 悬浮 / 分离（浮层顺序见 KB_ORDER）。
 *   2026-10-28 进入界面检测设备类型：最小宽度 ≥ 600dp 视为平板，可手动选布局；
 *              手机隐藏「键盘布局」卡，布局随屏幕方向自动切换（横屏悬浮、竖屏平铺）。
 *   2026-10-28 深浅色模式改为气泡框选择（浅色 / 深色 / 跟随系统），尺寸与主题/布局浮层一致；
 *              该卡右侧由「切换」按钮改为 78×33 带边框值框，卡标题固定为「深浅色模式」。
 *   2026-10-28 「触感反馈」开关按客户 Figma（Frame 13 / Frame 14）重绘：轨道直角实心
 *              （关 #DDDDDD、开主题色），滑块 34×25 白色、距边 3dp、带 2dp 实心投影，
 *              滑块内标记为关闭圆环 / 开启竖线。
 *   2026-10-29 交互动画统一：开关状态切换改为 280ms 过渡（滑块滑移 + 轨道/投影颜色插值 +
 *              标记由圆环交叉淡变为竖线）；主题 / 键盘布局 / 深浅色三个气泡浮层打开时
 *              遮罩透明度 0→1、模糊 0→26 同步渐变，面板上移并由 0.97 放大到 1，关闭反向播放、
 *              动画结束后才 GONE；另开浮层时旧浮层 dismissInstant() 直接收掉避免叠影。
 *              后续新增组件/交互须同步配置过渡（时长与曲线统一取 UiBlur.DUR / EASE_OUT）。
 *   2026-10-31 圆润首页细节对齐 Figma 129-1780：关于行数值右缘 325/356（右距 31）、箭头按
 *              绝对定位 left331（16×8 旋转后右距 9）；外观卡两行箭头移到行右内边距区
 *              （left331，right -22，行关闭 clipChildren）；触感行右出 17 让开关右缘落在
 *              342，行3 top 对齐 106（行距 23）；开关改为 49×22 胶囊轨道 + 18×18 白圆滑块、
 *              无投影（SwitchView.setRound）；深浅色浮层锚点按设计稿（面板 top 差 17、
 *              圆润遮罩 #00000080、文案贴面板左内边距 21、勾选 15×10 落在内容右缘外
 *              4px、行间 10）；
 *              圆润候选栏芯片深色改 #2E2E2E 底白字（与输入法候选栏一致，原固定浅灰白字看不清）。
 *   2026-10-31 真机验证修复：外观卡右内边距 31→14（设计稿 17/14/19/19），卡片 setClipChildren/
 *              setClipToPadding(false)，行内箭头右距 -22→-5、触感行去掉 -17 负边距：
 *              原来箭头整体落在内边距盒外被裁掉不可见，开关右缘 17dp 也被裁成缺角。
 *   2026-10-31 按客户新版 Figma 一比一重排圆润首页（129-1780）、深浅色浮层（131-4550）：
 *              底色 #F3F3F3、强调色 #2E73F3；
 *              logo 白卡 62×62 圆角 16 描边 #EDEDED、标题 20sp（「接化发」加粗）+ 13sp 副标题；
 *              组头 12sp #949FAB 左 28 高 27；关于卡 378×60 圆角 22（值 15sp #9F9F9F 右距 31、
 *              箭头 12×6 右距 11）；外观卡 378×174 圆角 22（行距 35/32、开关 50×28 圆滑块 22）；
 *              键盘块上距 140，候选栏顶部圆角 18、芯片 75×35 圆角 9 字号 15sp；
 *              深浅色浮层文案改「深色模式/浅色模式/跟随系统」、行 37、勾 15×10。
 *   2026-10-31 按深色稿 177-1169 一比一校准圆润首页：底色 #252525、卡片 #373737、组头 #949FAB、
 *              右值 #868686、logo 白卡白描边、开关深色轨道蓝 + 滑块 #484848、副标题浅色可读；
 *              「外观和显示」组头按设计更名「通用」；新增「键盘试用输入框」组头 + 378×48
 *              圆角 30 卡（文字 16sp、箭头 @x352），点卡在原位展开键盘预览（175-618），
 *              候选栏右下 ⌄ 收起还原卡片；深色候选栏 #0E0E0E。
 *   2026-10-31 真机深色验证修复：圆润 logo 卡在深色稿里仍是白卡（177-1169），buildLogo 圆润时
 *              恒用浅色字层 ic_logo（白卡上深色层不可见，只剩蓝色勾）；
 *              候选栏按 175-618/177-751/177-1655 改为与键盘同底色（浅 #EAEAEA / 深 #252525）、
 *              无圆角、中间无输入框底；左芯片 75×35 白/ #484848 胶囊圆角 25、17sp「符号」，
 *              ⌄ 芯片 35×35 同色圆角 23；去掉旧的 #0E0E0E 栏底 + #2E2E2E 圆角9 芯片。
 *   2026-10-31 首页「键盘试用输入框」的页内预览键盘跟随 kb_mode（化学 / 普通），
 *              展开预览时再对齐一次；预览恒为化学布局是之前误判「模式被设置页重置」的原因。
 *   2026-10-31 圆润首页两处纵向对齐修复：触感反馈行 TextView 补 CENTER_VERTICAL
 *              （原来内部默认 TOP，字形墨迹偏上，与右侧开关轨道中心不齐）；「点击唤起键盘」
 *              的 TextView 同样补内部 CENTER_VERTICAL（外层 LayoutParams 居中只管视图盒，
 *              墨迹中心仍比卡片中心高约 5dp）。
 *              试用卡按 129-1780 补 2dp 青蓝横向渐变描边（#2B73DB→#00B4E8，外圆角 30、
 *              内层卡片色圆角 28、2dp 内缩），buildRoundUi 与 restyleAll 两处统一用
 *              roundTrialBg()，深浅色切换后描边不丢失。
 *   2026-10-31 圆润卡片指向箭头按设计稿重做：新增 12×6 的 ic_chevron_12（比例 2:1），
 *              原来复用的 18×12 图标塞进 12×6 会被 fitCenter 缩成 9×6、旋转后视觉只有 6×9；
 *              颜色由正文色改为设计稿实测值（浅 #B2B2B2 / 深 #6D6D6D），
 *              buildRoundUi 与 restyleAll 统一走 roundArrowColor()。
 *              触感开关深色滑块由 #484848 改为纯白（177-1169 实测轨道 #2E73F3、滑块 #FFFFFF）。
 *   2026-11-01 沉浸式适配：新增 applyNavigationBar()，导航栏填页面底色（浅 #F3F3F3 / 深 #252525），
 *              Android 9+ 去掉分隔线、Android 10+ 关闭强制对比度黑纱、按深浅色切换导航栏图标，
 *              首页底部不再出现系统黑条。
 *   2026-11-01 删除首页自绘预览键盘（展开式预览卡）：
 *              「点击唤起键盘」改为聚焦一个 1dp 全透明的真实 EditText，再由
 *              InputMethodManager 唤起系统输入法，看到的是真正的系统键盘。
 *   2026-11-03 按客户要求只保留圆润风格：删除首页「界面风格」卡、风格选择浮层与首启选择弹窗；
 *              外观白卡由三行改两行（174 → 120 高，触感反馈上移一行）。
 *              所有气泡浮层出现时状态栏/导航栏与遮罩同步压暗 50%（并转白色图标），
 *              最后一个浮层收起动画结束后恢复沉浸式系统栏。
 *   2026-11-07 图标随深浅色自动切换：深色用 ic_app_logo_dark（图标-1.png）与桌面
 *              DarkAlias（图标.png），浅色回退默认图标；统一由 restyleAll() 走
 *              AppIcon，状态未变时不重复切换（避免桌面闪烁）。
 *   2026-11-07 深色配色调整（客户要求）：页面底色 #252525 → #000000，卡片 #373737 → #242424，
 *              深浅色等气泡浮层同步改 #242424；输入法（键盘）配色不动。
 *              首页 / 关于软件页的应用图标增加 1dp 灰色细描边（AppIcon.stroke，前景层绘制，
 *              圆角取图标 26%，不改尺寸与内边距）。
 *   2026-11-07 应用内图标圆角改为 G2 连续曲率（SmoothCorners，移植 Capsule）：
 *              drawable-nodpi 图标按 SmoothCorners 重新生成 alpha 遮罩，
 *              描边改用 SmoothDrawable 走同一条 G2 路径；描边色浅色 #E7E7E7、深色 #242424。
 *   2026-12-08 工具链与系统栏升级：compileSdk/targetSdk 36、Java 17、AGP 8.13.2；
 *              系统栏改走 UiStyle（WindowInsetsController），API 35+ 由 wrap 背景铺满并自行让出
 *              状态栏/导航栏高度；返回键改用 OnBackInvokedCallback；动态广播显式 NOT_EXPORTED。
 *              返回预览：浮层打开时注册 OnBackAnimationCallback，浮层跟手滑出、松手再关闭；
 *              操作引导面板同样纳入返回预览，返回优先收起引导；
 *              浮层全部关闭后注销回调，把页面返回交还系统播放原生预测性返回动画。
 *   2026-12-13 操作引导迁移为 Miuix GlassDialog 玻璃弹窗（Compose 侧），
 *              删除 Java 自绘 GuidePanel；显隐由 uiState.guideVisible 驱动，
 *              系统栏压暗在抽屉离场动画结束后恢复；返回由玻璃抽屉自行处理，
 *              handleBack 仅保留低版本兜底。
 *   2026-12-13 切换深浅色闪退修复：applyMode 的 restyleAll 延迟 450ms 执行，
 *              避开玻璃气泡离场动画播放中主题重组重建采样层导致的渲染崩溃。
 *   2026-12-13 「关于软件」并入主页：删除首页关于卡片入口，主页底部加 Miuix 官方
 *              GlassNavigationBar 悬浮底栏（主页/关于两档，同级整页平移切换）；
 *              关于页交互（QQ 深链 / 网页弹层 / 作者 / 工作室 / 许可清单 / 组件 / GitHub /
 *              长按调试）自 AboutActivity 移植，aboutState 随 restyleAll 同步深浅色与图标。
 *   2026-12-14 配色方案接线：显示卡片「配色」行跳转 ColorActivity 二级页；
 *              uiState/aboutState 同步 appColorIndex，restyleAll 的 Compose 整树
 *              重建条件扩展为深浅色或应用配色变化；mainBackgroundColor 改带 Context
 *              读所选方案 surface；页面背景与系统栏底色随配色刷新。
 */
public class MainActivity extends ComponentActivity {

    static final String[] THEME_NAMES = {"AgBr", "KMnO₄", "CuCl₂", "Fe₂O₃", "自动"};
    static final String[] THEME_IDS = {"agbr", "kmno4", "cucl2", "fe2o3", ChemKeyboardView.THEME_AUTO};
    /** 键盘布局浮层里的显示顺序：平铺 → 悬浮 → 分离（常量值不变，避免旧偏好错位）。 */
    static final int[] KB_ORDER = {ChemKeyboardView.LAYOUT_FULL, ChemKeyboardView.LAYOUT_FLOAT,
            ChemKeyboardView.LAYOUT_SPLIT};
    /** 深浅色模式：0 浅色、1 深色、2 跟随系统。 */
    static final String[] MODE_NAMES = {"浅色", "深色", "跟随系统"};
    /** 圆润浮层（Figma 131-4550）：深色 / 浅色 / 跟随系统。 */
    static final String[] ROUND_MODE_NAMES = {"深色模式", "浅色模式", "跟随系统"};

    private String themeId = "cucl2";
    private boolean darkMode = false;
    /** 深浅色是否跟随系统（客户意见 11）。 */
    private boolean followSystem = false;
    /** 按键触感反馈开关（2026-10-26，与输入法共用 prefs 键 haptic）。 */
    private boolean haptic = true;
    /** 底栏风格开关（2026-12-13，prefs 键 glass_nav）：true 玻璃悬浮岛 / false 澎湃OS3 普通底栏。 */
    private boolean glassNav = true;
    /** 英文单词后补全空格开关（2026-12-15，prefs 键 english_space_after_word，默认关闭）。 */
    private boolean englishSpace = false;

    private ScrollView scroll;
    /** 阶段3 第一步：Miuix Compose 首页（替换圆润静态设置区，与 Java 浮层混跑）。 */
    private ComposeView composeHome;
    private MainSettingsState uiState;
    /** 关于软件页状态（2026-12-13 并入主页悬浮底栏同级切换，与 AboutActivity 同源）。 */
    private com.jhf.jiehuafa.ui.AboutUiState aboutState;
    /** 关于页链接常量（自 AboutActivity 移植）。 */
    private static final String QQ_GROUP_URL = "https://qm.qq.com/q/6qnVMKTrz2";
    private static final String DOC_URL =
            "https://my.feishu.cn/docx/PHNfdxuEYoLYJpx0IXUcMurD6id?from=from_copylink";
    private static final String QQ_PACKAGE = "com.tencent.mobileqq";
    private static final String AUTHOR_URL = "https://github.com/uHaDawn";
    private static final String REPO_URL = "https://github.com/uHaDawn/JHF_ChemistryInputMethod";
    private static final String STUDIO_URL = "https://github.com/Yinqiu100102/HAGo-HTML";
    private FrameLayout headCard, themeBar, modeCard, hapticCard, kbLayoutCard;
    private TextView hapticLabel;
    private SwitchView hapticSwitch;
    /** 键盘布局：标题 + 右侧当前模式值框（点卡弹出气泡选择，2026-10-28）。 */
    private TextView kbLayoutTitle, kbLayoutValue;
    private int kbLayout = ChemKeyboardView.LAYOUT_FULL;
    private TextView themeBarLabel, themeBarValue, modeLabel;
    /** 深浅色当前值框（与主题条/键盘布局同款 78×33 带边框，2026-10-28）。 */
    private TextView modeValue;
    private TextView aboutBtn;
    /** 品牌标题：必须持有引用，深浅色切换时要跟着刷新（漏刷会白底白字/黑底黑字直接消失）。 */
    private TextView brandTitle, brandSub;
    private ImageView headIcon;
    /** 键盘模式（2026-10-31）：0 化学 / 1 普通，与输入法共用 prefs 键 kb_mode。 */
    private int kbMode = ChemKeyboardView.MODE_CHEM;

    /** 壁纸换了要立刻丢掉「自动」主题的旧色并重刷（客户 2026-10-25 反馈自动模式不生效）。 */
    private BroadcastReceiver wallpaperReceiver;

    /** 根容器：Compose 首页 + 试用输入叠层。三套 Java 气泡浮层已删（2026-12-13，深浅色迁 Miuix 玻璃下拉）。 */
    private FrameLayout wrap;
    private final List<TextView> sectionTexts = new ArrayList<>();

    private int cBg, cCard, cText, cSub;

    // ---------- 首页控件引用（圆润版面 Figma 129-1780） ----------
    /** 圆润首页专用引用（restyleAll 里全部做空判断）。 */
    private FrameLayout roundHeadCard, roundAboutCard, roundTemplateCard;
    private LinearLayout roundAppearCard, roundModeRow;
    private TextView roundBrandTitle, roundBrandSub, roundAboutValue, roundTemplateValue;
    private TextView roundModeValue;
    private SwitchView roundHapticSwitch;
    /** 圆润首页「键盘试用输入框」卡（378×48 圆角30，点击唤起系统输入法）。 */
    private FrameLayout roundTrialCard;
    /** API 33+ 的返回回调持有者（低版本为 null）。 */
    private Object backCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 【隔离包 2026-12-13】崩溃自诊断：Java 异常落盘，下次启动 toast 上报首行+关键栈，
        // 免 logcat。若闪退后重启没有任何「崩溃诊断」提示 = native 渲染层崩溃。
        try {
            final android.content.SharedPreferences cd =
                    getSharedPreferences("crashdiag", MODE_PRIVATE);
            String last = cd.getString("last", null);
            long ts = cd.getLong("time", 0);
            if (last != null && System.currentTimeMillis() - ts < 10 * 60 * 1000L) {
                Toast.makeText(this, "崩溃诊断: " + last, Toast.LENGTH_LONG).show();
            }
            cd.edit().remove("last").remove("time").apply();
            final Thread.UncaughtExceptionHandler prev =
                    Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                try {
                    StringBuilder sb = new StringBuilder();
                    sb.append(t.getName()).append(" | ").append(e);
                    StackTraceElement[] st = e.getStackTrace();
                    for (int i = 0; i < Math.min(6, st.length); i++) {
                        sb.append(" << ").append(st[i]);
                    }
                    Throwable c = e.getCause();
                    if (c != null) sb.append(" << cause ").append(c);
                    // 崩溃处理器里必须用 commit 同步落盘：进程即将终止，apply 的异步写可能丢失
                    @android.annotation.SuppressLint("ApplySharedPref")
                    SharedPreferences.Editor ed = cd.edit();
                    //noinspection ApplySharedPref
                    ed.putString("last", sb.toString())
                            .putLong("time", System.currentTimeMillis()).commit();
                } catch (Throwable ignored) {
                }
                if (prev != null) prev.uncaughtException(t, e);
            });
        } catch (Throwable ignored) {
        }
        try {
            // 「自动」主题要先解析系统壁纸色，下面所有取色都依赖它
            ChemKeyboardView.resolveAutoColors(this);
            loadPrefs();
            buildUi();
            wallpaperReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    ChemKeyboardView.invalidateAutoColors();
                    if (ChemKeyboardView.THEME_AUTO.equals(themeId)) restyleAll();
                }
            };
            // Android 13+ 动态注册必须显式声明导出标记；壁纸广播属于系统保护广播，
            // 用 NOT_EXPORTED 仍能正常接收，同时避免以后新增非系统广播时崩溃（2026-12-08）
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(wallpaperReceiver,
                        new IntentFilter(Intent.ACTION_WALLPAPER_CHANGED), Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(wallpaperReceiver, new IntentFilter(Intent.ACTION_WALLPAPER_CHANGED));
            }
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    private void buildUi() {
        restyleColors();
        buildRoundUi();
    }

    // ---------- 圆润首页（Figma 129-1780 2026-10-31 版，402 宽基准，全部尺寸按 dp 自适应） ----------
    private void buildRoundUi() {
        // 阶段3 第一步：静态设置区改用 Miuix Compose（标准 HyperOS 风格）。
        // 气泡浮层 / 操作引导 / 主题取色 / 系统集成仍由 Java 侧负责（buildOverlays / restyleAll）。
        uiState = new MainSettingsState();
        uiState.setVersion(appVersion());
        uiState.setDark(darkMode);
        uiState.setHaptic(haptic);
        uiState.setModeName(MODE_NAMES[modeIndex()]);
        uiState.setModeIndex(roundModeIndex());
        uiState.setLogo(buildLogo());
        uiState.setNavGlass(glassNav);
        uiState.setEnglishSpace(englishSpace);
        // 2026-12-14 配色方案：Compose 主题色板随所选方案（无色/莫奈/红橙黄绿青蓝紫）
        uiState.setAppColorIndex(prefsColorApp());
        // 2026-12-13 关于软件页并入主页（悬浮底栏同级切换），状态与 AboutActivity 同源。
        aboutState = new com.jhf.jiehuafa.ui.AboutUiState();
        syncAboutState();
        composeHome = new ComposeView(this);
        mountHomeCompose();
        buildOverlays();
        // 智能联想（A 方案）：首次安装 / 版本升级后首次打开，弹下载引导弹层
        // （markPrompted 记当前版本后同版本不再弹；深浅色切换重跑 buildRoundUi 时已为 false）
        if (com.jhf.jiehuafa.association.AssociationPrefs.shouldPromptDownload(this)) {
            uiState.setModelPromptVisible(true);
        }
    }

    /**
     * 挂载（或重建）Compose 首页内容。2026-12-13：深浅色切换后由 restyleAll
     * disposeComposition() 再调本方法整树重建——玻璃采样层 / 弹窗宿主 / shader 全部
     * 全新创建，绕开主题增量重组中旧渲染状态与新配色混用导致的渲染层闪退。
     */
    private void mountHomeCompose() {
        MainSettingsScreenKt.mountMainSettings(
                composeHome, uiState, aboutState,
                (idx) -> { applyMode(idx); return Unit.INSTANCE; },
                // 配色二级页（2026-12-14）：个性化 → 显示 → 配色；写入与整树重建在 ColorActivity
                () -> { startActivity(new Intent(this, ColorActivity.class)); return Unit.INSTANCE; },
                (b) -> {
                    haptic = b;
                    uiState.setHaptic(b);
                    savePrefs();
                    toast(b ? "触感反馈已开启" : "触感反馈已关闭");
                    return Unit.INSTANCE;
                },
                (b) -> {
                    glassNav = b;
                    uiState.setNavGlass(b);
                    savePrefs();
                    return Unit.INSTANCE;
                },
                // 2026-12-17：跳空白笔记页，页面自身进入即聚焦并自动唤起键盘
                () -> { startActivity(new Intent(this, NoteActivity.class)); return Unit.INSTANCE; },
                // ---- 关于软件页交互（2026-12-13 自 AboutActivity 移植，底栏同级切换内嵌） ----
                () -> { openQqGroup(); return Unit.INSTANCE; },
                () -> { aboutState.openWeb("应用文档", DOC_URL); return Unit.INSTANCE; },
                () -> { openInBrowser(AUTHOR_URL); return Unit.INSTANCE; },
                () -> { aboutState.openWeb("HAGo Studio", STUDIO_URL); return Unit.INSTANCE; },
                () -> { onStudioLongPress(); return Unit.INSTANCE; },
                () -> { aboutState.openList(ThirdParty.licenses(), "第三方许可清单");
                        return Unit.INSTANCE; },
                () -> { aboutState.openList(ThirdParty.components(), "第三方组件");
                        return Unit.INSTANCE; },
                () -> { aboutState.openWeb("GitHub", REPO_URL); return Unit.INSTANCE; },
                // 操作引导（Miuix GlassDialog 玻璃弹窗，2026-12-13 替代旧 Java GuidePanel）：
                // 第一行「启用」跳系统输入法设置；第二行「切换到」优先弹系统输入法选择器，
                // 未启用时选择器里没有本输入法，回退跳设置页（沿用旧 showPickerOrSettings 逻辑）。
                () -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Throwable ignored) {
                    }
                    return Unit.INSTANCE;
                },
                () -> { showGuideSwitch(); return Unit.INSTANCE; },
                () -> { uiState.setGuideVisible(false); return Unit.INSTANCE; },
                () -> { onModalOverlayVisibility(false); return Unit.INSTANCE; },
                // 智能联想（A 方案）：功能页入口跳模型管理页
                () -> { startActivity(new Intent(this, ModelActivity.class)); return Unit.INSTANCE; },
                // 首次引导「下载启用」：记当前版本已提示 → 关弹层 → 进模型管理页
                () -> {
                    com.jhf.jiehuafa.association.AssociationPrefs.markPrompted(this);
                    uiState.setModelPromptVisible(false);
                    startActivity(new Intent(this, ModelActivity.class));
                    return Unit.INSTANCE;
                },
                // 首次引导「暂不」/点外部：记当前版本已提示 → 关弹层（同版本不再弹）
                () -> {
                    com.jhf.jiehuafa.association.AssociationPrefs.markPrompted(this);
                    uiState.setModelPromptVisible(false);
                    return Unit.INSTANCE;
                },
                // 2026-12-15 英文单词后补全空格开关：写入 prefs 并同步 uiState
                (b) -> {
                    englishSpace = b;
                    uiState.setEnglishSpace(b);
                    com.jhf.jiehuafa.association.AssociationPrefs.setEnglishSpaceEnabled(this, b);
                    toast(b ? "英文单词后补全空格已开启" : "英文单词后补全空格已关闭");
                    return Unit.INSTANCE;
                });
    }

    /** 关于页状态同步（深浅色 / 版本 / logo / 工作室图标），初始与换肤时调用。 */
    private void syncAboutState() {
        if (aboutState == null) return;
        aboutState.setDark(darkMode);
        aboutState.setAppColorIndex(prefsColorApp());
        aboutState.setVersion(appVersion());
        aboutState.setLogo(AppIcon.logo(this, darkMode));
        // 2026-12-13 作者卡头像（客户提供资源，设计稿 349-172）
        aboutState.setAvatar(getDrawable(R.drawable.ic_author_avatar));
        aboutState.setStudio(getDrawable(darkMode
                ? R.drawable.ic_studio_dark : R.drawable.ic_studio));
    }

    // ---------- 关于软件页交互（2026-12-13 自 AboutActivity 移植） ----------

    /** 「出品工作室」长按 5 秒 → 进入开发调试页（仅 Gradle 链包含，反射跳转）。 */
    private void onStudioLongPress() {
        try {
            Class<?> cls = Class.forName("com.jhf.jiehuafa.debug.DebugActivity");
            startActivity(new Intent(this, cls));
        } catch (ClassNotFoundException e) {
            Toast.makeText(this, "开发调试页仅 Gradle 构建包含", Toast.LENGTH_SHORT).show();
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    /** 加入 QQ 群：装了 QQ 直接跳 QQ 内加群页，否则用系统浏览器打开群链接。 */
    private void openQqGroup() {
        if (isQqInstalled()) {
            String encoded = android.net.Uri.encode(QQ_GROUP_URL, "UTF-8");
            Intent deep = new Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("mqqopensdkapi://bizAgent/qm/qr?url=" + encoded));
            deep.setPackage(QQ_PACKAGE);
            if (tryStart(deep)) return;
            Intent https = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(QQ_GROUP_URL));
            https.setPackage(QQ_PACKAGE);
            if (tryStart(https)) return;
        }
        openInBrowser(QQ_GROUP_URL);
    }

    /** 系统浏览器打开链接（ACTION_VIEW + BROWSABLE，只命中浏览器类应用）。 */
    private void openInBrowser(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(i);
        } catch (Throwable e) {
            Toast.makeText(this, "无法打开浏览器", Toast.LENGTH_SHORT).show();
        }
    }

    /** QQ 是否已安装（Android 11+ 依赖 Manifest 的 <queries> 包可见性声明）。 */
    private boolean isQqInstalled() {
        return UiStyle.isPackageInstalled(this, QQ_PACKAGE);
    }

    private boolean tryStart(Intent intent) {
        try {
            startActivity(intent);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** 圆润白卡背景（可指定圆角/颜色）。 */
    private SmoothDrawable roundWhiteCard(int radius) {
        return roundWhiteCard(radius, 0xFFFFFFFF);
    }

    private SmoothDrawable roundWhiteCard(int radius, int color) {
        SmoothDrawable g = new SmoothDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    /** 圆润卡片指向箭头颜色（设计稿实测：浅色 #B2B2B2、深色 #6D6D6D，比正文/值文字更弱）。 */
    private int roundArrowColor() {
        return darkMode ? 0xFF6D6D6D : 0xFFB2B2B2;
    }

    /**
     * 「点击唤起键盘」试用卡背景（Figma 129-1780）：2dp 青蓝横向渐变描边，
     * 外层 #2B73DB → #00B4E8 铺满、圆角 30，内层卡片色以 2dp 内缩、圆角 28。
     */
    private Drawable roundTrialBg(int innerColor) {
        SmoothDrawable border = new SmoothDrawable();
        border.setGradient(0xFF2B73DB, 0xFF00B4E8);
        border.setCornerRadius(dp(30));
        SmoothDrawable inner = new SmoothDrawable();
        inner.setColor(innerColor);
        inner.setCornerRadius(dp(28));
        LayerDrawable bg = new LayerDrawable(new Drawable[]{border, inner});
        int inset = dp(2);
        bg.setLayerInset(1, inset, inset, inset, inset);
        return bg;
    }

    /** 圆润首页组头：12sp #949FAB、左28、高27；不再用 ◤ 三角（设计稿是纯文字）。 */
    private LinearLayout roundGroupLabel(String title, int topMargin) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(12);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(darkMode ? 0xFF8A97A5 : 0xFF949FAB);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout box = new LinearLayout(this);
        box.addView(tv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(27)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(28), dp(topMargin), 0, 0);
        box.setLayoutParams(lp);
        sectionTexts.add(tv);
        return box;
    }

    /** 圆润首页行：17sp 标题 + 71 宽 15sp 右侧值（#9F9F9F）+ 12×6 箭头（可点）。 */
    private LinearLayout roundRow(String label, TextView value, boolean arrow) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        // 箭头按设计稿绝对定位在行右内边距区，允许画出行边界
        r.setClipChildren(false);

        TextView text = new TextView(this);
        text.setText(label);
        text.setTextSize(17);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextColor(cText);
        r.addView(text, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        value.setTextSize(15);
        value.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        value.setTextColor(0xFF9F9F9F);
        value.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        r.addView(value, new LinearLayout.LayoutParams(dp(71),
                LinearLayout.LayoutParams.MATCH_PARENT));

        if (arrow) {
            ImageView iv = new ImageView(this);
            iv.setImageResource(R.drawable.ic_chevron_12);
            iv.setRotation(-90f);
            iv.setColorFilter(roundArrowColor());
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(12), dp(6));
            // 设计稿箭头 349..361（内容右缘 363），距值右缘 8、距内容右缘 2
            ivLp.setMargins(dp(8), 0, dp(2), 0);
            r.addView(iv, ivLp);
        }
        return r;
    }

    private TextView valueText() {
        TextView tv = new TextView(this);
        tv.setText("");
        return tv;
    }

    /** Compose 首页叠层。气泡浮层与操作引导均已迁为 Miuix 玻璃组件。 */
    private void buildOverlays() {
        wrap = new FrameLayout(this);
        wrap.addView(composeHome, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        applyEdgeToEdgeInsets();
        setContentView(wrap);
        restyleAll();
    }

    /**
     * targetSdk 36 在 Android 15+ 强制 edge-to-edge（2026-12-08）：
     * 页面铺满全屏后自行让出状态栏与导航栏高度，系统栏区域由 wrap 背景色铺满，视觉与旧版一致；
     * Android 14 及以下仍由系统自动 inset，保持原样。
     */
    private void applyEdgeToEdgeInsets() {
        if (Build.VERSION.SDK_INT < 35) return;
        // Compose Scaffold/TopAppBar 自行让出状态栏/导航栏 insets（defaultWindowInsetsPadding），
        // wrap 背景只负责铺满系统栏区域，颜色与 Miuix 页面背景一致（restyleAll 刷新）。
        wrap.setBackgroundColor(MainSettingsScreenKt.mainBackgroundColor(this, darkMode));
    }

    /** 取安装包版本号（关于软件行右侧、关于页都用实际版本，避免写死）。 */
    private String appVersion() {
        String v = UiStyle.appVersion(this);
        if (v != null && !v.isEmpty()) return v;
        return "0.0.1";
    }

    /** 是否还有正在显示的模态浮层（现仅 Compose 玻璃引导弹窗）。 */
    private boolean hasVisiblePicker() {
        return uiState != null && uiState.getGuideVisible();
    }

    /** 操作引导等全局遮罩显示/收起时，同步系统栏压暗（2026-11-03）。 */
    void onModalOverlayVisibility(boolean visible) {
        if (visible) dimSystemBars();
        else if (!hasVisiblePicker()) restoreSystemBars();
    }

    /** 主题色偏暗用白字，偏亮用深字。 */
    private static int onAccent(int accent) {
        double l = 0.299 * Color.red(accent) + 0.587 * Color.green(accent) + 0.114 * Color.blue(accent);
        return l < 160 ? 0xFFFFFFFF : 0xE6101418;
    }

    /** 系统当前是否深色。 */
    private boolean systemDark() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /** 当前深浅色模式下标：0 浅色、1 深色、2 跟随系统（2026-10-28）。 */
    private int modeIndex() {
        return followSystem ? 2 : (darkMode ? 1 : 0);
    }

    /** 圆润浮层下标（Figma 131-4550 顺序）：0 深色、1 浅色、2 跟随系统。 */
    private int roundModeIndex() {
        return followSystem ? 2 : (darkMode ? 0 : 1);
    }

    /**
     * 应用深浅色模式（Miuix 玻璃下拉浮层选中回调，下标同 ROUND_MODE_NAMES：0 深 / 1 浅 / 2 跟随）。
     * 取代旧 Java 气泡浮层 buildModePicker 的行点击逻辑：保存偏好 → 全局重刷 → 提示。
     */
    private void applyMode(int idx) {
        followSystem = idx == 2;
        darkMode = idx == 2 ? systemDark() : (idx == 0);
        savePrefs();
        toast(ROUND_MODE_NAMES[idx]);
        // 2026-12-13 闪退修复：选中瞬间玻璃气泡的离场动画仍在播放、浮层还在采样
        // pageBackdrop，立即刷新主题会与动画中的渲染状态冲突。延迟到离场动画
        // （约 300ms）播完后再 restyleAll；主题重建逻辑统一收口在 restyleAll 末尾。
        if (composeHome != null) composeHome.postDelayed(this::restyleAll, 450);
        else restyleAll();
    }

    /** 平板判定：最小宽度 ≥ 600dp（与输入法侧 JhfImeService.isTablet() 一致）。 */
    private boolean isTabletDevice() {
        return getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    private boolean isLandscapeNow() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    // ---------- 样式 ----------

    private void restyleColors() {
        if (darkMode) {
            // 深色（2026-11-07 客户要求）：底 #000000、卡 #242424、弱化字 #868686
            cBg = 0xFF000000;
            cCard = 0xFF242424;
            cText = 0xFFFFFFFF;
            cSub = 0xFF868686;
        } else {
            // 浅色按 Figma 129-1780：底 #F3F3F3、卡白
            cBg = 0xFFF3F3F3;
            cCard = 0xFFFFFFFF;
            cText = 0xFF000000;
            cSub = 0x66000000;
        }
    }

    /** 主题/深浅变化后统一刷新（避免重建 Activity 造成闪烁）。 */
    private void restyleAll() {
        // 2026-12-13 闪退修复：记录刷新前的 Compose 主题，深浅色变化时在末尾整树重建
        final boolean composeDarkBefore = uiState != null && uiState.getDark();
        // 2026-12-14 配色方案：应用配色变化同样走整树重建（新色板全新玻璃采样层）
        final int composeColorBefore = uiState != null ? uiState.getAppColorIndex() : 0;
        // 2026-12-15 兼容性壁纸取色开关会改变莫奈种子来源（官方 dynamic color ↔ 静态取色），
        // 莫奈方案下色板随之变化，故一并纳入整树重建判据。
        final boolean composeCompatBefore =
                com.jhf.jiehuafa.ui.ColorSchemePrefs.compatEnabled(this);
        // 「自动」主题的颜色来自系统壁纸，必须在算 accent 之前重新解析：
        // 否则换过壁纸、或从后台回到前台时（只走 onResume）拿到的还是进程启动时的旧色，
        // 表现就是客户反馈的「壁纸取色没生效」。
        ChemKeyboardView.resolveAutoColors(this);
        int accent = ChemKeyboardView.themeColor(themeId);
        restyleColors();
        // 桌面图标同步跟随深浅色（2026-11-07）：状态已正确时内部直接返回，不会反复刷新桌面
        // 【隔离包A 2026-12-13】临时禁用：排查「切换深浅色闪退」是否为 alias 切换杀进程
        // AppIcon.syncLauncher(this, darkMode);
        // 阶段3 第一步：同步 Compose 首页状态（静态设置区由 Miuix 渲染）
        if (uiState != null) {
            uiState.setDark(darkMode);
            uiState.setHaptic(haptic);
            uiState.setModeName(MODE_NAMES[modeIndex()]);
            uiState.setModeIndex(roundModeIndex());
            uiState.setLogo(buildLogo());
        uiState.setNavGlass(glassNav);
        uiState.setAppColorIndex(prefsColorApp());
            syncAboutState();
        }
        if (scroll != null) scroll.setBackgroundColor(cBg);

        // 状态栏与页面背景同色；页面背景改取 Miuix 默认背景，与 Compose 页面一致
        int pageBg = MainSettingsScreenKt.mainBackgroundColor(this, darkMode);
        UiStyle.setSystemBarColors(getWindow(), pageBg, pageBg);
        if (wrap != null && Build.VERSION.SDK_INT >= 35) wrap.setBackgroundColor(pageBg);
        applyStatusBarIcons();
        // 导航栏同样跟随页面底色（2026-11-01 沉浸式），避免底部出现系统黑条
        applyNavigationBar();
        for (TextView t : sectionTexts) t.setTextColor(cText);
        // 品牌标题也要跟着刷新：它是唯一「漏刷就整条消失」的控件
        // （浅色卡上是黑字，深色卡上是白字；切完不刷新就变成同色）。
        if (brandTitle != null) brandTitle.setTextColor(cText);
        if (brandSub != null) brandSub.setTextColor(cText);
        if (headIcon != null) {
            headIcon.setImageDrawable(buildLogo());
            // 描边色随深浅色刷新（浅 #E7E7E7 / 深 #242424），不重建 View 避免闪烁
            AppIcon.stroke(headIcon, 62, darkMode);
        }

        // ---- 圆润首页（Figma 129-1780 2026-10-31 版）：白卡圆角 22、行文字 17sp、蓝色强调 ----
        int blue = UiStyle.ACCENT;
        int valueColor = darkMode ? 0xFF868686 : 0xFF9F9F9F;
        int sectionColor = 0xFF949FAB;      // 深色设计稿组头仍为 #949FAB
        // 组头「应用信息 / 通用 / 键盘试用输入框」是 12sp #949FAB，不能用正文色
        for (TextView t : sectionTexts) t.setTextColor(sectionColor);
        if (roundHeadCard != null) {
            // 2026-11-07 去掉 logo 白卡：图标自带圆角，卡底留空才没有一圈白边
            roundHeadCard.setBackground(null);
        }
        if (roundBrandTitle != null) roundBrandTitle.setTextColor(cText);
        if (roundBrandSub != null) roundBrandSub.setTextColor(darkMode ? 0xCCFFFFFF : 0xFF091F26);
        if (roundAboutCard != null) {
            roundAboutCard.setBackground(rounded(cCard, dp(22)));
            // 标签与箭头随深浅色刷新：漏刷时黑卡上是黑字，整行「关于软件」会消失
            for (int i = 0; i < roundAboutCard.getChildCount(); i++) {
                View v = roundAboutCard.getChildAt(i);
                if (v instanceof TextView) ((TextView) v).setTextColor(cText);
                if (v instanceof ImageView) ((ImageView) v).setColorFilter(roundArrowColor());
            }
        }
        if (roundAboutValue != null) roundAboutValue.setTextColor(valueColor);
        if (roundTemplateCard != null) {
            // 2026-12-12：模板入口卡之前是局部变量、restyleAll 漏刷，深色下仍是白卡+硬编码灰字
            roundTemplateCard.setBackground(rounded(cCard, dp(22)));
            for (int i = 0; i < roundTemplateCard.getChildCount(); i++) {
                View v = roundTemplateCard.getChildAt(i);
                if (v instanceof TextView) ((TextView) v).setTextColor(cText);
                if (v instanceof ImageView) ((ImageView) v).setColorFilter(roundArrowColor());
            }
        }
        if (roundTemplateValue != null) roundTemplateValue.setTextColor(valueColor);
        if (roundAppearCard != null) {
            roundAppearCard.setBackground(rounded(cCard, dp(22)));
            for (int i = 0; i < roundAppearCard.getChildCount(); i++) {
                View row = roundAppearCard.getChildAt(i);
                if (row instanceof LinearLayout) {
                    TextView label = (TextView) ((LinearLayout) row).getChildAt(0);
                    label.setTextColor(cText);
                    for (int j = 1; j < ((LinearLayout) row).getChildCount(); j++) {
                        View v = ((LinearLayout) row).getChildAt(j);
                        if (v instanceof ImageView) ((ImageView) v).setColorFilter(roundArrowColor());
                        // 右侧值文字用设计稿弱化色 #9F9F9F
                        if (v instanceof TextView) ((TextView) v).setTextColor(valueColor);
                    }
                }
            }
        }
        if (roundModeValue != null) {
            roundModeValue.setText("切换");     // 设计稿行1 右侧固定文案
            roundModeValue.setTextColor(valueColor);
        }
        if (roundHapticSwitch != null) {
            roundHapticSwitch.setStyle(blue, darkMode);
            roundHapticSwitch.setChecked(haptic);
        }
        if (roundTrialCard != null) {
            roundTrialCard.setBackground(roundTrialBg(cCard));
            for (int i = 0; i < roundTrialCard.getChildCount(); i++) {
                View v = roundTrialCard.getChildAt(i);
                if (v instanceof TextView) ((TextView) v).setTextColor(cText);
                if (v instanceof ImageView) ((ImageView) v).setColorFilter(roundArrowColor());
            }
        }

        if (themeBar != null) {
            themeBar.setBackground(filled(accent, 0));
            themeBarLabel.setTextColor(Color.WHITE);
            themeBarValue.setTextColor(Color.WHITE);
            themeBarValue.setBackground(ring(Color.WHITE, 0));
            themeBarValue.setText(themeFormula());
        }

        if (aboutBtn != null) stylePill(aboutBtn, "关于", cCard, accent, accent);
        // 深浅色卡右侧改成与主题条同款 78×33 带边框值框（2026-10-28）
        if (modeValue != null) {
            modeValue.setText(MODE_NAMES[modeIndex()]);
            modeValue.setTextColor(accent);
            modeValue.setBackground(ring(accent, 0));
        }
        if (modeLabel != null) {
            modeLabel.setText("深浅色模式");
            modeLabel.setTextColor(cText);
        }

        if (headCard != null) headCard.setBackground(rounded(cCard, 0));
        if (modeCard != null) modeCard.setBackground(rounded(cCard, 0));
        if (hapticCard != null) {
            hapticCard.setBackground(rounded(cCard, 0));
            hapticLabel.setTextColor(cText);
            hapticSwitch.setStyle(accent, darkMode);
            hapticSwitch.setChecked(haptic);
        }
        if (kbLayoutCard != null) {
            kbLayoutCard.setBackground(rounded(cCard, 0));
            kbLayoutTitle.setTextColor(cText);
            // 值框与主题条/深浅色卡一致：主题色描边 + 主题色文字（2026-10-28）
            kbLayoutValue.setTextColor(accent);
            kbLayoutValue.setBackground(ring(accent, 0));
            kbLayoutValue.setText(ChemKeyboardView.LAYOUT_NAMES[kbLayout]);
        }
        // 操作引导两行完成态同步给 Compose 玻璃抽屉（2026-12-13 迁移）
        if (uiState != null) {
            uiState.setGuideEnabled(ImeStatusHelper.isEnabled(this));
            uiState.setGuideCurrent(ImeStatusHelper.isCurrent(this));
        }
        // 2026-12-13 闪退修复：深浅色变化会让 Miuix 玻璃组件（吸顶栏 / 下拉气泡 /
        // 引导弹窗）在增量重组中复用旧的采样层与渲染状态、混入新配色，触发无 Java
        // 堆栈的渲染层崩溃。改为清空 ComposeView 整树重挂：玻璃层全部全新创建，
        // 覆盖气泡动画中切换（applyMode 延迟）、跟随系统（onConfigurationChanged）、
        // 回前台（onResume）等全部主题切换路径。
        if (uiState != null && composeHome != null
                && (composeDarkBefore != darkMode || composeColorBefore != uiState.getAppColorIndex()
                    || composeCompatBefore
                        != com.jhf.jiehuafa.ui.ColorSchemePrefs.compatEnabled(this))) {
            try {
                composeHome.disposeComposition();
                mountHomeCompose();
            } catch (Throwable e) {
                ErrorActivity.launch(this, e);
            }
        }
    }

    /** 浅色背景用深色状态栏图标，深色背景用浅色图标（2026-12-08 改走 UiStyle/WindowInsetsController）。 */
    private void applyStatusBarIcons() {
        try {
            UiStyle.setSystemBarIcons(getWindow(), !darkMode, !darkMode);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 导航栏沉浸式（2026-11-01）：与页面底色同色，按深浅色切换图标明暗；
     * Android 9+ 去掉分隔线，Android 10+ 关闭系统「强制对比度」遮罩（那层黑纱就是底部的黑条）。
     */
    private void applyNavigationBar() {
        try {
            // API 35+ 已废弃系统栏配色，改由 wrap 背景铺满系统栏区域（见 buildOverlays 的 inset 处理）
            UiStyle.setSystemBarColors(getWindow(), cBg, cBg);
            UiStyle.setSystemBarIcons(getWindow(), !darkMode, !darkMode);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 浮层出现时系统栏跟着压暗（2026-11-03）：与遮罩同 50% 黑，
     * 并把状态栏/导航栏图标改为白色，避免顶部和底部留下两条没变色的带子。
     */
    private void dimSystemBars() {
        try {
            int dim = blendColor(cBg, 0xFF000000, 0.5f);
            // API 35+ 配色无效：浮层遮罩本身铺满全屏，状态栏区域会随遮罩一起压暗，这里只切图标为白色
            UiStyle.setSystemBarColors(getWindow(), dim, dim);
            UiStyle.setSystemBarIcons(getWindow(), false, false);
        } catch (Throwable ignored) {
        }
        refreshBackCallback();
    }

    /** 浮层全部关闭后恢复沉浸式系统栏。 */
    private void restoreSystemBars() {
        try {
            UiStyle.setSystemBarColors(getWindow(), cBg, cBg);
        } catch (Throwable ignored) {
        }
        applyStatusBarIcons();
        applyNavigationBar();
        refreshBackCallback();
    }

    /** 两个不透明颜色按 k (0..1) 混合。 */
    private static int blendColor(int from, int to, float k) {
        int a = (int) (Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * k);
        int r = (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * k);
        int g = (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * k);
        int b = (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * k);
        return Color.argb(a, r, g, b);
    }

    private String themeFormula() {
        return labelOf(themeId);
    }

    private static String labelOf(String id) {
        for (int i = 0; i < THEME_IDS.length; i++) {
            if (THEME_IDS[i].equals(id)) return THEME_NAMES[i];
        }
        return "CuCl₂";
    }

    private void loadPrefs() {
        SharedPreferences p = getSharedPreferences("jhf_settings", MODE_PRIVATE);
        themeId = p.getString("theme", "cucl2");
        followSystem = p.getBoolean("follow", false);
        darkMode = followSystem ? systemDark() : p.getBoolean("dark", false);
        haptic = p.getBoolean("haptic", true);
        glassNav = p.getBoolean("glass_nav", true);
        englishSpace = p.getBoolean("english_space_after_word", false);
        kbLayout = p.getInt("kb_layout", ChemKeyboardView.LAYOUT_FULL);
        kbMode = p.getInt("kb_mode", ChemKeyboardView.MODE_CHEM);
        // 手机不给手动选布局：横屏自动悬浮、竖屏自动平铺（2026-10-28）
        if (!isTabletDevice()) {
            kbLayout = isLandscapeNow()
                    ? ChemKeyboardView.LAYOUT_FLOAT : ChemKeyboardView.LAYOUT_FULL;
        }
    }

    private void savePrefs() {
        SharedPreferences p = getSharedPreferences("jhf_settings", MODE_PRIVATE);
        p.edit().putString("theme", themeId)
                .putBoolean("dark", darkMode)
                .putBoolean("follow", followSystem)
                .putBoolean("haptic", haptic)
                .putBoolean("glass_nav", glassNav)
                .putBoolean("english_space_after_word", englishSpace)
                .putInt("kb_layout", kbLayout)
                .apply();
    }

    /** 应用配色方案下标（jhf_settings color_app，2026-12-14 配色方案，夹取 0-8）。 */
    private int prefsColorApp() {
        int v = getSharedPreferences("jhf_settings", MODE_PRIVATE).getInt("color_app", 0);
        return Math.max(0, Math.min(8, v));
    }

    /** 跟随系统时，系统深浅色一变就刷新；手机旋转后自动布局也要重算（2026-10-28）。 */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        boolean changed = false;
        if (followSystem) {
            darkMode = systemDark();
            changed = true;
        }
        if (!isTabletDevice()) {
            int mode = isLandscapeNow()
                    ? ChemKeyboardView.LAYOUT_FLOAT : ChemKeyboardView.LAYOUT_FULL;
            if (mode != kbLayout) {
                kbLayout = mode;
                changed = true;
            }
        }
        if (changed) restyleAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            loadPrefs();
            restyleAll();
            refreshGuide();
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    /**
     * 系统输入法选择器是 Dialog，选完之后不会触发 onResume，
     * 所以窗口重新获得焦点时再判一次，引导面板才能自己关掉（客户意见 5）。
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) refreshGuide();
    }

    /**
     * 返回键（2026-12-08）：API 33+ 改走 OnBackInvokedCallback，低版本仍由 onBackPressed 承接。
     * 统一入口 handleBack()：有浮层先关浮层，没有浮层再退出页面。
     */
    @Override
    @android.annotation.SuppressLint({"MissingSuperCall", "GestureBackNavigation"})
    // 不调 super：handleBack() 自己决定关浮层还是退出，交给 super 会重复 finish。
    // 手势返回不派发到 onBackPressed，但 API 33+ 已注册 OnBackInvokedCallback（refreshBackCallback），
    // 本方法只作为低版本兜底，故无需迁移 OnBackPressedDispatcher。
    public void onBackPressed() {
        handleBack();
    }

    /**
     * 返回回调策略（2026-12-13 简化）：三套 Java 气泡浮层已删除，跟手预览机制随之退役；
     * 玻璃引导弹窗 / 深浅色玻璃下拉由 Compose NavigationBackHandler 自行消费返回。
     * Java 侧不再注册任何回调，把返回交还系统，由系统播放原生页面退出预览；
     * API 33 以下仍由 onBackPressed → handleBack 兜底。
     */
    private void refreshBackCallback() {
        if (Build.VERSION.SDK_INT < 33) return;
        if (backCallback != null) {
            getOnBackInvokedDispatcher()
                    .unregisterOnBackInvokedCallback((OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
    }

    private void handleBack() {
        // 操作引导盖在最上层，返回先收起引导，再处理浮层与页面（2026-12-13 迁移为 Compose 状态）。
        // API 33+ 玻璃抽屉由 NavigationBackHandler 自行消费返回；这里是低版本兜底
        // （无 OnBackInvokedDefaultInput 桥接时返回会落到 onBackPressed）。
        if (uiState != null && uiState.getGuideVisible()) {
            uiState.setGuideVisible(false);
            onModalOverlayVisibility(false);
            return;
        }
        finish();
    }

    /** 未启用 / 未切换到本输入法时自动弹出操作引导（已就绪则不再打扰）。 */
    private void refreshGuide() {
        if (uiState == null) return;
        // 完成态先同步（抽屉打开状态下从系统设置返回时也要刷新两行状态）
        uiState.setGuideEnabled(ImeStatusHelper.isEnabled(this));
        uiState.setGuideCurrent(ImeStatusHelper.isCurrent(this));
        boolean ready = ImeStatusHelper.isReady(this);
        if (ready) {
            if (uiState.getGuideVisible()) {
                uiState.setGuideVisible(false);
                // 系统栏压暗在抽屉离场动画结束后由 onGuideDismissed 回调恢复
            }
        } else if (!uiState.getGuideVisible()) {
            uiState.setGuideVisible(true);
            onModalOverlayVisibility(true);
        }
    }

    /** 引导第二行「切换到」：优先弹系统输入法选择器；未启用时选择器里没有本输入法，改跳设置页。 */
    private void showGuideSwitch() {
        if (!ImeStatusHelper.isEnabled(this)) {
            try {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm == null) throw new IllegalStateException();
            imm.showInputMethodPicker();
        } catch (Throwable e) {
            try {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Throwable ignored) {
            }
        }
    }

    // ---------- 控件工厂 ----------

    private void stylePill(TextView tv, String text, int bg, int stroke, int textColor) {
        tv.setText(text);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(0);
        if (stroke != 0) g.setStroke((int) (1.3f * getResources().getDisplayMetrics().density), stroke);
        tv.setBackground(g);
        tv.setTextColor(textColor);
    }

    private SmoothDrawable filled(int color, float radius) {
        SmoothDrawable g = new SmoothDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private SmoothDrawable ring(int color, float radius) {
        SmoothDrawable g = new SmoothDrawable();
        g.setColor(Color.TRANSPARENT);
        g.setCornerRadius(radius);
        g.setStroke((int) (1.3f * getResources().getDisplayMetrics().density), color);
        return g;
    }

    private SmoothDrawable rounded(int color, float radius) {
        SmoothDrawable g = new SmoothDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    /**
     * 顶栏 logo：2026-11-07 起直接用新的应用图标（drawable/ic_app_logo，四角圆角 26%），
     * 不再拆「字层 + 勾层」两层。
     * 2026-11-07 深色模式改用 ic_app_logo_dark（图标-1.png），浅色恢复默认图标；
     * 取不到深色图时 AppIcon 会自动回退默认图标。
     */
    private Drawable buildLogo() {
        return AppIcon.logo(this, darkMode);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /**
     * 「触感反馈」开关（2026-10-26 自绘；2026-10-28 按客户 Figma Frame 13 / Frame 14 重绘）：
     * 轨道 78×33 直角实心；关闭 #DDDDDD、开启主题色（设计稿 #05BEC1）。
     * 滑块 34×25 白色，距轨道左/右、上边各 3dp，带向下 2dp 的实心投影
     * （关闭 #ADADAD、开启取主题色的压暗色，设计稿 #009295）。
     * 滑块内标记：关闭为 13×13 黑色 1px 圆环，开启为 11dp 高黑色竖线，均居中。
     */
    private class SwitchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF track = new RectF();
        private final RectF knob = new RectF();
        /** G2 连续圆角的胶囊轨道（2026-11-03，Capsule）。 */
        private final Path roundPath = new Path();
        private final ArgbEvaluator argb = new ArgbEvaluator();
        private boolean checked;
        private int accent = 0xFF00C4D2;
        /** true = 圆润风格开关（Figma 129-1780：49×22 胶囊轨道 + 18×18 白色圆滑块）。 */
        private boolean round;
        private boolean dark;
        /* 2026-10-29 过渡动画：anim 为 0(关)→1(开) 的进度，滑块位置/配色/滑块内标记都按它插值 */
        private float anim = 0f;
        private boolean animInit;
        private ValueAnimator animator;

        SwitchView(Context ctx) {
            super(ctx);
        }

        void setChecked(boolean on) {
            if (checked == on) {
                if (!animInit) {
                    anim = on ? 1f : 0f;
                    animInit = true;
                }
                invalidate();
                return;
            }
            checked = on;
            if (!animInit) {           // 首次绑定直接落到目标态，不播动画
                animInit = true;
                anim = on ? 1f : 0f;
                invalidate();
                return;
            }
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(anim, on ? 1f : 0f);
            animator.setDuration(280);
            animator.setInterpolator(new android.view.animation.PathInterpolator(
                    0.16f, 0.84f, 0.22f, 1f));
            animator.addUpdateListener(a -> {
                anim = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        void setStyle(int accentColor, boolean darkModeNow) {
            accent = accentColor;
            dark = darkModeNow;
            invalidate();
        }

        /** 圆润开关形态（只在圆润首页创建时设置一次）。 */
        void setRound(boolean on) {
            round = on;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float p = anim;

            // 圆润（Figma 129-1780 / 177-1169）：50×28 胶囊轨道 + 22×22 圆滑块、内缩 3、无投影。
            // 深浅色设计稿的滑块都是纯白圆（深色稿 177-1169 实测轨道 #2E73F3、滑块 #FFFFFF），
            // 之前深色用了 #484848 滑块，与设计稿不符。
            if (round) {
                track.set(0, 0, w, h);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark
                        ? (Integer) argb.evaluate(p, 0xFF6E6E6E, accent)
                        : (Integer) argb.evaluate(p, 0xFFDDDDDD, accent));
                SmoothCorners.build(roundPath, track, h / 2f);
                c.drawPath(roundPath, paint);
                float kw = dp(22);
                float inset = dp(3);
                float left = inset + p * (w - 2 * inset - kw);
                paint.setColor(Color.WHITE);
                c.drawCircle(left + kw / 2f, h / 2f, kw / 2f, paint);
                return;
            }

            // 轨道：直角实心，关闭灰底 → 开启主题色（颜色按进度插值）
            track.set(0, 0, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((Integer) argb.evaluate(p, 0xFFDDDDDD, accent));
            c.drawRect(track, paint);

            // 滑块：34×25，左/右/上各留 3dp，位置从左侧滑到右侧
            float kw = dp(34);
            float kh = dp(25);
            float inset = dp(3);
            float left = inset + p * (w - 2 * inset - kw);
            float top = dp(3);
            knob.set(left, top, left + kw, top + kh);

            // 滑块投影：0 2px 0，关闭 #ADADAD，开启为压暗的主题色
            float shadowY = dp(2);
            paint.setColor((Integer) argb.evaluate(p, 0xFFADADAD, darken(accent, 0.78f)));
            c.drawRect(left, top + shadowY, left + kw, top + kh + shadowY, paint);

            paint.setColor(Color.WHITE);
            c.drawRect(knob, paint);

            // 滑块内标记：圆环 → 竖线，按进度交叉淡出淡入（黑色 1px）
            float cx = (knob.left + knob.right) / 2f;
            float cy = (knob.top + knob.bottom) / 2f;
            float stroke = dp(1);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(Color.BLACK);
            if (p < 0.98f) {
                paint.setAlpha((int) (255 * (1f - p)));
                c.drawCircle(cx, cy, dp(13) / 2f * (0.55f + 0.45f * (1f - p)), paint);
            }
            if (p > 0.02f) {
                paint.setAlpha((int) (255 * p));
                float half = dp(11) / 2f * p;
                c.drawLine(cx, cy - half, cx, cy + half, paint);
            }
            paint.setAlpha(255);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    /** 取主题色的压暗变体（阴影用，0.78 倍即设计稿 #05BEC1 → #009295 的比例）。 */
    private static int darken(int color, float factor) {
        return Color.rgb((int) (Color.red(color) * factor),
                (int) (Color.green(color) * factor),
                (int) (Color.blue(color) * factor));
    }

    @Override
    protected void onDestroy() {
        if (wallpaperReceiver != null) {
            try {
                unregisterReceiver(wallpaperReceiver);
            } catch (Throwable ignored) {
            }
            wallpaperReceiver = null;
        }
        super.onDestroy();
    }
}
