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
 */
package com.jhf.jiehuafa;

import androidx.activity.ComponentActivity;
import androidx.activity.ComponentActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.jhf.jiehuafa.ui.AboutScreenKt;

/**
 * 关于软件页（Figma 设计稿 402 宽）：底色 #E4E4E4、内边距 47/23，返回箭头 20×10 →
 * 关于软件 24sp Medium → logo 白卡 99×98 圆角 25 → 软件信息组头 15sp → 版本卡 →
 * 作者信息组头 → 作者卡 356×116 圆角 16（18sp 双行 + 16sp #00000033 值 + HAGO logo 86×15）。
 *
 * 修改日志：
 *   2026-10-31 新增圆润风格版面（Figma 130-4004）：返回由描边按钮改为 20×10 旋转箭头，
 *              标题 24sp Medium，logo 白卡 99×98 圆角 25，组头 15sp Medium 左 32，
 *              作者卡圆角 16 内边距 22/16/22/21，并在「软件信息」下方的设计稿留白处
 *              补一张 56 高圆角 16 的版本卡（设计稿未画出，但版本号必须可见）。
 *              卡片宽度随屏宽自适应（左右 23 边距）。
 *   2026-10-31 按新版 Figma 130-4004 一比一重排圆润版面：底色 #F3F3F3、左右边距 12、
 *              返回 20×10 左 6、标题 32sp Medium（上 24 左 11 高 34）；
 *              软件卡 378×208 圆角 22（logo 盒 70×70 + 53×45 图 + 描边 #E7E7E7，
 *              名称 17sp / 版本 14sp #9D9D9D，两行链接值 15sp #9F9F9F、箭头 12×6）；
 *              作者组头 12sp #949FAB（上 8 左 17），作者卡 378×117 圆角 22
 *              （左列 17sp 行距 35，右列「哈潚」15sp + HAGO 盒 76×27 圆角 6）。
 *              强调色随 UiStyle.ACCENT 改为 #2E73F3。
 *   2026-10-31 深色圆润按 Figma 177-1311：底色 #252525、卡片 #373737、组头 #949FAB、
 *              版本 #9D9D9D、右值/作者名 #868686、logo 盒白底白描边（图用深色版）、
 *              HAGO 盒 #373737 + 描边 #3D3D3D。
 *   2026-10-31 圆润版面修复与文案：返回箭头 20×10 旋转 90° 后视觉盒为 10×20，
 *              上半截（约 5dp）落到根布局上内边距区域，被默认 clipToPadding 裁掉，
 *              改为 root.setClipToPadding(false) 让箭头完整显示（布局坐标不变）；
 *              作者卡左列第二行文案「界面风格」改为「出品工作室」。
 *   2026-10-31 「软件交流群」「应用文档」两行接入真实跳转：交流群点击时若已安装 QQ，
 *              优先 mqqopensdkapi://bizAgent/qm/qr?url=<编码后的群链接> 拉起 QQ 加群页，
 *              失败再试 https 群链接限定 QQ 包，最后用系统浏览器 ACTION_VIEW 打开；
 *              应用文档用系统浏览器（ACTION_VIEW + CATEGORY_BROWSABLE）打开飞书手册。
 *              QQ 安装检测依赖 AndroidManifest 的 <queries> 包可见性声明（Android 11+）。
 *   2026-10-31 圆润版面箭头按设计稿重做：返回键改用 20×10 的 ic_back_arrow（旋转后视觉
 *              10×20，旧的 18×12 塞进 20×10 只能画出 15×10）；软件卡两行指向箭头改用
 *              12×6 的 ic_chevron_12（旋转后 6×12），颜色取设计稿实测值（浅 #B2B2B2 /
 *              深 #6D6D6D），返回键为浅 #5B5B5B / 深 #838383。
 *   2026-11-01 沉浸式适配：新增 applyImmersiveBars()，状态栏与导航栏都填页面底色，
 *              Android 9+ 去掉导航栏分隔线、Android 10+ 关闭强制对比度黑纱，底部不再有黑条。
 *   2026-11-01 按 Figma 209-60 / 212-72 补齐圆润版面：新增「许可与鸣谢」组头与三行
 *              许可卡（第三方许可清单 / 第三方组件 / 前往 GitHub），并加入滚动吸顶栏
 *              （168 高白渐变 + 44 白色圆钮返回 + 20sp 标题，随 scrollY 淡入）。
 *              三行分别打开 AboutSheet 的许可清单、组件清单和 GitHub 链接。
 *   2026-11-01 新增 AboutSheet：底部大弹层（Figma 209-105 / 209-144 / 209-185），
 *              iOS 风格上浮曲线 + 背景快照渐进模糊（API 31+ RenderEffect），
 *              许可证全文以二级页从右推入。
 *   2026-11-05 吸顶栏垂直对齐修复：标题盒原 top 10（中心 27），比 44 圆钮（top 12、中心 34）
 *              高 7dp，上滑后返回键与标题看起来错位；改为 top 17，与弹层 AboutSheet 的
 *              「文字盒中心 = 圆钮中心」基准一致（盒高 34 不变，Gravity.CENTER 保证任意字号居中）。
 *   2026-11-07 页面 logo 跟随深浅色：深色取 ic_app_logo_dark（图标-1.png），
 *              浅色取默认 ic_app_logo，统一走 AppIcon.logo()，取不到时自动回退默认图标。
 *   2026-11-07 深色配色调整（客户要求）：页面底色 #252525 → #000000，卡片 #373737 → #242424，
 *              吸顶栏渐变与返回圆钮同步；页面 logo 增加 1dp 灰色细描边（AppIcon.stroke）。
 *   2026-11-07 页面 logo 圆角改为 G2 连续曲率（SmoothCorners / Capsule 移植），
 *              描边改用 SmoothDrawable 的 G2 路径，浅色 #E7E7E7、深色 #242424。
 *   2026-11-09 作者卡与许可卡链接按客户要求拆开：整卡点击取消，改为右侧「哈潚」单独点击
 *              跳作者主页 https://github.com/uHaDawn；「出品工作室」右侧 HAGo 图标连续点击
 *              6 次进入界面模板页（首页入口已隐藏）；
 *              许可卡「前往 GitHub · 访问」跳项目仓库 https://github.com/uHaDawn/JHF_ChemistryInputMethod。
 *   2026-12-08 targetSdk 36 适配：系统栏改走 UiStyle，页面底色铺满系统栏区域；返回键改用
 *              OnBackInvokedCallback；版本号与包可见性读取统一走 UiStyle。
 *              返回预览：弹层打开时跟手下移预览；
 *              弹层关闭后注销返回回调，交还系统播放原生预测性返回动画。
 *   2026-12-10 返回键统一为 BackButtonView（与弹层共用同一组件）：删除页面顶部独立箭头，
 *              只保留吸顶栏槽位的一个 48dp 圆钮；未吸顶时圆底与阴影透明、仅显示箭头，
 *              吸顶过程中随滚动进度渐显，两个状态坐标完全一致（左 16dp、上 状态栏+12dp）。
 *   2026-12-10 吸顶栏改用分层渐变模糊，渐变遮罩实色区由 33.72% 缩短到 17.73%，
 *              并与弹层一致在顶部 55% 高度处结束，让模糊能露出来。
 *   2026-12-10 自定义 overscroll：拖出边界时内容与吸顶栏模糊同步平移，松手弹性回弹。
 *   2026-12-10 吸顶栏返回按钮内层图标改为完全不透明的纯黑/纯白。
 *   2026-12-13 清单弹层与网页弹层迁移为 Miuix 玻璃组件（AboutScreen 内 GlassBottomSheet 实现）：
 *              删除 AboutSheet / WebSheetDialog 调用、windowSnapshot 截图与 Java 侧弹层返回回调，
 *              返回键交还系统预测性返回，弹层打开时由 Compose 浮层自行拦截。
 *   2026-12-14 配色方案接线：aboutState 同步 appColorIndex（页面整套 Miuix 色板随所选
 *              方案）；页面底色改走 mainBackgroundColor(this, dark) 读所选方案 surface。
 */
public class AboutActivity extends ComponentActivity {

    /** QQ 群「接化发·软件交流群｜化学输入法」加群链接。 */
    private static final String QQ_GROUP_URL = "https://qm.qq.com/q/6qnVMKTrz2";
    /** 应用文档：接化发 · 化学输入法 用户使用手册。 */
    private static final String DOC_URL =
            "https://my.feishu.cn/docx/PHNfdxuEYoLYJpx0IXUcMurD6id?from=from_copylink";
    /** QQ Android 包名（加群深链与安装检测用）。 */
    private static final String QQ_PACKAGE = "com.tencent.mobileqq";
    /** 作者主页（作者信息卡右侧「哈潚」）。 */
    private static final String AUTHOR_URL = "https://github.com/uHaDawn";
    /** 项目仓库（许可与鸣谢卡「前往 GitHub · 访问」）。 */
    private static final String REPO_URL = "https://github.com/uHaDawn/JHF_ChemistryInputMethod";
    /** HAGo 工作室主页（「出品工作室」点击打开的网页弹层）。 */
    private static final String STUDIO_URL = "https://github.com/Yinqiu100102/HAGo-HTML";

    private int cBg;
    private boolean dark;
    /** 页面根（Compose 首页 + 弹层截图源）。 */
    private FrameLayout pageRoot;
    /** Miuix 关于页 Compose 视图与状态（2026-12-13 迁移）。 */
    private androidx.compose.ui.platform.ComposeView composeAbout;
    private com.jhf.jiehuafa.ui.AboutUiState aboutState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            SharedPreferences sp = getSharedPreferences("jhf_settings", MODE_PRIVATE);
            dark = sp.getBoolean("follow", false)
                    ? ((getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES)
                    : sp.getBoolean("dark", false);
            // 页面底色与首页 Miuix surface 对齐（随配色方案与深浅色两套），弹层截图兜底也用同色
            cBg = com.jhf.jiehuafa.ui.MainSettingsScreenKt.mainBackgroundColor(this, dark);
            // 状态栏与导航栏都与页面背景同色（2026-11-01 沉浸式），避免顶部/底部出现系统色带
            applyImmersiveBars();

            buildComposeUi();
        } catch (Throwable e) {
            ErrorActivity.launch(this, e);
        }
    }

    /**
     * 挂载 Miuix 玻璃关于页（2026-12-13 替代旧 Java 自绘 buildRoundUi）。
     * 页面结构与交互回调全部走 AboutScreen；清单弹层、网页弹层已迁为 AboutScreen 内的
     * GlassBottomSheet 玻璃浮层（2026-12-13）。QQ 深链、作者主页外链、HAGO 6 连击彩蛋仍由本 Activity 承担。
     */
    private void buildComposeUi() {
        aboutState = new com.jhf.jiehuafa.ui.AboutUiState();
        aboutState.setDark(dark);
        // 2026-12-14 配色方案：主题色板随所选方案（无色/莫奈/红橙黄绿青蓝紫）
        aboutState.setAppColorIndex(clampColorIdx(getSharedPreferences("jhf_settings", MODE_PRIVATE)
                .getInt("color_app", 0)));
        aboutState.setVersion(appVersion());
        aboutState.setLogo(AppIcon.logo(this, dark));
        // 2026-12-13 作者卡头像（客户提供资源，设计稿 349-172）
        aboutState.setAvatar(getDrawable(R.drawable.ic_author_avatar));
        aboutState.setStudio(getDrawable(dark ? R.drawable.ic_studio_dark : R.drawable.ic_studio));
        pageRoot = new FrameLayout(this);
        pageRoot.setBackgroundColor(cBg);
        pageRoot.setClipChildren(false);
        composeAbout = new androidx.compose.ui.platform.ComposeView(this);
        pageRoot.addView(composeAbout, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(pageRoot);
        AboutScreenKt.mountAbout(
                composeAbout, aboutState,
                () -> { openQqGroup(); return kotlin.Unit.INSTANCE; },
                () -> { aboutState.openWeb("应用文档", DOC_URL);
                        return kotlin.Unit.INSTANCE; },
                () -> { openInBrowser(AUTHOR_URL); return kotlin.Unit.INSTANCE; },
                () -> { onStudioTap(); return kotlin.Unit.INSTANCE; },
                () -> { onStudioLongPress(); return kotlin.Unit.INSTANCE; },
                () -> { aboutState.openList(ThirdParty.licenses(), "第三方许可清单");
                        return kotlin.Unit.INSTANCE; },
                () -> { aboutState.openList(ThirdParty.components(), "第三方组件");
                        return kotlin.Unit.INSTANCE; },
                () -> { aboutState.openWeb("GitHub", REPO_URL);
                        return kotlin.Unit.INSTANCE; });
    }

    /** 「出品工作室」点击 → 打开 HAGo 工作室网页弹层。 */
    private void onStudioTap() {
        aboutState.openWeb("HAGo Studio", STUDIO_URL);
    }

    /** 「出品工作室」长按 5 秒 → 进入开发调试页（Miuix 合并页，仅 Gradle 链包含，反射跳转）。 */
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

    /**
     * 沉浸式系统栏（2026-11-01）：状态栏与导航栏都填成页面底色，并按深浅色切换图标明暗；
     * Android 10+ 关闭导航栏「强制对比度」（系统会自己加一层半透明黑纱），避免底部黑条。
     */
    private void applyImmersiveBars() {
        try {
            // 状态栏透明 + 内容延伸到状态栏区域（2026-11-08）：窗口系统栏不再盖一条不透明色带，
            // 吸顶栏返回圆钮的柔和阴影可以完整绘制进状态栏区域，不会被截断；
            // 状态栏区域由页面自身绘制（状态栏底垫按吸顶栏同色渐变，见 addStickyHeader）。
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            // 2026-12-08：API 35+ 配色 API 失效，状态栏/导航栏由 pageRoot 背景铺满；
            // 低版本仍按原样上色，行为不变。
            UiStyle.setSystemBarColors(getWindow(), Color.TRANSPARENT, cBg);
            if (Build.VERSION.SDK_INT < 35) {
                View decor = getWindow().getDecorView();
                int flags = decor.getSystemUiVisibility();
                flags |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
                flags |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                decor.setSystemUiVisibility(flags);
            }
            UiStyle.setSystemBarIcons(getWindow(), !dark, !dark);
            // 刘海屏 / 挖孔屏：状态栏区域也按沉浸式铺满，避免顶部又被退回黑边。
            if (Build.VERSION.SDK_INT >= 28) {
                getWindow().getAttributes().layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
        } catch (Throwable ignored) {
        }
    }


    /** 方案下标夹取到合法范围（0-8）。 */
    private static int clampColorIdx(int v) {
        return Math.max(0, Math.min(8, v));
    }

    /** 取安装包版本号（与首页「关于软件」行一致，避免写死）。 */
    private String appVersion() {
        String v = UiStyle.appVersion(this);
        if (v != null && !v.isEmpty()) return v;
        return "0.0.1";
    }

    /** 加入 QQ 群：装了 QQ 就直接跳 QQ 内加群页，否则用系统浏览器打开群链接。 */
    private void openQqGroup() {
        if (isQqInstalled()) {
            // QQ 官方二维码加群深链：mqqopensdkapi://bizAgent/qm/qr?url=<编码后的群链接>
            String encoded = Uri.encode(QQ_GROUP_URL, "UTF-8");
            Intent deep = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("mqqopensdkapi://bizAgent/qm/qr?url=" + encoded));
            deep.setPackage(QQ_PACKAGE);
            if (tryStart(deep)) return;
            // 个别 QQ 版本不接自定义 scheme，只接管 http(s) 链接本身
            Intent https = new Intent(Intent.ACTION_VIEW, Uri.parse(QQ_GROUP_URL));
            https.setPackage(QQ_PACKAGE);
            if (tryStart(https)) return;
        }
        openInBrowser(QQ_GROUP_URL);
    }

    /** 系统浏览器打开链接（ACTION_VIEW + BROWSABLE，只命中浏览器类应用）。 */
    private void openInBrowser(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(i);
        } catch (Throwable e) {
            Toast.makeText(this, "无法打开浏览器", Toast.LENGTH_SHORT).show();
        }
    }

    /** QQ 是否已安装（Android 11+ 需要在 Manifest 声明 <queries> 才能查到）。 */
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
}
