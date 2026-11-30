# Graph Report - Project-B  (2026-11-30)

## Corpus Check
- 155 files · ~124,502 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 19, .properties 2, (none) 1)

## Summary
- 2707 nodes · 8280 edges · 172 communities (69 shown, 103 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 703 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a826bca7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- zoneid
- handler.ts
- MainActivity.kt
- adapters.test.ts
- WorkSessionState
- WeeklyStatistics.kt
- TodayScreen
- FocusRuntime
- TaskRepositoryTest
- Spesifikasi scheduler dan timer
- CalendarScreen
- FocusScreens.kt
- ReleaseUiTest
- FocusService.kt
- FocusPreset
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- IcsParser
- FocusNotifications.kt
- TazerDao
- neu
- TazerApp.kt
- parseJson
- ByokVault.kt
- PlannerPreferences
- Supabase Auth
- ReminderAlarms
- IntegrationError
- WorkSession
- SyncJournal.kt
- focusDndAction
- PendingAuth
- TazerViewModel.kt
- FocusNotificationSoundTest.kt
- Signed APK Release
- fail
- TasksScreen
- DataBackupSetting.kt
- ImageScanTest
- DATA_AND_API_CONTRACT.md
- WorkSession
- FocusWidgetTest.kt
- SchedulePages.kt
- Claude 5.5 model mapping
- TaskPackage
- package.json
- TazerAccent
- FocusRuntime.kt
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- ReminderSettings
- CalendarRepositoryTest.kt
- ReminderAlarms.kt
- 20261125000000_entitlement.sql
- tazer-v1.sql
- IcsParserTest
- ScheduleDraft
- TaskSearch.kt
- public.tazer_sync_pull
- TazerViewModel
- Autentikasi dan endpoint HTTP
- TaskRepository
- HTTP error envelope
- ImageScan.kt
- image.ts
- ReminderSound
- OfflineAnalyzerTest
- FocusAlarms
- .get
- ReminderChannelsTest.kt
- IcsImportTest.kt
- CourseColorStore
- .decode
- generate_reminder_sounds.py
- StatisticsScreen
- node.ts
- RoutinePlannerTest.kt
- FocusScreen
- SubtaskRepository
- parseReleaseUpdate
- AndroidIntegrationTest.kt
- providers.ts
- PrimaryButton
- supabase.ts
- ScheduleScreens.kt
- SessionVault
- ReleaseUiTest.kt
- WidgetContent.kt

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 133 edges
2. `TaskRepository` - 83 edges
3. `FocusRuntime` - 73 edges
4. `WorkSession` - 72 edges
5. `ReleaseUiTest` - 65 edges
6. `FocusMoment` - 62 edges
7. `AndroidIntegration` - 54 edges
8. `fail()` - 54 edges
9. `TazerDatabase` - 42 edges
10. `TaskRepositoryTest` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Slot kosong dan batas sesi` --references--> `FixedSchedule`  [INFERRED]
  docs/SCHEDULER_SPEC.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
- `Optional analyzer subtasks negotiation` --references--> `AndroidIntegration`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/integration/AndroidIntegration.kt
- `Room` --references--> `WorkSession`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/Entities.kt
- `Room v4 migration and sync journal` --references--> `TazerDatabase`  [INFERRED]
  docs/DATA_AND_API_CONTRACT.md → android/app/src/main/java/com/tazer/taskorganizer/data/TazerDatabase.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Transactional work history and replanning** — agents_room_repository, docs_data_and_api_contract_worksession, docs_data_and_api_contract_task, docs_scheduler_spec_smart_shift, docs_scheduler_spec_dynamic_reschedule, docs_scheduler_spec_weighted_time_allocation [EXTRACTED 1.00]
- **Agenda pada kalender lokal** — docs_data_and_api_contract_calendarevent, docs_data_and_api_contract_worksession, docs_data_and_api_contract_fixedschedule, docs_data_and_api_contract_task [EXTRACTED 1.00]
- **Persistensi status, progres, dan sisa waktu saat jeda** — docs_scheduler_spec_paused, docs_scheduler_spec_jeda_dan_lanjutkan, docs_data_and_api_contract_worksession_pausedremainingms, docs_data_and_api_contract_worksession_pausedfromstate, docs_data_and_api_contract_worksession_workbeforesegmentms, docs_data_and_api_contract_worksession_continuousworkbeforesegmentms [INFERRED 0.95]

## Communities (172 total, 103 thin omitted)

### Community 0 - "zoneid"
Cohesion: 0.08
Nodes (11): DurationRange, ALL, LONG, MEDIUM, SHORT, TaskSort, DEADLINE, DIFFICULTY (+3 more)

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "MainActivity.kt"
Cohesion: 0.05
Nodes (21): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+13 more)

### Community 3 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 4 - "WorkSessionState"
Cohesion: 0.18
Nodes (9): FocusNotificationTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+1 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.12
Nodes (17): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+9 more)

### Community 6 - "TodayScreen"
Cohesion: 0.14
Nodes (23): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, ReminderSetting(), accentChipColors() (+15 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.13
Nodes (6): FocusRuntime, FocusSettings, FocusPermissionsDialog(), Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.16
Nodes (7): AndroidIntegration, Session, Tokens, scanBody(), Account, fail(), string()

### Community 10 - "CalendarScreen"
Cohesion: 0.12
Nodes (21): AgendaItem, AgendaPill(), CalendarScreen(), CalendarWeek(), MonthPicker(), color(), CourseChip(), CourseColorSetting() (+13 more)

### Community 12 - "FocusScreens.kt"
Cohesion: 0.07
Nodes (3): formatTimer(), timerText(), captureUri()

### Community 15 - "FocusPreset"
Cohesion: 0.07
Nodes (21): toSpec(), PlannerSnapshot, DailyPlanner, DayAdjustments, DayLayers, EventSpec, MinuteBlock, PlacedRoutine (+13 more)

### Community 16 - "FocusEvent"
Cohesion: 0.17
Nodes (8): FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER, START_ALARM

### Community 17 - "WidgetContent.kt"
Cohesion: 0.18
Nodes (3): FocusWidget, Portable WorkSession history and local monotonic timer, Home screen widget follows selected account and focus state

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (41): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, SourceIcon(), TazerGlyph (+33 more)

### Community 19 - "IcsParser"
Cohesion: 0.10
Nodes (16): deleteEvent(), observeEvents(), IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength (+8 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "neu"
Cohesion: 0.16
Nodes (25): AmbientOrbs(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SignInButton(), SignUpButton(), blend() (+17 more)

### Community 23 - "TazerApp.kt"
Cohesion: 0.07
Nodes (4): Pemetaan layar, Remember Me, Spesifikasi UI neumorphic biru-putih (v1.9.0), Token

### Community 24 - "parseJson"
Cohesion: 0.17
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.13
Nodes (5): PlannerPreferences, UserKind, GENERAL, STUDENT, WORKER

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (36): Android data layer, Backend, Kotlin domain, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM (+28 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (30): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+22 more)

### Community 31 - "SyncJournal.kt"
Cohesion: 0.26
Nodes (7): SyncCursor, SyncDevice, SyncEntry, SyncJournal, Optional analyzer subtasks negotiation, Room v4 migration and sync journal, Task checklist: Subtask with composite owner foreign key

### Community 32 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 33 - "PendingAuth"
Cohesion: 0.16
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "TazerViewModel.kt"
Cohesion: 0.11
Nodes (15): AnalysisSource, AI, OFFLINE, TaskStatus, DONE, IN_PROGRESS, PENDING, SubtaskDraft (+7 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.12
Nodes (19): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+11 more)

### Community 37 - "fail"
Cohesion: 0.12
Nodes (19): analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI, GROQ (+11 more)

### Community 38 - "TasksScreen"
Cohesion: 0.14
Nodes (13): ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor(), ImportPackageButton() (+5 more)

### Community 39 - "DataBackupSetting.kt"
Cohesion: 0.22
Nodes (3): ExportIcsButton(), readDocument(), writeDocument()

### Community 41 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.08
Nodes (28): Aturan global, Batas modul dan struktur target, Handoff `i-have-adhd`, i-have-adhd handoff, Pemeriksaan sebelum handoff, Ponytail, Tazer (Task Organizer), Tim Orkestra Claude 5.5 (+20 more)

### Community 42 - "WorkSession"
Cohesion: 0.23
Nodes (13): CalendarEvent, FixedSchedule, Routine, Subtask, Task, UserProfile, BackupCounts, BackupData (+5 more)

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.10
Nodes (29): Android :app, Android timer layer, APK Debug, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, Impeccable (+21 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "TazerAccent"
Cohesion: 0.09
Nodes (16): TazerApp(), tazerColorScheme(), AccentSwatch(), isDark(), TazerAccent, BLUE, GREEN, ORANGE (+8 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.34
Nodes (3): ByokVault, CredentialCipher, AccountUid

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.07
Nodes (17): CloudSyncTest, Remote, CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED (+9 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 56 - "ReminderSettings"
Cohesion: 0.27
Nodes (4): ReminderSchedule, ReminderSettings, ReminderTarget, ReminderScheduleTest

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "ScheduleDraft"
Cohesion: 0.07
Nodes (14): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, extractScheduleWithGemini() (+6 more)

### Community 63 - "TaskSearch.kt"
Cohesion: 0.10
Nodes (13): CourseColors, CourseSwatch, CourseTone, DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS (+5 more)

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 65 - "TazerViewModel"
Cohesion: 0.05
Nodes (11): IcsImportPreview, previewIcs(), IntegrationException, ImportBatch, AnalyzerMode, BYOK, CLOUD, OFFLINE (+3 more)

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "TaskRepository"
Cohesion: 0.05
Nodes (16): FixedScheduleKind, BREAK, ROUTINE, WorkSession, FocusChange, PlannerLayers, TaskRepository, continuousWorkMs() (+8 more)

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.19
Nodes (12): ByokCredential, compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "ReminderSound"
Cohesion: 0.22
Nodes (7): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 99 - ".decode"
Cohesion: 0.17
Nodes (3): TazerBackup, BackupAndPackageTest, PlannerDataTest

### Community 102 - "StatisticsScreen"
Cohesion: 0.46
Nodes (6): DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes()

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "RoutinePlannerTest.kt"
Cohesion: 0.10
Nodes (9): RoutinePlannerTest, RoutineDraft, RoutineRepository, toSpec(), DayPart, AFTERNOON, EVENING, MORNING (+1 more)

### Community 114 - "FocusScreen"
Cohesion: 0.29
Nodes (7): ExtensionDialog(), focusClock(), FocusRhythm(), FocusScreen(), isOvertime(), formatDate(), formatTime()

### Community 116 - "parseReleaseUpdate"
Cohesion: 0.11
Nodes (14): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, parseReleaseUpdate(), ReleaseUpdate (+6 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "PrimaryButton"
Cohesion: 0.08
Nodes (42): AccountSettings(), ByokForm(), SecretField(), NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme() (+34 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "ScheduleScreens.kt"
Cohesion: 0.07
Nodes (3): readBytes(), Navigasi jadwal dan acara, 3. Perubahan navigasi

### Community 126 - "SessionVault"
Cohesion: 0.14
Nodes (14): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 5. Filter tugas v1.9.1 (mengikuti `task-filter-dropdown-reference.jpg`), 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Audit highlight biru (v1.9.1) (+6 more)

### Community 134 - "ReleaseUiTest.kt"
Cohesion: 0.09
Nodes (5): ActivityMonitor, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

### Community 156 - "WidgetContent.kt"
Cohesion: 0.13
Nodes (16): FocusWidgetTest, FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK (+8 more)

## Knowledge Gaps
- **182 isolated node(s):** `PENDING`, `IN_PROGRESS`, `DONE`, `OFFLINE`, `AI` (+177 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 555 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **103 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `FocusRuntime` connect `FocusRuntime` to `MainActivity.kt`, `ReleaseUiTest.kt`, `FocusScreens.kt`, `ReleaseUiTest`, `FocusService.kt`, `WidgetContent.kt`, `FocusNotifications.kt`, `neu`, `TazerApp.kt`, `PlannerPreferences`, `ReminderAlarms`, `TazerViewModel.kt`, `FocusWidgetTest.kt`, `FocusRuntime.kt`, `TazerViewModel`, `TaskRepository`, `FocusAlarms`, `FocusScreen`, `PrimaryButton`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PENDING`, `IN_PROGRESS`, `DONE` to the rest of the system?**
  _182 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `zoneid` be split into smaller, more focused modules?**
  _Cohesion score 0.07936507936507936 - nodes in this community are weakly interconnected._
- **Why does `TazerViewModel` connect `TazerViewModel` to `MainActivity.kt`, `WeeklyStatistics.kt`, `TodayScreen`, `FocusRuntime`, `Spesifikasi scheduler dan timer`, `CalendarScreen`, `IcsParser`, `neu`, `PlannerPreferences`, `WidgetContent.kt`, `TazerViewModel.kt`, `TasksScreen`, `DataBackupSetting.kt`, `WorkSession`, `TaskPackage`, `TazerAccent`, `CloudSync`, `ReminderSettings`, `TaskRepository`, `CourseColorStore`, `.decode`, `RoutinePlannerTest.kt`, `FocusScreen`, `SubtaskRepository`, `PrimaryButton`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `FocusRuntime` (e.g. with `FocusAlarms` and `FocusDnd`) actually correct?**
  _`FocusRuntime` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._