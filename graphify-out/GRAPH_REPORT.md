# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 235 files · ~214,168 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4774 nodes · 14072 edges · 296 communities (138 shown, 158 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1407 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b7112efc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SettingsScreen
- handler.ts
- AppStore
- Scheduler
- WorkSessionState
- WeeklyStatistics.kt
- TodayScreen
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- StatisticsScreen.kt
- Bool
- MinuteBlock
- ReleaseUiTest
- Codable
- PlannerLayer
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- ReminderAlarms.kt
- NeuPrimaryButton
- TazerDao
- .build
- CourseDot
- parseJson
- String
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- SyncJournal.kt
- neu
- PendingAuth
- ScheduleDraft
- Equatable
- Signed APK Release
- fail
- TaskSearch.kt
- RefinementTest
- FocusClock
- ScheduleScan.kt
- WorkSession
- assertequals
- CivilDate
- DATA_AND_API_CONTRACT.md
- SchedulePages.kt
- package.json
- View
- FocusService
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- .requireUid
- publish-ios-release
- V210Views.swift
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- TazerBackup.kt
- CivilDate
- public.tazer_sync_pull
- SettingsView
- Autentikasi dan endpoint HTTP
- String
- HTTP error envelope
- ImageScan.kt
- image.ts
- PlannerPreferences
- OfflineAnalyzerTest
- Scheduler
- AccountScreens.kt
- ReleaseUiTest.kt
- .decode
- IcsImportTest.kt
- .create
- NotificationManager
- generate_assets.py
- DailyBriefingAlarms.kt
- node.ts
- StatisticsScreen.kt
- DayMode
- ReminderSound
- SubtaskRepository
- DateStripTest.kt
- AndroidIntegrationTest.kt
- FlexibleBlock
- providers.ts
- TaskCardRow
- supabase.ts
- TzPressStyle
- AgendaEntry
- CourseColors
- TaskRepository
- Motion.kt
- ParityFeatureTests
- Sendable
- LocalStore
- ReminderSettings
- FocusNotifications
- base
- scan_ipa_secrets.py
- SchedulerTest
- TasksScreen
- DailyBriefingTest
- FocusScreen
- generate_altstore_source.py
- FocusDnd.kt
- CaseIterable
- WidgetContent.kt
- .runAction
- FormChoices
- .analyze
- TaskPackage
- SessionVault
- Spesifikasi scheduler dan timer
- NoteSpan
- TazerState
- .importFeedText
- NeumorphicTokensTest.kt
- TaskSearchAndColorsTest
- SchedulePages.kt
- TazerViewModel
- TaskFormSheet
- .apply
- TazerScreenshotTests
- parseReleaseUpdate
- TodayScreens.kt
- Tazer iOS 2.1.0 (sideload, gratis)
- TazerBackup.kt
- Claude 5.5 model mapping
- TazerViewModel.kt
- FocusStartTest.kt
- test_ios_scripts.py
- CalendarRepositoryTest.kt
- Row
- Tazer iOS 2.2.3 (sideload, gratis)
- TazerUITests
- .apply
- TazerTests
- extract_xcresult_screenshots.py
- options
- Tazer
- AltStoreSourceTests
- path
- Tazer iOS 2.0.4 (sideload, gratis)
- RoutineRepository
- ImageScanTest
- adapters.test.ts
- RootTab
- Tazer iOS 2.2.1 (sideload, gratis)
- CourseColorStore
- .change
- Test
- .events
- LoginScreen
- DayPart
- Tazer iOS 2.1.1 (sideload, gratis)
- PlannerLayer
- Arsitektur Tazer iOS (SwiftUI, v2.1.0)
- Tazer iOS 2.2.0 (sideload, gratis)
- Polish v1.9.1
- TasksScreen
- Tazer iOS 2.2.2 (sideload, gratis)

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 156 edges
2. `AppStore` - 138 edges
3. `WorkspaceData` - 88 edges
4. `TaskRepository` - 85 edges
5. `CivilDate` - 84 edges
6. `ReleaseUiTest` - 76 edges
7. `FocusRuntime` - 74 edges
8. `FocusMoment` - 63 edges
9. `neu()` - 62 edges
10. `Row` - 55 edges

## Surprising Connections (you probably didn't know these)
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
- `GitHub Releases SemVer checks and signed APK distribution` --references--> `ReleaseUpdate`  [INFERRED]
  docs/WAVE_PLAN.md → android/app/src/main/java/com/tazer/taskorganizer/integration/ReleaseUpdates.kt
- `Paritas v2.1.0` --references--> `WorkspaceData`  [INFERRED]
  docs/IOS_ARCHITECTURE.md → ios/Tazer/Sources/Domain/Models.swift
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Optional analyzer subtasks negotiation` --references--> `AndroidIntegration`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/integration/AndroidIntegration.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (296 total, 158 thin omitted)

### Community 0 - "SettingsScreen"
Cohesion: 0.31
Nodes (7): HapticSetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField(), parseMinute()

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.06
Nodes (9): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, .today, .weeklyReview, WorkspaceData (+1 more)

### Community 3 - "Scheduler"
Cohesion: 0.15
Nodes (16): continuousWorkMs(), focusAvailableMs(), FocusPreset, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO, PlannedWork (+8 more)

### Community 4 - "WorkSessionState"
Cohesion: 0.25
Nodes (8): WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING, RUNNING

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.11
Nodes (17): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+9 more)

### Community 6 - "TodayScreen"
Cohesion: 0.08
Nodes (39): CustomValueBox(), minutesLabel(), NeuDropdown(), MinutesSetting(), ReminderSetting(), formatMinute(), formatTime(), localDate() (+31 more)

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.14
Nodes (11): AndroidIntegration, Session, Tokens, scanBody(), Account, fail(), string(), Subscription (+3 more)

### Community 10 - "StatisticsScreen.kt"
Cohesion: 0.32
Nodes (8): CalibrationBlock(), DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes(), WeeklyReflectionCard()

### Community 11 - "Bool"
Cohesion: 0.05
Nodes (22): Motion v2.2.0, TzAnimationModifier, TzBreathing, TzCheckMark, .body, TzGrowing, .body, TzHaptics (+14 more)

### Community 12 - "MinuteBlock"
Cohesion: 0.13
Nodes (9): toSpec(), DailyPlanner, DayLayers, EventSpec, MinuteBlock, PlacedRoutine, RoutineDay, RoutineSpec (+1 more)

### Community 13 - "ReleaseUiTest"
Cohesion: 0.13
Nodes (3): ReleaseUiTest, ActivityMonitor, ThemePreference

### Community 14 - "Codable"
Cohesion: 0.06
Nodes (53): .nowMinute, BackupData, AnalysisSource, ai, offline, CalendarEventItem, .asSpec, FixedScheduleItem (+45 more)

### Community 15 - "PlannerLayer"
Cohesion: 0.33
Nodes (6): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT

### Community 16 - "FocusEvent"
Cohesion: 0.07
Nodes (13): FocusNotificationTest, FocusAlarm, FocusAlarms, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE (+5 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.10
Nodes (14): TazerAccent, BLUE, GREEN, ORANGE, PURPLE, RED, TEAL, TazerThemeMode (+6 more)

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "ReminderAlarms.kt"
Cohesion: 0.11
Nodes (4): ReminderChannelsTest, ReminderAlarms, ReminderPreview, ReminderReceiver

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.08
Nodes (35): formatMinuteClock(), AgendaRowCard, .body, CalendarView, .body, EventFormSheet, .body, FixedSchedulesSheet (+27 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - ".build"
Cohesion: 0.22
Nodes (5): CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews

### Community 23 - "CourseDot"
Cohesion: 0.33
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 24 - "parseJson"
Cohesion: 0.14
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.06
Nodes (23): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified (+15 more)

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 28 - "Int"
Cohesion: 0.11
Nodes (21): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+13 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (31): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+23 more)

### Community 31 - "SyncJournal.kt"
Cohesion: 0.26
Nodes (7): SyncCursor, SyncDevice, SyncEntry, SyncJournal, Optional analyzer subtasks negotiation, Room v4 migration and sync journal, Task checklist: Subtask with composite owner foreign key

### Community 32 - "neu"
Cohesion: 0.15
Nodes (21): CalendarBar(), Neu, neu(), NeuAccentSquircle(), NeuCard(), NeuFillIconButton(), NeuIconAction(), neumorphicInset() (+13 more)

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "ScheduleDraft"
Cohesion: 0.08
Nodes (12): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, DraftEditor() (+4 more)

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (37): BackendErrorEnvelopeDTO, Body, CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint (+29 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.14
Nodes (15): analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI, GROQ (+7 more)

### Community 38 - "TaskSearch.kt"
Cohesion: 0.10
Nodes (17): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, DurationRange, ALL (+9 more)

### Community 39 - "RefinementTest"
Cohesion: 0.14
Nodes (10): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+2 more)

### Community 40 - "FocusClock"
Cohesion: 0.19
Nodes (4): FocusClock, focusDurationMs(), remainingAfterInterruption(), FocusTest

### Community 41 - "ScheduleScan.kt"
Cohesion: 0.62
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 42 - "WorkSession"
Cohesion: 0.12
Nodes (28): IcsImportPreview, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind, BREAK (+20 more)

### Community 44 - "CivilDate"
Cohesion: 0.08
Nodes (8): YearMonth, .lengthOfMonth, CivilDate, .epochDay, .isoDayOfWeek, .isoString, .lengthOfMonth, DateStripMonthTests

### Community 45 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.06
Nodes (34): Aturan global, Batas modul dan struktur target, Handoff `i-have-adhd`, i-have-adhd handoff, Pemeriksaan sebelum handoff, Ponytail, Tazer (Task Organizer), Tim Orkestra Claude 5.5 (+26 more)

### Community 46 - "SchedulePages.kt"
Cohesion: 0.07
Nodes (5): ExportIcsButton(), readDocument(), writeDocument(), formatTimer(), timerText()

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.09
Nodes (27): AddMenuRow, DateSpinnerStrip, .body, FocusTimerSheet, formattedIndonesianDate(), formattedLongDate(), formattedMonthYear(), FreeTimeGapCard (+19 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.13
Nodes (6): ByokCredential, ByokVault, CredentialCipher, credentialStorage(), AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.07
Nodes (16): CloudSyncTest, Remote, CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED (+8 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 57 - "publish-ios-release"
Cohesion: 0.05
Nodes (45): GH_TOKEN, TAZER_BACKEND_URL, TAZER_SUPABASE_PUBLISHABLE_KEY, TAZER_SUPABASE_URL, TAZER_VERSION, VERSION, outputs, runs-on (+37 more)

### Community 58 - "V210Views.swift"
Cohesion: 0.14
Nodes (12): AturHariSheet, .body, DayCaption, .body, dayControlActive(), DayControlPill, .body, DayModeChoices (+4 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "TazerBackup.kt"
Cohesion: 0.13
Nodes (4): TaskPackage, TaskPackages, Routine, PlannerDataTest

### Community 63 - "CivilDate"
Cohesion: 0.18
Nodes (9): BriefingKind, evening, morning, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, DailyBriefing (+1 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 65 - "SettingsView"
Cohesion: 0.09
Nodes (7): SettingsView, .body, .briefingSection, .cloudAccountContent, .reminderGroupContent, TextExportDocument, .readableContentTypes

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "String"
Cohesion: 0.10
Nodes (18): PulledSyncChange, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow, SyncJournalState, .hasPending (+10 more)

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.20
Nodes (11): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize(), scanSchema() (+3 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "PlannerPreferences"
Cohesion: 0.06
Nodes (15): PlannerPreferences, PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayAdjustments, DayMode (+7 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.16
Nodes (11): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+3 more)

### Community 81 - "ReleaseUiTest.kt"
Cohesion: 0.12
Nodes (7): MainActivity, Factory, Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity, Per-account focus preset controls planning and breaks

### Community 92 - ".decode"
Cohesion: 0.18
Nodes (8): Foundation, BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 99 - "NotificationManager"
Cohesion: 0.07
Nodes (3): AVFoundation, NotificationManager, SoundPlayer

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.14
Nodes (14): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+6 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "StatisticsScreen.kt"
Cohesion: 0.10
Nodes (5): deleteEvent(), observeEvents(), WeeklyReview, WeeklyReviews, Remember Me

### Community 109 - "DayMode"
Cohesion: 0.09
Nodes (10): DayMode, custom, deadline, .hint, .label, weekend, workday, DayModeParams (+2 more)

### Community 114 - "ReminderSound"
Cohesion: 0.11
Nodes (17): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderSound, bell, .bundleFileName, chime (+9 more)

### Community 116 - "DateStripTest.kt"
Cohesion: 0.23
Nodes (5): visibleCenterDay(), todayTitle(), DateStripTest, Cell, LazyListLayoutInfo

### Community 119 - "FlexibleBlock"
Cohesion: 0.11
Nodes (13): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+5 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "TaskCardRow"
Cohesion: 0.18
Nodes (6): TaskCardRow, TaskFilterSheet, .body, TasksView, .body, .doneTasks

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "TzPressStyle"
Cohesion: 0.08
Nodes (24): FloatingTabBar, .body, FloatingTimerDeck, .body, RootShellView, .body, .effectiveDark, .preferredScheme (+16 more)

### Community 124 - "AgendaEntry"
Cohesion: 0.17
Nodes (10): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+2 more)

### Community 125 - "CourseColors"
Cohesion: 0.27
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 126 - "TaskRepository"
Cohesion: 0.14
Nodes (4): FocusChange, PlannerLayers, FocusMoment, isOvertime()

### Community 131 - "Motion.kt"
Cohesion: 0.07
Nodes (6): readAnimatorScale(), ContentObserver, TzHaptics, TzMotionSettings, tzPressTracker(), Motion (v2.2.0) — profil A "Tactile Neumorphic Spring"

### Community 133 - "Sendable"
Cohesion: 0.22
Nodes (8): IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock, IcsParseResult

### Community 134 - "LocalStore"
Cohesion: 0.12
Nodes (5): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.16
Nodes (11): ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE (+3 more)

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 145 - "TasksScreen"
Cohesion: 0.12
Nodes (14): rememberTzHaptics(), ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor() (+6 more)

### Community 147 - "FocusScreen"
Cohesion: 0.15
Nodes (13): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), DeferFocusDialog(), ExtensionDialog() (+5 more)

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.15
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.11
Nodes (8): FocusDndTest, FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "CaseIterable"
Cohesion: 0.07
Nodes (30): AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend, routine (+22 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.12
Nodes (11): FocusWidgetTest, FocusLinkKind, ACTIVE, EXTEND, REMINDER, activeWidget(), link(), loadWidgetSnapshot() (+3 more)

### Community 160 - "FormChoices"
Cohesion: 0.15
Nodes (7): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND

### Community 161 - ".analyze"
Cohesion: 0.15
Nodes (6): AnalysisSuggestion, AnalyzerMode, BYOK, CLOUD, OFFLINE, ScanSuggestion

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 164 - "Spesifikasi scheduler dan timer"
Cohesion: 0.19
Nodes (13): Android data layer, Android timer layer, Kotlin domain, Room repository, Analisis offline, Analyzer offline, Android timer dan pemulihan, Priority Ranking Engine (+5 more)

### Community 166 - "NoteSpan"
Cohesion: 0.23
Nodes (10): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, ReleaseNotesView(), ReleaseUpdateSetting() (+2 more)

### Community 167 - "TazerState"
Cohesion: 0.10
Nodes (28): CategorySetting(), ColorChoice(), DeleteDialog(), EventForm(), eventMarker(), EventsPage(), eventSummary(), FixedForm() (+20 more)

### Community 168 - ".importFeedText"
Cohesion: 0.15
Nodes (3): BusyUndo, CalendarIntegrationContent, .body

### Community 170 - "TaskSearchAndColorsTest"
Cohesion: 0.25
Nodes (3): TaskFacts, TaskSearch, TaskSearchAndColorsTest

### Community 171 - "SchedulePages.kt"
Cohesion: 0.13
Nodes (5): IntegrationException, captureUri(), readBytes(), Navigasi jadwal dan acara, 3. Perubahan navigasi

### Community 173 - "TaskFormSheet"
Cohesion: 0.14
Nodes (9): BufferEditorSheet, .body, PackageImportSheet, RescheduleSheet, RoutineFormSheet, TaskFormSheet, .body, PhotosUI (+1 more)

### Community 174 - ".apply"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 177 - "TazerScreenshotTests"
Cohesion: 0.08
Nodes (4): StubURLProtocol, TazerScreenshotTests, Tazer, XCTest

### Community 178 - "parseReleaseUpdate"
Cohesion: 0.23
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 179 - "TodayScreens.kt"
Cohesion: 0.05
Nodes (12): neuCanvas(), AccentSwatch(), isDark(), ThemeSystemBars(), Aksen tema (v2.0.0), Hari Ini dan Statistik (v2.1.1), Modifier, Pemetaan layar (+4 more)

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 184 - "TazerBackup.kt"
Cohesion: 0.17
Nodes (4): BackupCounts, BackupPreview, BackupRepository, TazerBackup

### Community 185 - "Claude 5.5 model mapping"
Cohesion: 0.17
Nodes (18): Android :app, APK Debug, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, Impeccable, Verifikasi render Android Compose (+10 more)

### Community 190 - "TazerViewModel.kt"
Cohesion: 0.08
Nodes (15): previewIcs(), IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime (+7 more)

### Community 198 - "Row"
Cohesion: 0.15
Nodes (16): agendaColor(), AgendaRow(), CalendarItem, CalendarScreen(), DateCell(), MonthGrid(), monthItems(), MonthPicker() (+8 more)

### Community 200 - "Tazer iOS 2.2.3 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.3, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.3 (sideload, gratis)

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 202 - ".apply"
Cohesion: 0.24
Nodes (7): BusyMode, PLUS_15, PLUS_30, PLUS_60, REST_OF_DAY, BusyOutcome, BusyShift

### Community 203 - "TazerTests"
Cohesion: 0.25
Nodes (8): target, TazerTests, dependencies, deploymentTarget, platform, settings, type, dependencies

### Community 204 - "extract_xcresult_screenshots.py"
Cohesion: 0.48
Nodes (3): export_xcode16(), main(), match_key()

### Community 205 - "options"
Cohesion: 0.29
Nodes (7): iOS, options, bundleIdPrefix, createIntermediateGroups, deploymentTarget, generateEmptyDirectories, xcodeVersion

### Community 206 - "Tazer"
Cohesion: 0.29
Nodes (7): testTargets, Tazer, deploymentTarget, platform, scheme, settings, type

### Community 208 - "path"
Cohesion: 0.40
Nodes (5): buildPhase, path, sources, sources, sources

### Community 209 - "Tazer iOS 2.0.4 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.0.4, Pasang & update dalam 3 langkah (SideStore / AltStore), Tazer iOS 2.0.4 (sideload, gratis)

### Community 213 - "RoutineRepository"
Cohesion: 0.14
Nodes (4): RoutinePlannerTest, PlannerLayerSource, RoutineDraft, RoutineRepository

### Community 215 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 216 - "RootTab"
Cohesion: 0.12
Nodes (12): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+4 more)

### Community 217 - "Tazer iOS 2.2.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.1, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.1 (sideload, gratis)

### Community 234 - "Test"
Cohesion: 0.13
Nodes (6): CalendarFeedUrl, CalibrationSuggestion, ReviewSession, BusyShiftTest, CalendarFeedUrlTest, WeeklyReviewTest

### Community 239 - "LoginScreen"
Cohesion: 0.25
Nodes (11): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+3 more)

### Community 246 - "DayPart"
Cohesion: 0.25
Nodes (6): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT

### Community 256 - "Tazer iOS 2.1.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.1 (polish UX), Pasang & update (SideStore / AltStore), Tazer iOS 2.1.1 (sideload, gratis)

### Community 257 - "PlannerLayer"
Cohesion: 0.29
Nodes (7): PlannerLayer, event, fixed, .label, routine, task, urgent

### Community 263 - "Arsitektur Tazer iOS (SwiftUI, v2.1.0)"
Cohesion: 0.25
Nodes (8): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS)

### Community 264 - "Tazer iOS 2.2.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.2.0 (sistem animasi, profil Tactile Neumorphic Spring), Pasang & update (SideStore / AltStore), Tazer iOS 2.2.0 (sideload, gratis)

### Community 265 - "Polish v1.9.1"
Cohesion: 0.20
Nodes (10): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Referensi visual · Neumorphic biru-putih, Tipografi dan hierarki (+2 more)

### Community 279 - "TasksScreen"
Cohesion: 0.08
Nodes (16): progressFraction(), rememberReducedMotion(), TzMotion, tzReduced(), rememberBreathScale(), rememberCountUp(), rememberGrow(), rememberIsResumed() (+8 more)

### Community 283 - "Tazer iOS 2.2.2 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.2, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.2 (sideload, gratis)

## Knowledge Gaps
- **391 isolated node(s):** `.raisable`, `.day`, `.today`, `.zone`, `PasswordRecovery` (+386 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1132 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **158 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `SettingsView`, `TaskCardRow`, `String`, `Sendable`, `LocalStore`, `.importFeedText`, `CivilDate`, `TaskFormSheet`, `Codable`, `View`, `NeuPrimaryButton`, `RootTab`, `String`, `V210Views.swift`, `TzPressStyle`, `Int`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `.raisable`, `.day`, `.today` to the rest of the system?**
  _391 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._
- **Why does `SubscriptionDTO` connect `String` to `AppStore`, `Equatable`, `Codable`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `AppStore` be split into smaller, more focused modules?**
  _Cohesion score 0.05768132495716733 - nodes in this community are weakly interconnected._