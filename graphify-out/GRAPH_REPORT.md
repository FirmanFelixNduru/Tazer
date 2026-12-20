# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 207 files · ~190,403 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4141 nodes · 12537 edges · 211 communities (110 shown, 101 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1241 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c4077fbd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- IcsParser.kt
- handler.ts
- AppStore
- FormChoices
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreens.kt
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- CourseColorStore
- AccountScreens.kt
- ReleaseUiTest
- Codable
- MinuteBlock
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- IcsParser
- NeuPrimaryButton
- TazerDao
- TazerAccent
- TazerApp.kt
- parseJson
- String
- PlannerPreferences
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- TazerDatabase
- FocusDndTest.kt
- PendingAuth
- TazerViewModel.kt
- Equatable
- Signed APK Release
- fail
- TasksScreen
- RefinementTest
- ImageScanTest
- DATA_AND_API_CONTRACT.md
- WorkSession
- assertequals
- Neumorphic.kt
- Claude 5.5 model mapping
- ScheduleScreens.kt
- package.json
- View
- FocusRuntime.kt
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- ReminderAlarms
- publish-ios-release
- MainActivity.kt
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- ScheduleDraft
- CivilDate
- public.tazer_sync_pull
- TazerViewModel
- Autentikasi dan endpoint HTTP
- String
- HTTP error envelope
- ImageScan.kt
- image.ts
- DayAdjustments
- OfflineAnalyzerTest
- Scheduler
- CaseIterable
- ReleaseUiTest.kt
- SettingsView
- CalendarRepository.kt
- .create
- .decode
- generate_assets.py
- DailyBriefingAlarms.kt
- node.ts
- RoutineRepository
- ReminderSound
- SubtaskRepository
- parseReleaseUpdate
- AndroidIntegrationTest.kt
- FlexibleBlock
- providers.ts
- FixedSchedulesPage
- supabase.ts
- RootTab
- TaskRepository
- TazerState
- ParityFeatureTests
- Sendable
- LocalStore
- ReminderSettings
- base
- scan_ipa_secrets.py
- FocusWidgetTest
- DayPart
- generate_altstore_source.py
- FocusDnd.kt
- Referensi visual · Neumorphic biru-putih
- WidgetContent.kt
- SyncJournalState
- DailyBriefingTest
- TaskPackage
- NotificationManager
- CloudClientContractTests
- TaskCardRow
- CourseColorStore
- .insideTheGapAfterTheJedaTheRaiseStartsNow
- schedule.test.ts
- TaskFormSheet
- CloudSyncTest.kt
- StatisticsScreen
- RoutineDao
- SoundPlayer
- TazerAccent
- NoteSpan
- test_ios_scripts.py
- FocusPreset
- ScheduleScan.kt
- TazerScreenshotTests
- TazerBackup.kt
- StubURLProtocol
- TazerUITests
- TazerTests
- extract_xcresult_screenshots.py
- options
- Tazer
- AltStoreSourceTests
- path
- Tazer iOS 2.0.4 (sideload, gratis)

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 140 edges
2. `AppStore` - 112 edges
3. `TaskRepository` - 85 edges
4. `WorkspaceData` - 81 edges
5. `FocusRuntime` - 74 edges
6. `ReleaseUiTest` - 70 edges
7. `FocusMoment` - 62 edges
8. `CivilDate` - 61 edges
9. `WorkSession` - 58 edges
10. `AndroidIntegration` - 54 edges

## Surprising Connections (you probably didn't know these)
- `GitHub Releases SemVer checks and signed APK distribution` --references--> `ReleaseUpdate`  [INFERRED]
  docs/WAVE_PLAN.md → android/app/src/main/java/com/tazer/taskorganizer/integration/ReleaseUpdates.kt
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Personal pace median from completed work` --references--> `PaceCalibration`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/domain/PaceCalibration.kt
- `Offline queue acknowledgement and cursor` --references--> `CloudSync`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/CloudSync.kt
- `Optional analyzer subtasks negotiation` --references--> `AndroidIntegration`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/integration/AndroidIntegration.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (211 total, 101 thin omitted)

### Community 0 - "IcsParser.kt"
Cohesion: 0.10
Nodes (5): ExportBlock, ExportEvent, ExportSession, IcsWriter, IcsWriterTest

### Community 1 - "handler.ts"
Cohesion: 0.11
Nodes (19): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+11 more)

### Community 2 - "AppStore"
Cohesion: 0.07
Nodes (10): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .nowMinute, .timeZone, .today, WorkspaceData (+2 more)

### Community 3 - "FormChoices"
Cohesion: 0.17
Nodes (7): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.06
Nodes (12): FocusNotificationSoundTest, FocusNotificationTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED (+4 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.13
Nodes (14): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+6 more)

### Community 6 - "TodayScreens.kt"
Cohesion: 0.09
Nodes (50): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, CustomValueBox(), minutesLabel() (+42 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.10
Nodes (3): FocusAlarm, FocusRuntime, FocusSettings

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.18
Nodes (6): AndroidIntegration, Session, Tokens, scanBody(), Account, fail()

### Community 10 - "CourseColorStore"
Cohesion: 0.20
Nodes (9): CourseSwatch, CourseTone, color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette (+1 more)

### Community 12 - "AccountScreens.kt"
Cohesion: 0.05
Nodes (14): BriefingRow(), DailyBriefingSetting(), ExportIcsButton(), readDocument(), writeDocument(), DeferFocusDialog(), ExtensionDialog(), focusClock() (+6 more)

### Community 14 - "Codable"
Cohesion: 0.06
Nodes (43): BackupData, BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec (+35 more)

### Community 15 - "MinuteBlock"
Cohesion: 0.17
Nodes (9): DailyPlanner, DayLayers, EventSpec, MinuteBlock, PlacedRoutine, RoutineDay, RoutineSpec, SchedulingTask (+1 more)

### Community 16 - "FocusEvent"
Cohesion: 0.10
Nodes (9): FocusAlarms, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER (+1 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.14
Nodes (7): TazerThemeMode, DARK, LIGHT, SYSTEM, FocusWidget, Portable WorkSession history and local monotonic timer, Home screen widget follows selected account and focus state

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.23
Nodes (9): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+1 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.06
Nodes (45): .body, TopHeaderBar, .body, formatMinuteClock(), AgendaRowCard, .body, CalendarView, .body (+37 more)

### Community 22 - "TazerAccent"
Cohesion: 0.12
Nodes (10): tazerColorScheme(), TazerAccent, BLUE, GREEN, ORANGE, PURPLE, RED, TEAL (+2 more)

### Community 23 - "TazerApp.kt"
Cohesion: 0.04
Nodes (12): dashedBorder(), captureUri(), ImageSource, rememberImageSource(), scanFailureMessage(), ScanImageButton(), ScanReview(), ImportPackageButton() (+4 more)

### Community 24 - "parseJson"
Cohesion: 0.18
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.07
Nodes (20): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified (+12 more)

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 28 - "Int"
Cohesion: 0.08
Nodes (27): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+19 more)

### Community 29 - "IntegrationError"
Cohesion: 0.07
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (31): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+23 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.11
Nodes (14): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+6 more)

### Community 33 - "PendingAuth"
Cohesion: 0.11
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "TazerViewModel.kt"
Cohesion: 0.12
Nodes (11): AnalysisSource, AI, OFFLINE, SubtaskDraft, TaskPackage, TaskPackages, ChecklistItem, checklistItem() (+3 more)

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (35): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, CourseTone, DailyFocusPoint, .id, DeadlineRange (+27 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.12
Nodes (19): analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI, GROQ (+11 more)

### Community 38 - "TasksScreen"
Cohesion: 0.05
Nodes (37): CourseColors, DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, DurationRange (+29 more)

### Community 39 - "RefinementTest"
Cohesion: 0.18
Nodes (9): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+1 more)

### Community 41 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.08
Nodes (28): Aturan global, Batas modul dan struktur target, Handoff `i-have-adhd`, i-have-adhd handoff, Pemeriksaan sebelum handoff, Ponytail, Tazer (Task Organizer), Tim Orkestra Claude 5.5 (+20 more)

### Community 42 - "WorkSession"
Cohesion: 0.30
Nodes (13): CalendarEvent, FixedSchedule, Routine, Subtask, Task, TaskStatus, DONE, IN_PROGRESS (+5 more)

### Community 43 - "assertequals"
Cohesion: 0.10
Nodes (3): CalendarRepositoryTest, ReminderChannelsTest, SyncConflictTest

### Community 44 - "Neumorphic.kt"
Cohesion: 0.06
Nodes (46): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+38 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.10
Nodes (31): Android :app, Android data layer, Android timer layer, APK Debug, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify (+23 more)

### Community 46 - "ScheduleScreens.kt"
Cohesion: 0.09
Nodes (10): ReleaseNotesView(), ReleaseUpdateSetting(), styled(), DateSpinner(), ProfileForm(), SettingRowTitle(), SettingsScreen(), TimeField() (+2 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.09
Nodes (30): BufferEditorSheet, EventFormSheet, RescheduleSheet, AddMenuRow, .body, DateSpinnerStrip, .body, FocusTimerSheet (+22 more)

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
Cohesion: 0.12
Nodes (11): CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED, PROFILE, SESSION (+3 more)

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

### Community 62 - "ScheduleDraft"
Cohesion: 0.09
Nodes (9): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, XlsxAndScheduleScanTest (+1 more)

### Community 63 - "CivilDate"
Cohesion: 0.12
Nodes (13): BriefingKind, evening, morning, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, DailyBriefing (+5 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 65 - "TazerViewModel"
Cohesion: 0.05
Nodes (9): AnalyzerMode, BYOK, CLOUD, OFFLINE, ChecklistChange, FocusTarget, rejectsSession(), TaskInput (+1 more)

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
Cohesion: 0.20
Nodes (11): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize(), scanSchema() (+3 more)

### Community 70 - "image.ts"
Cohesion: 0.11
Nodes (24): calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput(), ImageMimeType (+16 more)

### Community 73 - "DayAdjustments"
Cohesion: 0.22
Nodes (6): PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayAdjustments

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.17
Nodes (10): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+2 more)

### Community 80 - "CaseIterable"
Cohesion: 0.07
Nodes (27): Foundation, AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend (+19 more)

### Community 81 - "ReleaseUiTest.kt"
Cohesion: 0.08
Nodes (8): FocusStartTest, ActivityMonitor, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.08
Nodes (7): SettingsView, .body, .briefingSection, .reminderGroupContent, TextExportDocument, .readableContentTypes, UniformTypeIdentifiers

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.16
Nodes (6): IcsImportTest, deleteEvent(), IcsImportCounts, IcsImportPreview, observeEvents(), previewIcs()

### Community 99 - ".decode"
Cohesion: 0.16
Nodes (4): TazerBackup, Routine, BackupAndPackageTest, PlannerDataTest

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.16
Nodes (12): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+4 more)

### Community 105 - "node.ts"
Cohesion: 0.22
Nodes (8): mockDependencies(), bridgeError(), createNodeServer(), loopback, requestBody(), listen(), task, 100 monthly PRO analysis slots by account

### Community 108 - "RoutineRepository"
Cohesion: 0.14
Nodes (5): RoutinePlannerTest, PlannerLayerSource, toSpec(), RoutineDraft, RoutineRepository

### Community 114 - "ReminderSound"
Cohesion: 0.11
Nodes (17): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderSound, bell, .bundleFileName, chime (+9 more)

### Community 116 - "parseReleaseUpdate"
Cohesion: 0.23
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 119 - "FlexibleBlock"
Cohesion: 0.14
Nodes (12): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+4 more)

### Community 120 - "providers.ts"
Cohesion: 0.12
Nodes (28): analysisSchema, Env, realHandler(), imageInstructions(), scheduleInstructions(), NodeEnv, geminiConfig(), geminiImage() (+20 more)

### Community 121 - "FixedSchedulesPage"
Cohesion: 0.11
Nodes (29): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), PrimaryButton(), ColorChoice() (+21 more)

### Community 122 - "supabase.ts"
Cohesion: 0.27
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), integerBetween(), isUtcTimestamp(), object(), taskInput(), httpsOrigin() (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.07
Nodes (20): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+12 more)

### Community 126 - "TaskRepository"
Cohesion: 0.05
Nodes (24): FixedScheduleKind, BREAK, ROUTINE, WorkSession, FocusChange, PlannerLayers, TaskRepository, continuousWorkMs() (+16 more)

### Community 131 - "TazerState"
Cohesion: 0.14
Nodes (12): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+4 more)

### Community 132 - "ParityFeatureTests"
Cohesion: 0.09
Nodes (11): Arsitektur Tazer iOS (SwiftUI, v2.0.4), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS), ImageExtraction (+3 more)

### Community 133 - "Sendable"
Cohesion: 0.20
Nodes (10): BackendErrorEnvelopeDTO, Body, IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event (+2 more)

### Community 134 - "LocalStore"
Cohesion: 0.13
Nodes (5): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.16
Nodes (11): ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE (+3 more)

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.15
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 142 - "DayPart"
Cohesion: 0.29
Nodes (6): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.15
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.12
Nodes (11): FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest, Scoped DND rule and rollback on leaving a countdown (+3 more)

### Community 155 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.15
Nodes (12): SessionVault, 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 3. Perubahan navigasi, 4. Saran per peran, 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset (+4 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.25
Nodes (11): FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, activeWidget(), link(), loadWidgetSnapshot() (+3 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.26
Nodes (4): SyncJournalState, .hasPending, .rows, SyncEngineTests

### Community 162 - "TaskPackage"
Cohesion: 0.18
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 164 - "CloudClientContractTests"
Cohesion: 0.16
Nodes (4): CloudClientContractTests, CodecAndBackendDTOTests, Tazer, XCTest

### Community 165 - "TaskCardRow"
Cohesion: 0.18
Nodes (8): TaskCardRow, TaskDetailSheet, TaskFilterSheet, .body, TasksView, .activeTasks, .body, .doneTasks

### Community 168 - "schedule.test.ts"
Cohesion: 0.29
Nodes (4): MAX_IMAGE_BYTES, scheduleExtractionSchema, body, jpeg

### Community 169 - "TaskFormSheet"
Cohesion: 0.19
Nodes (5): PackageImportSheet, RoutineFormSheet, TaskFormSheet, .body, PhotosUI

### Community 172 - "StatisticsScreen"
Cohesion: 0.29
Nodes (6): DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes()

### Community 184 - "TazerAccent"
Cohesion: 0.17
Nodes (11): TazerAccent, blue, .darkFillHex, .darkTextHex, green, .label, .lightHex, orange (+3 more)

### Community 190 - "NoteSpan"
Cohesion: 0.35
Nodes (6): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes

### Community 196 - "FocusPreset"
Cohesion: 0.20
Nodes (10): FocusPreset, .breakMinutes, .breakMs, .minimumMinutes, .workMinutes, FocusPresetMode, custom, deepWork (+2 more)

### Community 197 - "ScheduleScan.kt"
Cohesion: 0.62
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 199 - "TazerBackup.kt"
Cohesion: 0.29
Nodes (3): BackupCounts, BackupPreview, BackupRepository

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 203 - "TazerTests"
Cohesion: 0.25
Nodes (8): target, TazerTests, dependencies, deploymentTarget, platform, settings, type, dependencies

### Community 204 - "extract_xcresult_screenshots.py"
Cohesion: 0.39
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

## Knowledge Gaps
- **370 isolated node(s):** `Combine`, `today`, `tasks`, `calendar`, `statistics` (+365 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 955 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **101 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `SyncJournalState`, `String`, `TaskCardRow`, `LocalStore`, `TaskFormSheet`, `Codable`, `SettingsView`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `Int`, `CivilDate`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Combine`, `today`, `tasks` to the rest of the system?**
  _370 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `IcsParser.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09682539682539683 - nodes in this community are weakly interconnected._
- **Why does `CivilDate` connect `CivilDate` to `AppStore`, `Equatable`, `ParityFeatureTests`, `Sendable`, `Codable`, `Scheduler`, `CaseIterable`, `View`, `parseReleaseUpdate`, `NeuPrimaryButton`, `FlexibleBlock`, `Int`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11264367816091954 - nodes in this community are weakly interconnected._