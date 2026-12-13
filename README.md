# DesignKit

一个**双风格**的 Android UI 模板：同一份页面代码，可以在 **Material 3 Expressive** 和 **Miuix** 两种设计语言之间运行时切换。

它从 [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) 的 manager UI 层剥离而来：保留主题引擎、组件形态、页面骨架与排版规则，删除全部 root / 内核 / 模块 / KPM / 主题商店 / AI 业务。

| Miuix | Material 3 |
|---|---|
| ![Miuix home](screenshots/home_miuix.png) | ![Material home](screenshots/home_material.png) |
| ![Miuix catalog](screenshots/catalog_miuix2.png) | ![Material catalog](screenshots/catalog_material.png) |
| ![Miuix settings](screenshots/settings_miuix.png) | ![Miuix dark](screenshots/settings_dark.png) |

## 当前状态（v0.1）

- **主题引擎**：7 种色彩模式 × 10 种调色板风格 × 3 代 ColorSpec；Material 与 Miuix 共用同一颗种子色。
- **组件库**：`DkScreen`、`DkCard`、`DkSection`、`DkRow`、`DkSwitchRow`、`DkArrowRow`、`DkButton`、`DkSwitch`、`DkStatusTag`、`DkSegmented`、`DkColorSwatches`、`DkBottomBar`、`DkText`、`DkIcon`、`DkDivider`、`DkEmptyState`。
- **示例页面**：Home / Catalog / Settings / About，四页共享一份源码。
- **已验证**：JDK 21 + Android SDK 37.2 + build-tools 37.0.0 下 `assembleDebug` 通过；模拟器上两种风格、明暗色、种子色切换均正常。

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

## 构建

```bash
# designkit/local.properties
sdk.dir=C\:\\Android\\sdk

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1
gradlew.bat :app:assembleDebug
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`。

## 架构

```
designkit/
├── core/          :core        主题引擎：DkTheme、7 色彩模式、10 调色板、Material/Miuix 双主题
├── components/    :components  组件库：Dk* 组件、设计令牌、统一色板
├── catalog/       :catalog     组件画廊（独立 module，可只在 debug 构建中打入）
└── app/           :app         MainActivity + Home / Settings / About 示例页
```

源码位置：

```
core/src/main/java/dev/daji/designkit/core/theme/DkTheme.kt
components/src/main/java/dev/daji/designkit/ui/
├── DkTokens.kt       # DkSpacing / DkRadius / DkSize / DkMotion
├── DkPalette.kt      # dkColors()：两种主题的统一色板
├── DkText.kt         # DkText / DkIcon / DkDivider / DkIcons
├── DkComponents.kt   # DkCard / DkSection / DkButton / DkSwitch / DkStatusTag / DkSegmented ...
├── DkRows.kt         # DkRow / DkSwitchRow / DkArrowRow
└── DkShell.kt        # DkScreen / DkBottomBar
catalog/src/main/java/dev/daji/designkit/catalog/CatalogScreen.kt
app/src/main/java/dev/daji/designkit/{MainActivity.kt, screens/Screens.kt}
```

依赖方向：`:app` → `:catalog` / `:components` / `:core`；`:catalog` → `:components` → `:core`。

## 设计规则（硬约束）

1. **页面只写一次。** 屏幕里只允许出现 `Dk*` 组件；不要直接 `import androidx.compose.material3.*` 或 `top.yukonga.miuix.*` 来画 UI。
2. **颜色只从 `dkColors()` 取。** 不允许 `Color(0xFF...)` 硬编码（种子色选择器除外）。语义角色用 `primary` / `onPrimaryContainer` / `error` 等。
3. **间距只用 `DkSpacing`。** 页面左右边距 24dp；卡片圆角 24dp；触控目标 ≥48dp。
4. **文本只用 `DkText`。** 标题/正文/说明/标签/脚注共 6 个角色，两种风格的字号与字重由它统一映射。
5. **主题状态由宿主持有。** `DkThemeConfig` 是纯数据，模板不写 SharedPreferences；宿主想怎么持久化就怎么持久化。
6. **扩展组件必须双实现。** 新增 `DkXxx` 时在内部 `when (LocalDkUiMode.current)` 同时给出 Material 与 Miuix 两条渲染路径，否则切换风格会破相。

## 在新项目里使用

最小接入：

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
        DkScreen(title = "Home", subtitle = "One source, two styles") {
            DkCard { DkText("Hello DesignKit") }
        }
    }
}
```

依赖：`androidx.compose.material3`、`material-icons-core`、`com.materialkolor:material-color-utilities:6.1.0`，以及 Miuix 的 6 个 module。完整清单见 `app/build.gradle.kts` 与 `gradle/libs.versions.toml`。

## 许可证与资产

- 代码：**GPL-3.0-or-later**，继承自 SukiSU Nova。把 DesignKit 嵌进应用意味着该应用也要满足 GPL。
- SukiSU 的角色插画/图标有单独授权，**不在**本模板内，不能随模板再分发。
- Material 3 Expressive 归 Google；Miuix 归其作者；`material-color-utilities` 归 MaterialKolor。

## 路线图

- [x] `:core` / `:components` / `:catalog` / `:app` 模块拆分
- [ ] 大标题折叠顶栏（Material `LargeFlexibleTopAppBar` / Miuix `GlassTopAppBar`）
- [ ] 液态玻璃底栏与背景模糊
- [ ] 分组设置列表（复刻 `SegmentedList`）
- [ ] 搜索栏、对话框、底部弹层
- [ ] 组件画廊支持搜索与代码片段
