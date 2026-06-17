# 赛博小猫 (Cyber Kitty) - 应用内版本

一个温馨的父亲节礼物 - 应用内陪伴型宠物猫

## 项目简介

这是一个陪伴型应用，小猫住在应用内。当你长时间使用手机时，小猫会通过通知提醒你休息、喝水、睡觉。

**设计理念：**
- 不是桌面悬浮宠物，而是应用内互动小猫
- 通过系统通知温柔提醒，不打扰正常使用
- 记录每日互动次数，培养陪伴感

## 功能特性

- 🐱 **应用内小猫** - 打开应用就能看到可爱的小猫
- 💬 **点击互动** - 点击小猫会随机说温暖的话
- 🎭 **表情变化** - 根据互动和时长变换不同表情
- 👀 **通知提醒** - 长时间使用手机后发送通知提醒休息
- 💧 **喝水提醒** - 每3小时通知提醒喝水
- 🌙 **睡觉提醒** - 每天23:00通知提醒休息
- 📊 **互动统计** - 记录每日陪伴、摸摸、聊天次数
- 🔒 **隐私保护** - 不联网、不上传任何数据

## 核心改进（应用内版本）

### 主要变化
1. **移除悬浮窗功能** - 小猫住在应用内，不再悬浮在桌面
2. **通知替代弹窗** - 休息提醒通过系统通知发送
3. **简化权限** - 只需要「使用情况访问权限」和「通知权限」
4. **更流畅体验** - 无需悬浮窗权限，启动更简单

### 使用流程
1. 打开应用 → 授予使用情况权限（可选授予通知权限）
2. 进入主界面看到小猫
3. 点击小猫互动，查看统计
4. 后台监控使用时长，达到阈值发送通知

## 技术栈

- Kotlin
- Android SDK (minSdk 26, targetSdk 34)
- Material Design Components
- SharedPreferences (本地数据存储)
- Gson (JSON解析)
- 后台服务 (UsageMonitorService)
- 系统通知 (NotificationCompat)

## 项目结构

```
CyberKitty/
├── app/
│   ├── src/main/
│   │   ├── java/com/cyberkitty/dad/
│   │   │   ├── MainActivity.kt           # 启动页和权限申请
│   │   │   ├── HomeActivity.kt           # 主界面（小猫互动）
│   │   │   ├── UsageMonitorService.kt    # 使用监控服务
│   │   │   ├── ReminderManager.kt        # 通知提醒管理器
│   │   │   ├── PetStateManager.kt        # 宠物状态管理
│   │   │   ├── ReplyRepository.kt        # 对话文案仓库
│   │   │   ├── PermissionHelper.kt       # 权限辅助类
│   │   │   └── BootReceiver.kt           # 开机自启接收器
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml     # 启动页布局
│   │   │   │   └── activity_home.xml     # 主界面布局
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

## 权限说明

| 权限 | 用途 | 必需性 |
|------|------|--------|
| PACKAGE_USAGE_STATS | 检测连续使用时间 | 必需 |
| POST_NOTIFICATIONS | 显示提醒通知 | 推荐 |
| FOREGROUND_SERVICE | 后台监控服务 | 必需 |
| RECEIVE_BOOT_COMPLETED | 开机自启 | 可选 |

**已移除的权限：**
- ❌ SYSTEM_ALERT_WINDOW - 不再需要悬浮窗权限

## 编译运行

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
   ```bash
   ./gradlew assembleDebug
   ```

4. **生成APK**
   ```bash
   ./gradlew assembleDebug
   ```
   APK位置: `app/build/outputs/apk/debug/app-debug.apk`

## 使用说明

### 首次启动
1. 打开应用
2. 系统提示授予「使用情况访问权限」
3. 点击"去设置"并授予权限
4. 返回应用，自动进入主界面

### 主界面功能
- **点击小猫** - 显示随机温暖对话，小猫变开心表情
- **摸摸小猫按钮** - 同点击小猫效果
- **我喝水了** - 记录喝水次数
- **我站起来啦** - 确认休息动作
- **今天不提醒** - 关闭当天所有通知提醒

### 提醒功能
- **休息提醒** - 连续使用手机45分钟后发送通知
- **喝水提醒** - 每3小时发送一次通知
- **睡觉提醒** - 每天23:00发送通知
- 点击通知可直接打开应用查看小猫

### 小猫表情
- **NORMAL** - 正常状态
- **HAPPY** - 点击互动后短暂显示
- **TIRED** - 使用1小时后显示
- **SLEEPY** - 使用3小时后随机显示困倦表情

## 配色方案

| 颜色 | 代码 | 用途 |
|------|------|------|
| 粉色主色 | #F8BBD0 | 主要UI元素 |
| 浅粉色 | #FFDCE8 | 次要UI元素 |
| 奶油粉 | #FFF4F8 | 背景色 |
| 粉色强调 | #FF8DB1 | 高光 |
| 深棕色 | #3A2E39 | 文字、描边 |

## 常见问题

### Q: 没有收到提醒通知？
A: 检查是否授予了通知权限，部分手机需要在设置中关闭电池优化。

### Q: 小猫不说话？
A: 检查 `assets/replies.json` 文件是否存在，确保文案库完整。

### Q: 如何卸载？
A: 像普通应用一样卸载即可，所有数据会一起删除。

### Q: 会耗电吗？
A: 后台服务采用低功耗设计，每分钟检查一次，对电量影响很小。

### Q: 数据会上传吗？
A: 完全不会。应用没有网络权限，无法上传任何数据。

## 开发说明

### 修改对话文案
编辑 `app/src/main/assets/replies.json` 文件

### 修改提醒时间
- 休息提醒: `UsageMonitorService.kt` (45分钟)
- 喝水提醒: `UsageMonitorService.kt` (3小时)
- 睡觉提醒: `UsageMonitorService.kt` (23:00)

### 修改配色
编辑 `app/src/main/res/values/colors.xml` 文件

### 添加小猫表情
1. 添加图片到 `res/drawable/`
2. 在 `PetStateManager.CatMood` 枚举中添加新状态
3. 在 `HomeActivity.updateCatMood()` 中添加映射

## 与悬浮窗版本的对比

| 特性 | 悬浮窗版本 | 应用内版本 |
|------|----------|----------|
| 小猫位置 | 桌面悬浮 | 应用内 |
| 权限需求 | 悬浮窗+使用情况 | 仅使用情况 |
| 提醒方式 | 悬浮对话框 | 系统通知 |
| 使用体验 | 随时可见 | 需打开应用 |
| 系统兼容性 | 部分手机限制 | 兼容性好 |
| 电量消耗 | 较高 | 较低 |

## 许可证

本项目为个人礼物项目，代码仅供参考学习使用。

## 致谢

献给所有辛苦工作的爸爸们 ❤️

---

**项目名称**: 赛博小猫  
**英文名**: Cyber Kitty  
**包名**: com.cyberkitty.dad  
**版本**: 2.0 (应用内版本)  
**最低Android版本**: Android 8.0 (API 26)  
**目标Android版本**: Android 14 (API 34)
