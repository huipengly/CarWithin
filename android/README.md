# CarWithin Android

**简体中文** · [English](README.en.md) · [CarWithin 项目首页](../README.md)

CarWithin 在同一台 Android 手机上接收系统 CarLife 画面，支持手机预览、触控回传和 Wi-Fi Direct 仪表投屏。

## 下载与安装

从 [GitHub Releases](https://github.com/xmz28/CarWithin/releases) 下载带有 Android APK 附件的版本，在手机上打开 APK 并按系统提示安装。最低安装目标为 Android 8.0（API 26）。

同机 CarLife 需要本机车联组件提供 CarLife 服务端，支持以下两种方式（启动时自动识别，若同时存在则优先使用 OPPO Car+）：

- **OPPO Car+**：系统自带（`com.oplus.ocar`），无需额外安装，首版以此为测试环境。
- **独立版百度 CarLife+**（通用 Android 手机适配）：安装官方独立版「[百度 CarLife+](https://mobile.baidu.com/item?pid=1486333)」（包名 `com.baidu.carlife`，已实测 `v8.9.5`），无需 Root、无需 ADB、不依赖厂商车联框架。

**TODO：其他厂商定制版 CarLife+**：测试发现vivo(`com.baidu.carlife.vivo`)的版本无法拉起，会一直报错。其他手机、系统版本及车联组件版本仍需对应真机验证，待适配。

## 开始使用

1. 打开手机 Wi-Fi，让仪表进入其投屏或导航互联模式。
2. 【OPPO 用户可跳过】，非 OPPO 的其他 Android 手机，请先安装官方独立版 **百度 CarLife+**（`com.baidu.carlife`），手动打开一次并同意用户协议与必要权限。
3. 在 CarWithin 首页打开「当前输出」，选择仪表类型，扫描并连接自己的仪表。首次扫描按系统提示授予附近设备或位置权限。
4. 回首页确认卡片副标题已识别为「OPPO Car+」或「百度 CarLife+」，点「启动本机 CarLife」。
   - **OPPO Car+**：进入 Car+ 后可回 CarWithin 查看界面或切换全屏。
   - **百度 CarLife+**：CarWithin 会自动拉起百度 CarLife+，协商出画后尝试自动切回 CarWithin；停止后再次启动时，如本机端口仍在监听会直接热重连而不弹出 CarLife+ 界面。
   - 部分国产系统（例如 vivo OriginOS）首次拉起 CarLife+ 时，系统可能弹出「使用智能车载 / 使用其他车载」选择框，请选择**「使用其他车载」**；若系统拦截应用关联启动或后台切回前台，请按提示放行（或手动切回 CarWithin）。
5. 应用会向已连接的仪表发送画面，后续启动也会尝试重连上次成功连接的仪表。无画面时，从「当前输出」先测试动态测试图。使用结束后，在首页停止 CarLife。

「设置 → 画面帧率」可选 20、25 或 30 FPS，用于本机 CarLife 和九号 5 寸。实际帧率取决于手机和仪表。其他仪表沿用各自的投屏预设。

## 兼容性

| 设备或功能 | 验证范围 |
|---|---|
| OPPO PHB110，Android 16（OPPO Car+） | 已验证本机 CarLife 出画与触控 |
| 九号 KZ110 5 寸 | 已验证 OPPO 同机 CarLife 到仪表出画 |
| vivo X200 Pro mini + 百度 CarLife+（v8.9.5） | 已验证本机 CarLife 出画、触控回传、全屏切换与热重连 |
| Samsung Galaxy Z Flip4（SM-F7210）+ 百度 CarLife+（v8.9.5） | 已验证本机 CarLife 出画（仪表投屏待该机实测） |
| 极核 6.2 寸（经 极核 AE5i + vivo X200 Pro mini） | 已验证同机 CarLife 到仪表投屏出画 |
| 其他 Android 手机 + 百度 CarLife+（`com.baidu.carlife`） | 原理通用，不同 ROM 的后台与关联启动策略待对应机型验证 |
| 九号 7 寸、九号 4.3 寸 | 实验模式，待对应仪表验证 |
| 台铃 4.3 寸 | 已接入协议预设，待 CarWithin 真机验证 |

## 从源码构建

用 Android Studio 打开本目录。需要 JDK 21 和 Android SDK 37。首次构建由 Gradle Wrapper 下载对应版本和依赖。

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Linux 或 macOS 使用 ./gradlew，参数相同。Debug APK 位于 app/build/outputs/apk/debug/。正式发行包使用发布者自己的发行签名；应用版本和构建号定义在 app/build.gradle.kts。

Android 的「关于 → 检查更新」从仓库 Latest 读取 update.json。独立发布且不标记 Latest 的 Android 包请从 Releases 手动下载。

代码按仓库的 [AGPL-3.0](../LICENSE) 发布。复用模块和第三方文本见 [Android 第三方声明](THIRD_PARTY_NOTICES.md)。
