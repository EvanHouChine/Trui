# TruiCode (Trui)

基于 Android 的智能遥控器桌面启动器（Home Launcher），支持遥控器按键导航、配置驱动的动态界面加载、图片预览等功能。

## 项目概述

TruiCode 是一个 Android 桌面启动器应用，专为电视/机顶盒等使用遥控器操作的设备设计。应用通过读取外部配置文件（`config.json`）动态渲染界面，支持：

- 遥控器方向键（上/下/左/右）导航
- 确认、返回、菜单、重置等遥控器按键
- 数字快捷键快速切换页面
- 横竖屏自适应布局
- 配置动态加载与重置
- 亮度、对比度、工作距离、语言等系统设置

## 技术栈

| 技术         | 版本       |
| ------------ | ---------- |
| Gradle       | 8.10+      |
| Android Gradle Plugin | 8.10.0 |
| Compile SDK  | 35         |
| Min SDK      | 28         |
| Target SDK   | 35         |
| Java         | 17         |

### 主要依赖

- AndroidX AppCompat (`1.6.1`)
- Material Components (`1.10.0`)
- AndroidX Activity (`1.8.0`)
- ConstraintLayout (`2.1.4`)
- FastJSON / FastJSON2 (`2.0.31`) — 用于解析 JSON 配置文件

## 项目结构

```
TruiCode/
├── app/
│   ├── build.gradle                    # 应用模块构建配置
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml     # 清单文件（权限、Activity 声明）
│   │   │   └── java/com/truicompany/trui/
│   │   │       ├── MainActivity.java         # 主 Activity（遥控器控制、图片加载）
│   │   │       ├── MySettings.java           # 设置页面（亮度/对比度/语言/方向等）
│   │   │       ├── MyMeuns.java              # 菜单页面
│   │   │       ├── controlls/
│   │   │       │   └── RemoteControlManager.java  # 遥控器按键事件管理
│   │   │       ├── tools/
│   │   │       │   ├── ConfigLoader.java          # 配置文件加载器（从外部存储读取）
│   │   │       │   └── ConfigSaved.java           # 配置文件保存器（保存到外部存储）
│   │   │       └── utils/
│   │   │           ├── ConfigDataUtil.java        # 配置数据解析工具
│   │   │           ├── DialogForItem.java         # 列表选择对话框组件
│   │   │           ├── SharedPreferencesUtil.java # 本地存储工具
│   │   │           ├── LogUtils.java              # 日志工具
│   │   │           └── SettingsPermissionUtils.java # 权限请求工具
│   ├── sing/                            # 签名文件
│   └── release/                         # 发布包
├── gradle/
│   ├── libs.versions.toml               # 版本目录（Version Catalog）
│   └── wrapper/
├── build.gradle                         # 根构建配置
├── settings.gradle                      # 项目设置
└── gradle.properties                    # Gradle 属性
```

## 核心功能说明

### 1. 遥控器导航

`RemoteControlManager` 处理所有遥控器按键事件，`MainActivity` 通过实现 `RemoteControlListener` 和 `ExtendedRemoteControlListener` 接口来响应按键。方向键事件通过统一的 `handleDirectionPressed()` 方法处理，减少重复逻辑：

| 按键     | 键码 | 功能                     |
| -------- | ---- | ------------------------ |
| 上       | 19   | 焦点上移                 |
| 下       | 20   | 焦点下移                 |
| 左       | 21   | 焦点左移                 |
| 右       | 22   | 焦点右移                 |
| 确认     | 66   | 选中/打开大图预览        |
| 返回     | 4    | 返回 / 关闭大图预览      |
| 菜单     | 8    | 打开设置页面             |
| 重置     | 111  | 重置配置并重启应用       |
| 数字键   | 67-101 | 快速跳转到对应页面     |

### 2. 配置驱动界面

应用通过读取 `ExternalFilesDir/trui/config.json` 配置文件动态生成 UI：

- 配置文件定义页面列表、图片路径、坐标点、分辨率适配等
- 主界面布局包含背景图和可导航的图标网格
- 支持横竖屏不同分辨率配置
- 配置加载支持重试机制（最多 3 次，间隔 1 秒）
- 配置变更后可通过 `ConfigSaved` 保存回外部存储

### 3. 图片加载

- 在后台线程验证图片文件有效性
- 主线程解码图片并添加到布局
- 自动计算采样率（`inSampleSize`）优化内存使用
- 格式使用 `RGB_565` 减少内存占用
- 支持懒加载大图预览

### 4. 设置功能

`MySettings` 页面提供以下系统设置：

- **亮度调节**：25% / 50% / 75% / 100% 四档可选
- **对比度调节**：25% / 50% / 75% / 100% 四档可选
- **工作距离**：根据配置文件中的分辨率方案切换
- **主页面**：选择默认首页类型
- **屏幕方向**：竖屏 / 横屏切换（同步修改系统旋转设置）
- **语言**：English / 简体中文切换（修改后自动重启应用）
- **退出应用**：结束进程并关闭所有 Activity

### 5. 权限

应用在 Android 11+（API 30+）上会动态请求以下权限：

- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` — 读取外部存储中的图片资源
- `WRITE_SETTINGS` — 修改系统设置（亮度、屏幕方向等）
- `SYSTEM_ALERT_WINDOW` — 悬浮窗权限
- `KILL_BACKGROUND_PROCESSES` — 重启时结束进程

## 构建方法

### 环境要求

- Android Studio Hedgehog 或更高版本
- JDK 17+
- Android SDK 35

### 构建步骤

```bash
# 克隆项目
git clone https://e.coding.net/demohou/trui/truicode.git

# 进入项目目录
cd truicode

# Debug 构建
./gradlew assembleDebug

# Release 构建
./gradlew assembleRelease
```

### 签名

Debug 和 Release 共用同一签名文件，位于 `app/sing/trui.jks`：

```
storePassword: 123456
keyAlias:      trui
keyPassword:   123456
```

> **注意**: 签名文件与密码仅用于开发和测试环境，生产环境请替换为自有签名。

## 配置文件说明

应用启动时会读取 `{ExternalFilesDir}/trui/config.json` 文件，格式示例如下：

```json
{
  "baseUrl": "trui/",
  "commonResolutions": [
    {
      "resolution": "1920x1080",
      "juliUrl": "/3m/",
      "orientations": {
        "portrait": {
          "ishome": true,
          "points": [
            { "x": 100, "y": 200, "img": "icon1.png", "clickUrl": "detail1.png" },
            { "x": 300, "y": 200, "img": "icon2.png", "clickUrl": "detail2.png" }
          ],
          "rowNum": [2]
        },
        "landscape": {
          "ishome": false,
          "points": [],
          "rowNum": []
        }
      }
    }
  ],
  "pages": [
    {
      "ishome": true,
      "pageType": "home",
      "btnId": "1",
      "subUrl": "home/"
    }
  ]
}
```

- `baseUrl` — 图片资源基础路径
- `commonResolutions` — 分辨率适配配置，包含工作距离（`juliUrl`）和各方向的具体配置
- `orientations` — 按屏幕方向配置，`ishome` 标记当前是否为主方案
- `points` — 页面中的图标坐标（x, y）、图片路径及点击后的大图路径
- `rowNum` — 每行图标数量，用于遥控器导航计算
- `pages` — 页面列表，`ishome` 标记首页，`btnId` 对应数字快捷键，`subUrl` 为子路径

## License

Copyright © 2026 TruiCompany. All rights reserved.