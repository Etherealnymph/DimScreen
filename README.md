# DimScreen

[下载 1.1.3 APK](release/DimScreen-1.1.3.apk)　·　Android 10 及以上　·　`com.etherealnymph.dim.next`

使用主界面按钮、系统快捷设置、桌面快捷方式或悬浮球熄屏。仅手动检查与下载更新时需要网络。

DimScreen locks the display through a system accessibility action or device administration. Choose the control that fits your workflow.

在「设置」中点「检查更新」。若当前版本还没有该按钮，先下载安装上方的 APK 覆盖升级。业务数据保存在本机，锁屏操作无需联网。手动检查时读取 [更新清单](release/update.json)，选下载后校验大小、SHA-256、包名、签名及版本号，再交给系统确认。也可以在更新页选本地 APK。首次安装更新可能需要在系统设置中允许此来源安装应用。请勿卸载旧版。更新不上传个人数据。

Updates are optional. Use **Check for updates** in settings to download or select a newer, same-signed APK. Confirm installation in Android to keep existing data.

沿用上一版的应用 ID 和签名，可覆盖升级。无 .next 后缀的早期版本仍为独立应用，数据和授权彼此独立。

<p>
  <img src="preview/day.webp" width="260" alt="日间界面">
  <img src="preview/night.webp" width="260" alt="夜间界面">
</p>

*Android 14 模拟器截图。*

## 设置与使用

首次打开时选择一种锁屏方式，按系统提示授权。旧版已获授权时，仍需为「DimScreen」单独设置。

| 操作入口 | 使用方式 |
| --- | --- |
| 主界面 | 点击中央按钮 |
| 快捷设置 | 在控制中心添加「熄屏」磁贴 |
| 桌面 | 长按应用图标，选择「立即熄屏」 |
| 悬浮球 | 启用无障碍服务后打开悬浮球，可拖动到屏幕边缘 |

自动模式优先尝试系统无障碍锁屏操作。若服务未连接且设备管理员已启用，可回退到管理员锁屏。管理员只申请 `force-lock` 策略。卸载前请先在系统设置里停用已开启的设备管理员，并关闭不再使用的无障碍服务。

## 1.1.3 的变化（2026-12-26）

增加手动更新、在本机选择 APK 和系统安装确认。检查版本不会自动下载或安装。

## 1.1.2 的变化（2026-12-26）

显示设置列出安装包版本号、该版更新日期和作者主页入口。版本信息来自已安装的应用，日期来自 `res/values/release.xml` 中的发布记录。自定义版本与记录不符时，日期显示为待确认。

## 1.1.1 的变化

主界面改为静止的矢量按钮和按压反馈，移除了空闲时持续刷新的动画。悬浮球在屏幕尺寸变化时重新计算边界。右上角设置面板支持更大的文字与小屏滚动。

## 显示设置

主题可选跟随系统、日间和夜间。字号支持跟随系统、90%、115% 和 130%。默认窗口大小可选自适应或 360、480、720 dp 的内容宽度上限，小屏和分屏会按可用空间缩小。选择会保存在本机。

## 在 Windows 构建

需要 JDK 17、Android SDK Platform 34 和 Build-Tools 34.0.0。可在 Android Studio 打开项目，或使用 PowerShell 脚本。脚本使用 AAPT2、javac、R8、zipalign 和 apksigner，输出 `dist/DimScreen-1.1.1.apk`。

```powershell
.\build-apk.ps1 -JdkPath $env:JAVA_HOME -SdkPath $env:ANDROID_HOME
```

签名密钥别名为 `dim`。可使用 `APK_KEYSTORE_PATH` 指定密钥库，口令从 `APK_KEYSTORE_PASSWORD` 读取。默认路径是 `%LOCALAPPDATA%\Guanlan\AndroidSigning\DimScreen\next.p12`。脚本也能读取同目录中由当前 Windows 用户通过 DPAPI 保护的 `password.dpapi`。请在仓库外保管签名文件，后续更新须沿用同一私钥。

## 许可

仅供个人学习与自用。


作者 [Etherealnymph](https://etherealnymph.github.io/web-projects/index.html)。在显示设置中轻点作者按钮即可打开主页。
