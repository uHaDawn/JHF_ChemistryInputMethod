# 接化发 R8 规则（2026-12-08 开启压缩后新增）
# 界面全部由代码直接构造，没有 XML 布局里的自定义 View；
# Manifest 中的 Application/Activity/Service/Receiver 由 AGP 默认规则自动保留。
# 这里只保留可能被系统按类名反射加载的入口，避免以后新增组件被裁掉。

-keep class com.jhf.jiehuafa.JhfApp { *; }
-keep class com.jhf.jiehuafa.ime.JhfImeService { *; }

# 原生库入口由 System.loadLibrary 加载，类名与方法签名保持稳定
-keep class com.kingzcheung.xime.rime.** { *; }
