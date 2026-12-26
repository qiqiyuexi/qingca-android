# 轻擦 · Qingca

轻擦是一款离线安卓图片修复工具。使用手指标记要处理的区域，预览效果后再另存为 PNG。应用没有申请联网权限。

**[下载轻擦 2.0 APK](https://github.com/qiqiyuexi/qingca-android/releases/download/v2.0/Qingca-2.0.apk)** · [仓库内的安装包](./Qingca-2.0.apk) · [SHA-256 校验值](./SHA256SUMS)

## 使用方法

1. 在 Android 8.0 或更新版本上安装 APK，打开轻擦并选择 JPG、PNG 或 WebP 图片。
2. 双指放大，单指涂抹。日期和图标可以先试“浅色角标”，小字可选择“浅色细字”或“深色文字”。
3. 对于同尺寸、等间距重复的浅色图案，选择“平铺识别”，涂满其中完整的一组。预览时请检查其他匹配位置。
4. 从标准强度开始。按住对比查看原图，点“返回调整”可保留笔迹并切换到轻度或强力。
5. 点“应用修复”，再点“保存”。Android 10 及以上保存到 Pictures/Qingca，旧版本会弹出文件选择窗口。

## 局限

图片最长边超过 4096 像素或总像素超过 800 万时会缩小。复杂线条、低对比度文字和不规则平铺可能出现残影或误选。只处理有权编辑的图片。

## 源码与构建

- [安卓界面、选图与保存](app/src/main/java/app/qingca/offline/Main.java)
- [离线编辑器与修复算法](app/src/main/assets/index.html)

使用 JDK 17、Android SDK 35 和 Gradle 8.9。在仓库根目录运行 `gradle :app:assembleDebug`，调试安装包输出到 `app/build/outputs/apk/debug/`。调试签名与发布版不同，无法直接覆盖发布版。

发布的 APK 使用 Android SDK 命令行工具构建和签名。仓库不包含私钥。2.0 已检查签名并使用模拟笔迹测试，尚未完成安卓真机验证。
