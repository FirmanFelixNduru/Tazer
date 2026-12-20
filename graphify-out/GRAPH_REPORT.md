# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 224 files · ~204,130 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4506 nodes · 13393 edges · 281 communities (131 shown, 150 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1330 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d1f348fa`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- TazerState
- handler.ts
- AppStore
- SchedulerTest
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreens.kt
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- StatisticsScreen.kt
- NotificationManager
- ScheduleScreens.kt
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
- ThemePreference.kt
- parseJson
- String
- PlannerPreferences
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- TazerDatabase
- CalendarScreens.kt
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
- Neumorphic.kt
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
- TaskScreens.kt
- supabase.ts
- RootTab
- DayPart
- ScheduleTable
- TaskRepository
- TazerState
- ParityFeatureTests
- Sendable
- LocalStore
- ReminderSettings
- FocusNotifications
- base
- scan_ipa_secrets.py
- .weeklyReview
- FormChoices
- .events
- TazerScreenshotTests
- generate_altstore_source.py
- FocusDnd.kt
- Referensi visual · Neumorphic biru-putih
- WidgetContent.kt
- SyncJournalState
- ReminderAlarms
- XlsxReader.kt
- TaskPackage
- CourseColors
- CloudClientContractTests
- NoteSpan
- SchedulePages.kt
- CloudSyncTest
- TaskFormSheet
- FocusStartTest
- .updateDay
- Int
- Foundation
- NeumorphicTokensTest.kt
- ImageScanTest
- .build
- Tazer iOS 2.1.0 (sideload, gratis)
- .runAction
- WorkSessionState
- test_ios_scripts.py
- TazerAccent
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
- SoundPlayer
- .change
- adapters.test.ts
- ReminderSound
- DurationRange
- DailyBriefingTest
- CalendarFeedStore
- ScheduleDraft
- FocusDndTest.kt
- Test
- CourseColorStore
- TaskPackage
- Tazer
- GapKind
- SyncConflictTest.kt
- Tazer iOS 2.1.1 (sideload, gratis)
- FocusScreen
- ByokVault.kt
- V210Views.swift
- TaskSort

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 156 edges
2. `AppStore` - 138 edges
3. `WorkspaceData` - 88 edges
4. `TaskRepository` - 85 edges
5. `CivilDate` - 77 edges
6. `FocusRuntime` - 74 edges
7. `ReleaseUiTest` - 71 edges
8. `FocusMoment` - 62 edges
9. `neu()` - 58 edges
10. `AndroidIntegration` - 54 edges

## Surprising Connections (you probably didn't know these)
- `GitHub Releases SemVer checks and signed APK distribution` --references--> `ReleaseUpdate`  [INFERRED]
  docs/WAVE_PLAN.md → android/app/src/main/java/com/tazer/taskorganizer/integration/ReleaseUpdates.kt
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
- `Paritas v2.1.0` --references--> `WorkspaceData`  [INFERRED]
  docs/IOS_ARCHITECTURE.md → ios/Tazer/Sources/Domain/Models.swift
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Personal pace median from completed work` --references--> `PaceCalibration`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/domain/PaceCalibration.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (281 total, 150 thin omitted)

### Community 0 - "TazerState"
Cohesion: 0.08
Nodes (25): AccountSettings(), ByokForm(), SecretField(), BriefingRow(), DailyBriefingSetting(), CategorySetting(), ReleaseNotesView(), ReleaseUpdateSetting() (+17 more)

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.06
Nodes (7): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, WorkspaceData, .body

### Community 3 - "SchedulerTest"
Cohesion: 0.09
Nodes (20): continuousWorkMs(), focusAvailableMs(), focusDurationMs(), remainingAfterInterruption(), FocusPreset, DeadlineRisk, PlannedWork, SchedulePlan (+12 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.10
Nodes (3): DailyBriefingReceiver, FocusReceiver, ReminderReceiver

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.12
Nodes (15): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+7 more)

### Community 6 - "TodayScreens.kt"
Cohesion: 0.09
Nodes (41): CustomValueBox(), dashedBorder(), minutesLabel(), NeuDropdown(), MinutesSetting(), ReminderSetting(), formatMinute(), formatTime() (+33 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.10
Nodes (3): FocusChange, FocusRuntime, FocusSettings

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.18
Nodes (6): AndroidIntegration, Session, Tokens, Account, fail(), string()

### Community 10 - "StatisticsScreen.kt"
Cohesion: 0.24
Nodes (12): TaskStatus, DONE, IN_PROGRESS, PENDING, CalibrationBlock(), DailyFocusChart(), duration(), Statistic() (+4 more)

### Community 12 - "ScheduleScreens.kt"
Cohesion: 0.04
Nodes (4): ExportIcsButton(), readDocument(), writeDocument(), DateSpinner()

### Community 13 - "ReleaseUiTest"
Cohesion: 0.16
Nodes (3): ReleaseUiTest, ActivityMonitor, ThemePreference

### Community 14 - "Codable"
Cohesion: 0.05
Nodes (66): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, BackendErrorEnvelopeDTO, Body, IOSReleaseUpdate, SubscriptionDTO, BackupData, AnalysisSource (+58 more)

### Community 16 - "FocusEvent"
Cohesion: 0.10
Nodes (11): FocusNotificationTest, FocusAlarm, FocusAlarms, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE (+3 more)

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.11
Nodes (14): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+6 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.07
Nodes (41): formatMinuteClock(), .body, .body, .body, .body, .body, .body, .body (+33 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "BackupError"
Cohesion: 0.22
Nodes (7): BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 23 - "ThemePreference.kt"
Cohesion: 0.13
Nodes (10): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer(), AccentSwatch() (+2 more)

### Community 24 - "parseJson"
Cohesion: 0.17
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.10
Nodes (6): CloudClient, CloudConfig, .isConfigured, CloudSessionTokens, ReleaseUpdateChecker, SyncRowDTO

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (36): Android data layer, Backend, Kotlin domain, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM (+28 more)

### Community 28 - "Int"
Cohesion: 0.09
Nodes (21): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+13 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.11
Nodes (38): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+30 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.10
Nodes (16): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+8 more)

### Community 32 - "CalendarScreens.kt"
Cohesion: 0.11
Nodes (12): agendaColor(), AgendaRow(), CalendarBar(), CalendarItem, CalendarScreen(), DateCell(), MonthGrid(), monthItems() (+4 more)

### Community 33 - "PendingAuth"
Cohesion: 0.18
Nodes (8): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, PendingAuth, AuthPkceTest, Google OAuth browser PKCE with state and cancellation

### Community 34 - "V210Tests"
Cohesion: 0.09
Nodes (7): CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews, CodecAndBackendDTOTests, V210Tests

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (34): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint, .id, DeadlineRange (+26 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.13
Nodes (18): analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI, GROQ (+10 more)

### Community 38 - "TaskQuery"
Cohesion: 0.21
Nodes (4): TaskFacts, TaskQuery, TaskSearch, TaskSearchAndColorsTest

### Community 39 - "RefinementTest"
Cohesion: 0.18
Nodes (6): FlexibleBlock, FreeSlot, RaisePlan, TimelineGaps, RaiseVisibilityTest, RefinementTest

### Community 41 - "IntegrationException"
Cohesion: 0.12
Nodes (7): IntegrationException, AnalysisSuggestion, AnalyzerMode, BYOK, CLOUD, OFFLINE, ScanSuggestion

### Community 42 - "TazerViewModel.kt"
Cohesion: 0.11
Nodes (21): CalendarRepositoryTest, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind, BREAK (+13 more)

### Community 44 - "Neumorphic.kt"
Cohesion: 0.08
Nodes (37): AmbientOrbs(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SignInButton(), SignUpButton(), blend() (+29 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.16
Nodes (19): Android :app, APK Debug, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, Impeccable, Room repository (+11 more)

### Community 46 - "DeadlineRange"
Cohesion: 0.29
Nodes (6): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.08
Nodes (35): BufferEditorSheet, EventFormSheet, FixedSchedulesSheet, PackageImportSheet, RescheduleSheet, RoutineFormSheet, AddMenuRow, .body (+27 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.25
Nodes (5): ByokCredential, ByokVault, CredentialCipher, AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.19
Nodes (22): Android timer layer, Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, Android timer dan pemulihan, CANCELLED session, DONE task, Durasi fokus penuh (+14 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.12
Nodes (11): CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED, PROFILE, SESSION (+3 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 57 - "publish-ios-release"
Cohesion: 0.05
Nodes (45): GH_TOKEN, TAZER_BACKEND_URL, TAZER_SUPABASE_PUBLISHABLE_KEY, TAZER_SUPABASE_URL, TAZER_VERSION, VERSION, outputs, runs-on (+37 more)

### Community 58 - ".dayLayers"
Cohesion: 0.18
Nodes (5): PlannerLayerSource, toSpec(), DailyPlanner, DayLayers, EventSpec

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "TaskCardRow"
Cohesion: 0.27
Nodes (5): TaskDetailSheet, TaskFilterSheet, .body, TasksView, .body

### Community 63 - "CivilDate"
Cohesion: 0.09
Nodes (17): .nowMinute, .today, BriefingKind, evening, morning, BriefingMessage, BriefingSession, BriefingSettings (+9 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "String"
Cohesion: 0.12
Nodes (15): PulledSyncChange, SyncApplyResult, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow, SyncKind (+7 more)

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.17
Nodes (12): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "DayMode"
Cohesion: 0.13
Nodes (12): PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayMode, CUSTOM, DEADLINE (+4 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.16
Nodes (11): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+3 more)

### Community 80 - "CaseIterable"
Cohesion: 0.07
Nodes (31): AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend, routine (+23 more)

### Community 81 - "MainActivity.kt"
Cohesion: 0.08
Nodes (8): FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO, MainActivity, Factory, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.09
Nodes (7): SettingsView, .body, .briefingSection, .reminderGroupContent, TextExportDocument, .readableContentTypes, UniformTypeIdentifiers

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.18
Nodes (5): IcsImportTest, deleteEvent(), IcsImportCounts, observeEvents(), previewIcs()

### Community 99 - ".decode"
Cohesion: 0.16
Nodes (3): TazerBackup, Routine, PlannerDataTest

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.16
Nodes (11): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+3 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "RoutineRepository"
Cohesion: 0.17
Nodes (3): RoutinePlannerTest, RoutineDraft, RoutineRepository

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
Nodes (11): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+3 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "TaskScreens.kt"
Cohesion: 0.10
Nodes (14): captureUri(), ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor() (+6 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.08
Nodes (22): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+14 more)

### Community 124 - "DayPart"
Cohesion: 0.13
Nodes (15): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT, PlacedRoutine, PlannerLayer (+7 more)

### Community 125 - "ScheduleTable"
Cohesion: 0.26
Nodes (3): ScheduleTable, Columns, ScheduleImportTest

### Community 126 - "TaskRepository"
Cohesion: 0.16
Nodes (4): PlannerLayers, TaskRepository, FocusMoment, isOvertime()

### Community 131 - "TazerState"
Cohesion: 0.16
Nodes (10): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+2 more)

### Community 132 - "ParityFeatureTests"
Cohesion: 0.10
Nodes (13): CloudIntegrationError, aiUnavailable, emailUnverified, .errorDescription, invalidAuth, networkUnavailable, notConfigured, proRequired (+5 more)

### Community 133 - "Sendable"
Cohesion: 0.22
Nodes (8): IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock, IcsParseResult

### Community 134 - "LocalStore"
Cohesion: 0.08
Nodes (7): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, CalendarIntegrationContent, .body, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.31
Nodes (4): ReminderSchedule, ReminderSettings, ReminderTarget, ReminderScheduleTest

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 145 - "FormChoices"
Cohesion: 0.17
Nodes (7): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND

### Community 146 - ".events"
Cohesion: 0.12
Nodes (4): Foundation, BusyUndo, CalendarFeedImport, CalendarFeedURL

### Community 147 - "TazerScreenshotTests"
Cohesion: 0.09
Nodes (4): StubURLProtocol, TazerScreenshotTests, Tazer, XCTest

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.16
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.14
Nodes (7): FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.13
Nodes (14): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 5. Filter tugas v1.9.1 (mengikuti `task-filter-dropdown-reference.jpg`), 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Audit highlight biru (v1.9.1) (+6 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.09
Nodes (16): FocusWidgetTest, FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK (+8 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.22
Nodes (4): SyncJournalState, .hasPending, .rows, SyncEngineTests

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 163 - "CourseColors"
Cohesion: 0.24
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 164 - "CloudClientContractTests"
Cohesion: 0.16
Nodes (9): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS) (+1 more)

### Community 166 - "NoteSpan"
Cohesion: 0.33
Nodes (7): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, styled()

### Community 167 - "SchedulePages.kt"
Cohesion: 0.09
Nodes (36): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), FocusPermissionsDialog(), PrimaryButton() (+28 more)

### Community 173 - "Int"
Cohesion: 0.16
Nodes (5): YearMonth, .lengthOfMonth, AgendaRowCard, CalendarView, .body

### Community 174 - "Foundation"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 179 - ".build"
Cohesion: 0.27
Nodes (5): CalibrationSuggestion, ReviewSession, WeeklyReview, WeeklyReviews, WeeklyReviewTest

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 185 - "WorkSessionState"
Cohesion: 0.16
Nodes (9): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+1 more)

### Community 196 - "TazerAccent"
Cohesion: 0.18
Nodes (7): TazerAccent, BLUE, GREEN, ORANGE, PURPLE, RED, TEAL

### Community 197 - "ScheduleScan.kt"
Cohesion: 0.54
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 200 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.09
Nodes (24): Aturan global, Batas modul dan struktur target, Handoff `i-have-adhd`, i-have-adhd handoff, Pemeriksaan sebelum handoff, Ponytail, Tazer (Task Organizer), Tim Orkestra Claude 5.5 (+16 more)

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 202 - "Test"
Cohesion: 0.18
Nodes (8): BusyMode, PLUS_15, PLUS_30, PLUS_60, REST_OF_DAY, BusyOutcome, BusyShift, DayAdjustments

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

### Community 214 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 215 - "ReminderSound"
Cohesion: 0.22
Nodes (7): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 232 - "ScheduleDraft"
Cohesion: 0.50
Nodes (4): PreviewRow, ScheduleDraft, SchedulePreview, TableImport

### Community 234 - "Test"
Cohesion: 0.13
Nodes (4): CalendarFeedUrl, BusyShiftTest, CalendarFeedUrlTest, DayModeTest

### Community 237 - "Tazer"
Cohesion: 0.40
Nodes (5): Baru di v2.1.0 (Android dan iOS), Instalasi Android, Instalasi iOS (sideload, gratis) · update 1 ketukan, Pengembangan lokal, Tazer

### Community 240 - "GapKind"
Cohesion: 0.50
Nodes (4): GapKind, BUFFER, FREE, OVERLAP

### Community 256 - "Tazer iOS 2.1.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.1 (polish UX), Pasang & update (SideStore / AltStore), Tazer iOS 2.1.1 (sideload, gratis)

### Community 260 - "FocusScreen"
Cohesion: 0.19
Nodes (8): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusRhythm(), FocusScreen(), formatTimer(), timerText(), FocusTarget

### Community 265 - "ByokVault.kt"
Cohesion: 0.10
Nodes (3): isAuthCallback(), credentialStorage(), SessionVault

### Community 268 - "V210Views.swift"
Cohesion: 0.16
Nodes (10): AturHariSheet, .body, DayCaption, .body, dayControlActive(), DayControlPill, .body, DayModeChoices (+2 more)

### Community 272 - "TaskSort"
Cohesion: 0.40
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

## Knowledge Gaps
- **392 isolated node(s):** `Tasks`, `Timeline`, `Calendar`, `Settings`, `Statistics` (+387 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1068 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **150 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `SyncJournalState`, `String`, `Sendable`, `LocalStore`, `TaskFormSheet`, `V210Views.swift`, `Int`, `.weeklyReview`, `Codable`, `View`, `.events`, `NeuPrimaryButton`, `String`, `RootTab`, `SettingsView`, `TaskCardRow`, `CivilDate`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Tasks`, `Timeline`, `Calendar` to the rest of the system?**
  _392 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TazerState` be split into smaller, more focused modules?**
  _Cohesion score 0.07804878048780488 - nodes in this community are weakly interconnected._
- **Why does `TazerViewModel` connect `TazerViewModel` to `TazerState`, `FocusScreen`, `TodayScreens.kt`, `FocusRuntime`, `Spesifikasi scheduler dan timer`, `StatisticsScreen.kt`, `ScheduleScreens.kt`, `IcsParser`, `PlannerPreferences`, `WidgetContent.kt`, `CalendarScreens.kt`, `SchedulePages.kt`, `IntegrationException`, `TazerViewModel.kt`, `Neumorphic.kt`, `.updateDay`, `CloudSync`, `.runAction`, `.saveReminders`, `.publishPlanner`, `.enter`, `MainActivity.kt`, `.change`, `.decode`, `CalendarFeedStore`, `CourseColorStore`, `RoutineRepository`, `TaskPackage`, `SubtaskRepository`, `TaskScreens.kt`, `TaskRepository`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._