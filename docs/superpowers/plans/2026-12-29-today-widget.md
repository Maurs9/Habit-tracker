# Today Widget Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans (or subagent-driven-development). Steps use checkboxes.

**Goal:** A resizable home screen widget listing today's habits, checkable in place.

**Architecture:** A pure function in `uhabits-core` decides rows and counts. A provider
renders header plus a `ListView` fed by a `RemoteViewsService`. Row taps go through a
no-UI activity, because one list has one click template and rows need both a broadcast
(toggle) and an activity (number entry).

**Tech Stack:** Kotlin, RemoteViews, minSdk 28.

**Spec:** docs/superpowers/specs/2026-12-29-today-widget-design.md

## Global Constraints
- No new dependencies or permissions.
- Strings in `values/` and `values-ro-rRO/`.
- Existing widgets behave as before.

## Review Focus
- Tap on a row left over from yesterday: acts on today, never silently on yesterday.
- Chosen section deleted: shows all sections.
- Habit deleted or archived before a tap: nothing happens, list refreshes.
- No active habits / all hidden: a message, not a blank card.
- Long habit names and RTL: one line, ellipsized, value stays visible.

---

### Task 1: Row selection (core)
**Files:** Create `uhabits-core/src/jvmMain/java/org/isoron/uhabits/core/ui/widgets/TodayList.kt`; test `uhabits-core/src/jvmTest/java/org/isoron/uhabits/core/ui/widgets/TodayListTest.kt`.
**Produces:** `data class TodayList(val rows: List<Habit>, val done: Int, val total: Int)`;
`fun buildTodayList(habits: Iterable<Habit>, sectionId: Long?, hideCompleted: Boolean): TodayList`
- [ ] Failing tests: `unfinishedComeFirstKeepingListOrder`, `archivedAreExcluded`,
  `sectionFilterLimitsRowsAndCounts`, `hideCompletedKeepsTotals` (done=1,total=3, rows=2),
  `emptyListHasZeroCounts`.
- [ ] Run `./gradlew :uhabits-core:jvmTest --tests '*TodayListTest'`: fails.
- [ ] Implement using `Habit.isCompletedToday()`. The caller passes null for a section that no longer exists.
- [ ] Run: passes. Commit.

### Task 2: Preference for the section
**Files:** Modify `uhabits-core/.../preferences/WidgetPreferences.kt`; test in `PreferencesTest.kt`.
**Produces:** `fun getSectionId(widgetId: Int): Long?`, `fun setSectionId(widgetId: Int, sectionId: Long?)`; `removeWidget` clears it.
- [ ] Failing test `todayWidgetSectionRoundTripsAndIsRemoved`. Implement. Pass. Commit.

### Task 3: Widget, list and refresh
**Files:** Create `widgets/TodayWidgetProvider.kt`, `widgets/TodayWidgetService.kt`,
`widgets/activities/TodayWidgetClickActivity.kt`, layouts `widget_today.xml`,
`widget_today_row.xml`, `widget_preview_today.xml`, `xml/widget_today_info.xml`; modify
`AndroidManifest.xml`, `widgets/WidgetUpdater.kt`, `intents/PendingIntentFactory.kt`, strings.
**Consumes:** Task 1, Task 2.
**Produces:** `TodayWidgetProvider.render(context, manager, widgetId)`;
click extras `habit` (data URI), `timestamp`, `numerical`.
Info: 3x3 cells, resizable both ways, `configuration_optional`.
- [ ] Failing instrumented tests `TodayWidgetTest`: `headerShowsDoneOverTotal`,
  `rowsFollowTodayListOrder`, `emptyListShowsMessage`,
  `booleanClickSendsToggleForToday`, `numericalClickOpensNumberPicker`,
  `staleTimestampIsReplacedByToday`, `deletedHabitClickDoesNothing`.
- [ ] Implement. `WidgetUpdater` refreshes Today widgets for every command (no habit filter) and on day change.
- [ ] Run tests on emulator: pass. Commit.

### Task 4: Settings screen
**Files:** Create `widgets/activities/TodayWidgetConfigActivity.kt`, `layout/widget_today_configure.xml`; modify manifest, strings, info xml (`configure`, `reconfigurable`).
**Consumes:** `setSectionId`, `WidgetPreferences.setOptions`.
- [ ] Failing test `savingStoresSectionAndOptions` (and cancel stores nothing).
- [ ] Implement: section spinner ("All sections" first), hide completed, opacity, rounded, pure black, show settings button. Pass. Commit.

### Task 5: Verify and open PR
- [ ] CHANGELOG `[Unreleased]`; ktlint, JVM tests; place widget on emulator, toggle a row, enter a number, resize, screenshot.
- [ ] Push `feat/today-widget`, open PR.
