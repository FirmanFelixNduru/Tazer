# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 231 files · ~210,461 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4711 nodes · 13905 edges · 295 communities (141 shown, 154 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1397 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a0db2743`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- TazerState
- handler.ts
- AppStore
- Scheduler
- ReminderAlarms.kt
- WeeklyStatistics.kt
- neu
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- StatisticsScreen.kt
- Bool
- FocusScreens.kt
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
- CalendarScreen
- PendingAuth
- SchedulePages.kt
- Equatable
- Signed APK Release
- fail
- TaskQuery
- RefinementTest
- FocusClock
- IntegrationException
- WorkSession
- PrimaryButton
- DATA_AND_API_CONTRACT.md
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
- TazerBackup.kt
- CivilDate
- public.tazer_sync_pull
- NotificationManager
- Autentikasi dan endpoint HTTP
- String
- HTTP error envelope
- ImageScan.kt
- image.ts
- PlannerPreferences
- OfflineAnalyzerTest
- Scheduler
- TazerViewModel.kt
- MainActivity.kt
- SettingsView
- CalendarRepository.kt
- .create
- BackupAndPackageTest
- generate_assets.py
- DailyBriefingAlarms.kt
- node.ts
- PlannerPreferences
- V210Tests
- ReminderSound
- SubtaskRepository
- IcsWriter.kt
- AndroidIntegrationTest.kt
- FlexibleBlock
- providers.ts
- WorkspaceScreen
- supabase.ts
- RootTab
- AgendaEntry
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
- FormChoices
- DailyBriefingTest
- TazerScreenshotTests
- generate_altstore_source.py
- FocusDnd.kt
- AgendaKind
- WidgetContent.kt
- SyncJournalState
- ReminderAlarms
- FormControls.kt
- TaskPackage
- CourseColors
- RootShellView
- NoteSpan
- SchedulePages.kt
- CloudSyncTest
- .build
- FocusStartTest
- DataBackupSetting.kt
- TazerViewModel
- TaskFormSheet
- Foundation
- TazerAccent
- SessionVault
- TodayScreens.kt
- Tazer iOS 2.1.0 (sideload, gratis)
- CourseColorStore
- Spesifikasi scheduler dan timer
- IcsParser.kt
- schedule.test.ts
- test_ios_scripts.py
- DeadlineRange
- FocusAlarms
- FocusPresetMode
- SyncRowDTO
- Spesifikasi UI neumorphic biru-putih (v1.9.0)
- TazerUITests
- .apply
- TazerTests
- extract_xcresult_screenshots.py
- options
- Tazer
- AltStoreSourceTests
- path
- Tazer iOS 2.0.4 (sideload, gratis)
- SoundPlayer
- RoutineRepository
- GapKind
- SyncConflictTest.kt
- DurationRange
- Tazer iOS 2.2.1 (sideload, gratis)
- CalendarFeedStore
- TaskEditor
- DayPart
- Tazer
- SyncKind
- Tazer iOS 2.1.1 (sideload, gratis)
- Arsitektur Tazer iOS (SwiftUI, v2.1.0)
- Tazer iOS 2.2.0 (sideload, gratis)
- Referensi visual · Neumorphic biru-putih
- V210Views.swift
- TasksScreen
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
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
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

## Communities (295 total, 154 thin omitted)

### Community 0 - "TazerState"
Cohesion: 0.11
Nodes (18): CategorySetting(), HapticSetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField(), parseMinute() (+10 more)

### Community 1 - "handler.ts"
Cohesion: 0.12
Nodes (18): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+10 more)

### Community 2 - "AppStore"
Cohesion: 0.06
Nodes (11): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, .today, .weeklyReview, WorkspaceData (+3 more)

### Community 3 - "Scheduler"
Cohesion: 0.18
Nodes (11): continuousWorkMs(), focusAvailableMs(), remainingAfterInterruption(), FocusPreset, PlannedWork, SchedulePlan, Scheduler, Option (+3 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.07
Nodes (12): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+4 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.10
Nodes (18): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+10 more)

### Community 6 - "neu"
Cohesion: 0.07
Nodes (52): CustomValueBox(), minutesLabel(), NeuDropdown(), neu(), MinutesSetting(), ReminderSetting(), FilterButton(), FilterPill() (+44 more)

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.16
Nodes (7): AndroidIntegration, Session, Tokens, Account, AuthCallback, PasswordRecovery, SignedIn

### Community 10 - "StatisticsScreen.kt"
Cohesion: 0.32
Nodes (8): CalibrationBlock(), DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes(), WeeklyReflectionCard()

### Community 11 - "Bool"
Cohesion: 0.06
Nodes (21): Motion v2.2.0, TzAnimationModifier, TzBreathing, TzCheckMark, .body, TzGrowing, .body, TzHaptics (+13 more)

### Community 12 - "FocusScreens.kt"
Cohesion: 0.07
Nodes (6): TaskStatus, DONE, IN_PROGRESS, PENDING, formatTimer(), timerText()

### Community 13 - "ReleaseUiTest"
Cohesion: 0.15
Nodes (3): ReleaseUiTest, ActivityMonitor, ThemePreference

### Community 14 - "Codable"
Cohesion: 0.04
Nodes (74): BackendErrorEnvelopeDTO, Body, BackupData, CalendarViewMode, agenda, month, AnalysisSource, ai (+66 more)

### Community 15 - "MinuteBlock"
Cohesion: 0.11
Nodes (17): toSpec(), DailyPlanner, DayLayers, EventSpec, MinuteBlock, PlacedRoutine, PlannerLayer, EVENT (+9 more)

### Community 16 - "FocusEvent"
Cohesion: 0.15
Nodes (9): FocusNotificationTest, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER (+1 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.21
Nodes (3): FocusWidget, Portable WorkSession history and local monotonic timer, Home screen widget follows selected account and focus state

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.23
Nodes (9): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+1 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.05
Nodes (56): FloatingTabBar, .body, FloatingTimerDeck, .body, .body, TopHeaderBar, .body, .body (+48 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "BackupError"
Cohesion: 0.22
Nodes (7): BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 23 - "CourseDot"
Cohesion: 0.33
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 24 - "parseJson"
Cohesion: 0.18
Nodes (5): backendJson(), HttpResponse, parseJson(), parseJsonValue(), ImageScanTest

### Community 25 - "String"
Cohesion: 0.07
Nodes (20): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified (+12 more)

### Community 27 - "Supabase Auth"
Cohesion: 0.11
Nodes (28): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Atomic quota RPC, Entitlement akun dan kuota bulanan, Gemini API Free (+20 more)

### Community 28 - "Int"
Cohesion: 0.08
Nodes (28): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+20 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (30): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+22 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.26
Nodes (7): SyncCursor, SyncDevice, SyncEntry, SyncJournal, Optional analyzer subtasks negotiation, Room v4 migration and sync journal, Task checklist: Subtask with composite owner foreign key

### Community 32 - "CalendarScreen"
Cohesion: 0.18
Nodes (11): agendaColor(), AgendaRow(), CalendarBar(), CalendarItem, CalendarScreen(), DateCell(), MonthGrid(), monthItems() (+3 more)

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "SchedulePages.kt"
Cohesion: 0.13
Nodes (4): captureUri(), readBytes(), Navigasi jadwal dan acara, 3. Perubahan navigasi

### Community 35 - "Equatable"
Cohesion: 0.08
Nodes (33): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint, .id, DeadlineRange (+25 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.12
Nodes (19): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+11 more)

### Community 37 - "fail"
Cohesion: 0.15
Nodes (23): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), call() (+15 more)

### Community 38 - "TaskQuery"
Cohesion: 0.19
Nodes (4): TaskFacts, TaskQuery, TaskSearch, TaskSearchAndColorsTest

### Community 39 - "RefinementTest"
Cohesion: 0.16
Nodes (7): DayAdjustments, FlexibleBlock, FreeSlot, RaisePlan, TimelineGaps, RaiseVisibilityTest, RefinementTest

### Community 40 - "FocusClock"
Cohesion: 0.25
Nodes (3): FocusClock, focusDurationMs(), FocusTest

### Community 41 - "IntegrationException"
Cohesion: 0.15
Nodes (7): IntegrationException, extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema(), ScanSuggestion

### Community 42 - "WorkSession"
Cohesion: 0.24
Nodes (13): CalendarRepositoryTest, IcsImportPreview, CalendarEvent, FixedSchedule, Routine, Subtask, Task, UserProfile (+5 more)

### Community 44 - "PrimaryButton"
Cohesion: 0.15
Nodes (21): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+13 more)

### Community 45 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.07
Nodes (37): Android :app, Aturan global, Batas modul dan struktur target, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, Handoff `i-have-adhd` (+29 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.08
Nodes (31): formatEpochClock(), formatMinuteClock(), AddMenuRow, DateSpinnerStrip, .body, FocusTimerSheet, formattedIndonesianDate(), formattedLongDate() (+23 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.11
Nodes (9): ByokCredential, ByokVault, CredentialCipher, credentialStorage(), AccountUid, ByokProvider, GEMINI, GROQ (+1 more)

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.10
Nodes (14): CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED, PROFILE, SESSION (+6 more)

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

### Community 62 - "TazerBackup.kt"
Cohesion: 0.14
Nodes (6): BackupCounts, BackupPreview, BackupRepository, TazerBackup, Routine, PlannerDataTest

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
Cohesion: 0.17
Nodes (7): PulledSyncChange, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow, PackageImportSheet

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.17
Nodes (12): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.11
Nodes (24): calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput(), ImageMimeType (+16 more)

### Community 73 - "PlannerPreferences"
Cohesion: 0.11
Nodes (13): PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayMode, CUSTOM, DEADLINE (+5 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.18
Nodes (10): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+2 more)

### Community 80 - "TazerViewModel.kt"
Cohesion: 0.10
Nodes (14): AnalysisSource, AI, OFFLINE, FixedScheduleKind, BREAK, ROUTINE, SubtaskDraft, ChecklistItem (+6 more)

### Community 81 - "MainActivity.kt"
Cohesion: 0.14
Nodes (4): MainActivity, Factory, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.11
Nodes (6): SettingsView, .body, .briefingSection, .reminderGroupContent, TextExportDocument, .readableContentTypes

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.18
Nodes (5): IcsImportTest, deleteEvent(), IcsImportCounts, observeEvents(), previewIcs()

### Community 99 - "BackupAndPackageTest"
Cohesion: 0.20
Nodes (3): TaskPackage, TaskPackages, BackupAndPackageTest

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.16
Nodes (11): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+3 more)

### Community 105 - "node.ts"
Cohesion: 0.18
Nodes (10): Env, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody(), listen() (+2 more)

### Community 108 - "PlannerPreferences"
Cohesion: 0.08
Nodes (3): RoutinePlannerTest, PlannerLayerSource, PlannerPreferences

### Community 109 - "V210Tests"
Cohesion: 0.05
Nodes (14): Foundation, BusyUndo, CalendarFeedImport, CalendarFeedURL, DayMode, custom, deadline, .hint (+6 more)

### Community 114 - "ReminderSound"
Cohesion: 0.11
Nodes (17): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderSound, bell, .bundleFileName, chime (+9 more)

### Community 116 - "IcsWriter.kt"
Cohesion: 0.20
Nodes (5): ExportBlock, ExportEvent, ExportSession, IcsWriter, IcsWriterTest

### Community 119 - "FlexibleBlock"
Cohesion: 0.14
Nodes (12): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+4 more)

### Community 120 - "providers.ts"
Cohesion: 0.14
Nodes (22): analysisSchema, imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+14 more)

### Community 121 - "WorkspaceScreen"
Cohesion: 0.14
Nodes (13): ExtensionDialog(), focusClock(), FocusPermissionsDialog(), FocusRhythm(), FocusScreen(), AddFab(), AddOption, FloatingTimerDeck() (+5 more)

### Community 122 - "supabase.ts"
Cohesion: 0.20
Nodes (16): Analysis, analysisOutput(), analysisSubtasks(), integerBetween(), isUtcTimestamp(), object(), taskInput(), realHandler() (+8 more)

### Community 123 - "RootTab"
Cohesion: 0.10
Nodes (14): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+6 more)

### Community 124 - "AgendaEntry"
Cohesion: 0.17
Nodes (10): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+2 more)

### Community 125 - "ScheduleDraft"
Cohesion: 0.09
Nodes (9): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, XlsxAndScheduleScanTest (+1 more)

### Community 126 - "TaskRepository"
Cohesion: 0.17
Nodes (5): FocusChange, PlannerLayers, TaskRepository, FocusMoment, isOvertime()

### Community 131 - "Motion.kt"
Cohesion: 0.08
Nodes (3): TzHaptics, TzMotionSettings, tzPressTracker()

### Community 132 - "ParityFeatureTests"
Cohesion: 0.12
Nodes (4): ImageExtraction, ImageScan, CodecAndBackendDTOTests, ParityFeatureTests

### Community 133 - "Sendable"
Cohesion: 0.10
Nodes (14): .nowMinute, IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock (+6 more)

### Community 134 - "LocalStore"
Cohesion: 0.10
Nodes (5): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.17
Nodes (11): ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE (+3 more)

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 145 - "FormChoices"
Cohesion: 0.17
Nodes (7): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND

### Community 147 - "TazerScreenshotTests"
Cohesion: 0.09
Nodes (4): StubURLProtocol, TazerScreenshotTests, Tazer, XCTest

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.15
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.11
Nodes (8): FocusDndTest, FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "AgendaKind"
Cohesion: 0.14
Nodes (12): AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend, routine (+4 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.12
Nodes (16): FocusWidgetTest, FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK (+8 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.24
Nodes (4): SyncJournalState, .hasPending, .rows, SyncEngineTests

### Community 160 - "ReminderAlarms"
Cohesion: 0.13
Nodes (3): ReminderChannelsTest, ReminderAlarms, ReminderPreview

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 163 - "CourseColors"
Cohesion: 0.27
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 164 - "RootShellView"
Cohesion: 0.18
Nodes (5): RootShellView, .effectiveDark, .preferredScheme, TazerApp, .body

### Community 166 - "NoteSpan"
Cohesion: 0.12
Nodes (14): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, parseReleaseUpdate(), ReleaseUpdate (+6 more)

### Community 167 - "SchedulePages.kt"
Cohesion: 0.11
Nodes (27): BriefingRow(), DailyBriefingSetting(), NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner() (+19 more)

### Community 168 - "CloudSyncTest"
Cohesion: 0.16
Nodes (3): CloudSyncTest, Remote, Callback

### Community 169 - ".build"
Cohesion: 0.22
Nodes (5): CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews

### Community 171 - "DataBackupSetting.kt"
Cohesion: 0.10
Nodes (3): ExportIcsButton(), readDocument(), writeDocument()

### Community 172 - "TazerViewModel"
Cohesion: 0.06
Nodes (3): FocusTarget, rejectsSession(), TazerViewModel

### Community 173 - "TaskFormSheet"
Cohesion: 0.12
Nodes (9): PaceCalibration, BufferEditorSheet, .body, RescheduleSheet, RoutineFormSheet, TaskFormSheet, .body, PhotosUI (+1 more)

### Community 174 - "Foundation"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 177 - "TazerAccent"
Cohesion: 0.13
Nodes (9): TazerAccent, BLUE, GREEN, ORANGE, PURPLE, RED, TEAL, NeumorphicTokensTest (+1 more)

### Community 179 - "TodayScreens.kt"
Cohesion: 0.06
Nodes (3): neuCanvas(), isDark(), ThemeSystemBars()

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 185 - "Spesifikasi scheduler dan timer"
Cohesion: 0.11
Nodes (23): Android data layer, Android timer layer, APK Debug, Kotlin domain, Room repository, Android Keystore AES-GCM, BYOK, FREE tier (+15 more)

### Community 190 - "IcsParser.kt"
Cohesion: 0.12
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

### Community 191 - "schedule.test.ts"
Cohesion: 0.29
Nodes (4): MAX_IMAGE_BYTES, scheduleExtractionSchema, body, jpeg

### Community 196 - "DeadlineRange"
Cohesion: 0.33
Nodes (6): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY

### Community 198 - "FocusPresetMode"
Cohesion: 0.40
Nodes (4): FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

### Community 200 - "Spesifikasi UI neumorphic biru-putih (v1.9.0)"
Cohesion: 0.15
Nodes (12): readAnimatorScale(), ContentObserver, Aksen tema (v2.0.0), Hari Ini dan Statistik (v2.1.1), Modifier, Motion (v2.2.0) — profil A "Tactile Neumorphic Spring", Pemetaan layar, Perbaikan UX (v2.0.1) (+4 more)

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 202 - ".apply"
Cohesion: 0.14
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

### Community 214 - "GapKind"
Cohesion: 0.50
Nodes (4): GapKind, BUFFER, FREE, OVERLAP

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 217 - "Tazer iOS 2.2.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.1, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.1 (sideload, gratis)

### Community 231 - "CalendarFeedStore"
Cohesion: 0.14
Nodes (3): CalendarFeedStore, CalendarFeedUrl, CalendarFeedUrlTest

### Community 233 - "TaskEditor"
Cohesion: 0.16
Nodes (8): ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), ImportPackageButton(), TaskEditor(), ChecklistChange, TaskInput

### Community 234 - "DayPart"
Cohesion: 0.18
Nodes (10): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT, CalibrationSuggestion, ReviewSession (+2 more)

### Community 237 - "Tazer"
Cohesion: 0.20
Nodes (7): Gate rilis 1.9.0, Baru di v2.1.0 (Android dan iOS), Baru di v2.2.0 (Android dan iOS), Instalasi Android, Instalasi iOS (sideload, gratis) · update 1 ketukan, Pengembangan lokal, Tazer

### Community 240 - "SyncKind"
Cohesion: 0.20
Nodes (9): SyncApplyResult, SyncKind, event, fixed, .order, profile, session, subtask (+1 more)

### Community 256 - "Tazer iOS 2.1.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.1 (polish UX), Pasang & update (SideStore / AltStore), Tazer iOS 2.1.1 (sideload, gratis)

### Community 263 - "Arsitektur Tazer iOS (SwiftUI, v2.1.0)"
Cohesion: 0.25
Nodes (8): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS)

### Community 264 - "Tazer iOS 2.2.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.2.0 (sistem animasi, profil Tactile Neumorphic Spring), Pasang & update (SideStore / AltStore), Tazer iOS 2.2.0 (sideload, gratis)

### Community 265 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.14
Nodes (14): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 5. Filter tugas v1.9.1 (mengikuti `task-filter-dropdown-reference.jpg`), 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Audit highlight biru (v1.9.1) (+6 more)

### Community 268 - "V210Views.swift"
Cohesion: 0.11
Nodes (12): AturHariSheet, .body, CalendarIntegrationContent, DayCaption, .body, dayControlActive(), DayControlPill, .body (+4 more)

### Community 279 - "TasksScreen"
Cohesion: 0.06
Nodes (25): progressFraction(), rememberReducedMotion(), rememberTzHaptics(), TzMotion, tzReduced(), rememberBreathScale(), rememberCountUp(), rememberGrow() (+17 more)

### Community 281 - "Per-account focus preset controls planning and breaks"
Cohesion: 1.00
Nodes (3): Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

## Knowledge Gaps
- **391 isolated node(s):** `Tasks`, `Timeline`, `Calendar`, `Settings`, `Statistics` (+386 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1118 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **154 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `RootShellView`, `Sendable`, `LocalStore`, `V210Views.swift`, `TaskFormSheet`, `Codable`, `SettingsView`, `V210Tests`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `Int`, `SyncJournalState`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Tasks`, `Timeline`, `Calendar` to the rest of the system?**
  _391 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TazerState` be split into smaller, more focused modules?**
  _Cohesion score 0.11494252873563218 - nodes in this community are weakly interconnected._
- **Why does `TazerViewModel` connect `TazerViewModel` to `TazerState`, `WeeklyStatistics.kt`, `neu`, `FocusRuntime`, `Spesifikasi scheduler dan timer`, `StatisticsScreen.kt`, `TasksScreen`, `WidgetContent.kt`, `CalendarScreen`, `SchedulePages.kt`, `IntegrationException`, `DataBackupSetting.kt`, `PrimaryButton`, `ByokVault.kt`, `CloudSync`, `CourseColorStore`, `TazerBackup.kt`, `PlannerPreferences`, `TazerViewModel.kt`, `MainActivity.kt`, `RoutineRepository`, `BackupAndPackageTest`, `CalendarFeedStore`, `TaskEditor`, `PlannerPreferences`, `SubtaskRepository`, `IcsWriter.kt`, `WorkspaceScreen`, `TaskRepository`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.12433862433862433 - nodes in this community are weakly interconnected._