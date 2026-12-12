# EduTrack

**English** | [中文](#中文)

EduTrack is a local-first study progress tracker for Android. It helps you log
study sessions, organise them by subject, set weekly goals and review how your
time is distributed — entirely offline, with no account and no network
permission.

<p align="center">
  <img src="docs/screenshots/dashboard.png" width="240" alt="Dashboard" />
  <img src="docs/screenshots/history.png" width="240" alt="Session history" />
  <img src="docs/screenshots/stats.png" width="240" alt="Progress and stats" />
</p>

## English

### Features

- **Dashboard** — today's study time, a weekly goal ring, the current streak,
  per-subject progress and the most recent sessions.
- **Log / edit a session** — subject picker, duration chips plus free numeric
  input, date picker, notes with a 300-character counter and inline validation.
- **History** — sessions grouped by day and filtered by subject and by
  _all time / this week / this month_.
- **Session detail** — the full record with edit and delete actions; deleting
  asks for confirmation.
- **Subject manager** — create, edit and delete subjects with a colour tag and
  a weekly goal. Duplicate names are rejected, and deleting a subject also
  removes its sessions.
- **Progress & stats** — all-time totals, current streak, weekly goal progress,
  a seven-day bar chart and hours by subject.
- **Feedback and empty states** — a Snackbar confirms every create, update and
  delete, and each empty list points to the next useful action.

### Tech stack

| Layer | Technology |
| --- | --- |
| UI | Kotlin, Jetpack Compose, Material 3 |
| Architecture | MVVM with a single `EduTrackViewModel`, an immutable `EduTrackUiState` and `StateFlow` |
| Persistence | Room 2.8.5 with two entities, DAOs, `@Relation` and a foreign-key cascade |
| Navigation | Navigation Compose 2.10.2 with typed route helpers |
| Async | Kotlin coroutines and Flow |
| Build | Gradle 9.5.0, Android Gradle Plugin 9.3.3, Kotlin 2.2.10, KSP |
| SDK | minSdk 26, compileSdk / targetSdk 37 |

### Architecture

<img src="docs/architecture.png" width="820" alt="EduTrack architecture: Compose UI, ViewModel, Repository and Room" />

- One ViewModel is shared by every destination, so Room-backed data stays
  consistent while the user navigates.
- `uiState` combines the subject and session flows and derives today's minutes,
  the weekly goal, the streak and the seven-day totals.
- The History screen re-queries Room when a filter changes instead of filtering
  a large in-memory list.
- The repository is the only layer that touches DAOs, which keeps SQL out of the
  UI and makes the data source replaceable.

### Screens

| Dashboard | History | Progress & Stats |
|:---:|:---:|:---:|
| <img src="docs/screenshots/dashboard.png" width="230" alt="Dashboard" /> | <img src="docs/screenshots/history.png" width="230" alt="History" /> | <img src="docs/screenshots/stats.png" width="230" alt="Progress and stats" /> |

| Subject Manager | Log study session | Session detail |
|:---:|:---:|:---:|
| <img src="docs/screenshots/subjects.png" width="230" alt="Subject manager" /> | <img src="docs/screenshots/session-form.png" width="230" alt="Log a study session" /> | <img src="docs/screenshots/session-detail.png" width="230" alt="Session detail" /> |

### Data model

```
Subject 1 ───────────── N StudySession
```

```
Subject(id, name, colorArgb, weeklyGoalMinutes)
StudySession(id, subjectId, durationMinutes, date, notes, createdAt)
```

- `study_sessions.subjectId` references `subjects.id` with
  `ON DELETE CASCADE`; `subjectId` and `date` are both indexed.
- `date` is normalised to local midnight, so grouping by day and date-range
  filters stay accurate regardless of when a session was entered.
- `SessionWithSubject` embeds the session row and resolves its subject with
  `@Relation`, so a list needs one query rather than N + 1.

### Getting started

Requirements:

- Android Studio with support for Android Gradle Plugin 9.3.3
- JDK 21 or newer. The wrapper pins a JDK 25 toolchain and Gradle provisions it
  automatically through the foojay resolver.
- Android SDK Platform 37
- An emulator or device running Android 8.0 (API 26) or newer

From a terminal:

```bash
git clone https://github.com/carsonlin612/EduTrack.git
cd EduTrack
./gradlew assembleDebug
```

On Windows use `gradlew.bat assembleDebug`. The APK is written to
`app/build/outputs/apk/debug/app-debug.apk`.

Alternatively, open the project folder in Android Studio, let Gradle sync and
press Run.

The first launch is empty by design: create a subject on the Subjects tab, then
use **Log study** on the Home tab to record a session.

### Project structure

```
app/src/main/java/com/edutrack/app/
├── data/
│   ├── dao/            SubjectDao, StudySessionDao
│   ├── database/       AppDatabase
│   ├── entity/         Subject, StudySession
│   ├── model/          SessionWithSubject
│   └── EduTrackRepository.kt
├── ui/
│   ├── components/     shared cards, progress bars, avatars, empty states
│   ├── model/          EduTrackUiState, SubjectProgress, history filters
│   ├── navigation/     route definitions
│   ├── screens/        six Compose screens
│   └── theme/          Material 3 colours, type and shapes
├── util/               date, duration and formatting helpers
├── viewmodel/          EduTrackViewModel
├── EduTrackApplication.kt
└── MainActivity.kt
```

### Testing and roadmap

The app has been exercised manually on a Pixel 9 emulator running Android 17
(API 37): creating, editing and deleting subjects and sessions; validation on
both forms; subject and date-range filters; empty states; cascade deletion; and
persistence after a process restart.

There is no automated test suite yet. The next step is JVM unit tests for date
normalisation, streak calculation and history filtering, plus Compose UI tests
for the forms and navigation.

Planned improvements:

- Move UI strings into `strings.xml` and add localisation.
- Export and import study data (CSV / JSON).
- Study reminders and a home-screen widget.
- Automated unit and UI tests.

---

## 中文

### 项目简介

EduTrack 是一个本地优先的 Android 学习进度追踪应用。它可以记录学习会话、按科目
整理、设置每周目标，并查看时间分布。所有数据都保存在本机，不需要账号，也不需要
网络权限。

### 功能

- **仪表盘** — 今日学习时长、每周目标圆环、连续学习天数、各科目进度和最近的
  学习记录。
- **记录 / 编辑学习会话** — 科目下拉框、时长快捷选项和数字输入、日期选择器、
  带 300 字计数的备注，以及行内校验。
- **历史记录** — 按天分组的会话列表，支持按科目和「全部时间 / 本周 / 本月」
  筛选。
- **会话详情** — 展示完整记录，支持编辑和删除；删除前会二次确认。
- **科目管理** — 新增、编辑和删除科目，可设置颜色标签和每周目标；重名会被拒绝，
  删除科目时会一并删除其会话。
- **进度与统计** — 累计时长、当前连续天数、每周目标进度、最近七天柱状图和各科目
  时长。
- **反馈与空状态** — 每次增删改都有 Snackbar 提示，列表为空时会引导下一步操作。

### 技术栈

| 层次 | 技术 |
| --- | --- |
| UI | Kotlin、Jetpack Compose、Material 3 |
| 架构 | MVVM：单一 `EduTrackViewModel`、不可变 `EduTrackUiState`、`StateFlow` |
| 持久化 | Room 2.8.5：两个实体、DAO、`@Relation`、外键级联删除 |
| 导航 | Navigation Compose 2.10.2，集中管理路由参数 |
| 异步 | Kotlin 协程与 Flow |
| 构建 | Gradle 9.5.0、Android Gradle Plugin 9.3.3、Kotlin 2.2.10、KSP |
| SDK | minSdk 26，compileSdk / targetSdk 37 |

### 架构

架构图见上方 [docs/architecture.png](docs/architecture.png)。

- 所有页面共享同一个 ViewModel，导航过程中 Room 数据保持一致。
- `uiState` 合并科目和会话两条 Flow，派生今日时长、周目标、连续天数和最近七天
  数据。
- 历史页在筛选条件变化时重新查询 Room，而不是在内存里过滤整张表。
- Repository 是唯一接触 DAO 的层，UI 不包含 SQL，数据源也可以替换。

### 数据模型

```
Subject 1 ───────────── N StudySession
```

```
Subject(id, name, colorArgb, weeklyGoalMinutes)
StudySession(id, subjectId, durationMinutes, date, notes, createdAt)
```

- `study_sessions.subjectId` 通过 `ON DELETE CASCADE` 引用 `subjects.id`；
  `subjectId` 和 `date` 都建立了索引。
- `date` 统一归一化到本地时间的零点，因此按天分组和日期范围筛选不会受录入时间
  影响。
- `SessionWithSubject` 使用 `@Relation` 把会话和科目组装成读取模型，列表只需
  一次查询，避免 N + 1。

### 运行

环境要求：

- 支持 Android Gradle Plugin 9.3.3 的 Android Studio
- JDK 21 或更高版本；Gradle wrapper 固定使用 JDK 25 工具链，并通过 foojay
  resolver 自动下载
- Android SDK Platform 37
- Android 8.0（API 26）或更高版本的模拟器 / 设备

在终端中执行：

```bash
git clone https://github.com/carsonlin612/EduTrack.git
cd EduTrack
./gradlew assembleDebug
```

Windows 下使用 `gradlew.bat assembleDebug`。APK 输出在
`app/build/outputs/apk/debug/app-debug.apk`。

也可以直接用 Android Studio 打开项目，等待 Gradle 同步完成后点击 Run。

首次启动时数据为空：先在「Subjects」页新建科目，再到「Home」页点击
**Log study** 记录学习会话。

### 目录结构

```
app/src/main/java/com/edutrack/app/
├── data/
│   ├── dao/            SubjectDao、StudySessionDao
│   ├── database/       AppDatabase
│   ├── entity/         Subject、StudySession
│   ├── model/          SessionWithSubject
│   └── EduTrackRepository.kt
├── ui/
│   ├── components/     通用卡片、进度条、头像、空状态
│   ├── model/          EduTrackUiState、SubjectProgress、历史筛选模型
│   ├── navigation/     路由定义
│   ├── screens/        六个 Compose 页面
│   └── theme/          Material 3 颜色、字体和形状
├── util/               日期、时长和格式化工具
├── viewmodel/          EduTrackViewModel
├── EduTrackApplication.kt
└── MainActivity.kt
```

### 测试与后续

应用已在 Pixel 9 模拟器（Android 17 / API 37）上进行手动测试，覆盖科目和会话
的新增、编辑、删除，表单校验，科目与日期筛选，空状态，级联删除，以及进程重启后
的数据持久化。

目前还没有自动化测试。后续计划补充：日期归一化、连续天数计算和历史筛选的 JVM
单元测试，以及表单和导航的 Compose UI 测试。

可继续改进的方向：

- 将 UI 文案抽取到 `strings.xml`，并增加多语言支持。
- 支持学习数据的导出和导入（CSV / JSON）。
- 学习提醒和桌面小组件。
- 自动化单元测试与 UI 测试。

---

## License / 许可证

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

本项目基于 MIT 许可证开源，详见 [LICENSE](LICENSE)。
