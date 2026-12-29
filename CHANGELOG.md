# Changelog

## [2.8.0] -- 2026-12-30

### Added

- A "Today" home screen widget: a resizable list of habits with the day's progress, checkable in place, optionally limited to one section.

### Fixed

- Keep the settings button on home screen graph widgets from covering the habit name.

## [2.7.2] -- 2026-12-27

### Added

- Place home screen widgets immediately on Android 12+ (`configuration_optional`), auto-selecting the first eligible active habit (or showing a tap-to-configure card when none exist yet).
- Lightweight XML widget previews (`previewLayout`), cell size metadata, and English/Romanian descriptions for faster loading in the launcher widget picker.

### Fixed

- Skip empty widget update broadcasts and update only the edited widget when saving from the picker.
- Move widget resize rendering off the main thread onto a shared background worker backed by `goAsync()`.
- Render stacked widgets once per update, apply `WidgetTheme` in `StackWidgetService`, and handle deleted habits gracefully.
- Fix section shortcut button contrast in the widget habit picker and raise cold-start habit initialization thread priority.

## [2.7.1] -- 2026-12-27

### Added

- Per-widget option to show or hide the settings button on home screen widgets.

### Fixed

- Restore default opaque background alpha on widget views rendered without an explicit alpha override.
- Return to the habit list when saving from the widget settings panel if a selected habit is no longer available.
- Preserve all draft widget options explicitly across screen rotation and match stacked widget default opacity in the preview.
- Add a neutral backdrop behind the widget preview so it remains readable in Light, Dark, and Pure Black themes.
- Render the all-completed widget state with the widget's appearance options and make the full widget area tappable to reopen settings.
- Isolate widget configuration pickers into their own task and use a crisp vector settings icon with a larger touch target.

## [2.7.0] -- 2026-12-27

### Added

- Keep a copy of the database up to date in a file chosen with the system picker, such as one in Google Drive. See [docs/SYNC.md](docs/SYNC.md).
- Edit existing home screen widgets, with per-widget opacity, rounded corners, black background and hiding of completed habits.

### Fixed

- Stop the widget habit picker from crashing when it opens, which made it impossible to add a widget.
- Make the Settings and Cancel buttons of the widget habit picker readable in the light theme.

## Earlier releases, up to 2.6.0

### Fixed

- Remap habit colors saved by version 2.3.1 onto the 52-slot palette by hue family and tone (database version 30). Databases that already use a new slot are left unchanged.
- Count an at-most habit as completed when the measurement is within its limit, matching the list button, history, streaks, and score.
- Restore unsaved editor text and list positions when an activity is recreated after startup finishes.
- Load stored frequencies outside the valid range by coercing them instead of failing startup, and keep the habit list complete after a failed load.
- Keep numerical automatic rest days when only a note is added for that day.
- Do not replay a widget or notification entry popup after a theme change.
- Stop chart flings at the oldest data instead of scrolling invisibly past it.
- Restore the start-of-day widget refresh broadcast.
- Use one readable color for a habit row's name, score ring, and buttons.
- Show a plain message for invalid frequency numbers.
- Do not ask to discard hidden measurable fields when creating a yes/no habit.
- Show the snooze delay picker without an opaque loading page during a cold start.
- Refresh only the affected habit in the list after widget entry changes.
- Apply pure-black theme changes consistently in automatic and explicit dark mode, including existing and recycled habit rows.
- Refresh list entry dates and open history calendars when the logical day changes; protect empty charts and calendar dates before 1970.
- Ignore retired list-density preferences so older values cannot break startup, and retain settings-screen cutout and navigation-bar insets.
- Make entry replacement atomic and propagate database insertion errors instead of losing the previous entry or reporting a successful write.
- Separate skip markers from numerical measurements with database version 29. Preserve historical skips while allowing new `0.003` measurements.
- Keep numerical skips within streaks, restore missing-day behavior for at-most scores, and use wide arithmetic for aggregate totals.
- Include frequency repetitions and actual calendar-quarter lengths in target progress; reject unsupported frequency intervals before persistence.
- Preserve live habit ordering after deletion and correctly import numerical values, types, and locale dates from HabitBull.
- Recompute imported Rewire and Tickmate history, escape habit names in aggregate CSV headers, and back up the actual Android preferences file.
- Resume regular reminders after an expired snooze, cancel surviving notifications after archive/reminder changes, and keep widget and notification entry dates independent.
- Serialize automation adjustments with their reads, preserve notes, and prevent status markers, overflow, or negative quantities from becoming measurements.
- Keep habit-name text readable in every palette slot and selection state. Slightly lighten dark-theme indigo to meet the pure-black contrast threshold.

### Added

- Add accessible chart data, keyboard date navigation and habit movement, and descriptive widget and entry actions.
- Add habit/date and measurement context to check-in dialogs, with draft recovery after interruptions and rotation.
- Add a larger-target named color list alongside the wheel and dirty-only confirmation before leaving the habit editor.
- Show responsive loading, retry and cancel states while habit history initializes in the background.
- Add a multi-habit widget checklist with section shortcuts, explicit Save/Cancel, and rotation-safe selections. Save follows list order, preserves widget type restrictions, and asks for review if selected habits become unavailable.
- Show tags and sections in habit details and add detail-menu shortcuts for tags, reminder times, and skipping a date range.
- Add the Sections data layer: ordered, validated section names, optional habit assignments, version 28 database backups, name-based import merging, and a Section column in CSV exports.
- Add optional section grouping with accessible headers and visible-habit completion counts, single-section assignment in the editor and selection menu, and a Sections manager in Settings. Keep Other last and restrict grouped manual dragging to the same section. Saved filters remember grouping while remaining compatible with older filters.
- Highlight today's list column and header date, show filtered-list progress and selected tags in the toolbar subtitle, and tint the filter icon when tags or hidden-completed filtering are active. Adjust highlighted-cell foregrounds locally for contrast while preserving the 6% tint and saved/base palette.

### Changed

- Streamline numerical check-in dialogs to display only the habit target or limit, removing the redundant value-label row.
- Increase statistics selector targets, adapt chart text and geometry to system font sizing, and improve onboarding, calendar-action and color-preview contrast without changing saved palette colors.
- Reuse entry buttons across ordinary row binds, expose sort direction to accessibility services, and distinguish within-limit measurements and filtered/archived empty states from completed goals.
- Preserve original activity and fragment state until history is ready, and defer widget/reminder actions rather than reading partially initialized data.
- Document macOS screenshot capture and per-image review, including the pending Android baselines and device checks.
- Open habit creation directly with a Yes or No / Measurable toggle; keep type fixed for existing habits and move Question and Notes into a rotation-safe More options fold.
- Replace free-text tags with a checklist and new-tag field; preserve selections and unfinished names through rotation.
- Redesign all 40 habit color slots with Vibrant, Muted, and Deep tones and readable text contrast in light, dark, and pure-black themes. Existing habits keep their slot but look different; CSV color values change.
- Increase text-grey and inactive-mark contrast, use the dark palette for widgets with contrasting filled-state text, and use light-palette notification tints.
- Default new habits to Vibrant Blue and remember the last color saved when creating a habit. Restore theme-primary toolbars on non-habit screens.
- Remove the legacy color picker and duplicate XML palettes; expose all 40 wheel colors to accessibility services and keyboard selection.
- Document JDK 17, SDK 36, platform-specific setup, and emulator requirements.
- Run Android JVM unit tests in CI and extend emulator coverage to APIs 31, 35, and 36.
- Remove unused Ktor dependencies, replace test-only Commons IO helpers with Kotlin APIs, and depend directly on AndroidX Core and Preference instead of legacy support bundles.
- Avoid an intermediate reversed list when sorting known entries; normalize the streak card presenter's name.
- Add deterministic long-history correctness checks and an opt-in JVM recomputation profiling task without timing thresholds.

## [2.3.1] -- 2025-08-13

### Changed

- Add notes to exported CSV files (@iSoron)

### Fixed

- Prevent some views from being obscured by system UI (@iSoron, #2171)
- Disable confetti if animations are disabled globally (@iSoron, #2170)
- Make symbols easier to distinguish in "pure black" dark mode (powerjungle, #2136)
- Trim unit labels when necessary (@hiqua, @iSoron, #2158)

## [2.3.0] -- 2025-06-23

### Added

- Add support for Android 15 and 16 (@iSoron)
- Show confetti animation (@gokulk16, @iSoron, #1743)
- Show streaks for measurable habits (@teckwarz, #2059)
- Allow user to unset measurable habits (@leontodd, @kalina559, #1899, #2109)

### Changed

- Change background widget color for habits with implicit checks (@wobbba, #1915)

### Fixed

- Fix notification when goal type is set to maximum (@manish99verma, #1931)
- Never mark "at most" habits as completed for the day (@kalina559, #2077)
- Increase minimum widget size (@iSoron, #2118)
- Improve Gradle configuration (@jimlyas, #2108)

## [2.2.0] -- 2024-01-30

### Added

- Add support for Android 14 (@iSoron, @hiqua)
- Allow user to change app language (@leondzn)

### Fixed

- Implement workaround to make notifications non-dismissible in Android 14 (@iSoron, #1872)
- Fix splash screen background color in dark mode (@SIKV, #1888)

## [2.1.3] -- 2023-08-28

### Fixed

- Use text input on Samsung devices (@iSoron, #1719)
- Prevent crash if alarm permission is revoked (@iSoron)
- Adjust widget colors (@iSoron)
- Fix bug preventing screens from updating at midnight (@iSoron)
- Fix skip button in locales that use comma instead of dot (@iSoron, #1721)

## [2.1.2] -- 2023-05-26

### Fixed

- Fix bug that caused widget to enter checkmark on wrong date (@iSoron, #1541)
- Fix widget corners on Android 12 (@iSoron)
- Fix bug that caused notes to be lost when editing a checkmark (@iSoron, #1566)
- Prevent soft keyboard from covering entry popup (@iSoron)
- Accept comma (instead of dot) in certain locales (@iSoron)

### Changed

- Remove update delay after entering a checkmark (@iSoron)

### Removed

- Remove stack widgets (@iSoron)

## [2.1.1] -- 2022-09-24

### Fixed

- Fix Tasker plugin (@iSoron, #1503)

## [2.1.0] -- 2022-09-10

### Added

- Allow user to add notes to specific dates (@vbh, #1103)
- Allow user to track "at most" numerical habits (@KristianTashkov, #1101)
- Allow user to add skips to measurable habits (@kalina559, #1319)
- Bring back custom frequencies (x times in y days) (@hiqua, #1079)
- Improve number picker (@hiqua, @iSoron, #1082, #1370)
- Add new checkmark and number picker (@iSoron, #1370)
- Allow user to import numerical habits from HabitBull (@hiqua, #1278)
- Add support for Android 13 themed icons (@cheeeeer, #1497)

### Removed

- Hide snooze button Android 12 notifications (@hiqua, #1226)
- Remove preference to set LED lights (@iSoron)

### Changed

- Hide failed habits along with completed ones (@hiqua, #1052)
- Cycle through all checkmark states when toggling (@iSoron)
- Add delay after toggling a habit (@hiqua, @kalina559, #1147)
- Small theme improvements (@KristianTashkov, #1113)
- Left-align habit notes (@iSoron)
- Increase target SDK to 31 (@hiqua)

### Fixed

- Fix small dialog buttons (@kalina559, #1096)
- Fix invalid CSV files (@hiqua, #1177)
- Fix small issues in calendar chart (@kalina559, #1314)
- Resort habit list after edit (@hiqua, #1350)
- Fix marker scaling in frequency display (@eduebernal, #1425)
- Fix widgets not working correctly on API 33 (@iSoron, #1488)

### Refactoring & Testing

- Replace raster icons by vector assets (@kalina559)
- Remove JVM dependencies from uhabits-core module (@sgallese)
- Add various missing tests (@sgallese)
- Upgrade project dependencies (@hiqua, @sgallese)

## [2.0.3] - 2021-08-21

### Fixed

- Improve automatic checkmarks for monthly habits (@iSoron, #947)
- Fix small theme issues (@iSoron)
- Fix ANR on some Samsung phones (@iSoron, #962)
- Fix dates before the year 2000 (@iSoron, #967)
- Fix notification adding checkmarks to the wrong day (@hiqua, #969)
- Fix crashes in widgets (@hiqua, @iSoron, #907, #966, #965)
- Fix crash when moving habits (@hiqua, #968)

## [2.0.2] - 2021-05-23

### Changed

- Make checkmark widget resizable

### Fixed

- Fix crash caused by numerical habits with zero target (@iSoron, #903)
- Fix small issues with font size (@iSoron)
- Allow fractional target values (@sumanabhi, #911)
- Fix IllegalStateException in androidx.customview.view (@iSoron, #906)
- Fix crash when selecting habit frequency in some languages (@iSoron, #926)
- Fix IllegalArgumentException in RingView (@iSoron, #904)

## [2.0.1] - 2021-05-09

### Added

- Make midnight delay optional and disabled by default (@hiqua)
- Add arrows to sort menu (@iSoron)

### Removed

- Temporarily remove experimental device sync functionality. This feature will be re-added in
  Loop 2.1.

### Changed

- Make implicit checkmarks easier to read (@iSoron)
- Update and improve list of translators (@hiqua, @iSoron)

### Fixed

- Disable transparency for stacked widgets (@hiqua)
- Fix various color issues on the dark theme (@hiqua, @iSoron)
- Fix "customize notifications" on older devices (@hiqua)
- Fix snooze button in notifications when device is locked (@hiqua)
- Fix a crash when deleting habits (@engineering4good)
- Fix checkmark widget not rendering properly on some Samsung phones (@iSoron)

### Refactoring & Testing

- Finish conversion of the entire project to Kotlin (@hiqua, @iSoron, @MarKco)
- Automatically run large tests on GitHub Actions (@iSoron)
- Remove unused v21 resources (@hiqua)

## [2.0.0-alpha] - 2020-11-29

### Added

- Track numeric habits (@iSoron, @namnl)
- Skip days without breaking streak (@KristianTashkov)
- Sort habits by status (@hiqua)
- Sort habits in reverse order (@iSoron)
- Add notes to habits (@recheej)
- Improve readibility of charts (@chennemann)
- Delay new day until 3am (@KristianTashkov)
- Export backups daily (@iSoron)

### Removed

- Drop support to devices older than Android 6.0 (API 23)

### Fixed

- Reset chart offset when switching scale (@alxmjo)
- Don't show reminders from archived habits (@KristianTashkov)
- Lapses on non-daily habits decrease the score too much (@iSoron)
- Update widgets at midnight (@KristianTashkov)

### Refactoring

- Convert files to Kotlin (@olegivo)

## [1.8.12] - 2021-01-30

- Fix bug that caused incorrect check marks to show after scrolling (#713)
- Fix issue preventing widgets from updating at midnight (#680)

## [1.8.11] - 2020-12-29

- Fix theme issues on Xiaomi phones

## [1.8.10] - 2020-11-26

- Update translations

## [1.8.9] - 2020-11-18

- Manage exceptions when activities don't exist to handle intents (#181)
- MemoryHabitList: Inherit parent's order (#598)
- Remove notification groups; revert to default system behavior
- Remove SyncManager and Internet permission

## [1.8.8] - 2020-06-21

- Make small changes to the habit scheduling algorithm, so that "1 time every x days" habits work
  more predictably.
- Fix crash when saving habit

## [1.8.0] - 2020-01-01

- New bar chart showing number of repetitions performed in each week, month, quarter or year.
- Improved calculation of streaks for non-daily habits: performing habits on irregular weekdays will
  no longer break your streak.
- Many more colors to choose from (now 20 in total).
- Ability to customize how transparent the widgets are on your home screen.
- Ability to customize the first day of the week.
- Yes/No buttons on notifications, instead of just "Check".
- Automatic dark theme according to phone settings (Android 10).
- Smaller APK and backup files.
- Many other internal code changes improving performance and stability.

## [1.7.11] - 2019-08-10

- Fix bug that produced corrupted CSV files in some countries

## [1.7.10] - 2019-06-15

- Fix bug that prevented some devices from showing notifications.
- Update targetSdk to Android Pie (API level 28)

## [1.7.8] - 2018-04-21

- Add support for adaptive icons (Oreo)
- Add support for notification channels (Oreo)
- Update translations

## [1.7.7] - 2017-09-30

- Fix bug that caused reminders to show repeatedly on DST changes

## [1.7.6] - 2017-07-18

- Fix bug that caused widgets not to render sometimes
- Fix other minor bugs
- Update translations

## [1.7.3] - 2017-05-30

- Improve performance of 'sort by score'
- Other minor bug fixes

## [1.7.2] - 2017-05-27

- Fix crash at startup

## [1.7.1] - 2017-05-21

- Fix crash (BadParcelableException)
- Fix layout for RTL languages such as Arabic
- Automatically detect and reject invalid database files
- Add Hebrew translation

## [1.7.0] - 2017-03-31

- Sort habits automatically
- Allow swiping the header to see previous days
- Import backups directly from Google Drive or Dropbox
- Refresh data automatically at midnight
- Other minor bug fixes and enhancements

## [1.6.2] - 2016-10-13

- Fix crash on Android 4.1

## [1.6.1] - 2016-10-10

- Fix a crash at startup when database is corrupted

## [1.6.0] - 2016-10-10

- Add option to make notifications sticky
- Add option to hide completed habits
- Display total number of repetitions for each habit
- Pebble integration: check/snooze habits from the watch
- Tasker/Locale integration: allow third-party apps to add checkmarks
- Export an unified CSV file, with checkmarks for all the habits
- Increase width of name column according to screen size
- Stop showing reminders for archived habits
- Add Danish, Dutch, Greek, Hindi and Portuguese (PT) translations
- Other minor fixes and enhancements

## [1.5.6] - 2016-06-19

- Fix bug that prevented checkmark widget from working

## [1.5.5] - 2016-06-19

- Fix bug that prevented check button on notification to work sometimes
- Fix bug that caused back button to apparently erase some checkmarks
- Complete French translation
- Add Croatian and Slovenian translations

## [1.5.4] - 2016-05-29

- Fix crash upon opening settings screen in some phones
- Fix missing folders in CSV archive
- Add Serbian translation

## [1.5.3] - 2016-05-22

- Complete Arabic and Czech translations
- Fix crash at startup
- Fix checkmark widget on custom launchers

## [1.5.2] - 2016-05-19

- Fix missing attachment on bug reports
- Fix bug that prevents some widgets from rendering
- Complete Japanese translation

## [1.5.1] - 2016-05-17

- Fix build on F-Droid

## [1.5.0] - 2016-05-15

- Add night mode, with AMOLED support
- Backport material design to older devices
- Display more information on statistics screen
- Display score on main screen and checkmark widget
- Make widgets react immediately to touch
- Reschedule reminders after reboot
- Pick first day of the week according to country
- Add option to reverse order of days on main screen
- Add option to change notification sounds
- Add Catalan, Indonesian, Turkish, Ukrainian translations
- Switch between Simplified/Traditional Chinese according to country

## [1.4.1] - 2016-04-09

- Show error message on widgets, instead of crashing
- Complete French translation
- Minor fixes to other translations

## [1.4.0] - 2016-04-07

- Ability to import data from third-party apps
- Ability to save and restore full database backup
- Show more information on streak chart
- Simplify interface for creating habits
- Add link to Frequently Asked Questions (FAQ)
- Reduce app loading time and lag on widgets
- Generate bug reports on crash and from settings screen
- Disable vibration according to phone settings
- Add Czech translation
- Fix wrong month names for some languages

## [1.3.3] - 2016-03-20

- Add Spanish and Korean translations
- Make small corrections to other translations
- Fix incorrect date in history calendar

## [1.3.2] - 2016-03-18

- Add Arabic, Italian, Polish, Russian and Swedish translations
- Minor fixes to German and French translations
- Minor bug fixes

## [1.3.1] - 2016-03-15

- Fixes crash on devices with large screen, such as the Nexus 10
- Fixes crash when clicking widgets and reminders of deleted habits
- Other minor bug fixes

## [1.3.0] - 2016-03-12

- New frequency plot: view total repetitions per day of week
- New history editor: put checkmarks in the past
- Add German, French and Japanese translations
- Add about screen, with credits to all contributors
- Fix small bug that prevented habit from being reordered
- Fix small bug caused by rotating the device

## [1.2.0] - 2016-03-04

- Ability to export habit data as CSV
- Widgets (checkmark, history, score and streaks)
- More natural scrolling on data views (fling)
- Minor UI improvements on pre-Lollipop devices
- Fix crash on Samsung Galaxy TabS 8.4
- Other minor bug fixes

## [1.1.1] - 2016-02-24

- Show reminder only on chosen days of the week
- Rearrange habits by long-pressing then dragging
- Select and modify multiple habits simultaneously
- 12/24 hour format according to phone preferences
- Permanently delete habits
- Usage hints during startup
- Translation to Brazilian Portuguese and Chinese
- Other minor fixes

## [1.0.0] - 2016-02-19

- Initial release
