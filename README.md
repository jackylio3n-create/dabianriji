# 排便日记

一个极简离线 Android 排便记录 App。应用专注于两件事：一键记录当前排便时间，以及通过月历回看历史记录分布和某一天的详细记录。

## 功能特点

- 一键记录当前本地时间
- 首页展示当天记录列表
- 支持删除单条记录
- 月历查看有记录的日期
- 左右滑动切换月份
- 点击日期查看当天记录明细
- 首页和日历页数据实时同步
- 完全离线使用，不需要登录、联网或服务器

## 技术栈

- Kotlin
- Jetpack Compose
- Material 3
- Android Navigation Compose
- Room
- Kotlin Coroutines / Flow
- Gradle Kotlin DSL

## 项目结构

```text
app/src/main/java/com/tracker/bowel/
  common/       时间与格式化工具
  data/         Room 数据库、DAO、Repository 实现
  domain/       领域模型、Repository 接口、UseCase
  ui/           Compose 页面、导航、主题
```

主要页面：

- `Home`：快速记录和查看今天的记录
- `Calendar`：按月查看记录分布和某一天的明细

## 安装包

已构建的调试安装包放在：

```text
releases/tracker-debug-v1.0.apk
```

可以下载该 APK 到 Android 设备上安装测试。该文件是 debug 包，仅用于本地测试和功能预览。

## 本地构建

构建前请确保已安装 Android Studio 或 JDK 17，并配置好 Android SDK。

在项目根目录执行：

```bash
./gradlew assembleDebug
```

Windows 如果使用本项目自带的本地 Gradle 缓存工具目录，可以执行：

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\.tools\gradle-8.7\bin\gradle.bat assembleDebug
```

构建成功后，APK 会生成在：

```text
app/build/outputs/apk/debug/app-debug.apk
```

如果需要把新的安装包随仓库一起发布，可以将生成的 APK 复制到 `releases/` 目录。

## 设计原则

- 极简优先：记录动作尽量一步完成
- 离线优先：全部数据保存在本地
- 查看清晰：通过首页列表和月历分布快速理解记录情况
- 操作直接：只保留记录、查看和删除三类核心操作

## 当前范围

当前版本只包含移动端竖屏场景，主要实现首页、月历查看、记录明细和删除能力。不包含账号、云同步、导出、提醒、统计报表或多设备同步。
