# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 208 files · ~190,615 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4144 nodes · 12539 edges · 226 communities (114 shown, 112 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1241 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `30bd7757`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- TaskFilterBar.kt
- handler.ts
- AppStore
- SchedulerTest
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreens.kt
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- CourseColorStore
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
- CalendarScreens.kt
- PendingAuth
- TaskPackage
- Equatable
- Signed APK Release
- fail
- CourseColors
- RefinementTest
- ScheduleRule
- IcsParser.kt
- TazerViewModel.kt
- Neumorphic.kt
- Claude 5.5 model mapping
- SettingsScreen
- package.json
- View
- FocusRuntime.kt
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- FocusPreset
- publish-ios-release
- ByokVault.kt
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- XlsxAndScheduleScanTest.kt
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
- .decode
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
- DateTimeButtons.kt
- TasksScreen
- TaskFormSheet
- FocusStartTest
- IntegrationException
- SoundPlayer
- Analyzer offline
- test_ios_scripts.py
- FocusAlarms
- ScheduleScan.kt
- .enter
- AGENTS.md
- TazerUITests
- TazerTests
- extract_xcresult_screenshots.py
- options
- Tazer
- AltStoreSourceTests
- path
- Tazer iOS 2.0.4 (sideload, gratis)
- ReminderSound
- SyncKind
- TaskInput
- adapters.test.ts
- ExportIcsButton
- DurationRange
- IcsImportPreview
- FocusPresetMode
- SyncRowDTO
- SyncConflictTest.kt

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
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Personal pace median from completed work` --references--> `PaceCalibration`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/domain/PaceCalibration.kt
- `Offline queue acknowledgement and cursor` --references--> `CloudSync`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/CloudSync.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (226 total, 112 thin omitted)

### Community 0 - "TaskFilterBar.kt"
Cohesion: 0.07
Nodes (15): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, TaskQuery, dashedBorder() (+7 more)

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.08
Nodes (8): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, WorkspaceData, .dataAndAppContent, .body

### Community 3 - "SchedulerTest"
Cohesion: 0.23
Nodes (4): DeadlineRisk, PlannedWork, SchedulePlan, SchedulerTest

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.08
Nodes (11): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+3 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.07
Nodes (22): PaceCalibration, PaceSample, ScheduleTable, Columns, TableImport, civilDate(), CourseFocus, DailyFocus (+14 more)

### Community 6 - "TodayScreens.kt"
Cohesion: 0.07
Nodes (59): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, FormChoices, RepeatChoice (+51 more)

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.15
Nodes (7): AndroidIntegration, Session, Tokens, Account, AuthCallback, PasswordRecovery, SignedIn

### Community 10 - "CourseColorStore"
Cohesion: 0.19
Nodes (13): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer(), DailyFocusChart() (+5 more)

### Community 12 - "SchedulePages.kt"
Cohesion: 0.06
Nodes (6): captureUri(), ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), readBytes()

### Community 14 - "Codable"
Cohesion: 0.06
Nodes (52): .nowMinute, BackupData, AnalysisSource, ai, offline, CalendarEventItem, .asSpec, FixedScheduleItem (+44 more)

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
Cohesion: 0.11
Nodes (14): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+6 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.06
Nodes (52): .body, TopHeaderBar, .body, formatMinuteClock(), .body, .body, BufferEditorSheet, .body (+44 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "TazerAccent"
Cohesion: 0.12
Nodes (9): TazerAccent, BLUE, GREEN, ORANGE, PURPLE, RED, TEAL, NeumorphicTokensTest (+1 more)

### Community 23 - "TazerApp.kt"
Cohesion: 0.05
Nodes (21): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusPermissionsDialog(), FocusRhythm(), FocusScreen(), formatTimer(), isOvertime() (+13 more)

### Community 24 - "parseJson"
Cohesion: 0.18
Nodes (5): backendJson(), HttpResponse, parseJson(), parseJsonValue(), ImageScanTest

### Community 25 - "String"
Cohesion: 0.07
Nodes (17): CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified, .errorDescription, invalidAuth (+9 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.11
Nodes (5): PlannerPreferences, UserKind, GENERAL, STUDENT, WORKER

### Community 27 - "Supabase Auth"
Cohesion: 0.11
Nodes (27): Backend, Node.js + TypeScript, Server secret store, Analyzer input validation, Cloudflare Workers Free, Entitlement akun dan kuota bulanan, Gemini API Free, GET /auth/session (+19 more)

### Community 28 - "Int"
Cohesion: 0.10
Nodes (21): DailyPlanner, DayAdjustments, .isEmpty, DayLayers, DayPart, afternoon, .endMinute, evening (+13 more)

### Community 29 - "IntegrationError"
Cohesion: 0.09
Nodes (23): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+15 more)

### Community 30 - "WorkSession"
Cohesion: 0.11
Nodes (37): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+29 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.11
Nodes (14): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+6 more)

### Community 32 - "CalendarScreens.kt"
Cohesion: 0.13
Nodes (12): agendaColor(), AgendaRow(), CalendarBar(), CalendarItem, CalendarScreen(), DateCell(), MonthGrid(), monthItems() (+4 more)

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 35 - "Equatable"
Cohesion: 0.07
Nodes (33): CourseColors, CourseFocusBreakdown, .id, CourseSwatch, DailyFocusPoint, .id, DeadlineRange, all (+25 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.12
Nodes (18): APK sideload, GitHub Releases gratis, Rp 0 free tier, Signed APK Release, POST /extract-task-image, Scan tugas dari gambar, apksigner verify, GitHub Releases (+10 more)

### Community 37 - "fail"
Cohesion: 0.15
Nodes (23): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), call() (+15 more)

### Community 38 - "CourseColors"
Cohesion: 0.10
Nodes (12): CourseColors, CourseSwatch, CourseTone, NoteBlock, Bullet, Heading, Paragraph, NoteSpan (+4 more)

### Community 39 - "RefinementTest"
Cohesion: 0.17
Nodes (9): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+1 more)

### Community 40 - "ScheduleRule"
Cohesion: 0.19
Nodes (7): continuousWorkMs(), focusAvailableMs(), FocusClock, focusDurationMs(), remainingAfterInterruption(), ScheduleRule, FocusTest

### Community 41 - "IcsParser.kt"
Cohesion: 0.08
Nodes (17): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST, Backup JSON, Catatan rilis, Ekspor .ics (+9 more)

### Community 42 - "TazerViewModel.kt"
Cohesion: 0.08
Nodes (27): CalendarRepositoryTest, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind, BREAK (+19 more)

### Community 44 - "Neumorphic.kt"
Cohesion: 0.09
Nodes (31): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+23 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.13
Nodes (24): Android :app, Android timer layer, APK Debug, Aturan global, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify (+16 more)

### Community 46 - "SettingsScreen"
Cohesion: 0.15
Nodes (12): TaskSearch, BriefingRow(), DailyBriefingSetting(), ReleaseNotesView(), ReleaseUpdateSetting(), ProfileForm(), SettingRowTitle(), SettingsGroup() (+4 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.10
Nodes (27): AddMenuRow, .body, FocusTimerSheet, formattedIndonesianDate(), formattedLongDate(), formattedMonthYear(), FreeTimeGapCard, .body (+19 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.21
Nodes (7): ByokVault, CredentialCipher, AccountUid, ByokProvider, GEMINI, GROQ, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.21
Nodes (21): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+13 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.10
Nodes (13): CloudSyncTest, Remote, CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED (+5 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 56 - "FocusPreset"
Cohesion: 0.26
Nodes (6): PlannerLayers, FocusPreset, Scheduler, Option, Work, TimeBlock

### Community 57 - "publish-ios-release"
Cohesion: 0.05
Nodes (45): GH_TOKEN, TAZER_BACKEND_URL, TAZER_SUPABASE_PUBLISHABLE_KEY, TAZER_SUPABASE_URL, TAZER_VERSION, VERSION, outputs, runs-on (+37 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 63 - "CivilDate"
Cohesion: 0.12
Nodes (15): BriefingKind, evening, morning, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, DailyBriefing (+7 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "String"
Cohesion: 0.17
Nodes (6): PulledSyncChange, SyncEngine, LocalRow, SyncEntryState, SyncError, invalidRow

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.18
Nodes (13): ByokCredential, compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions() (+5 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "DayAdjustments"
Cohesion: 0.18
Nodes (11): toSpec(), PlannerSnapshot, DailyPlanner, DayAdjustments, DayLayers, EventSpec, MinuteBlock, PlacedRoutine (+3 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.35
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.17
Nodes (10): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+2 more)

### Community 80 - "CaseIterable"
Cohesion: 0.05
Nodes (40): AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend, routine (+32 more)

### Community 81 - "ReleaseUiTest.kt"
Cohesion: 0.08
Nodes (4): ActivityMonitor, MainActivity, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 92 - "SettingsView"
Cohesion: 0.09
Nodes (7): SettingsView, .body, .briefingSection, .reminderGroupContent, TextExportDocument, .readableContentTypes, UniformTypeIdentifiers

### Community 93 - "CalendarRepository.kt"
Cohesion: 0.15
Nodes (4): IcsImportTest, deleteEvent(), IcsImportCounts, observeEvents()

### Community 99 - ".decode"
Cohesion: 0.16
Nodes (3): TazerBackup, Routine, PlannerDataTest

### Community 100 - "generate_assets.py"
Cohesion: 0.24
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.14
Nodes (14): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+6 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "RoutineRepository"
Cohesion: 0.11
Nodes (10): RoutinePlannerTest, PlannerLayerSource, RoutineDraft, RoutineRepository, toSpec(), DayPart, AFTERNOON, EVENING (+2 more)

### Community 114 - "ReminderSound"
Cohesion: 0.17
Nodes (7): ReminderSchedule, ReminderSettings, .isNever, .summary, ReminderTarget, ScheduledNotificationItem, RemindersTests

### Community 115 - "SubtaskRepository"
Cohesion: 0.16
Nodes (6): SubtaskDao, SubtaskDraft, SubtaskRepository, ChecklistItem, checklistItem(), asDraft()

### Community 116 - "parseReleaseUpdate"
Cohesion: 0.26
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 119 - "FlexibleBlock"
Cohesion: 0.06
Nodes (15): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+7 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "FixedSchedulesPage"
Cohesion: 0.15
Nodes (20): PreviewRow, ScheduleDraft, SchedulePreview, ColorChoice(), decodeText(), DraftEditor(), EventForm(), eventMarker() (+12 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.08
Nodes (18): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+10 more)

### Community 126 - "TaskRepository"
Cohesion: 0.12
Nodes (3): FocusChange, TaskRepository, FocusMoment

### Community 131 - "TazerState"
Cohesion: 0.16
Nodes (10): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+2 more)

### Community 132 - "ParityFeatureTests"
Cohesion: 0.15
Nodes (4): ImageExtraction, ImageScan, ParityFeatureTests, UIKit

### Community 133 - "Sendable"
Cohesion: 0.14
Nodes (16): Foundation, .today, AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, BackendErrorEnvelopeDTO, Body, IcsCodec, IcsExportBlock (+8 more)

### Community 134 - "LocalStore"
Cohesion: 0.11
Nodes (5): DisplayPreferences, KeychainVault, LocalStore, .deviceWriterId, Security

### Community 135 - "ReminderSettings"
Cohesion: 0.08
Nodes (14): ReminderChannelsTest, ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA (+6 more)

### Community 137 - "base"
Cohesion: 0.07
Nodes (27): ASSETCATALOG_COMPILER_APPICON_NAME, BUNDLE_LOADER, CODE_SIGN_IDENTITY, CODE_SIGN_STYLE, CODE_SIGNING_ALLOWED, CODE_SIGNING_REQUIRED, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM (+19 more)

### Community 138 - "scan_ipa_secrets.py"
Cohesion: 0.17
Nodes (8): jwt_role(), main(), scan_bytes(), scan_ipa(), scan_sources(), scan_text(), make_ipa(), SecretScanTests

### Community 142 - ".decode"
Cohesion: 0.22
Nodes (7): BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.16
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "FocusDnd.kt"
Cohesion: 0.11
Nodes (8): FocusDndTest, FocusDnd, FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.13
Nodes (14): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 5. Filter tugas v1.9.1 (mengikuti `task-filter-dropdown-reference.jpg`), 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Audit highlight biru (v1.9.1) (+6 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.16
Nodes (15): FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK, LIGHT (+7 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.32
Nodes (3): SyncJournalState, .hasPending, SyncEngineTests

### Community 162 - "TaskPackage"
Cohesion: 0.17
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 164 - "CloudClientContractTests"
Cohesion: 0.17
Nodes (8): Arsitektur Tazer iOS (SwiftUI, v2.0.4), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS), CloudClientContractTests

### Community 165 - "TaskCardRow"
Cohesion: 0.13
Nodes (8): AgendaRowCard, TaskCardRow, TaskFilterSheet, .body, TasksView, .activeTasks, .doneTasks, SwiftUI

### Community 167 - "DateTimeButtons.kt"
Cohesion: 0.16
Nodes (6): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner()

### Community 168 - "TasksScreen"
Cohesion: 0.15
Nodes (11): scanFailureMessage(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor(), ImportPackageButton(), formatDate(), schedulingTask(), TaskAction() (+3 more)

### Community 173 - "IntegrationException"
Cohesion: 0.16
Nodes (5): IntegrationException, AnalyzerMode, BYOK, CLOUD, OFFLINE

### Community 190 - "Analyzer offline"
Cohesion: 0.18
Nodes (14): Android data layer, Kotlin domain, account_entitlements, analysis_usage, Android Keystore AES-GCM, Atomic quota RPC, BYOK, FREE tier (+6 more)

### Community 197 - "ScheduleScan.kt"
Cohesion: 0.54
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 200 - "AGENTS.md"
Cohesion: 0.20
Nodes (8): Batas modul dan struktur target, Handoff `i-have-adhd`, Pemeriksaan sebelum handoff, Tazer (Task Organizer), Tim Orkestra Claude 5.5, Workflow `graphify`, AGENTS.md import, Tazer · Claude

### Community 201 - "TazerUITests"
Cohesion: 0.22
Nodes (8): name, settings, targets, TazerUITests, deploymentTarget, platform, settings, type

### Community 203 - "TazerTests"
Cohesion: 0.25
Nodes (8): target, TazerTests, dependencies, deploymentTarget, platform, settings, type, dependencies

### Community 204 - "extract_xcresult_screenshots.py"
Cohesion: 0.43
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

### Community 211 - "ReminderSound"
Cohesion: 0.20
Nodes (10): ReminderSound, bell, .bundleFileName, chime, `default`, .isSilent, .label, marimba (+2 more)

### Community 212 - "SyncKind"
Cohesion: 0.20
Nodes (9): SyncApplyResult, SyncKind, event, fixed, .order, profile, session, subtask (+1 more)

### Community 214 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 215 - "ExportIcsButton"
Cohesion: 0.33
Nodes (3): ExportIcsButton(), readDocument(), writeDocument()

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 219 - "FocusPresetMode"
Cohesion: 0.40
Nodes (4): FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

## Knowledge Gaps
- **370 isolated node(s):** `PhotosUI`, `PasswordRecovery`, `EVENING`, `MORNING`, `.isNever` (+365 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 959 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **112 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `Sendable`, `LocalStore`, `TaskCardRow`, `TaskFormSheet`, `Codable`, `CaseIterable`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `SettingsView`, `CivilDate`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PhotosUI`, `PasswordRecovery`, `EVENING` to the rest of the system?**
  _370 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TaskFilterBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06666666666666667 - nodes in this community are weakly interconnected._
- **Why does `TazerViewModel` connect `TazerViewModel` to `WeeklyStatistics.kt`, `TodayScreens.kt`, `FocusRuntime`, `ReminderSettings`, `Spesifikasi scheduler dan timer`, `IcsParser`, `TazerApp.kt`, `PlannerPreferences`, `WidgetContent.kt`, `CalendarScreens.kt`, `TaskPackage`, `CourseColorStore`, `TasksScreen`, `TazerViewModel.kt`, `Neumorphic.kt`, `IntegrationException`, `SettingsScreen`, `.updateDay`, `CloudSync`, `.runAction`, `.change`, `.enter`, `ReleaseUiTest.kt`, `TaskInput`, `ExportIcsButton`, `IcsImportPreview`, `.decode`, `RoutineRepository`, `SubtaskRepository`, `FixedSchedulesPage`, `TaskRepository`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._