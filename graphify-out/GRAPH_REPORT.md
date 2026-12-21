# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 230 files · ~210,250 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4701 nodes · 13898 edges · 296 communities (140 shown, 156 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1397 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d601c15e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- TazerState
- handler.ts
- AppStore
- Scheduler
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreen
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- StatisticsScreen.kt
- Bool
- SchedulePages.kt
- ReleaseUiTest
- Codable
- MinuteBlock
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- IcsParser
- NeuPrimaryButton
- TazerDao
- BackupError
- CourseDot
- parseJson
- String
- TazerApp.kt
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- TazerDatabase
- Row
- PendingAuth
- V210Tests
- Equatable
- Signed APK Release
- fail
- TaskQuery
- RefinementTest
- FocusClock
- IntegrationException
- TazerViewModel.kt
- ReleaseUiTest.kt
- neu
- Claude 5.5 model mapping
- package.json
- View
- FocusService
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- publish-ios-release
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- TaskCardRow
- CivilDate
- public.tazer_sync_pull
- .focusAction
- Autentikasi dan endpoint HTTP
- String
- HTTP error envelope
- ImageScan.kt
- image.ts
- PlannerPreferences
- OfflineAnalyzerTest
- Scheduler
- CaseIterable
- MainActivity.kt
- SettingsView
- CalendarRepository.kt
- .create
- .decode
- generate_assets.py
- DailyBriefingAlarms.kt
- node.ts
- RoutineRepository
- DayMode
- ReminderSound
- SubtaskRepository
- parseReleaseUpdate
- AndroidIntegrationTest.kt
- FlexibleBlock
- providers.ts
- WorkspaceScreen
- supabase.ts
- RootTab
- DayPart
- ScheduleDraft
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
- RoutineForm
- .events
- TazerScreenshotTests
- generate_altstore_source.py
- FocusDnd.kt
- Sendable
- WidgetContent.kt
- SyncJournalState
- ReminderAlarms
- FormControls.kt
- TaskPackage
- CourseColors
- CloudClientContractTests
- NoteSpan
- SchedulePages.kt
- CloudSyncTest
- .build
- .updateDay
- TaskFormSheet
- Foundation
- NeumorphicTokensTest.kt
- ImageScanTest
- TodayScreens.kt
- Tazer iOS 2.1.0 (sideload, gratis)
- Spesifikasi scheduler dan timer
- zoneid
- test_ios_scripts.py
- POST /extract-task-image
- FocusAlarms
- .enter
- DATA_AND_API_CONTRACT.md
- TazerUITests
- Test
- TazerTests
- extract_xcresult_screenshots.py
- options
- Tazer
- AltStoreSourceTests
- path
- Tazer iOS 2.0.4 (sideload, gratis)
- SoundPlayer
- .change
- adapters.test.ts
- focusDndAction
- DurationRange
- FocusWidgetTest
- CalendarFeedStore
- TaskFilterSheet
- TaskInput
- Test
- XCTest
- AGENTS.md
- Tazer
- SyncKind
- StubURLProtocol
- Tazer iOS 2.1.1 (sideload, gratis)
- Atomic quota RPC
- Arsitektur Tazer iOS (SwiftUI, v2.1.0)
- Tazer iOS 2.2.0 (sideload, gratis)
- ByokVault.kt
- V210Views.swift
- TaskSort
- TzMotion
- Per-account focus preset controls planning and breaks

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 156 edges
2. `AppStore` - 138 edges
3. `WorkspaceData` - 88 edges
4. `TaskRepository` - 85 edges
5. `CivilDate` - 77 edges
6. `FocusRuntime` - 74 edges
7. `ReleaseUiTest` - 71 edges
8. `FocusMoment` - 63 edges
9. `neu()` - 62 edges
10. `Row` - 55 edges

## Surprising Connections (you probably didn't know these)
- `Perbaikan UX (v2.0.1)` --references--> `PrimaryButton()`  [INFERRED]
  docs/UI_NEUMORPHIC_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/ui/Neumorphic.kt
- `Paritas v2.1.0` --references--> `WorkspaceData`  [INFERRED]
  docs/IOS_ARCHITECTURE.md → ios/Tazer/Sources/Domain/Models.swift
- `GitHub Releases SemVer checks and signed APK distribution` --references--> `ReleaseUpdate`  [INFERRED]
  docs/WAVE_PLAN.md → android/app/src/main/java/com/tazer/taskorganizer/integration/ReleaseUpdates.kt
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

## Communities (296 total, 156 thin omitted)

### Community 0 - "TazerState"
Cohesion: 0.14
Nodes (17): HapticSetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField(), parseMinute(), BusyUndo (+9 more)

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.05
Nodes (12): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .nowMinute, .timeZone, .today, .weeklyReview (+4 more)

### Community 3 - "Scheduler"
Cohesion: 0.19
Nodes (12): continuousWorkMs(), focusAvailableMs(), FocusPreset, PlannedWork, SchedulePlan, Scheduler, Option, Work (+4 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.06
Nodes (12): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+4 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.11
Nodes (17): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+9 more)

### Community 6 - "TodayScreen"
Cohesion: 0.15
Nodes (22): formatMinute(), formatTime(), BufferSheet(), DayEntry(), DayRow, FitBadge(), FitColors, fitColors() (+14 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.10
Nodes (4): FocusAlarm, FocusRuntime, FocusSettings, FocusPermissionsDialog()

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.16
Nodes (4): AndroidIntegration, Session, scanBody(), TaskAnalysisInput

### Community 10 - "StatisticsScreen.kt"
Cohesion: 0.32
Nodes (8): CalibrationBlock(), DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes(), WeeklyReflectionCard()

### Community 11 - "Bool"
Cohesion: 0.06
Nodes (20): Motion v2.2.0, TzAnimationModifier, TzBreathing, TzCheckMark, .body, TzGrowing, .body, TzHaptics (+12 more)

### Community 12 - "SchedulePages.kt"
Cohesion: 0.12
Nodes (6): ExportIcsButton(), readDocument(), writeDocument(), formatTimer(), timerText(), readBytes()

### Community 13 - "ReleaseUiTest"
Cohesion: 0.14
Nodes (3): FocusStartTest, ReleaseUiTest, ThemePreference

### Community 14 - "Codable"
Cohesion: 0.06
Nodes (50): BackupData, AnalysisSource, ai, offline, CalendarEventItem, .asSpec, FixedScheduleItem, .asRule (+42 more)

### Community 15 - "MinuteBlock"
Cohesion: 0.13
Nodes (9): toSpec(), DailyPlanner, DayLayers, EventSpec, MinuteBlock, PlacedRoutine, RoutineDay, RoutineSpec (+1 more)

### Community 16 - "FocusEvent"
Cohesion: 0.14
Nodes (9): FocusNotificationTest, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER (+1 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.21
Nodes (3): FocusWidget, Portable WorkSession history and local monotonic timer, Home screen widget follows selected account and focus state

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (38): TazerGlyph, Add, ArrowRight, Back, Bell, Calendar, Camera, Check (+30 more)

### Community 19 - "IcsParser"
Cohesion: 0.11
Nodes (14): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+6 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.06
Nodes (46): .body, formatEpochClock(), formatMinuteClock(), .body, .body, .body, .body, .body (+38 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "BackupError"
Cohesion: 0.17
Nodes (8): Foundation, BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 23 - "CourseDot"
Cohesion: 0.33
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 24 - "parseJson"
Cohesion: 0.20
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.09
Nodes (14): CloudClient, CloudIntegrationError, aiUnavailable, emailUnverified, .errorDescription, invalidAuth, networkUnavailable, notConfigured (+6 more)

### Community 26 - "TazerApp.kt"
Cohesion: 0.05
Nodes (6): rememberBreathScale(), rememberCountUp(), rememberIsResumed(), RollingClock(), TzProgressRing(), TzStrikeText()

### Community 27 - "Supabase Auth"
Cohesion: 0.14
Nodes (22): Backend, Server secret store, Analyzer input validation, Entitlement akun dan kuota bulanan, Gemini API Free, GET /auth/session, GET /subscription, Groq Free (+14 more)

### Community 28 - "Int"
Cohesion: 0.10
Nodes (20): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+12 more)

### Community 29 - "IntegrationError"
Cohesion: 0.09
Nodes (23): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+15 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (31): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+23 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.13
Nodes (9): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Room v4 migration and sync journal (+1 more)

### Community 32 - "Row"
Cohesion: 0.10
Nodes (21): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+13 more)

### Community 33 - "PendingAuth"
Cohesion: 0.16
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (34): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint, .id, DeadlineRange (+26 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.13
Nodes (16): GitHub Releases gratis, Signed APK Release, Android Keystore AES-GCM, BYOK, apksigner verify, GitHub Releases, Keystore Tazer, Awalan system prompt untuk semua peran (+8 more)

### Community 37 - "fail"
Cohesion: 0.17
Nodes (18): Tokens, Account, analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, fail() (+10 more)

### Community 38 - "TaskQuery"
Cohesion: 0.23
Nodes (3): TaskFacts, TaskQuery, TaskSearchAndColorsTest

### Community 39 - "RefinementTest"
Cohesion: 0.15
Nodes (10): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+2 more)

### Community 40 - "FocusClock"
Cohesion: 0.21
Nodes (4): FocusClock, focusDurationMs(), remainingAfterInterruption(), FocusTest

### Community 41 - "IntegrationException"
Cohesion: 0.16
Nodes (5): IntegrationException, AnalyzerMode, BYOK, CLOUD, OFFLINE

### Community 42 - "TazerViewModel.kt"
Cohesion: 0.10
Nodes (25): CalendarRepositoryTest, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind, BREAK (+17 more)

### Community 43 - "ReleaseUiTest.kt"
Cohesion: 0.06
Nodes (5): ActivityMonitor, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

### Community 44 - "neu"
Cohesion: 0.08
Nodes (35): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+27 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.15
Nodes (21): Android :app, APK Debug, Aturan global, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, i-have-adhd handoff (+13 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.11
Nodes (24): AddMenuRow, DateSpinnerStrip, FocusTimerSheet, formattedIndonesianDate(), formattedLongDate(), FreeTimeGapCard, JedaGapRow, .body (+16 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.22
Nodes (7): ByokVault, CredentialCipher, AccountUid, ByokProvider, GEMINI, GROQ, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.11
Nodes (13): CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED, PROFILE, SESSION (+5 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 57 - "publish-ios-release"
Cohesion: 0.05
Nodes (45): GH_TOKEN, TAZER_BACKEND_URL, TAZER_SUPABASE_PUBLISHABLE_KEY, TAZER_SUPABASE_URL, TAZER_VERSION, VERSION, outputs, runs-on (+37 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "TaskCardRow"
Cohesion: 0.18
Nodes (8): TaskCardRow, TaskDetailSheet, TaskFilterSheet, .body, TasksView, .activeTasks, .body, .doneTasks

### Community 63 - "CivilDate"
Cohesion: 0.14
Nodes (10): BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, DailyBriefing, CivilDate, .epochDay, .isoDayOfWeek (+2 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "String"
Cohesion: 0.18
Nodes (6): PulledSyncChange, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.19
Nodes (12): ByokCredential, compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize() (+4 more)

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
Cohesion: 0.17
Nodes (10): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+2 more)

### Community 80 - "CaseIterable"
Cohesion: 0.07
Nodes (27): BriefingKind, evening, morning, PlannerLayer, event, fixed, .label, routine (+19 more)

### Community 81 - "MainActivity.kt"
Cohesion: 0.12
Nodes (4): MainActivity, Factory, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.05
Nodes (10): NotificationManager, SettingsView, .body, .briefingSection, .dataAndAppContent, .reminderGroupContent, TextExportDocument, .readableContentTypes (+2 more)

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.18
Nodes (6): IcsImportTest, deleteEvent(), IcsImportCounts, IcsImportPreview, observeEvents(), previewIcs()

### Community 99 - ".decode"
Cohesion: 0.12
Nodes (5): TaskPackage, TaskPackages, TazerBackup, Routine, PlannerDataTest

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.11
Nodes (14): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+6 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "RoutineRepository"
Cohesion: 0.15
Nodes (4): RoutinePlannerTest, PlannerLayerSource, RoutineDraft, RoutineRepository

### Community 109 - "DayMode"
Cohesion: 0.14
Nodes (9): DayMode, custom, deadline, .hint, .label, weekend, workday, DayModeParams (+1 more)

### Community 114 - "ReminderSound"
Cohesion: 0.11
Nodes (17): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderSound, bell, .bundleFileName, chime (+9 more)

### Community 115 - "SubtaskRepository"
Cohesion: 0.16
Nodes (6): SubtaskDao, SubtaskDraft, SubtaskRepository, ChecklistItem, checklistItem(), asDraft()

### Community 116 - "parseReleaseUpdate"
Cohesion: 0.23
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 119 - "FlexibleBlock"
Cohesion: 0.14
Nodes (8): FlexibleBlock, .uniqueKey, FreeSlot, .usable, RaisePlan, TimelineGaps, .body, TimelineGapsTests

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "WorkspaceScreen"
Cohesion: 0.09
Nodes (25): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusRhythm(), FocusScreen(), isOvertime(), tzReduced(), rememberGrow() (+17 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.07
Nodes (21): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+13 more)

### Community 124 - "DayPart"
Cohesion: 0.13
Nodes (12): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT, PlannerLayer, EVENT (+4 more)

### Community 125 - "ScheduleDraft"
Cohesion: 0.07
Nodes (14): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, extractScheduleWithGemini() (+6 more)

### Community 126 - "TaskRepository"
Cohesion: 0.17
Nodes (4): FocusChange, PlannerLayers, TaskRepository, FocusMoment

### Community 131 - "Motion.kt"
Cohesion: 0.08
Nodes (8): readAnimatorScale(), rememberReducedMotion(), ContentObserver, rememberTzHaptics(), TzHaptics, TzMotionSettings, tzPressTracker(), Motion (v2.2.0) — profil A "Tactile Neumorphic Spring"

### Community 132 - "ParityFeatureTests"
Cohesion: 0.11
Nodes (4): ImageScan, AutoPlannerTests, CodecAndBackendDTOTests, ParityFeatureTests

### Community 133 - "Sendable"
Cohesion: 0.22
Nodes (8): IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock, IcsParseResult

### Community 134 - "LocalStore"
Cohesion: 0.08
Nodes (7): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, CalendarIntegrationContent, .body, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.17
Nodes (11): ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE (+3 more)

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 145 - "RoutineForm"
Cohesion: 0.07
Nodes (24): CourseColorStore, FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND (+16 more)

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.16
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 155 - "Sendable"
Cohesion: 0.11
Nodes (23): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, BackendErrorEnvelopeDTO, Body, IOSReleaseUpdate, SubscriptionDTO, ImageExtraction, AgendaEntry (+15 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.16
Nodes (15): FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK, LIGHT (+7 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.26
Nodes (4): SyncJournalState, .hasPending, .rows, SyncEngineTests

### Community 160 - "ReminderAlarms"
Cohesion: 0.13
Nodes (3): ReminderChannelsTest, ReminderAlarms, ReminderPreview

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 163 - "CourseColors"
Cohesion: 0.24
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 164 - "CloudClientContractTests"
Cohesion: 0.17
Nodes (3): CloudConfig, .isConfigured, CloudClientContractTests

### Community 166 - "NoteSpan"
Cohesion: 0.22
Nodes (10): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, ReleaseNotesView(), ReleaseUpdateSetting() (+2 more)

### Community 167 - "SchedulePages.kt"
Cohesion: 0.07
Nodes (39): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), PrimaryButton(), ImageSource (+31 more)

### Community 168 - "CloudSyncTest"
Cohesion: 0.20
Nodes (4): CloudSyncTest, Remote, versionWins(), SyncConflictTest

### Community 169 - ".build"
Cohesion: 0.22
Nodes (5): CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews

### Community 173 - "TaskFormSheet"
Cohesion: 0.08
Nodes (17): CalendarMonth, YearMonth, .lengthOfMonth, AgendaRowCard, CalendarView, .body, BufferEditorSheet, .body (+9 more)

### Community 174 - "Foundation"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 185 - "Spesifikasi scheduler dan timer"
Cohesion: 0.19
Nodes (13): Android data layer, Android timer layer, Kotlin domain, Room repository, Analisis offline, Analyzer offline, Android timer dan pemulihan, Priority Ranking Engine (+5 more)

### Community 190 - "zoneid"
Cohesion: 0.07
Nodes (8): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, TaskSearch, WeeklyReviews

### Community 196 - "POST /extract-task-image"
Cohesion: 0.17
Nodes (12): APK sideload, Node.js + TypeScript, Rp 0 free tier, Cloudflare Workers Free, POST /extract-task-image, Scan tugas dari gambar, Web Fetch API, Daily Briefing alarms and channel (+4 more)

### Community 200 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.09
Nodes (24): Backup JSON, Catatan rilis, Ekspor .ics, Impor jadwal tetap, Navigasi jadwal dan acara, Paket tugas kelompok, Pencarian dan warna mata kuliah, 3. Perubahan navigasi (+16 more)

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 202 - "Test"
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

### Community 213 - ".change"
Cohesion: 0.13
Nodes (3): CategorySetting(), Workspace, categorySuggestions()

### Community 214 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 215 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 232 - "TaskFilterSheet"
Cohesion: 0.31
Nodes (7): FilterButton(), FilteredEmpty(), FilterPill(), SearchPill(), SheetHeading(), TaskFilterBar(), TaskFilterSheet()

### Community 233 - "TaskInput"
Cohesion: 0.25
Nodes (4): AnalysisSuggestion, ChecklistChange, ScanSuggestion, TaskInput

### Community 234 - "Test"
Cohesion: 0.13
Nodes (6): CalendarFeedUrl, CalibrationSuggestion, ReviewSession, BusyShiftTest, CalendarFeedUrlTest, WeeklyReviewTest

### Community 236 - "AGENTS.md"
Cohesion: 0.20
Nodes (8): Batas modul dan struktur target, Handoff `i-have-adhd`, Pemeriksaan sebelum handoff, Tazer (Task Organizer), Tim Orkestra Claude 5.5, Workflow `graphify`, AGENTS.md import, Tazer · Claude

### Community 237 - "Tazer"
Cohesion: 0.33
Nodes (6): Baru di v2.1.0 (Android dan iOS), Baru di v2.2.0 (Android dan iOS), Instalasi Android, Instalasi iOS (sideload, gratis) · update 1 ketukan, Pengembangan lokal, Tazer

### Community 240 - "SyncKind"
Cohesion: 0.20
Nodes (9): SyncApplyResult, SyncKind, event, fixed, .order, profile, session, subtask (+1 more)

### Community 256 - "Tazer iOS 2.1.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.1 (polish UX), Pasang & update (SideStore / AltStore), Tazer iOS 2.1.1 (sideload, gratis)

### Community 257 - "Atomic quota RPC"
Cohesion: 0.32
Nodes (8): account_entitlements, analysis_usage, Atomic quota RPC, FREE tier, Kuota bulanan UTC, PostgreSQL, PRO tier, SubscriptionTier

### Community 263 - "Arsitektur Tazer iOS (SwiftUI, v2.1.0)"
Cohesion: 0.25
Nodes (8): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS)

### Community 264 - "Tazer iOS 2.2.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.2.0 (sistem animasi, profil Tactile Neumorphic Spring), Pasang & update (SideStore / AltStore), Tazer iOS 2.2.0 (sideload, gratis)

### Community 265 - "ByokVault.kt"
Cohesion: 0.08
Nodes (12): credentialStorage(), SessionVault, 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset (+4 more)

### Community 268 - "V210Views.swift"
Cohesion: 0.11
Nodes (13): AturHariSheet, .body, DayCaption, .body, dayControlActive(), DayControlPill, .body, DayModeChoices (+5 more)

### Community 272 - "TaskSort"
Cohesion: 0.40
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

### Community 279 - "TzMotion"
Cohesion: 0.14
Nodes (3): progressFraction(), TzMotion, MotionTest

### Community 281 - "Per-account focus preset controls planning and breaks"
Cohesion: 1.00
Nodes (3): Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

## Knowledge Gaps
- **392 isolated node(s):** `Tasks`, `Timeline`, `Calendar`, `Settings`, `Statistics` (+387 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1113 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **156 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `SyncJournalState`, `Equatable`, `Sendable`, `LocalStore`, `Sendable`, `TaskFormSheet`, `Codable`, `V210Views.swift`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `SettingsView`, `TaskCardRow`, `CivilDate`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Tasks`, `Timeline`, `Calendar` to the rest of the system?**
  _392 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TazerState` be split into smaller, more focused modules?**
  _Cohesion score 0.13768115942028986 - nodes in this community are weakly interconnected._
- **Why does `SubscriptionDTO` connect `Sendable` to `String`, `AppStore`, `Codable`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._