# DesignKit

[![build](https://github.com/gxy1110/designkit/actions/workflows/build.yml/badge.svg)](https://github.com/gxy1110/designkit/actions/workflows/build.yml)

一个**双风格**的 Android UI 模板：同一份页面代码，可以在 **Material 3 Expressive** 和 **Miuix** 两种设计语言之间运行时切换。

它从 [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) 的 manager UI 层剥离而来：保留主题引擎、组件形态、页面骨架、折叠顶栏与浮动底栏，删除全部 root / 内核 / 模块 / KPM / 主题商店 / AI 业务。

## 配套 Agent Skill

设计规范与页面配方已独立成可分发的 skill 包：

**https://github.com/gxy1110/android-designkit-skill**

```bash
git clone https://github.com/gxy1110/android-designkit-skill.git
cd android-designkit-skill
./scripts/install.sh --with-template     # Windows: .\scripts\install.ps1 -WithTemplate
```

skill 负责“怎么设计、用哪些 `Dk*` 组件、遵守哪些令牌与检查项”；本仓库负责提供可编译的组件源码与示例页面。

| Miuix | Material 3 |
|---|---|
| ![Miuix home](screenshots/home_miuix.png) | ![Material home](screenshots/home_material.png) |
| ![Miuix catalog](screenshots/v2_catalog_zh.png) | ![Material catalog](screenshots/v2_catalog_material_zh.png) |
| ![Detail](screenshots/v2_detail.png) | ![Dialog](screenshots/v2_dialog_zh.png) |
| ![Chinese home](screenshots/v2_home_zh_top.png) | ![Dark](screenshots/settings_dark.png) |

## 当前状态（v0.4）

- **主题引擎**：7 种色彩模式 × 10 种调色板风格 × 3 代 ColorSpec；Material 与 Miuix 共用同一颗种子色（`:core`）。
- **组件库**（`:components`）：`DkScreen`、`DkCard`、`DkSection`、`DkRow`、`DkSwitchRow`、`DkArrowRow`、`DkButton`、`DkSwitch`、`DkSlider`、`DkStatusTag`、`DkSegmented`、`DkColorSwatches`、`DkBottomBar`、`DkText`、`DkIcon`、`DkIconButton`、`DkDivider`、`DkEmptyState`、`DkTextField`、`DkSearchBar`、`DkDialog`、`DkCodeBlock`、`DkDropdown`、`DkSearchableDropdown`、`DkBottomSheet`、`DkTabRow`。
- **折叠大标题顶栏**：随滚动连续缩放的标题、副标题渐隐、返回箭头；两套风格共用同一实现。
- **浮动底栏**：1:1 移植 SukiSU 的 `FloatingBottomBar`：`DampedDragAnimation` 阻尼拖拽、1.2× 按压放大（允许溢出）、ghost 内容层 + `drawBackdrop/lens` 玻璃透镜指示器、边缘高光。玻璃开关只切换表面材质，实心模式复用同一套动画与挤压。
- **横向切换**：四个 Tab 放在 `HorizontalPager` 中，左右滑动带页面动画；首屏不预组合相邻页，避免启动前几秒的主线程卡顿；返回键在非首页 Tab 上先回首页。
- **滚动性能**：折叠顶栏只在 draw/layer 阶段读取滚动值；标题用 `graphicsLayer` 缩放；Catalog 拆成多个 `LazyColumn` item；底栏始终录制 backdrop，避免重新显示时整条变透明。
- **统一间距**：`DkSection` 卡片间距 12dp，Catalog 分组卡 8dp 顶距，About/Home hero 同为 `primaryContainer` + 20dp 内边距。
- **返回栈与滚动位置**（`:app` 的 `DkNavigator` + `DkScrollPositions`）：Tab 作为栈根，二级页面 `push`；系统返回键与顶栏返回箭头都 `pop`；底栏只在栈根显示。导航栈与每个路由的滚动位置一起 `rememberSaveable`，Activity 重建后页面和滚动偏移都保留。
- **中文/英文**：`values` + `values-zh-rCN`，设置页可即时切换（Activity 重建，保留导航栈、滚动位置与主题状态）；语言切换后布局已验证。
- **搜索与代码片段**（`:catalog`）：搜索过滤、组件详情、可复制的 Kotlin 片段。
- **四模块**：`:core` / `:components` / `:catalog` / `:app`，依赖方向单向。

## 工具链

| 项 | 版本 |
|---|---|
| JDK | 21 |
| Gradle | 9.9.3（wrapper） |
| AGP | 9.5.3（内置 Kotlin，无需 kotlin-android 插件） |
| Kotlin / Compose 编译器 | 2.5.0 |
| Compose BOM | 2026.12.00 |
| compileSdk / targetSdk / minSdk | 37.2 / 37 / 24 |
| build-tools | 37.0.0 |
| Miuix | 0.9.5-rc06（ui / icons-symbol / nav / preference / blur / glass） |
| 调色板 | com.materialkolor:material-color-utilities 6.1.0 |

## 构建（Windows / macOS / Linux）

需要 JDK 21 与 Android SDK（platform `android-37.2`、build-tools `37.0.0`）。SDK 路径二选一：

```bash
# 方式 A：环境变量
export ANDROID_HOME=/path/to/Android/sdk      # Windows: set ANDROID_HOME=C:\Android\sdk

# 方式 B：local.properties（不要提交）
sdk.dir=/path/to/Android/sdk
```

```bash
# macOS / Linux
export JAVA_HOME=/path/to/jdk-21
./gradlew :app:assembleDebug

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1
gradlew.bat :app:assembleDebug
```

APK：`app/build/outputs/apk/debug/app-debug.apk`。

## 平台支持

- **应用目标**：Android（minSdk 24，targetSdk 37）。
- **开发主机**：Windows / macOS / Linux；GitHub Actions 矩阵已在这三种 runner 上跑通 `:app:assembleDebug`。
- **Compose Multiplatform（Desktop / iOS / Web）**：当前模块是 Android library，尚未做 KMP 迁移；需要另开分支把 `:core` / `:components` 的公共 UI 抽到 `commonMain`，并替换 Android 专属的 `SharedPreferences`、资源与玻璃 shader 回退。

CI 使用 GitHub Actions 矩阵（Ubuntu / Windows / macOS）跑同一个 `:app:assembleDebug`，见 `.github/workflows/build.yml`。

```bash
git clone https://github.com/gxy1110/designkit.git
```

## 架构

```
designkit/
├── core/          :core        主题引擎：DkTheme、7 色彩模式、10 调色板、Material/Miuix 双主题
├── components/    :components  组件库 + 设计令牌 + 统一色板 + 折叠顶栏/浮动底栏
├── catalog/       :catalog     可搜索组件画廊、组件详情、代码片段
└── app/           :app         MainActivity + DkNavigator + Home / Settings / About
```

```
core/src/main/java/dev/daji/designkit/core/theme/DkTheme.kt
components/src/main/java/dev/daji/designkit/ui/
├── DkTokens.kt       # DkSpacing / DkRadius / DkSize / DkMotion
├── DkPalette.kt      # dkColors()：两种主题的统一色板
├── DkText.kt         # DkText / DkIcon / DkIconButton / DkDivider / DkIcons
├── DkComponents.kt   # DkCard / DkSection / DkButton / DkSwitch / DkStatusTag / DkSegmented ...
├── DkRows.kt         # DkRow / DkSwitchRow / DkArrowRow
├── DkInputs.kt       # DkTextField / DkSearchBar / DkDialog / DkCodeBlock
├── DkOverlays.kt     # DkDropdown / DkSearchableDropdown / DkBottomSheet / DkTabRow
├── DkShell.kt        # DkScreen（折叠顶栏）/ DkBottomBar（玻璃/滑动/自动隐藏）
└── liquid/           # 从 SukiSU 移植的 Lens / Vibrancy 玻璃着色器
catalog/src/main/java/dev/daji/designkit/catalog/
├── CatalogScreen.kt  # 搜索、展示区、详情
├── DkCatalog.kt      # 组件元数据与代码片段
└── Showcase.kt       # 可视化展示区
app/src/main/java/dev/daji/designkit/
├── MainActivity.kt
├── navigation/DkNavigator.kt        # 返回栈（rememberSaveable）
├── navigation/DkScrollPositions.kt  # 每路由滚动位置（rememberSaveable）
└── screens/Screens.kt
app/src/main/res/values/strings.xml          # English
app/src/main/res/values-zh-rCN/strings.xml   # 中文
```

依赖方向：`:app` → `:catalog` / `:components` / `:core`；`:catalog` → `:components` → `:core`。

## 设计规则（硬约束）

1. **页面只写一次。** 屏幕里只允许出现 `Dk*` 组件；不要直接 `import androidx.compose.material3.*` 或 `top.yukonga.miuix.*` 来画 UI。
2. **颜色只从 `dkColors()` 取。** 不允许 `Color(0xFF...)` 硬编码（种子色选择器除外）。
3. **间距只用 `DkSpacing`。** 页面左右 24dp；卡片圆角 24dp；触控目标 ≥48dp。
4. **文本只用 `DkText`。** 六个角色：Headline / Title / Subtitle / Body / Label / Caption。
5. **二级页面必须入栈。** 使用 `navigator.push(...)` + `DkScreen(onBack = ...)`，系统返回键交给 `BackHandler`；不要用 `finish()` 直接退到桌面。
6. **底栏只在栈根。** `navigator.canGoBack` 为 true 时隐藏底栏，让二级页面专注于内容与返回。
7. **文案走资源。** 所有用户可见文本放 `strings.xml`，并同步 `values-zh-rCN`；组件自身的标签通过参数传入，不写死语言。
8. **扩展组件必须双实现。** 新增 `DkXxx` 时在内部 `when (LocalDkUiMode.current)` 同时给出 Material 与 Miuix 路径。
9. **一屏一个主 CTA。** 行文本最多两行；空态必须解释原因。
10. **边到边。** 不要自己加 `systemBarsPadding()`；`DkScreen` 已处理状态栏与导航栏。

## 在新项目里使用

```kotlin
setContent {
    DkTheme(
        uiMode = DkUiMode.Miuix, // 或 Material
        config = DkThemeConfig(
            colorMode = DkColorMode.SYSTEM,
            keyColor = 0xFFFF9CA8.toInt(),
            paletteStyle = DkPaletteStyle.TonalSpot,
        ),
    ) {
        DkScreen(
            title = "Settings",
            subtitle = "Theme and navigation",
            onBack = { navigator.pop() },
            bottomBar = { DkBottomBar(items, selected, onSelect) },
        ) {
            DkSection("APPEARANCE") {
                DkCard { DkSwitchRow("Dark mode", dark, onDarkChange) }
            }
        }
    }
}
```

导航最小实现：

```kotlin
sealed interface Route { data object Home : Route; data class Detail(val id: String) : Route }

class Navigator(initial: Route) {
    val stack = mutableStateListOf(initial)
    val current get() = stack.last()
    val canGoBack get() = stack.size > 1
    fun push(route: Route) = stack.add(route)
    fun pop() = if (canGoBack) stack.removeAt(stack.lastIndex) else false
}
```

## 中文支持

- 资源目录：`app/src/main/res/values-zh-rCN/strings.xml`，`catalog/src/main/res/values-zh-rCN/strings.xml`。
- 切换入口在设置页 `Language`；选择后写入 `SharedPreferences` 并 `recreate()`，`attachBaseContext` 应用 locale。
- 新增页面时：先加 English 字符串，再加中文；中文文案通常比英文短，但仍需验证长英文在窄屏下的截断。
- 已用截图验证：中文主页、中文组件库、中文设置、中文对话框。

## 许可证与资产

- 代码：**GPL-3.0-or-later**，继承自 SukiSU Nova。把 DesignKit 嵌进应用意味着该应用也要满足 GPL。
- SukiSU 的角色插画/图标有单独授权，**不在**本模板内。
- Material 3 Expressive 归 Google；Miuix 归其作者；`material-color-utilities` 归 MaterialKolor。

## 路线图

- [x] 大标题折叠顶栏
- [x] 液态玻璃底栏 + 滑动指示器 + 滚动自动隐藏
- [x] 搜索栏、`DkTextField`、`DkDialog`、`DkCodeBlock`
- [x] 真实返回栈与返回键处理
- [x] 语言切换保留当前路由与滚动位置
- [x] 中文/英文资源与语言切换
- [x] `:core` / `:components` / `:catalog` / `:app` 模块拆分
- [x] 下拉、底部弹层、标签页、可搜索下拉、自绘滑块
- [x] 液态玻璃底栏（双风格）+ 设置开关
- [x] 左右滑动切换 Tab，底栏胶囊连续跟随
- [ ] 真机验证（玻璃与动态取色在模拟器上不完整）
- [ ] 更多组件：可拖拽排序、日期选择
