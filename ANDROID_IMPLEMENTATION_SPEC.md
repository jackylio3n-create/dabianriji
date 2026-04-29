# Android 实现规格文档

## 1. 实现目标

本文件用于将 [APP_REQUIREMENTS.md](D:\Project\shit\APP_REQUIREMENTS.md) 进一步细化为可直接开发的 Android 实现规格。

本项目的实现边界如下：

- 仅开发 Android 端
- 使用原生 Android 官方推荐架构
- App 页面 UI 需尽量严格对齐现有原型文件
- 不使用演示数据、假数据、静态测试列表
- 页面展示直接基于真实运行数据

原型参考文件：

- `home/screen.png`
- `calendar/screen.png`
- `home/code.html`
- `calendar/code.html`
- `DESIGN.md`

## 2. 技术方案

### 2.1 技术栈

建议采用以下原生 Android 技术方案：

- `Kotlin`
- `Jetpack Compose`
- `Navigation Compose`
- `ViewModel`
- `StateFlow` / `Flow`
- `Room`
- `DataStore`（如后续需要轻量配置）
- `Material 3` 基础能力，但 UI 样式以原型为准，不直接套默认组件视觉

### 2.2 架构模式

采用官方推荐的分层架构，建议结构如下：

- `ui`
- `domain`
- `data`

推荐职责划分：

- `ui`：页面、组件、状态收集、用户交互
- `domain`：业务模型、用例、排序和展示规则
- `data`：本地数据库、DAO、Repository、时间来源封装

### 2.3 架构原则

- UI 层不直接访问数据库
- 所有页面数据通过 `ViewModel` 暴露
- Repository 作为唯一数据入口
- 页面展示全部来自真实本地数据和系统当前时间
- 禁止在 UI 中写死示例列表、示例时间、示例月份

## 3. UI 还原要求

### 3.1 总要求

- 页面结构、信息层级、排版节奏需尽量贴合原型
- 黑白灰单色体系必须保持一致
- 保留极简风格、大圆角和胶囊按钮
- 不使用阴影
- 不自行增加卡片感、渐变、彩色强调或额外装饰
- 文字大小、粗细、留白、分割线和底部导航风格需尽量贴近原型

### 3.2 首页 Home 还原要求

需保持以下视觉结构：

- 顶部品牌区：左侧图标 + `TRACKER`
- 中部大号当前时间
- 时间下方日期文本
- 居中大图标
- 醒目的 `LOG NOW` 胶囊按钮
- 下方 `TODAY'S LOGS` 区域
- 底部双标签导航

### 3.3 日历页 Calendar 还原要求

需保持以下视觉结构：

- 顶部月份标题，例如 `OCT`
- 右上 `MONTH / YEAR` 切换样式
- 星期标题行
- 月历网格
- 下方选中日期标题和条数
- 记录列表
- 底部双标签导航

### 3.4 YEAR 占位要求

- `YEAR` 仅保留样式和不可用占位
- 本期不进入真正的年视图页面
- 若用户点击 `YEAR`，可不响应，或仅保持选中不可切换状态，但不应跳转到未实现页面

## 4. 导航设计

### 4.1 导航结构

采用底部导航，包含：

- `Home`
- `Calendar`

### 4.2 导航实现建议

使用 `Navigation Compose` 实现两个一级路由：

- `home`
- `calendar`

### 4.3 页面状态保持

底部导航切换时应尽量保留页面状态，包括：

- 日历页当前所在月份
- 日历页当前选中日期
- 首页当前滚动位置

## 5. 数据设计

### 5.1 数据原则

本项目不使用测试数据或静态样例数据。

具体要求：

- 首次安装后数据库为空
- 首页无记录时展示空状态
- 日历无记录日期不显示打点/描边状态
- 所有时间信息来自设备当前本地时间
- 所有记录列表来自本地真实持久化数据

### 5.2 数据实体

建议定义本地实体 `BowelLogEntity`：

```kotlin
@Entity(tableName = "bowel_logs")
data class BowelLogEntity(
    @PrimaryKey val id: String,
    val loggedAtEpochMillis: Long,
    val localDate: String,
    val note: String? = null
)
```

字段说明：

- `id`：唯一标识，建议使用 UUID
- `loggedAtEpochMillis`：真实记录时间
- `localDate`：按本地时区计算后的日期字符串，建议格式 `yyyy-MM-dd`
- `note`：预留备注字段，本期可不在 UI 中开放编辑

### 5.3 DAO 能力

至少需要以下查询与写入能力：

- 插入一条记录
- 删除一条记录
- 查询某天全部记录，按时间倒序
- 查询当天全部记录，按时间倒序
- 查询某月内所有有记录的日期
- 统计某天记录数

## 6. 状态与业务流

### 6.1 首页状态

建议定义 `HomeUiState`，至少包含：

```kotlin
data class HomeUiState(
    val currentTimeText: String,
    val currentDateText: String,
    val todayLogs: List<BowelLogItemUi>,
    val isLogging: Boolean,
    val showSuccessFeedback: Boolean,
    val isEmpty: Boolean
)
```

说明：

- `currentTimeText` 和 `currentDateText` 来自系统时间
- `todayLogs` 必须来自数据库真实数据
- `isLogging` 用于防止重复点击

### 6.2 日历页状态

建议定义 `CalendarUiState`，至少包含：

```kotlin
data class CalendarUiState(
    val visibleMonth: YearMonth,
    val selectedDate: LocalDate,
    val today: LocalDate,
    val daysWithLogs: Set<LocalDate>,
    val selectedDateLogs: List<BowelLogItemUi>,
    val selectedDateEntryCount: Int,
    val isSelectedDateEmpty: Boolean
)
```

### 6.3 新增记录流程

点击 `LOG NOW` 后执行：

1. 读取系统当前本地时间
2. 构造真实记录对象
3. 写入 Room
4. 刷新首页当天列表
5. 刷新日历有记录日期集合
6. 若当前选中日期是今天，同步刷新日历明细
7. 显示轻量成功反馈

### 6.4 删除记录流程

删除一条记录后执行：

1. 从 Room 删除该记录
2. 重新查询当天列表或选中日期列表
3. 重新计算该日期是否仍有记录
4. 更新首页与日历页状态

## 7. 首页实现规格

### 7.1 当前时间显示

- 使用设备本地时区
- 至少按分钟刷新
- 不允许使用写死时间如 `14:28`
- 时间显示应在页面存活期间自动更新

实现建议：

- ViewModel 中基于 ticker 或定时协程刷新
- 仅更新时间文本，不触发无关大范围重组

### 7.2 当前日期显示

- 使用设备本地时区
- 格式需与原型风格一致，例如星期 + 月份 + 日期
- 不允许使用静态日期占位

### 7.3 LOG NOW 行为

- 点击即保存
- 不弹确认框
- 保存完成后提供轻量成功反馈
- 提交期间短暂锁定按钮，避免误触连点

### 7.4 当天列表

- 数据源为今天的真实记录
- 按倒序排列
- 每项展示时间
- 每项支持删除

### 7.5 空状态

当天没有记录时：

- 显示空状态文案
- 不显示假列表占位
- 仍保留 `LOG NOW` 主按钮

## 8. 日历页实现规格

### 8.1 月份展示

- 默认展示当前月份
- 顶部标题根据当前展示月份动态变化
- 不允许写死为 `OCT`

### 8.2 月份切换

- 支持左右滑动切换月份
- 切换后更新整个月历网格和下方明细

实现建议：

- 使用 `HorizontalPager` 或等价手势能力
- 页面切换以 `YearMonth` 为中心状态

### 8.3 日期状态规则

- 普通日期：默认文本样式
- 有记录日期：空心圆描边
- 选中日期：实心黑圆
- 今天：需与选中日期区分

建议优先级：

1. 选中日期
2. 今天
3. 有记录日期
4. 普通日期

### 8.4 日期点击行为

- 点击任意日期后更新选中日期
- 下方明细区刷新为该日期数据
- 若该日无数据，展示空状态

### 8.5 明细列表

- 数据源为选中日期的真实记录
- 按倒序排列
- 支持删除
- 当选中日期不是今天时，不显示固定 `TODAY`，应显示合理日期文本

## 9. Repository 与 UseCase 设计

### 9.1 Repository 接口建议

```kotlin
interface BowelLogRepository {
    fun observeLogsByDate(date: LocalDate): Flow<List<BowelLog>>
    fun observeDaysWithLogsInMonth(month: YearMonth): Flow<Set<LocalDate>>
    suspend fun insertLog(loggedAt: ZonedDateTime)
    suspend fun deleteLog(id: String)
}
```

### 9.2 UseCase 建议

建议至少拆出以下用例：

- `AddBowelLogUseCase`
- `DeleteBowelLogUseCase`
- `ObserveTodayLogsUseCase`
- `ObserveLogsByDateUseCase`
- `ObserveDaysWithLogsInMonthUseCase`

## 10. 时间与格式化约束

### 10.1 时间来源

- 所有时间必须来源于设备系统时间
- 所有日期计算必须基于设备本地时区

### 10.2 格式化建议

建议封装统一的时间格式化器，避免 UI 层散落格式逻辑。

至少包含以下格式：

- 首页大号时间
- 首页日期文案
- 列表时间
- 日历详情标题日期
- 相对日期文案，例如 `Today`

## 11. 禁止事项

以下实现方式不允许进入正式版本：

- 首页写死 `14:28`
- 首页写死 `MONDAY, OCT 23`
- 首页写死两条记录列表
- 日历页写死 `OCTOBER 13 / 2 Entries`
- 使用假数据预填数据库
- 用静态数组模拟“有记录日期”
- UI 先写死原型数据再不接入真实状态

说明：开发阶段可以临时调试，但提交到主干或交付版本前必须全部替换为真实运行数据。

## 12. 测试与验收重点

### 12.1 功能验收

- 首次安装打开时，首页和日历能正确显示空状态
- 点击 `LOG NOW` 后立即产生一条真实记录
- 首页列表实时更新
- 日历对应日期实时变为“有记录”
- 删除记录后首页和日历同时更新
- 左右滑动可切换月份
- 切换月份后日期打点正确
- 返回当前月后数据仍正确

### 12.2 真实数据验收

- 重启 App 后记录仍存在
- 不依赖任何模拟接口
- 不依赖任何预置样例数据
- 当前时间和日期随系统时间变化而变化

### 12.3 UI 验收

- 首页视觉结构与 `home/screen.png` 基本一致
- 日历页视觉结构与 `calendar/screen.png` 基本一致
- 底部导航风格一致
- 黑白灰视觉系统一致
- 间距、字号、圆角和分割线风格一致

## 13. 推荐目录结构

```text
app/
  src/main/java/.../
    data/
      local/
      repository/
    domain/
      model/
      repository/
      usecase/
    ui/
      navigation/
      home/
      calendar/
      components/
      theme/
    common/
      time/
      formatter/
```

## 14. 一句话实现要求

用原生 Android 官方架构实现一个只做 Android 端的离线排便记录 App，UI 尽量还原现有原型，所有页面直接绑定真实本地数据和系统时间，不允许保留任何写死的原型示例数据。
