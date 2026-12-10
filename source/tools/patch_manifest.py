# 为手工构建链（build.cmd）生成带 package/版本属性的临时 Manifest。
# 版本号唯一来源：app/build.gradle（2026-12-08 收敛，源 Manifest 不再重复写版本）。
# 输出两行 VERSION_CODE=/VERSION_NAME= 供 build.cmd 的 for /f 读取。
import os
import re
import sys

src, dst = sys.argv[1], sys.argv[2]
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
gradle_text = open(os.path.join(root, "app", "build.gradle"), encoding="utf-8").read()
version_code = re.search(r"versionCode\s+(\d+)", gradle_text).group(1)
version_name = re.search(r'versionName\s+"([^"]+)"', gradle_text).group(1)

text = open(src, encoding="utf-8").read()
# 先剥掉源清单里可能残留的 package / 版本属性，保证脚本重复执行也不会出现重复属性
text = re.sub(r'\s+package="[^"]*"', "", text)
text = re.sub(r'\s+android:versionCode="[^"]*"', "", text)
text = re.sub(r'\s+android:versionName="[^"]*"', "", text)
text = re.sub(
    r"<manifest\s+",
    '<manifest package="com.jhf.jiehuafa" android:versionCode="%s" android:versionName="%s" '
    % (version_code, version_name),
    text,
    count=1,
)
open(dst, "w", encoding="utf-8").write(text)
print("VERSION_CODE=%s" % version_code)
print("VERSION_NAME=%s" % version_name)
