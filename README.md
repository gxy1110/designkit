# DesignKit 1.0.0

[![build](https://github.com/gxy1110/designkit/actions/workflows/build.yml/badge.svg)](https://github.com/gxy1110/designkit/actions/workflows/build.yml)

DesignKit 从 [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) 管理器提取了 Android 界面层。同一份 Jetpack Compose 页面可以在 **Miuix** 和 **Material 3 Expressive** 之间切换。模板只包含 UI、导航和示例数据。

| Miuix 主页 | Material 3 主页 | 组件库 | 深色设置 |
|---|---|---|---|
| ![Miuix 主页](screenshots/home_miuix.png) | ![Material 主页](screenshots/home_material.png) | ![Miuix 组件库](screenshots/catalog_miuix.png) | ![深色设置](screenshots/settings_dark.png) |

## 快速体验

- **主页**展示当前风格、明暗模式、组件和调色板数量。点统计卡进入组件库或设置。下方可试用搜索与筛选、编辑资料、项目详情三个页面。
- **组件库**收录 50 个交互示例。输入组件名、分类或本地化关键词即可筛选。搜索 `BottomBar`，打开详情可体验独立底栏并复制 Kotlin 示例。普通控件详情可打开两种风格对照。搜索 DkButton 可调整文字、变体、宽度、图标和加载状态。
- **设置**提供界面风格、跟随系统、浅色与深色、纯黑背景、动态取色、HEX 颜色、液态玻璃、减少动效和中英文切换。默认 Miuix 使用原生中性色，Material 使用粉色种子。选择种子色后，两种风格会各自用它生成配色。点「恢复默认外观」重置外观并保留语言。外观偏好写入 Preferences DataStore，首次启动从旧版迁移语言和玻璃开关。
- 左右滑动可切换四个主页面。系统返回键先退出详情，再从非首页标签回到主页。

窗口小于 600dp 时使用悬浮底栏，达到 600dp 切换侧栏，达到 840dp 时可并排浏览组件与详情。单个内容区最大宽度 720dp。侧栏与底栏共用导航目标和详情返回路径。

| Miuix 深色 | Material 深色 | 宽屏列表与详情 |
|---|---|---|
| ![Miuix 深色](screenshots/dark_miuix.png) | ![Material 深色](screenshots/dark_material.png) | ![宽屏](screenshots/wide.png) |

## 构建调试版

在包含 `gradlew` 的目录执行。准备 JDK 21、Android SDK 平台 `android-37.2` 和 Build Tools `37.0.0`。将 `JAVA_HOME` 指向 JDK，`ANDROID_HOME` 指向 SDK。也可以在本地 `local.properties` 中通过 `sdk.dir` 指定 SDK 路径。

Windows PowerShell 下，若工程路径含中文，可用以下命令为本次构建跳过 Android Gradle 插件的路径检查。

```powershell
.\gradlew.bat "-Pandroid.overridePathCheck=true" :app:assembleDebug
```

macOS 或 Linux 下运行以下命令。

```sh
./gradlew :app:assembleDebug
```

生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。若复制工程后构建日志仍引用旧目录，在 `:app:assembleDebug` 前插入 `clean --no-build-cache`，重新生成本地构建产物。

应用支持 Android API 24 及以上，目标 API 37。项目使用 [Gradle Wrapper](gradle/wrapper/gradle-wrapper.properties) 9.9.3、AGP 9.5.3、Kotlin 2.5.0 和 Compose BOM 2026.12.00。依赖版本见[版本目录](gradle/libs.versions.toml)，各主机的构建任务见 [CI 配置](.github/workflows/build.yml)。

## 在项目中复用

已有 Compose 工程可引入 `:core` 和 `:components`，并对齐版本目录和仓库配置。组件库和演示应用可按需保留。

| 模块 | 入口 | 负责内容 |
|---|---|---|
| `:core` | [DkTheme.kt](core/src/main/java/dev/daji/designkit/core/theme/DkTheme.kt) | 主题配置、7 种色彩模式、10 种调色板风格 |
| `:components` | [DkShell.kt](components/src/main/java/dev/daji/designkit/ui/DkShell.kt) · [DkTokens.kt](components/src/main/java/dev/daji/designkit/ui/DkTokens.kt) | 页面容器、顶栏、行与控件、间距与动效参数 |
| `:catalog` | [DkCatalog.kt](catalog/src/main/java/dev/daji/designkit/catalog/DkCatalog.kt) · [Showcase.kt](catalog/src/main/java/dev/daji/designkit/catalog/Showcase.kt) | 组件分组、代码片段和交互预览 |
| `:app` | [MainActivity.kt](app/src/main/java/dev/daji/designkit/MainActivity.kt) · [DesignKitApp.kt](app/src/main/java/dev/daji/designkit/DesignKitApp.kt) · [Overview.kt](app/src/main/java/dev/daji/designkit/screens/Overview.kt) · [Screens.kt](app/src/main/java/dev/daji/designkit/screens/Screens.kt) | 主题状态、分页、导航、滚动位置和示例页面 |

下面的独立页面由宿主传入标题、开关文案和当前风格。接入已有 `DkTheme` 时，直接复用其中的 `DkScreen`，把明暗状态交给上层管理。

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.daji.designkit.core.theme.*
import dev.daji.designkit.ui.*

@Composable
fun AppearancePage(title: String, darkLabel: String, mode: DkUiMode) {
    var dark by rememberSaveable { mutableStateOf(false) }
    val config = DkThemeConfig(
        colorMode = if (dark) DkColorMode.DARK else DkColorMode.LIGHT,
    )
    DkTheme(uiMode = mode, config = config) {
        DkScreen(title = title) {
            DkGroupItem(index = 0, count = 1) {
                DkSwitchRow(
                    title = darkLabel,
                    checked = dark,
                    onCheckedChange = { dark = it },
                )
            }
        }
    }
}
```

- **布局**用 `DkScreen` 统一处理安全区、键盘和底部预留。内容最大宽度 720dp，`DkSpacing.page` 在 Miuix 下为 12dp，在 Material 下为 16dp。普通卡片默认圆角 24dp。用 `DkGroupItem` 包裹相邻设置行，分别呈现连续卡片和分段列表。
- **内容**通过 `dkColors()` 获取主题色，用 `DkText` 指定文字角色。用户文案同步维护在对应模块的 `res/values` 和 `res/values-zh-rCN` 中。长列表通过 `DkScreen(lazyContent = …)` 提供稳定键，避免重复嵌套整页纵向滚动。`DkSearchableDropdown` 会保留全部匹配项，`maxVisibleOptions` 控制可滚动区域的高度上限。
- **导航**用 [DkNavigator](app/src/main/java/dev/daji/designkit/navigation/DkNavigator.kt) 切换根标签，详情通过 `push` 入栈。详情页传入 `DkScreen(onBack = …)`，与系统返回共用 `pop`。宿主按路由键保存列表位置，详情键包含组件 ID。

## 悬浮底栏与动效

两套主题共用 [DkBottomBar](components/src/main/java/dev/daji/designkit/ui/DkBottomBar.kt) 和 [DkLiquidBottomBar](components/src/main/java/dev/daji/designkit/ui/DkLiquidBottomBar.kt)。本模板对照 SukiSU 的 `FloatingBottomBar` 悬浮分支，采用固定 4dp 模糊。上游可选的渐进模糊和停靠式 `GlassDock` 未接入。可查看[按压时的透镜效果](screenshots/dock_press.png)。

- **尺寸**采用 64dp 高度、4dp 内缩，每项期望宽度 76dp。屏幕两侧各保留 28dp，窄屏按实测可用宽度均分。底部有系统导航栏时额外留 8dp，无导航栏时留 28dp。
- **玻璃**采样实际滚动页面，应用模糊、24dp 折射与 40% 容器色。移动透镜再采样强调色图标和文字副本，副本不接收点击或焦点。按压时透镜从 56dp 放大到约 78dp，副本内容放大至 1.2 倍。
- **交互**在横滑时用 `currentPage + currentPageOffsetFraction` 驱动指示器。直接拖动底栏时，透镜跟随手势，松手后提交目标页。点按切页和横滑吸附共用 `PagerNavigationSpringSpec`。关闭玻璃、缺少取样层或设备不支持运行时着色器时，实色底栏保留手势和回弹。
- **接入**独立页面可把 `DkBottomBar` 放入 `DkScreen(bottomBar = …)`，由页面录制背景。多页共享底栏时，参照 `DesignKitApp.kt` 将底栏放在 `HorizontalPager` 上层，传入 `LocalDkBackdrop`、可见状态和连续页码。只录制页面，避免底栏采样到自身。

建议在亮色和深色下分别慢拖、跨页点击、快速反向滑动，检查图标是否重影、末行是否可完整滚入视野。倾斜高光和不同 GPU 上的流畅度需用真机验证。

## 组件开发与检查

- [公开函数与令牌](api/designkit.json) 提供可检索的签名快照。[DkChoices.kt](components/src/main/java/dev/daji/designkit/ui/DkChoices.kt) 负责单选、多选和筛选标签。[DkFields.kt](components/src/main/java/dev/daji/designkit/ui/DkFields.kt) 提供表单、数字、密码、多行及 HEX 颜色输入。[DkFeedback.kt](components/src/main/java/dev/daji/designkit/ui/DkFeedback.kt) 提供进度、骨架、反馈、错误与结果等状态。[DkNavigation.kt](components/src/main/java/dev/daji/designkit/ui/DkNavigation.kt) 提供侧栏、菜单及页面操作。
- 新增组件时同步 DkCatalog、CatalogIcons、Showcase 或 ExtraPreviews 和两套资源。运行 `python scripts/verify.py` 核对目录、签名、令牌和中英文资源。审阅变化后可用 `--write` 刷新基准。通过 `--compile` 编译所有代码片段及本页示例，另传 `--skill ../skills/android-designkit` 可编译同级可信技能包中的示例。脚本使用 Python 3.10+，编译结束会清理临时源码。
- 开发时运行 `./gradlew :app:testDebugUnitTest lintDebug`。连接测试设备后运行 `./gradlew :app:connectedDebugAndroidTest`，会安装测试应用。使用独立模拟器避免影响日常应用数据。Windows 将命令开头替换为 `.\gradlew.bat`。现有测试覆盖两种风格的目录预览、禁用与选中语义、手势取消、表单以及路由与偏好恢复。视觉检查和限制见[验证记录](docs/verification.md)。
- 复用源码时优先参考项目版本目录与模块依赖。运行 `./gradlew :core:assembleRelease :components:assembleRelease` 生成两个模块各自的 `build/outputs/aar/*-release.aar`。以文件方式接入时需要同时导入两个 AAR，并按各模块 build.gradle.kts 提供 Compose、Miuix 和 material-color-utilities 等依赖。使用 minSdk 24 的宿主还需核对 [Manifest](app/src/main/AndroidManifest.xml) 的 blur 和 glass 合并设置及低版本运行时回退。
- 玻璃关闭且使用独立页面底栏时可将 captureBackdrop 设为 false。作为嵌入式表单使用时让宿主保存输入，避免在示例内存储密码等敏感数据。降低动效设置覆盖页间转场、卡片和底栏，不会移除每个第三方控件的原生反馈。

## 设计技能与许可

配套 [android-designkit 技能](https://github.com/gxy1110/android-designkit-skill) 提供页面配方、组件索引、玻璃动效排查和截图检查方法。使用完整源码包时，可直接从同级的 `../skills/android-designkit/SKILL.md` 开始，按本地模板核对接口。

代码沿用 SukiSU Nova 的 **GPL-3.0-or-later**，见 [LICENSE](LICENSE)。部分玻璃与动效代码沿用原文件的 Apache-2.0 声明。模板未附带 SukiSU 的角色插画与单独授权的图标。
