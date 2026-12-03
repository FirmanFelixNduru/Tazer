# Graph Report - Project-B  (2026-12-03)

## Corpus Check
- 160 files · ~136,038 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 19, .properties 2, (none) 1)

## Summary
- 2840 nodes · 8815 edges · 195 communities (82 shown, 113 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 779 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `49b45835`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- handler.ts
- BriefingKind
- RoutineForm
- ReminderAlarms.kt
- WeeklyStatistics.kt
- TodayScreen
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- CourseColorStore
- TaskScreens.kt
- ReleaseUiTest
- FocusService.kt
- MinuteBlock
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- IcsParser
- ReminderPreview
- TazerDao
- neu
- TazerApp.kt
- parseJson
- ByokVault.kt
- PlannerPreferences
- Supabase Auth
- FocusPreset
- IntegrationError
- WorkSession
- TazerDatabase
- FocusDnd.kt
- PendingAuth
- TazerViewModel.kt
- WorkSessionState
- Signed APK Release
- fail
- TasksScreen
- RefinementTest
- ImageScanTest
- DATA_AND_API_CONTRACT.md
- WorkSession
- AccountScreens.kt
- Claude 5.5 model mapping
- ScheduleScreens.kt
- package.json
- SchedulerTest
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- ReminderAlarms
- TaskQuery
- MainActivity.kt
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- ScheduleDraft
- CourseColors
- public.tazer_sync_pull
- TazerViewModel
- Autentikasi dan endpoint HTTP
- TaskRepository
- HTTP error envelope
- ImageScan.kt
- image.ts
- ScheduleRule
- OfflineAnalyzerTest
- FocusAlarms
- TodayScreens.kt
- FocusStartTest
- .requireUid
- IcsImportTest.kt
- .create
- .decode
- generate_reminder_sounds.py
- Row
- node.ts
- RoutineRepository
- WorkspaceScreen
- SubtaskRepository
- ReleaseUpdateSetting
- AndroidIntegrationTest.kt
- NeuCard
- providers.ts
- FixedSchedulesPage
- supabase.ts
- SchedulePages.kt
- Scheduler
- TazerState
- FocusNotifications
- .queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones
- ReleaseUiTest.kt
- ReminderSettings
- FormControls.kt
- Spesifikasi scheduler dan timer
- FocusWidgetTest
- RoutineSpec
- focusDndAction
- BackupRepository
- WidgetContent.kt
- ReminderSound
- DailyBriefingTest
- TaskSearchAndColorsTest
- SettingsScreen
- NeumorphicTokensTest.kt
- ReminderChannelsTest.kt
- CourseColorStore
- FocusEventKind
- schedule.test.ts
- CourseColors.kt
- TaskSort
- StatisticsScreen
- DurationRange
- TazerThemeMode
- SyncConflictTest.kt

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 140 edges
2. `TaskRepository` - 84 edges
3. `FocusRuntime` - 74 edges
4. `ReleaseUiTest` - 69 edges
5. `FocusMoment` - 62 edges
6. `WorkSession` - 58 edges
7. `AndroidIntegration` - 54 edges
8. `fail()` - 54 edges
9. `neu()` - 50 edges
10. `Row` - 49 edges

## Surprising Connections (you probably didn't know these)
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Personal pace median from completed work` --references--> `PaceCalibration`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/domain/PaceCalibration.kt
- `Offline queue acknowledgement and cursor` --references--> `CloudSync`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/CloudSync.kt
- `Optional analyzer subtasks negotiation` --references--> `AndroidIntegration`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/integration/AndroidIntegration.kt
- `Task checklist: Subtask with composite owner foreign key` --references--> `SubtaskRepository`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/SubtaskRepository.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (195 total, 113 thin omitted)

### Community 1 - "handler.ts"
Cohesion: 0.11
Nodes (19): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+11 more)

### Community 2 - "BriefingKind"
Cohesion: 0.16
Nodes (11): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+3 more)

### Community 3 - "RoutineForm"
Cohesion: 0.09
Nodes (21): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND, CustomValueBox() (+13 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.10
Nodes (3): DailyBriefingReceiver, FocusReceiver, ReminderReceiver

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.12
Nodes (15): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+7 more)

### Community 6 - "TodayScreen"
Cohesion: 0.17
Nodes (29): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, neu(), formatTime() (+21 more)

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.19
Nodes (4): AndroidIntegration, Session, Tokens, fail()

### Community 10 - "CourseColorStore"
Cohesion: 0.33
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 12 - "TaskScreens.kt"
Cohesion: 0.10
Nodes (3): formatTimer(), timerText(), Polish v1.9.1

### Community 15 - "MinuteBlock"
Cohesion: 0.23
Nodes (3): MinuteBlock, SchedulingTask, DailyPlannerTest

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.10
Nodes (16): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+8 more)

### Community 20 - "ReminderPreview"
Cohesion: 0.22
Nodes (4): ReminderPreview, Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

### Community 21 - "TazerDao"
Cohesion: 0.07
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "neu"
Cohesion: 0.09
Nodes (22): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+14 more)

### Community 24 - "parseJson"
Cohesion: 0.19
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "ByokVault.kt"
Cohesion: 0.08
Nodes (12): credentialStorage(), SessionVault, 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset (+4 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.11
Nodes (7): PlannerPreferences, PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayAdjustments

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 28 - "FocusPreset"
Cohesion: 0.14
Nodes (12): PlannerLayers, continuousWorkMs(), focusAvailableMs(), FocusClock, focusDurationMs(), remainingAfterInterruption(), FocusPreset, FocusPresetMode (+4 more)

### Community 29 - "IntegrationError"
Cohesion: 0.09
Nodes (23): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+15 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (31): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+23 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.10
Nodes (16): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+8 more)

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "TazerViewModel.kt"
Cohesion: 0.11
Nodes (10): SubtaskDraft, TaskPackage, TaskPackages, ChecklistItem, checklistItem(), AnalyzerMode, BYOK, CLOUD (+2 more)

### Community 35 - "WorkSessionState"
Cohesion: 0.17
Nodes (9): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+1 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.14
Nodes (19): Account, analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI (+11 more)

### Community 38 - "TasksScreen"
Cohesion: 0.12
Nodes (15): ImageSource, rememberImageSource(), scanFailureMessage(), ScanImageButton(), ScanReview(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor() (+7 more)

### Community 39 - "RefinementTest"
Cohesion: 0.18
Nodes (9): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+1 more)

### Community 41 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.08
Nodes (28): Aturan global, Batas modul dan struktur target, Handoff `i-have-adhd`, i-have-adhd handoff, Pemeriksaan sebelum handoff, Ponytail, Tazer (Task Organizer), Tim Orkestra Claude 5.5 (+20 more)

### Community 42 - "WorkSession"
Cohesion: 0.15
Nodes (19): CalendarRepositoryTest, IcsImportPreview, previewIcs(), AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule (+11 more)

### Community 44 - "AccountScreens.kt"
Cohesion: 0.07
Nodes (4): neuCanvas(), Navigasi jadwal dan acara, 3. Perubahan navigasi, Token

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.16
Nodes (19): Android :app, APK Debug, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, Impeccable, Verifikasi render Android Compose (+11 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.27
Nodes (4): ByokVault, CredentialCipher, AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.14
Nodes (11): CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED, PROFILE, SESSION (+3 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 57 - "TaskQuery"
Cohesion: 0.18
Nodes (9): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, TaskFacts, TaskQuery (+1 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "ScheduleDraft"
Cohesion: 0.08
Nodes (14): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, extractScheduleWithGemini() (+6 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 65 - "TazerViewModel"
Cohesion: 0.05
Nodes (8): IntegrationException, AnalysisSuggestion, ChecklistChange, FocusTarget, rejectsSession(), ScanSuggestion, TaskInput, TazerViewModel

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "TaskRepository"
Cohesion: 0.17
Nodes (6): WorkSession, FocusChange, TaskRepository, FocusMoment, PlannedWork, SchedulePlan

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.17
Nodes (13): ByokCredential, compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions() (+5 more)

### Community 70 - "image.ts"
Cohesion: 0.11
Nodes (24): calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput(), ImageMimeType (+16 more)

### Community 73 - "ScheduleRule"
Cohesion: 0.35
Nodes (6): PlannerLayerSource, toSpec(), DailyPlanner, DayLayers, EventSpec, ScheduleRule

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 80 - "TodayScreens.kt"
Cohesion: 0.15
Nodes (4): ExportIcsButton(), readDocument(), writeDocument(), FitColors

### Community 92 - ".requireUid"
Cohesion: 0.14
Nodes (3): FixedScheduleKind, BREAK, ROUTINE

### Community 93 - "IcsImportTest.kt"
Cohesion: 0.20
Nodes (4): IcsImportTest, deleteEvent(), IcsImportCounts, observeEvents()

### Community 99 - ".decode"
Cohesion: 0.17
Nodes (4): TazerBackup, Routine, BackupAndPackageTest, PlannerDataTest

### Community 102 - "Row"
Cohesion: 0.33
Nodes (7): FilterButton(), FilteredEmpty(), FilterPill(), SearchPill(), SheetHeading(), TaskFilterBar(), TaskFilterSheet()

### Community 105 - "node.ts"
Cohesion: 0.22
Nodes (8): mockDependencies(), bridgeError(), createNodeServer(), loopback, requestBody(), listen(), task, 100 monthly PRO analysis slots by account

### Community 108 - "RoutineRepository"
Cohesion: 0.17
Nodes (3): RoutinePlannerTest, RoutineDraft, RoutineRepository

### Community 114 - "WorkspaceScreen"
Cohesion: 0.14
Nodes (16): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusRhythm(), FocusScreen(), isOvertime(), AddFab(), AddOption (+8 more)

### Community 116 - "ReleaseUpdateSetting"
Cohesion: 0.12
Nodes (14): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, parseReleaseUpdate(), ReleaseUpdate (+6 more)

### Community 119 - "NeuCard"
Cohesion: 0.32
Nodes (11): NeuAccentSquircle(), NeuCard(), NeuFillIconButton(), NeuIconAction(), neumorphicRaised(), NeuSegmented(), ProfilePrompt(), Hari Ini dan FAB (v2.0.0) (+3 more)

### Community 120 - "providers.ts"
Cohesion: 0.12
Nodes (28): analysisSchema, Env, realHandler(), imageInstructions(), scheduleInstructions(), NodeEnv, geminiConfig(), geminiImage() (+20 more)

### Community 121 - "FixedSchedulesPage"
Cohesion: 0.12
Nodes (27): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), FocusPermissionsDialog(), PrimaryButton() (+19 more)

### Community 122 - "supabase.ts"
Cohesion: 0.27
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), integerBetween(), isUtcTimestamp(), object(), taskInput(), httpsOrigin() (+4 more)

### Community 126 - "Scheduler"
Cohesion: 0.28
Nodes (4): Scheduler, Option, Work, TimeBlock

### Community 131 - "TazerState"
Cohesion: 0.11
Nodes (21): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+13 more)

### Community 135 - "ReminderSettings"
Cohesion: 0.28
Nodes (4): ReminderSchedule, ReminderSettings, ReminderTarget, ReminderScheduleTest

### Community 138 - "Spesifikasi scheduler dan timer"
Cohesion: 0.19
Nodes (13): Android data layer, Android timer layer, Kotlin domain, Room repository, Analisis offline, Analyzer offline, Android timer dan pemulihan, Priority Ranking Engine (+5 more)

### Community 142 - "RoutineSpec"
Cohesion: 0.22
Nodes (9): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT, PlacedRoutine, RoutineDay (+1 more)

### Community 154 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "BackupRepository"
Cohesion: 0.22
Nodes (4): BackupCounts, BackupPreview, BackupRepository, Factory

### Community 156 - "WidgetContent.kt"
Cohesion: 0.23
Nodes (11): FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, activeWidget(), link(), loadWidgetSnapshot() (+3 more)

### Community 159 - "ReminderSound"
Cohesion: 0.22
Nodes (7): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT

### Community 163 - "SettingsScreen"
Cohesion: 0.15
Nodes (13): BriefingRow(), DailyBriefingSetting(), CategorySetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField() (+5 more)

### Community 167 - "FocusEventKind"
Cohesion: 0.29
Nodes (7): FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER, START_ALARM

### Community 168 - "schedule.test.ts"
Cohesion: 0.29
Nodes (4): MAX_IMAGE_BYTES, scheduleExtractionSchema, body, jpeg

### Community 171 - "TaskSort"
Cohesion: 0.40
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

### Community 172 - "StatisticsScreen"
Cohesion: 0.46
Nodes (6): DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes()

### Community 173 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 174 - "TazerThemeMode"
Cohesion: 0.40
Nodes (4): TazerThemeMode, DARK, LIGHT, SYSTEM

## Knowledge Gaps
- **200 isolated node(s):** `PasswordRecovery`, `EVENT`, `FIXED`, `ROUTINE`, `TASK` (+195 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 573 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **113 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TazerViewModel` connect `TazerViewModel` to `TazerState`, `RoutineForm`, `WeeklyStatistics.kt`, `TodayScreen`, `FocusRuntime`, `ReminderSettings`, `Spesifikasi scheduler dan timer`, `IcsParser`, `neu`, `PlannerPreferences`, `BackupRepository`, `WidgetContent.kt`, `TazerViewModel.kt`, `SettingsScreen`, `TasksScreen`, `CourseColorStore`, `WorkSession`, `CloudSync`, `MainActivity.kt`, `TaskRepository`, `TodayScreens.kt`, `.decode`, `RoutineRepository`, `WorkspaceScreen`, `SubtaskRepository`, `FixedSchedulesPage`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PasswordRecovery`, `EVENT`, `FIXED` to the rest of the system?**
  _200 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `IcsParser.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.14619883040935672 - nodes in this community are weakly interconnected._
- **Why does `Impor jadwal tetap` connect `DATA_AND_API_CONTRACT.md` to `IcsParser.kt`, `image.ts`, `SchedulePages.kt`, `ScheduleDraft`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `FocusRuntime` (e.g. with `FocusAlarms` and `FocusDnd`) actually correct?**
  _`FocusRuntime` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11264367816091954 - nodes in this community are weakly interconnected._