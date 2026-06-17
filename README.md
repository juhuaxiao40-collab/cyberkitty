# 赛博小猫 (Cyber Kitty)

一个温馨的父亲节礼物 - 陪伴型桌面宠物Android应用

## 项目简介

这不是工具软件，不是健康管理软件，不是防沉迷软件，而是一个长期陪伴型的桌面宠物。

目标：让爸爸在刷手机的时候，感觉有一只小猫一直陪着他。

## 功能特性

- 🐱 **桌面悬浮小猫** - 可拖动、自动吸附边缘的像素风小猫
- 💬 **点击互动** - 点击小猫会随机说温暖的话
- 👀 **温柔提醒** - 连续看手机45分钟后温柔提醒休息
- 💧 **喝水提醒** - 每3小时提醒喝水
- 🌙 **睡觉提醒** - 每天23:00提醒休息
- 🎨 **复古像素风** - Win98 + Tamagotchi风格设计
- 🔒 **隐私保护** - 不联网、不上传任何数据

## 技术栈

- Kotlin
- Android SDK (minSdk 26, targetSdk 34)
- Material Design Components
- SharedPreferences (本地数据存储)
- Gson (JSON解析)

## 项目结构

```
CyberKitty/
├── app/
│   ├── src/main/
│   │   ├── java/com/cyberkitty/dad/
│   │   │   ├── MainActivity.kt           # 启动页和权限申请
│   │   │   ├── FloatingCatService.kt     # 悬浮窗服务
│   │   │   ├── UsageMonitorService.kt    # 使用监控服务
│   │   │   ├── ReminderManager.kt        # 提醒管理器
│   │   │   ├── PetStateManager.kt        # 宠物状态管理
│   │   │   ├── ReplyRepository.kt        # 对话文案仓库
│   │   │   ├── PermissionHelper.kt       # 权限辅助类
│   │   │   ├── BootReceiver.kt           # 开机自启接收器
│   │   │   └── PixelBubbleView.kt        # 像素气泡视图
│   │   ├── res/
│   │   │   ├── layout/                   # 布局文件
│   │   │   ├── values/                   # 资源值
│   │   │   ├── drawable/                 # 图片资源
│   │   │   └── mipmap/                   # 应用图标
│   │   ├── assets/
│   │   │   └── replies.json              # 对话文案库
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## 如何编译运行

### 前置要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 8 或更高版本
- Android SDK API 34
- Gradle 8.2

### 编译步骤

1. **打开项目**
   ```bash
   cd D:\赛博小猫\CyberKitty
   ```
   用Android Studio打开此目录

2. **Gradle同步**
   - Android Studio会自动同步Gradle
   - 等待依赖下载完成

3. **编译项目**
   - 方式1: 点击菜单 Build → Make Project
   - 方式2: 运行命令
   ```bash
   ./gradlew assembleDebug
   ```

4. **生成APK**
   - 方式1: 点击菜单 Build → Build Bundle(s) / APK(s) → Build APK(s)
   - 方式2: 运行命令
   ```bash
   ./gradlew assembleDebug
   ```
   - APK位置: `app/build/outputs/apk/debug/app-debug.apk`

### 安装到手机

1. **USB连接安装**
   - 手机开启开发者模式和USB调试
   - 连接电脑，在Android Studio点击运行按钮

2. **APK直接安装**
   - 将`app-debug.apk`传输到手机
   - 在手机上点击安装
   - 允许安装未知来源应用

### 首次使用配置

1. 启动应用后，需要授予两个权限：
   - **悬浮窗权限** - 让小猫显示在屏幕上
   - **使用情况访问权限** - 判断是否连续看手机太久

2. 授权完成后，小猫会自动出现在屏幕边缘

## 使用说明

### 基本互动
- **单击小猫** - 随机说一句温暖的话
- **长按小猫** - 打开主界面（查看今日互动统计）
- **双击小猫** - 隐藏30分钟
- **拖动小猫** - 可以移动位置，松手后自动吸附边缘

### 提醒功能
- **休息提醒** - 连续使用手机45分钟后触发
- **喝水提醒** - 每3小时提醒一次
- **睡觉提醒** - 每天23:00提醒一次
- **今天不提醒** - 可以关闭当天的所有提醒

### 数据统计
长按小猫打开主界面可以看到：
- 今日陪伴次数
- 今日摸摸次数
- 今日聊天次数

## 配色方案

| 颜色 | 代码 | 用途 |
|------|------|------|
| 粉色主色 | #F8BBD0 | 主要UI元素、小猫主体 |
| 浅粉色 | #FFDCE8 | 次要UI元素 |
| 奶油粉 | #FFF4F8 | 背景色 |
| 粉色强调 | #FF8DB1 | 腮红、高光 |
| 深棕色 | #3A2E39 | 文字、眼睛、描边 |

## 权限说明

应用请求的权限及用途：

| 权限 | 用途 | 必需性 |
|------|------|--------|
| SYSTEM_ALERT_WINDOW | 悬浮窗显示小猫 | 必需 |
| PACKAGE_USAGE_STATS | 检测连续使用时间 | 必需 |
| FOREGROUND_SERVICE | 保持服务运行 | 必需 |
| RECEIVE_BOOT_COMPLETED | 开机自启 | 可选 |
| POST_NOTIFICATIONS | 显示通知 | 可选 |

**明确禁止的权限**（确保隐私）：
- ❌ INTERNET - 不联网
- ❌ CAMERA - 不使用相机
- ❌ LOCATION - 不获取位置
- ❌ MICROPHONE - 不录音
- ❌ CONTACTS - 不读取联系人
- ❌ SMS - 不读取短信

## 常见问题

### Q: 小猫不显示怎么办？
A: 检查是否授予了悬浮窗权限，部分手机需要在设置中手动开启。

### Q: 提醒功能不工作？
A: 检查是否授予了使用情况访问权限，部分手机需要关闭电池优化。

### Q: 如何卸载？
A: 像普通应用一样卸载即可，所有数据会一起删除。

### Q: 会耗电吗？
A: 应用设计为低功耗运行，正常使用下对电量影响很小。

### Q: 数据会上传吗？
A: 完全不会。应用没有网络权限，无法上传任何数据。

## 开发说明

### 修改对话文案
编辑 `app/src/main/assets/replies.json` 文件

### 修改提醒时间
- 休息提醒: `UsageMonitorService.kt` 第55行
- 喝水提醒: `UsageMonitorService.kt` 第65行  
- 睡觉提醒: `UsageMonitorService.kt` 第75行

### 修改配色
编辑 `app/src/main/res/values/colors.xml` 文件

## 许可证

本项目为个人礼物项目，代码仅供参考学习使用。

## 致谢

献给所有辛苦工作的爸爸们 ❤️

---

**项目名称**: 赛博小猫  
**英文名**: Cyber Kitty  
**包名**: com.cyberkitty.dad  
**版本**: 1.0  
**最低Android版本**: Android 8.0 (API 26)  
**目标Android版本**: Android 14 (API 34)
