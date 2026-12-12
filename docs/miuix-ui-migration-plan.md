# Mihon 的 Miuix UI 重写考察与实施规划

考察日期：2026-12-12。本文是源码考察与实施建议，不代表已完成依赖接入、编译或设备验证。

## 已确定的方向与范围

以 `../miuix/example` 为标准参考应用，使用 Miuix 的页面结构、主题、组件和交互动效重写应用内界面，覆盖主题、页面布局、交互反馈、弹窗、菜单、阅读器操作界面及异常状态。逐阶段交付，每个阶段保持应用可以正常使用，最终移除迁移范围内的旧 Material 界面实现。

本轮修订落实三个方向：提高 SDK、使用 `miuix-nav` 替换 Navigation 3、UI 设计对齐 `miuix/example`。SDK 具体版本按下文方案实施；不再以兼容 API 26、沿用 Nav3 或只替换旧布局的控件为迁移前提。

保留业务逻辑、数据库、下载及同步服务、扩展协议、ViewModel 和现有路由的业务含义，导航运行时与页面组织按新方案重做。阅读器的图片解码、缩放、翻页和长条渲染继续使用现有引擎，重写其操作界面、状态提示和章节过渡。Miuix 是 UI 组件库，不能替代这些漫画渲染能力。

桌面小组件、通知、系统权限和系统分享界面受 Android 平台约束：能够自绘的部分统一视觉，系统绘制部分遵循平台能力。若目标还包含替换阅读引擎，应单独规划，避免将其混入 UI 重写。

## 考察依据

| 项目 | 本地快照 | 观察 |
| --- | --- | --- |
| Mihon | `2cf5477dd` | Android Kotlin / Compose，多模块；已有 Navigation 3 |
| Miuix | `5acd6ecc` | Compose Multiplatform；README 明确标注实验性 API |
| Miuix 版本配置 | `0.9.5` | 非 release 构建默认添加 Git 哈希及 SNAPSHOT 后缀，不等于已确认 Maven Central 发布版本 |

源码规模统计：`app/src/main/java` 有 631 个 Kotlin 文件，其中 174 个直接导入 Material 3；`presentation-core/src` 有 40 个 Kotlin 文件，其中 31 个直接导入 Material 3。`AppNavGraph.appEntries()` 注册 45 个应用级入口，主页另有书架、更新、历史、浏览、更多五个顶层页。

这些数字用于定位迁移规模，不等于完整页面数或工作量：一个文件可能包含多个界面，间接依赖主题的组件、View 界面和第三方 UI 也需要单独盘点。

关键入口：

- `app/src/main/java/eu/kanade/tachiyomi/ui/main/MainActivity.kt`：主界面宿主。
- `app/src/main/java/eu/kanade/tachiyomi/ui/home/HomeScreen.kt`：五个主页、导航栏/导航轨、标签状态及重选事件。
- `app/src/main/java/mihon/core/navigation/AppNavGraph.kt`：应用级路由注册。
- `core/navigation/src/main/kotlin/mihon/core/navigation/`：导航栈、预测返回、离场输入保护、双栏设置及覆盖层场景。
- `app/src/main/java/eu/kanade/presentation/theme/TachiyomiTheme.kt`：Material Expressive 主题、多配色及 AMOLED。
- `app/src/main/java/eu/kanade/presentation/more/settings/`：设置模型、渲染入口和控件。
- `app/src/main/java/eu/kanade/tachiyomi/ui/browse/extension/details/SourcePreferencesScreen.kt`：保留 AndroidX Preference 模型，以 Compose 绘制扩展设置，并处理自定义输入。
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/ReaderActivity.kt`：独立阅读器宿主及交互协调。
- `app/src/main/java/eu/kanade/tachiyomi/ui/reader/viewer/ReaderThemedContent.kt`：阅读器自身夜间模式与应用主题的边界。
- `presentation-widget/`：Glance 小组件，不是普通 Compose UI。

## 依赖与平台可行性

| 项目 | Mihon | 本地 Miuix | 判断 |
| --- | --- | --- | --- |
| Kotlin | 2.5.0 | 2.5.0 | 配置一致 |
| Android Gradle Plugin | 9.5.3 | 9.5.3 | 配置一致 |
| Compose | AndroidX BOM 2026.12.00 | Compose Multiplatform 1.13.0 | 需要检查 Android 实际解析版本，不能仅据版本号判定兼容 |
| compileSdk | 37.2 | 37.2 | 保持 37.2，已与示例一致 |
| targetSdk | 36 | 示例为 37 | 规划提高至 37，对齐示例并验证平台行为变化 |
| minSdk | 26 | 常规 UI 为 24；blur 为 33 | 规划提高至 33（Android 13），满足示例玻璃效果依赖 |
| Java / 工具链 | Java 配置 17 | JVM toolchain 21 | 接入前检查构建 JDK、Android 产物字节码与消费者兼容性 |
| 模糊 | 无此次新增依赖 | `miuix-blur` 最低 API 33 | 在提高 minSdk 后接入 |
| 玻璃组件 | 无此次新增依赖 | `miuix-glass` 传递依赖 blur | 与 blur 同阶段接入，作为示例默认视觉的一部分 |

接入 `miuix-ui`、`miuix-preference`、`miuix-nav`、`miuix-blur` 与 `miuix-glass`；图标按实际需要加入 `miuix-icons-symbol`。`miuix-material` 是渲染及材质模块，并非 AndroidX Material 3 的兼容层。`miuix-window` 面向桌面窗口，本次 Android 重写不需要引入。

用户已确定提高 SDK；本文将 minSdk 33、targetSdk 37 作为实施版本方案，compileSdk 保持 37.2。minSdk 与 targetSdk 分别解决依赖最低版本和平台行为适配，不能只提高其中一个就视为完成。示例 Android 工程虽引用全局 minSdk 24，但 glass 传递依赖 blur 的最低要求仍为 33，不能直接照抄该配置或强制覆盖 manifest。

实施时同步检查应用与参与打包模块的 SDK 配置、合并 manifest、工具链和 CI 环境。提高 minSdk 意味着 Android 8–12L 用户无法安装新版本，需在 CHANGELOG 与发布说明中写明最低 Android 13，并确认应用商店设备筛选及旧版保留策略。提高 targetSdk 后依据目标 API 37 的实际平台变更逐项检查返回分发、窗口与系统栏、权限、后台下载/前台服务、文件访问和安装扩展；不能从示例能构建推断 Mihon 已兼容。此次仅修改规划，不改 SDK 配置或 `gradle/`。

开发阶段可以评估 composite build 显式替换本地模块，或使用本地发布的固定快照。前者会配置 Miuix 的多平台、示例及文档工程；后者需要让所用传递模块一起发布。先做最小接入试验，再选择方式。正式构建应固定可获取的版本或提交产物，确保 CI 无需依赖某台机器的 `../miuix` 路径。

尚未确认：远程可用发布版本、Android 依赖解析结果、R8 后运行情况、包体增长、性能变化及设备上的组件行为。

## 推荐结构

继续在 `presentation-core` 放置复用的主题支持、布局及交互组件；页面实现留在 `app` 的对应 feature/presentation 目录；路由与状态生命周期继续由 `core/navigation` 管理。当前没有证据需要为此次重写新建一整套 UI 框架模块。

业务页面直接使用 Miuix 基础组件。只为 Mihon 特有且被多处使用的行为提供共享组件，例如带多选操作的工具栏、漫画封面条目和自适应面板；不为每个 Miuix Button/Text 再封装一个同义组件。

主题以示例 `ui/Theme.kt` 的 `ThemeController`、`MiuixTheme` 语义颜色和文字样式为基准，现有配色与 AMOLED 按新语义适配，避免把旧 Material 色值直接套进新布局。迁移期间可以让同一份主题选择同时生成旧 Material 和新 Miuix 主题，供尚未迁移的页面使用。该兼容层需要有移除阶段，不能成为永久双主题体系。

`core/navigation` 改为基于 Miuix Nav 的实现；最终不保留 Navigation 3 运行时、场景、结果总线或导航 UI 依赖。可以在迁移期间将尚未改绘的页面内容挂入新宿主，避免同时维护两套导航栈。阅读器仍是独立 Activity，其进入/退出与内部面板返回需要一并协调。

## 示例设计基线

以下路径均相对于 `../miuix/example/`。以本次记录的 Miuix 提交为参考快照；后续更新库或参考应用时记录差异，避免验收基线随本地源码漂移。

| 设计职责 | 标准参考源码 | Mihon 落地要求 |
| --- | --- | --- |
| 主题与文字 | `shared/src/commonMain/kotlin/ui/Theme.kt`、`AppState.kt` | 复用语义颜色、字阶、圆角和明暗/动态色机制，业务主题服从此体系 |
| 页面与导航外壳 | `shared/src/commonMain/kotlin/AppContent.kt` | Miuix Scaffold、玻璃顶栏、手机悬浮导航栏、宽屏玻璃导航轨及覆盖层层级 |
| 标准内容页 | `shared/src/commonMain/kotlin/MainPage.kt`、`SettingsPage.kt` | 大标题与滚动折叠、Card 分组、SmallTitle、Preference 行、间距与滚动反馈 |
| 主题/关于/许可证 | `shared/src/commonMain/kotlin/ThemeSettingsPage.kt`、`AboutPage.kt`、`LicensePage.kt` | 页面层级和行样式对齐；保留 Mihon 数据源和功能 |
| 窗口与安全区域 | `shared/src/commonMain/kotlin/utils/AdaptiveUtils.kt`、`utils/PageUtils.kt` | 对齐窗口断点、顶栏/导航轨避让、内容 padding、滚动与 backdrop 采样 |
| 弹窗与搜索 | `shared/src/commonMain/kotlin/component/DialogSection.kt`、`BottomSheetSection.kt`、`SearchBarSection.kt`、`SuperSearchBar.kt` | 对齐弹层外观、展示/关闭、搜索展开和键盘处理 |
| 导航与转场 | `shared/src/commonMain/kotlin/navigation/Route.kt`、`Navigator.kt`、`NavigateTestPage.kt`、`NestedNavTestPage.kt`、`MultiScaffoldTestPage.kt` | 类型化路由、NavDisplay、嵌套宿主、返回、转场和状态恢复 |

设计默认值以示例 `AppState()` 为准：系统明暗模式、玻璃顶栏（`topAppBarStyle = 1`）、悬浮玻璃底栏（`useFloatingNavigationBar = true`、`floatingNavigationBarStyle = 1`）、玻璃导航轨（`navigationRailStyle = 1`）、开启 blur 与 squircle；不默认展示演示用 FPS、浮动工具栏或 FAB。示例同时展示普通与玻璃变体，不能把所有演示选项都变成 Mihon 的新设置。运行时 shader 能力判断和无 backdrop 时的可读表面处理仍应沿用示例逻辑，minSdk 提高不等于可忽略渲染能力差异。

主导航保留书架、更新、历史、浏览、更多五个业务入口，但外壳、选中态、图标/文字比例、底部悬浮间距和导航轨布局按照示例重做。示例主页使用 Pager；Mihon 主页切换也按该模式规划，需验证与分类横滑、条目侧滑、多选和阅读器手势的冲突，不能为引入滑动切页而损失原有操作。

自适应断点参照示例：宽度至少 840dp，或宽度至少 600dp 且高宽比小于 1.2 时采用宽屏布局；1200dp 起导航轨展开。设置的列表/详情双栏仍需按 Mihon 内容实现，示例的分栏判断不等于已经提供现有设置场景的替代品。统一处理导航轨叠放时的标题避让与搜索偏移，系统栏和 pane padding 不重复累加。

页面验收需在同设备、窗口尺寸、字体缩放、明暗与动态色条件下对照示例截图和操作录像，核对标题折叠、分组留白、卡片圆角、分隔、玻璃采样、弹层、按压反馈和转场。漫画封面、章节和下载等示例未覆盖的业务内容使用相同设计规则补齐，不沿用旧 Material 页面排版作为默认答案。

若复制或改写示例的实质代码，按仓库要求在落地文件保留来源、版权和 Apache-2.0 许可标识，并将相关许可纳入应用许可证页。许可证页面沿用现有 AboutLibraries 数据能力，不为模仿示例而另抄一套演示 JSON 解析器。

## Miuix Nav 替换方案

参考示例的 `@Serializable sealed interface Route : NavKey`、显式类型参数 `rememberNavBackStack<Route>(...)` 与 `NavDisplay { entry<...> }`。在现有 `core/navigation` 模块迁移共享导航接口，再转换 45 个应用级入口及主页状态；页面调用通过该接口接入，不让各 feature 自行操作互不相关的栈。

| 当前 Navigation 3 能力 | Miuix Nav 迁移工作 | 验收要点 |
| --- | --- | --- |
| AppRoutes / AppNavGraph | 转换 NavKey、序列化和 entry 注册，逐项保持参数与入口映射 | 45 个入口均可到达，外部链接、快捷方式、通知跳转不丢参数 |
| Navigator 的 push/pop/replace/replaceAll/popTo | 以 Miuix back stack 实现现有业务语义 | 根页不可误弹出；目标不存在的 popTo 不清空栈；重复点击不重复打开 |
| 主页嵌套 NavigatorDisplay | 按示例主页 Pager 与应用级 NavDisplay 组织 | 五页查询、分类、滚动与选择状态保存，重选事件与导航栏隐藏正确 |
| TwoPaneSettingsScene | 用 Miuix 页面布局重建列表/详情组合及全屏例外 | 窄宽窗口切换不复制目的地、不丢状态，返回先退出详情 |
| OverlaySheetScene / TrackInfoDialogRoute | 按实际需求用 Miuix 弹层承载，需恢复的入口保留明确状态 | 弹层关闭不误退底层页面，跨双栏覆盖正确，重建后语义一致 |
| Nav3 预测返回与离场输入保护 | 接入 Miuix 返回、NavDisplayEffects 和转场处理 | 返回完成/取消、动画中重复输入、键盘和未保存编辑正确 |
| LocalResultEventBus / ResultEffect | 将主页状态、导航请求和一次性结果迁到有明确归属的状态或事件通道 | 不漏收、不重复消费、不同页面实例间不串结果 |
| 页面生命周期 / ViewModel / saved state | 接入 Miuix entry 的状态保存、LifecycleOwner 和 ViewModelStore | Metro 注入可用；切页不误销毁，出栈正确清理，进程恢复正确 |

示例 `Navigator.push` 会阻止栈内任何相等 key 再次入栈，而 Mihon 目前只跳过相同栈顶并为重复内容键区分实例，不能直接照抄其辅助类。先制定目的地身份规则：只需一个实例的入口明确复用策略，需要多次打开的同类页面携带可保存的实例标识；按实际重复路径验证内容键唯一性，避免栈内重复 key 导致运行时失败。保存/恢复的是路由与必要状态，不把完整漫画对象或临时回调塞进路由。

当前 `miuix-nav` 的 NavController 文档明确将结果通道延后，不能假定存在 `navigateForResult/setResult/observeResult`。迁移清单至少包括 `TabEvent`、`ShowBottomNavEvent`、主页重选、`LibrarySearchEvent`、`BrowseShowExtensionsEvent` 和来源迁移的 `MatchOverrideEvent`。持续状态放在所属状态持有者；导航请求和一次性结果按接收实例定向消费，明确接收方尚未挂载、切后台及进程重建时的规则。依据这些真实调用设计最小实现，避免新增通用事件框架，最终移除全部 Nav3 result imports。

默认导航动效对齐示例 `NavTransitions.MiuixDefault`、圆角裁剪与 dim；示例默认开启预测返回、关闭额外页面 swipe-back。Mihon 离场期间的输入保护及未保存内容拦截仍必须落实，不机械照抄示例默认关闭输入阻断的配置。只有具体入口需要时才使用 Expansion 或跨 Activity 转场，不把所有演示动画暴露为产品设置。

返回处理按当前焦点和弹层状态协调：输入法、菜单/弹窗/面板、页面内编辑或选择模式、详情页栈及 Activity 退出均需覆盖。独立 ReaderActivity、WebView/OAuth 宿主与应用栈不能各自消费同一次返回；旋转、进程恢复、预测返回取消后都需验证页面状态与 ViewModel 生命周期。

## 组件与交互映射

下表是候选映射；组件存在不等于语义完全等价，实施时逐项验证。

| 现有能力 | Miuix 候选 | 必须保留或补齐的行为 |
| --- | --- | --- |
| 应用主题 | `MiuixTheme`、颜色方案、`ThemeController` | 明暗模式、动态色、现有主题、AMOLED、阅读器独立模式 |
| 页面骨架与顶栏 | `Scaffold`、`TopAppBar` | 滚动折叠、多选模式、操作按钮、系统栏和键盘避让 |
| 底部导航 / 平板导航轨 | 按示例默认使用玻璃悬浮导航栏 / 玻璃导航轨 | 五个主页、徽标、重选事件、滚动位置、按需隐藏 |
| 搜索与页签 | `SearchBar`、`TextField`、`TabRow` | 输入法搜索、清除、查询恢复、来源切换、焦点 |
| 设置项 | `miuix-preference` 的 Switch/Checkbox/Slider/Arrow/Spinner 等 | 值校验、禁用与依赖、搜索高亮、持久化 |
| 对话框 / 面板 | `OverlayDialog`、`OverlayBottomSheet` 或 Window 变体 | 返回顺序、点击外侧、拖动关闭、键盘、旋转恢复 |
| 菜单 | `miuix-preference` 的 Overlay/Window 菜单 | 锚点、屏幕边缘、遮挡、滚动及返回关闭 |
| 轻提示 / 进度 / 刷新 | Snackbar、ProgressIndicator、PullToRefresh | 操作撤销、错误重试、刷新反馈、无障碍描述 |
| 漫画卡片 / 章节 / 下载条目 | Miuix Card、基础布局及现有业务内容 | 封面加载、多选、拖动排序、左右滑动、进度和徽标 |
| 筛选胶囊、复杂选择器、垂直阅读进度条 | 先审查 Miuix API，再用 Foundation 组合缺失部分 | 不缩减筛选能力、精度、手势与无障碍操作 |
| 许可证 / 富文本 / WebView | 保留数据及内容能力，重写外壳或渲染控件 | 许可证完整可读、编辑能力、链接、登录与文件选择 |

Miuix `Scaffold` 自带 popup host，并协调嵌套 popup/dialog 状态；现有自定义 Scaffold 向顶栏传递 scroll behavior，接口不同。不能批量替换 import 后就认为页面完成。应先明确根宿主、页面骨架、覆盖层各自的职责，验证弹窗跨双栏的显示范围及返回优先级。

扩展设置继续保留 AndroidX Preference 对象、SharedPreferences、变更监听和扩展回调，仅替换绘制与标准对话框。扩展提供的自定义 EditText 行为需要保留 Android View 互操作，不能直接改成不执行其回调的普通 TextField。

许可证页当前直接使用 AboutLibraries 的 Material 3 `LibrariesContainer`，需要迁移其展示。不能为移除 Material 而丢失许可数据；新增 Miuix 依赖也应出现在应用许可证界面。

## 页面范围与完成条件

| 范围 | 包含内容 | 关键验收 |
| --- | --- | --- |
| 公共外壳 | 主 Activity、五页导航、主题、顶栏、弹窗、提示、空/加载/错误状态 | 手机和平板、返回和恢复、窗口 inset 正常 |
| 设置与更多 | 设置首页、各设置子页、搜索、外观、关于、许可证、支持、新版本 | 每类设置可读可写；搜索定位、高亮、双栏保持 |
| 书架 | 分类、网格/列表、搜索、排序、筛选、多选、批量动作 | 分类与位置恢复；所有原操作仍可达 |
| 更新 / 历史 / 即将更新 | 筛选、刷新、续读、删除、撤销 | 跳转正确；删除与撤销语义一致 |
| 浏览 | 来源、扩展、详情、仓库、来源设置、全局及单源搜索、筛选 | 空/失败/分页；安装授权；自定义扩展设置 |
| 漫画详情 | 信息、章节、筛选、下载、分类、备注、封面、追踪 | 长标题、长列表、多选、编辑、登录与同步 |
| 下载及迁移 | 队列、排序、暂停/重试、来源迁移配置、列表与退出确认 | 运行任务不因界面切换丢失；取消及错误路径 |
| 阅读器 | 顶底栏、页码、章节导航、设置、页面动作、错误/加载、章节过渡 | 翻页/长条/WebGPU 路径；横竖屏；独立夜间模式 |
| 其他入口 | 首次启动、解锁、崩溃、深链接、WebView、OAuth 宿主、统计、调试 | 外部唤起、系统返回、安全显示、诊断功能 |
| 平台界面 | 桌面小组件、通知、启动窗口、系统操作 | 能自绘部分视觉协调；系统行为继续可用 |

## 分阶段实施

### 阶段 0：冻结范围与建立基线

列出全部应用入口、主页、对话框及关键状态，为主要路径录制当前行为并保存截图。记录手机/平板布局、主题、阅读器模式、启动和滚动性能。同时建立 `miuix/example` 的目标视觉基线，记录提交、默认设置和截图环境。冻结 SDK 方案（min 33 / target 37 / compile 37.2）、Miuix Nav 路由清单与示例默认玻璃设计；保留现有功能和阅读引擎。

完成条件：有可逐项勾选的页面/状态清单、基准截图和回归路径；实施者能明确某个页面的“完成”具体包括什么。

### 阶段 1：SDK、依赖、导航替换与高风险原型

提高 SDK，验证本地依赖方式、Android Compose 解析、Java 工具链与 release 构建。先完成示例风格的玻璃顶栏、底栏/导航轨、列表、设置、搜索、菜单和面板原型；验证 Miuix Nav 的重复路由、返回、双栏、覆盖层、结果传递、Metro ViewModel 和进程恢复，再将全应用入口切换到新宿主。尚未改绘的页面可暂时保留内容实现，但不以 Nav3 继续承担导航。在阅读器中验证设置面板、章节过渡、独立明暗模式及 Activity 边界。

完成条件：API 33 和目标 API 37 环境均可运行，release/R8 产物可安装；全部路由由 Miuix Nav 驱动，Nav3 场景和结果总线不再被业务依赖；返回、键盘、旋转、进程恢复和双栏路径通过验证。原型外观与示例基线一致，构建兼容性和阅读器主题边界已解决，再大规模迁移页面。

### 阶段 2：公共主题、组件与设置闭环

按示例落实颜色、字阶、字重、间距、圆角、分组卡片、选中与禁用状态；实现过渡主题兼容。迁移设置渲染入口及常用控件，再迁移设置页面、更多、关于和许可证。保持设置模型和键值不变，覆盖搜索高亮、配置依赖和扩展自定义设置。

完成条件：手机和平板上的设置从进入到修改、生效、返回、重启恢复形成完整闭环；旧页面在迁移期的颜色可预测。

### 阶段 3：主页外壳与日常浏览

在阶段 1 已切换的新导航外壳中补齐徽标、重选和自适应细节，依次完成书架、更新、历史和即将更新的示例风格布局。处理分类页签、多选模式、导航栏隐藏、列表/网格、刷新、删除撤销和状态恢复。

完成条件：五个主页的导航与状态保存正常，核心列表路径完成，未迁移的浏览页仍能从新外壳正常进入。

### 阶段 4：内容获取与漫画详情

完成浏览、扩展、搜索、来源筛选、漫画详情、章节、备注和追踪；完成下载、分类管理及来源迁移。基于阶段 2 已验证的扩展设置绘制继续迁移相关入口。

完成条件：搜索 → 打开漫画 → 加入书架 → 下载 → 阅读的完整路径可用；扩展、追踪和迁移的失败与取消路径不丢失。

### 阶段 5：阅读器完整重写

在阶段 1 原型基础上，迁移阅读器所有操作界面及内容状态。覆盖分页、长条、双页、WebGPU 相关路径，测试亮度、滤镜、方向、自动翻页、音量键和手势与新面板的冲突。

完成条件：应用与阅读器明暗模式的组合均可读；工具栏显隐和面板返回正确；图片渲染、阅读进度及章节切换不回退。

### 阶段 6：全入口验收与旧实现清理

补齐首次启动、安全、崩溃、WebView、外部链接和其他独立宿主。移除过渡主题及不再使用的 Material 组件、资源和依赖；核对并删除全部 Nav3 runtime/UI/result/Scene 依赖、旧转场和无效导航资源。对第三方依赖继续保留的 Material 部分逐项说明原因；若仍有旧界面由它们直接绘制，就不能宣布应用内 UI 已全部迁移。

完成条件：清单中的全部页面和状态有结果；完成设备回归、release/R8 检查、性能对比和许可证核对。按实际变更更新 CHANGELOG。

阶段按依赖关系拆分，不据文件数量承诺工期。阶段 1、2 完成后，依据真实适配成本估算其余工作；阅读器和扩展兼容性应单独留出验证时间。

## 验证安排

每个实现提交前按仓库要求执行 `./gradlew check`，修复失败，不能跳过或禁用检查。UI 或行为变更必须在设备/模拟器验证所触及的全部路径，报告实际结果及未覆盖项。只有规划文档的此次考察未运行该检查，也没有创建提交。

设备组合至少覆盖最低 API 33 与目标 API 37，并加入可用的中间版本，包含手机与平板/可调整窗口环境。提高 SDK 后补测旧版本升级安装与数据保留、权限拒绝、后台下载与扩展安装；低于 API 33 的系统不再作为新版本支持目标。主要状态维度包括：

- 浅色、深色、AMOLED、动态色；应用与阅读器模式不同。
- 横竖屏、分屏、窗口缩放、刘海/系统栏、键盘弹出。
- 正常返回、预测返回完成与取消、面板打开时返回、快速重复点击、同类路由多实例、popTo 目标不存在、跨 Activity 返回。
- 旋转、后台恢复、进程重建后的标签、查询、滚动、对话框及选中状态；结果消费与 ViewModel 清理。
- 同环境对照示例的玻璃外观、顶栏折叠、分组留白、导航轨避让与转场；blur 开启及 shader 不可用时的可读性。
- 空数据、长标题、大字体、RTL、TalkBack、禁用控件及触摸目标。
- 离线、网络错误、分页失败、权限拒绝、任务进行中和取消操作。

对导航状态、扩展 Preference 回调及数据动作采用有行为价值的自动化验证；视觉与手势在设备上验收。避免为简单外观替换编写只复述实现的测试。性能对比使用相同数据和设备，关注启动、书架/章节长列表滚动、弹窗动效、阅读器帧表现和内存，确认后更新相关 baseline profile。

## 当前验证限制与下一步

本次完成静态源码与本地文档考察，未修改应用代码、构建配置或 `gradle/`，未运行应用，也未验证依赖接入。当前 PATH 可找到 Java，未找到 adb；这不等于已确认机器完全没有 Android SDK，需要在实施阶段配置和确认设备环境。

下一步应实施阶段 0 与阶段 1：形成现有功能和示例设计两套基线，提高 SDK，交付可在设备运行的示例风格原型与 Miuix Nav 导航闭环，再按页面迁移。本文中的最低版本与导航方案已替换原先保留 API 26 / Navigation 3 的建议；实际兼容性仍以构建和设备结果为准。
