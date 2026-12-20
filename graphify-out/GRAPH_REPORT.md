# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 223 files · ~202,123 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4470 nodes · 13293 edges · 274 communities (129 shown, 145 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1328 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2bbde926`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- CourseColorUi.kt
- handler.ts
- AppStore
- SchedulerTest
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreens.kt
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- StatisticsScreen
- NotificationManager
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
- ScheduleScreens.kt
- parseJson
- String
- PlannerPreferences
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- .addingDays
- CalendarScreens.kt
- PendingAuth
- V210Tests
- Equatable
- Signed APK Release
- fail
- TaskQuery
- RefinementTest
- ScheduleRule
- TazerViewModel.kt
- TazerViewModel.kt
- ReleaseUiTest.kt
- AccountScreens.kt
- Claude 5.5 model mapping
- DeadlineRange
- package.json
- View
- .get
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- FocusPreset
- publish-ios-release
- .dayLayers
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- TaskCardRow
- CivilDate
- public.tazer_sync_pull
- TazerViewModel
- Autentikasi dan endpoint HTTP
- String
- HTTP error envelope
- ImageScan.kt
- image.ts
- DayMode
- OfflineAnalyzerTest
- Scheduler
- CivilDate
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
- TaskScreens.kt
- supabase.ts
- RootTab
- StubURLProtocol
- ScheduleDraft
- TaskRepository
- TazerState
- ParityFeatureTests
- Sendable
- LocalStore
- ReminderSettings
- FocusNotifications
- base
- scan_ipa_secrets.py
- .build
- FormChoices
- .events
- TazerScreenshotTests
- generate_altstore_source.py
- FocusDnd.kt
- Referensi visual · Neumorphic biru-putih
- WidgetContent.kt
- SyncJournalState
- ReminderAlarms
- TaskFilterBar.kt
- TaskPackage
- CourseColors
- CloudClientContractTests
- NoteSpan
- SchedulePages.kt
- CloudSyncTest
- TaskFormSheet
- FocusStartTest
- AnalyzerMode
- Foundation
- NeumorphicTokensTest.kt
- ImageScanTest
- Tazer iOS 2.1.0 (sideload, gratis)
- Per-account focus preset controls planning and breaks
- DayAdjustments
- test_ios_scripts.py
- FocusAlarms
- ScheduleScan.kt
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
- Equatable
- .change
- adapters.test.ts
- ReminderSound
- DurationRange
- RaiseVisibilityTest
- ReminderChannelsTest
- Cloudflare Workers Free
- PlannerLayer
- WeeklyReviewSheet
- CourseColors.kt
- FocusPresetMode
- TaskSort

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 154 edges
2. `AppStore` - 137 edges
3. `WorkspaceData` - 88 edges
4. `TaskRepository` - 85 edges
5. `FocusRuntime` - 74 edges
6. `ReleaseUiTest` - 71 edges
7. `CivilDate` - 70 edges
8. `FocusMoment` - 62 edges
9. `neu()` - 56 edges
10. `AndroidIntegration` - 54 edges

## Surprising Connections (you probably didn't know these)
- `Paritas v2.1.0` --references--> `WorkspaceData`  [INFERRED]
  docs/IOS_ARCHITECTURE.md → ios/Tazer/Sources/Domain/Models.swift
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Personal pace median from completed work` --references--> `PaceCalibration`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/domain/PaceCalibration.kt
- `Optional analyzer subtasks negotiation` --references--> `AndroidIntegration`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/integration/AndroidIntegration.kt
- `Perbaikan UX (v2.0.1)` --references--> `PrimaryButton()`  [INFERRED]
  docs/UI_NEUMORPHIC_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/ui/Neumorphic.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (274 total, 145 thin omitted)

### Community 0 - "CourseColorUi.kt"
Cohesion: 0.31
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.05
Nodes (11): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, BusyUndo, WorkspaceData, .body (+3 more)

### Community 3 - "SchedulerTest"
Cohesion: 0.23
Nodes (4): DeadlineRisk, PlannedWork, SchedulePlan, SchedulerTest

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.05
Nodes (17): FocusDndTest, FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED (+9 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.08
Nodes (21): PaceCalibration, PaceSample, CalibrationSuggestion, ReviewSession, WeeklyReview, WeeklyReviews, civilDate(), CourseFocus (+13 more)

### Community 6 - "TodayScreens.kt"
Cohesion: 0.06
Nodes (72): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, TaskSearch, CustomValueBox() (+64 more)

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.18
Nodes (5): AndroidIntegration, Session, Tokens, Account, fail()

### Community 10 - "StatisticsScreen"
Cohesion: 0.46
Nodes (6): DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes()

### Community 11 - "NotificationManager"
Cohesion: 0.08
Nodes (3): NotificationManager, SoundPlayer, UserNotifications

### Community 12 - "SchedulePages.kt"
Cohesion: 0.05
Nodes (14): BriefingRow(), DailyBriefingSetting(), ExportIcsButton(), readDocument(), writeDocument(), formatTimer(), timerText(), CategorySetting() (+6 more)

### Community 13 - "ReleaseUiTest"
Cohesion: 0.14
Nodes (3): ReleaseUiTest, ThemePreference, CalendarFeedUrlTest

### Community 14 - "Codable"
Cohesion: 0.05
Nodes (68): BackupData, AnalysisSource, ai, offline, CalendarEventItem, .asSpec, FixedScheduleItem, .asRule (+60 more)

### Community 15 - "MinuteBlock"
Cohesion: 0.23
Nodes (3): MinuteBlock, SchedulingTask, DailyPlannerTest

### Community 16 - "FocusEvent"
Cohesion: 0.14
Nodes (9): FocusNotificationTest, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER (+1 more)

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.23
Nodes (9): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+1 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.06
Nodes (39): .today, .body, TopHeaderBar, .body, formatEpochClock(), .body, .body, .body (+31 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "BackupError"
Cohesion: 0.19
Nodes (7): BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 23 - "ScheduleScreens.kt"
Cohesion: 0.03
Nodes (11): dashedBorder(), neuCanvas(), DateSpinner(), AccentSwatch(), isDark(), ThemeSystemBars(), Pemetaan layar, Perbaikan UX (v2.0.1) (+3 more)

### Community 24 - "parseJson"
Cohesion: 0.16
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.07
Nodes (20): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified (+12 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.11
Nodes (5): PlannerPreferences, UserKind, GENERAL, STUDENT, WORKER

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 28 - "Int"
Cohesion: 0.17
Nodes (12): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, EventSpec, MinuteBlock, .minutes, PlacedRoutine (+4 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.10
Nodes (38): Android timer layer, CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2 (+30 more)

### Community 31 - ".addingDays"
Cohesion: 0.11
Nodes (11): DayPart, afternoon, .endMinute, evening, .label, morning, night, .order (+3 more)

### Community 32 - "CalendarScreens.kt"
Cohesion: 0.19
Nodes (10): agendaColor(), AgendaRow(), CalendarBar(), CalendarItem, CalendarScreen(), DateCell(), MonthGrid(), monthItems() (+2 more)

### Community 33 - "PendingAuth"
Cohesion: 0.16
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (34): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint, .id, DeadlineRange (+26 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.13
Nodes (16): GitHub Releases gratis, Signed APK Release, Doze, apksigner verify, GitHub Releases, Keystore Tazer, Awalan system prompt untuk semua peran, Claude Opus 5.5 escalation (+8 more)

### Community 37 - "fail"
Cohesion: 0.12
Nodes (19): analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI, GROQ (+11 more)

### Community 38 - "TaskQuery"
Cohesion: 0.38
Nodes (3): TaskFacts, TaskQuery, TaskSearchAndColorsTest

### Community 39 - "RefinementTest"
Cohesion: 0.20
Nodes (8): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, TimelineGaps, RefinementTest

### Community 40 - "ScheduleRule"
Cohesion: 0.16
Nodes (9): continuousWorkMs(), focusAvailableMs(), FocusClock, focusDurationMs(), FocusMoment, remainingAfterInterruption(), ScheduleRule, isOvertime() (+1 more)

### Community 41 - "TazerViewModel.kt"
Cohesion: 0.09
Nodes (9): TaskPackage, TaskPackages, ExportBlock, ExportEvent, ExportSession, IcsWriter, IntegrationException, ScanSuggestion (+1 more)

### Community 42 - "TazerViewModel.kt"
Cohesion: 0.09
Nodes (26): CalendarRepositoryTest, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind, BREAK (+18 more)

### Community 44 - "AccountScreens.kt"
Cohesion: 0.09
Nodes (21): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+13 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.22
Nodes (15): Android data layer, Claude 5.5 model mapping, Compose UI and ViewModel, Impeccable, Kotlin domain, Room repository, Verifikasi render Android Compose, Analyzer offline (+7 more)

### Community 46 - "DeadlineRange"
Cohesion: 0.29
Nodes (6): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.07
Nodes (38): formatMinuteClock(), .body, BufferEditorSheet, EventFormSheet, .body, FixedSchedulesSheet, PackageImportSheet, RescheduleSheet (+30 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.12
Nodes (6): ByokCredential, ByokVault, CredentialCipher, credentialStorage(), AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.21
Nodes (21): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+13 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.06
Nodes (27): CloudSync, Change, SyncResult, SyncCursor, SyncDevice, SyncEntry, SyncJournal, SyncKind (+19 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 56 - "FocusPreset"
Cohesion: 0.29
Nodes (5): FocusPreset, Scheduler, Option, Work, TimeBlock

### Community 57 - "publish-ios-release"
Cohesion: 0.05
Nodes (45): GH_TOKEN, TAZER_BACKEND_URL, TAZER_SUPABASE_PUBLISHABLE_KEY, TAZER_SUPABASE_URL, TAZER_VERSION, VERSION, outputs, runs-on (+37 more)

### Community 58 - ".dayLayers"
Cohesion: 0.13
Nodes (13): toSpec(), toSpec(), DailyPlanner, DayLayers, DayPart, AFTERNOON, EVENING, MORNING (+5 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.15
Nodes (13): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db (+5 more)

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "TaskCardRow"
Cohesion: 0.16
Nodes (7): TaskCardRow, TaskDetailSheet, .body, TaskFilterSheet, .body, TasksView, .doneTasks

### Community 63 - "CivilDate"
Cohesion: 0.21
Nodes (8): BriefingKind, evening, morning, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, DailyBriefing

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "String"
Cohesion: 0.13
Nodes (15): PulledSyncChange, SyncApplyResult, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow, SyncKind (+7 more)

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.16
Nodes (12): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "DayMode"
Cohesion: 0.14
Nodes (9): PlannerSnapshot, DayMode, CUSTOM, DEADLINE, WEEKEND, WORKDAY, DayModeParams, DayModes (+1 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.20
Nodes (7): Scheduler, Option, Work, .placed, SchedulingTask, TimeBlock, .activeTasks

### Community 80 - "CivilDate"
Cohesion: 0.05
Nodes (29): .nowMinute, AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend (+21 more)

### Community 81 - "MainActivity.kt"
Cohesion: 0.08
Nodes (6): CalendarFeedStore, CourseColorStore, MainActivity, Factory, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.09
Nodes (8): SettingsView, .body, .briefingSection, .dataAndAppContent, .reminderGroupContent, TextExportDocument, .readableContentTypes, UniformTypeIdentifiers

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.18
Nodes (6): IcsImportTest, deleteEvent(), IcsImportCounts, IcsImportPreview, observeEvents(), previewIcs()

### Community 99 - ".decode"
Cohesion: 0.16
Nodes (3): TazerBackup, Routine, PlannerDataTest

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.12
Nodes (12): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+4 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "RoutineRepository"
Cohesion: 0.15
Nodes (3): RoutinePlannerTest, RoutineDraft, RoutineRepository

### Community 109 - "DayMode"
Cohesion: 0.14
Nodes (9): DayMode, custom, deadline, .hint, .label, weekend, workday, DayModeParams (+1 more)

### Community 114 - "ReminderSound"
Cohesion: 0.12
Nodes (16): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderSound, bell, .bundleFileName, chime (+8 more)

### Community 115 - "SubtaskRepository"
Cohesion: 0.17
Nodes (4): SubtaskDao, SubtaskDraft, SubtaskRepository, asDraft()

### Community 116 - "parseReleaseUpdate"
Cohesion: 0.21
Nodes (5): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest, GitHub Releases SemVer checks and signed APK distribution

### Community 119 - "FlexibleBlock"
Cohesion: 0.12
Nodes (11): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+3 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "TaskScreens.kt"
Cohesion: 0.07
Nodes (29): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusPermissionsDialog(), FocusRhythm(), FocusScreen(), ImageSource, rememberImageSource() (+21 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.08
Nodes (19): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+11 more)

### Community 125 - "ScheduleDraft"
Cohesion: 0.08
Nodes (12): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, DraftEditor() (+4 more)

### Community 126 - "TaskRepository"
Cohesion: 0.09
Nodes (3): FocusChange, PlannerLayers, TaskRepository

### Community 131 - "TazerState"
Cohesion: 0.17
Nodes (10): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+2 more)

### Community 132 - "ParityFeatureTests"
Cohesion: 0.11
Nodes (6): AVFoundation, Foundation, ImageExtraction, ImageScan, ParityFeatureTests, UIKit

### Community 133 - "Sendable"
Cohesion: 0.22
Nodes (8): IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock, IcsParseResult

### Community 134 - "LocalStore"
Cohesion: 0.12
Nodes (5): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.31
Nodes (4): ReminderSchedule, ReminderSettings, ReminderTarget, ReminderScheduleTest

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 141 - ".build"
Cohesion: 0.22
Nodes (6): .weeklyReview, CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews

### Community 145 - "FormChoices"
Cohesion: 0.17
Nodes (7): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND

### Community 147 - "TazerScreenshotTests"
Cohesion: 0.11
Nodes (5): CodecAndBackendDTOTests, RemindersTests, TazerScreenshotTests, Tazer, XCTest

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.16
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.17
Nodes (7): FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.17
Nodes (11): SessionVault, 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Referensi visual · Neumorphic biru-putih (+3 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.12
Nodes (16): FocusWidgetTest, FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK (+8 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.27
Nodes (3): SyncJournalState, .hasPending, SyncEngineTests

### Community 161 - "TaskFilterBar.kt"
Cohesion: 0.24
Nodes (7): FilterButton(), FilteredEmpty(), FilterPill(), SearchPill(), SheetHeading(), TaskFilterBar(), TaskFilterSheet()

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 164 - "CloudClientContractTests"
Cohesion: 0.16
Nodes (9): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS) (+1 more)

### Community 166 - "NoteSpan"
Cohesion: 0.35
Nodes (6): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes

### Community 167 - "SchedulePages.kt"
Cohesion: 0.13
Nodes (24): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), ColorChoice(), decodeText() (+16 more)

### Community 173 - "AnalyzerMode"
Cohesion: 0.50
Nodes (4): AnalyzerMode, BYOK, CLOUD, OFFLINE

### Community 174 - "Foundation"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 177 - "NeumorphicTokensTest.kt"
Cohesion: 0.36
Nodes (3): NeumorphicTokensTest, Aksen tema (v2.0.0), Kontras WCAG

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 185 - "Per-account focus preset controls planning and breaks"
Cohesion: 1.00
Nodes (3): Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

### Community 190 - "DayAdjustments"
Cohesion: 0.32
Nodes (3): DayAdjustments, RaisePlan, BusyUndo

### Community 197 - "ScheduleScan.kt"
Cohesion: 0.54
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 200 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.07
Nodes (33): Android :app, APK Debug, Aturan global, Batas modul dan struktur target, com.tazer.taskorganizer, Graphify, Handoff `i-have-adhd`, i-have-adhd handoff (+25 more)

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 202 - "Test"
Cohesion: 0.20
Nodes (8): BusyMode, PLUS_15, PLUS_30, PLUS_60, REST_OF_DAY, BusyOutcome, BusyShift, BusyShiftTest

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

### Community 210 - "Equatable"
Cohesion: 0.35
Nodes (6): BackendErrorEnvelopeDTO, Body, DeadlineRisk, PlannedWork, SchedulePlan, ScheduleRule

### Community 214 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 215 - "ReminderSound"
Cohesion: 0.22
Nodes (7): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 266 - "Cloudflare Workers Free"
Cohesion: 0.33
Nodes (7): APK sideload, Node.js + TypeScript, Rp 0 free tier, Cloudflare Workers Free, Web Fetch API, Worker secrets, Wrangler

### Community 267 - "PlannerLayer"
Cohesion: 0.29
Nodes (7): PlannerLayer, event, fixed, .label, routine, task, urgent

### Community 271 - "FocusPresetMode"
Cohesion: 0.40
Nodes (4): FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

### Community 272 - "TaskSort"
Cohesion: 0.40
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

## Knowledge Gaps
- **391 isolated node(s):** `PasswordRecovery`, `DEADLINE`, `DIFFICULTY`, `PRIORITY`, `SHORTEST` (+386 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1061 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **145 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TazerViewModel` connect `TazerViewModel` to `WeeklyStatistics.kt`, `TodayScreens.kt`, `FocusRuntime`, `Spesifikasi scheduler dan timer`, `SchedulePages.kt`, `PlannerPreferences`, `WidgetContent.kt`, `CalendarScreens.kt`, `SchedulePages.kt`, `TazerViewModel.kt`, `TazerViewModel.kt`, `AccountScreens.kt`, `.updateDay`, `.focusAction`, `CloudSync`, `.runAction`, `.saveReminders`, `.publishPlanner`, `.enter`, `MainActivity.kt`, `.change`, `.decode`, `RoutineRepository`, `SubtaskRepository`, `TaskScreens.kt`, `TaskRepository`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PasswordRecovery`, `DEADLINE`, `DIFFICULTY` to the rest of the system?**
  _391 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._
- **Why does `AppStore` connect `AppStore` to `String`, `Sendable`, `LocalStore`, `TaskFormSheet`, `WeeklyReviewSheet`, `Int`, `.build`, `Codable`, `CivilDate`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `SettingsView`, `TaskCardRow`, `SyncJournalState`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `AppStore` be split into smaller, more focused modules?**
  _Cohesion score 0.04647066793117464 - nodes in this community are weakly interconnected._