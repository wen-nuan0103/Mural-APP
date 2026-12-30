# 续绘 (Mural)

> 一款以敦煌壁画美学为灵感的数字修复与传统矿物采色 Android 应用，基于 **Kotlin** 与 **Jetpack Compose** 构建，将宣纸温润质感、石青夜色画境与多阶段壁画数字修复推演流程融为一体。

---

## 核心特性

### 1. 流彩开屏与多方式认证
- **流彩启动页**：莲花徽章、书法字标「续绘」与朱砂「修复」印章，搭配敦煌流彩飘带开屏过渡。
- **一键登录 & 短信验证码登录**：支持本机脱敏号码展示、中国移动认证提示、60 秒验证码倒计时、用户协议与隐私政策弹窗核验，以及微信/QQ 授权体验入口。

### 2. 「修绘」主工作流（日间宣纸 / 夜间石青双美学体系）
- **修复工作台 & 导入壁画**：提供「飞天捧莲」「莲花藻井」示范样本与本地图片导入预览。
- **标注缺损画板**：夜间石青沉浸式画布，支持画笔涂抹、橡皮擦除、手势缩放与平移、笔刷粗细调节、撤销/重做与原图叠加核对，矢量标注与裁切比例精准对齐。
- **初修推演 & 轮廓引导**：分阶段呈现初修复原进度，并支持手绘微调结构引导线。
- **阶段对比 & 区域敏感性分析**：
  - 支持「初修 / 结构引导 / 局部细化」多阶段切换，并可左右拖拽分隔滑杆实时比对前后效果。
  - 集成 **6×6 区域敏感性网格**，支持点击单元格查看遮挡像素变化读数、热力叠层开关，以及待修缺损区斜纹「未测试」标识。
- **局部重修 & 版本择优**：支持圈选局部区域重修并在双版本结果间对比选择。
- **评价、导出与「修复手记」**：支持星级与标签评价、将修复成果保存至系统相册（`MediaStore`），以及生成带有朱砂印鉴落款的「修复手记」卡片并保存。

### 3. 「拾色」敦煌矿物采色体系
- **环形矿物取色盘**：展示五色矿物主题色盘，支持点选画作任意像素位置实时取样替换色值。
- **配色手札 & 我的色卡**：支持自定义色名、一键复制色值（`ClipboardManager`）、导出配色记录及本地 `SharedPreferences` 持久化收藏管理。

### 4. 「画卷」修复档案与「我的」个人中心
- **修复档案与详情**：支持按「全部 / 待复核 / 修复中 / 已完成」筛选与关键词检索，并可从档案详情直达对应阶段对比页面。
- **我的与资料编辑**：全幅飞天壁画抬头搭配顶部状态栏护眼渐暗遮罩，支持头像与昵称本地编辑、色卡/档案快捷跳转及退出登录。
- **定制敦煌矢量底栏**：底部四栏导航（**修绘 / 拾色 / 画卷 / 我的**）采用成套 24dp 矢量图标，选中态呈现深石青、沙金、朱砂等多色分层与朱砂底线指示，未选中态切换为单色线稿轮廓。

---

## 技术栈与环境要求

| 项目 | 版本 / 说明 |
| :--- | :--- |
| 语言 | Kotlin `2.2.10` |
| UI 框架 | Jetpack Compose (BOM `2025.12.00`) + Material 3 |
| 构建工具 | Gradle `9.5.0` / Android Gradle Plugin `9.3.3` |
| JDK | Java `11` (`compileOptions` & `targetCompatibility`) |
| Android SDK | `minSdk = 31` (Android 12) · `compileSdk = 37` · `targetSdk = 37` |
| 应用标识 | `com.xuenai.mural` (`versionName = 1.0`) |
| 测试框架 | JUnit `4.13.2` · AndroidX Test Ext JUnit `1.1.5` · Espresso `3.7.0` |

---

## 项目目录结构

```text
mural/
├── build.gradle.kts                          # 根项目 Gradle 配置
├── settings.gradle.kts                       # 模块管理 (:app)
├── gradle/libs.versions.toml                 # Version Catalog 依赖版本清单
└── app/
    ├── build.gradle.kts                      # 应用模块构建与依赖配置
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml           # 应用入口 MainActivity 清单配置
        │   ├── java/com/xuenai/mural/
        │   │   ├── MainActivity.kt           # 主入口、导航编排与状态栏明暗联动
        │   │   └── ui/
        │   │       ├── components/           # 宣纸/夜色背景、顶栏/底栏、矢量标注叠加层、授权弹窗
        │   │       ├── screens/              # 启动登录页、修绘全流程、拾色、画卷、我的页面
        │   │       ├── state/                # AuthController、MainAppController 与领域模型
        │   │       ├── theme/                # 敦煌色彩系统、字体与 MaterialTheme
        │   │       └── util/                 # 像素取色、MediaStore 相册导出、SharedPreferences 存储
        │   └── res/
        │       ├── drawable/                 # 定制敦煌底栏图标（激活多色/未激活线稿）及功能矢量图标
        │       ├── drawable-nodpi/           # 飞天捧莲、莲花藻井、夜色飞天等高分辨率壁画素材
        │       └── values/                   # 应用名称与基础资源配置
        ├── test/java/com/xuenai/mural/       # JVM 单元测试（AuthFlowTest、MainAppFlowTest 等）
        └── androidTest/java/com/xuenai/mural/# 仪器化 Compose UI 测试（AuthScreensUiTest 等）
```

---

## 快速开始

### 1. 环境准备
1. 安装 **Android Studio**（支持 AGP `9.3.3` 与 Gradle `9.5.0`），配置 **JDK 11+** 及 **Android SDK (API 37)**。
2. 准备一台 `Android 12 (API 31)` 或以上版本的真机或模拟器。

### 2. 编译与运行
在项目根目录（`settings.gradle.kts` 所在目录）下执行：

```bash
# Windows (PowerShell / CMD)
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

安装至已连接的 Android 设备或模拟器并启动：

```bash
.\gradlew.bat installDebug
adb shell am start -n com.xuenai.mural/.MainActivity
```

### 3. 运行测试

```bash
# 运行 JVM 单元测试（AuthFlowTest / MainAppFlowTest / ExampleUnitTest）
.\gradlew.bat testDebugUnitTest

# 运行设备上的仪器化 UI 测试（AuthScreensUiTest / ExampleInstrumentedTest）
.\gradlew.bat connectedDebugAndroidTest
```

---

## 说明
当前版本专注于移动端修复交互推演、局部对比可视化、矿物取色与本地手记/色卡存档体验；示例壁画修复推演与敏感性读数为内置本地推演数据，不依赖远端推理服务，本地色卡与导入图像均保存在设备本地。
