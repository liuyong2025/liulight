#🌟小桔灯 - 多语言多控制模式记忆状态手电筒应用

一个简洁、高效、支持中英文切换的 Android 手电筒应用。
支持开启/暂停/闪烁三种模式，状态持久化，语言实时切换，滑动与按钮联动操作，可记忆恢复上次状态。

✅ 完全使用 原生 Java + AndroidX 开发
✅ 无第三方依赖（除zxing）
✅ 轻量级（APK < 11MB）
**界面及图标设计借助了AI创意，然后使用Photoshop设计，输出图片和图标；开发语言使用Java，代码编写借助了AI辅助，整合、调试、测试靠自己。**

#📱️功能特性
|功能|说明|
|:---|:---|
|手电筒模式|开启（常亮）、暂停（关闭）、闪烁（0.5s 间隔）|
|页面滑动切换模式|ViewPager2 支持左右滑动切换模式|
|底部按钮联动|点击按钮跳转对应页面并控制手电筒|
|语言实时切换|中文/英文，设置后立即生效，不重建当前页面|
|状态持久化|退出App后，再次打开自动恢复上次页面和灯状态|
|权限最小化|仅需CAMERA权限（用于控制闪光灯），通知(用于操作振动提示)|
#🖼️应用截图（示意图）
📁 截图存放于screenshots/ 目录

#🛠️ 构建与运行
##环境要求
Android Studio Giraffe 或更高版本
真机（带闪光灯）或模拟器（仅UI测试，无手电筒功能）

##步骤

##克隆本仓库：

git clone https://github.com/yourname/TorchApp.git
cd TorchApp

##在 Android Studio 中打开项目

**连接 Android 设备（需开启 USB 调试）**

**点击 ▶️ Run 'app'**
首次启动会请求相机，通知权限，请允许，不允许，无法使用

##生成 APK
**Debug 版本（直接安装测试）**
./gradlew assembleDebug
**APK 路径**
app/build/outputs/apk/debug/app-debug.apk

**Release版本（未签名）**
./gradlew assembleRelease
**APK 路径:**
app/build/outputs/apk/release/app-release-unsigned.apk
**本项目实际APK路径:**
app/build/bin/signed.apk

#🔒 权限说明
**本应用仅申请以下权限：**
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.FLASHLIGHT" />
<uses-permission android:name="android.permission.VIBRATE" />
 CAMERA ：Android 系统要求必须拥有相机权限才能控制闪光灯（即使不拍照）

**不会收集任何用户数据，所有配置仅保存在本地SharedPreferences**

#📁 项目结构
app/
├── activity/          # **Activity
├── fragment/          # Open/Pause/Blink 三个页面
├── util/              # AppConfig, Language**, LightUtil
└── res/               # 布局、多语言资源、菜单

#📝 待办（可选扩展）
**光线传感器、语音控制灯光待实现，有需要和时间的宝子可先行DIY**
#📜 许可证
MIT License
Copyright (c) 2026 liuyong



