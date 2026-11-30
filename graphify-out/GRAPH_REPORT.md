# Graph Report - Project-B  (2026-11-30)

## Corpus Check
- 160 files · ~131,730 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 19, .properties 2, (none) 1)

## Summary
- 2816 nodes · 8687 edges · 185 communities (80 shown, 105 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 768 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `96388f4b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- zoneid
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
- FocusDnd.kt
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
- TazerDatabase
- focusDndAction
- PendingAuth
- TazerViewModel.kt
- FocusNotificationSoundTest.kt
- Signed APK Release
- fail
- TasksScreen
- RefinementTest
- ImageScanTest
- AGENTS.md
- WorkSession
- TaskRepositoryTest.kt
- ScheduleScreens.kt
- Claude 5.5 model mapping
- package.json
- TazerAccent
- ByokVault.kt
- Focus timer state machine
- tazer-v3.sql
- CloudSync
- compilerOptions
- ReminderSettings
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
- FocusStartTest.kt
- assertequals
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
- providers.ts
- FixedSchedulesPage
- supabase.ts
- SchedulePages.kt
- 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih)
- TazerState
- FocusNotifications
- Rencana eksekusi Tazer
- ReleaseUiTest.kt
- Spesifikasi scheduler dan timer
- parseReleaseUpdate
- RoutineSpec
- WidgetContent.kt
- DailyBriefingAlarms.kt
- DailyBriefingTest
- TaskSearchAndColorsTest
- SettingsScreen
- NeumorphicTokensTest.kt
- FocusReceiver.kt
- schedule.test.ts
- DurationRange
- ImportSource
- PlannerDataTest
- CalendarRepository

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 138 edges
2. `TaskRepository` - 83 edges
3. `FocusRuntime` - 73 edges
4. `ReleaseUiTest` - 68 edges
5. `FocusMoment` - 62 edges
6. `WorkSession` - 61 edges
7. `AndroidIntegration` - 54 edges
8. `fail()` - 54 edges
9. `neu()` - 49 edges
10. `TazerGlyph` - 47 edges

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

## Communities (185 total, 105 thin omitted)

### Community 0 - "zoneid"
Cohesion: 0.07
Nodes (24): Backup JSON, Catatan rilis, Ekspor .ics, Impor jadwal tetap, Navigasi jadwal dan acara, Paket tugas kelompok, Pencarian dan warna mata kuliah, 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`) (+16 more)

### Community 1 - "handler.ts"
Cohesion: 0.11
Nodes (19): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+11 more)

### Community 2 - "BriefingKind"
Cohesion: 0.17
Nodes (8): BriefingKind, EVENING, MORNING, BriefingSettings, BriefingPreferences, DailyBriefingAlarms, BriefingRow(), DailyBriefingSetting()

### Community 3 - "RoutineForm"
Cohesion: 0.09
Nodes (20): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND, CustomValueBox() (+12 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.10
Nodes (9): WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING, RUNNING (+1 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.12
Nodes (15): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+7 more)

### Community 6 - "TodayScreen"
Cohesion: 0.14
Nodes (26): PlannerLayer, EVENT, FIXED, ROUTINE, TASK, URGENT, PrimaryButton(), formatTime() (+18 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.14
Nodes (3): FocusAlarm, FocusRuntime, FocusSettings

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.17
Nodes (5): AndroidIntegration, Session, Tokens, scanBody(), fail()

### Community 10 - "CourseColorStore"
Cohesion: 0.20
Nodes (8): CourseColorStore, color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 12 - "TaskScreens.kt"
Cohesion: 0.12
Nodes (5): ExportIcsButton(), readDocument(), writeDocument(), formatTimer(), timerText()

### Community 16 - "FocusEvent"
Cohesion: 0.16
Nodes (9): FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER, START_ALARM (+1 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.17
Nodes (5): TazerThemeMode, DARK, LIGHT, SYSTEM, FocusWidget

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (39): AddOption, TazerGlyph, Add, ArrowRight, Back, Bell, Calendar, Camera (+31 more)

### Community 19 - "IcsParser"
Cohesion: 0.09
Nodes (18): deleteEvent(), IcsImportPreview, observeEvents(), previewIcs(), IcsCalendar, IcsItem, Event, WeeklyBlock (+10 more)

### Community 20 - "FocusDnd.kt"
Cohesion: 0.21
Nodes (4): FocusDnd, Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

### Community 21 - "TazerDao"
Cohesion: 0.07
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "neu"
Cohesion: 0.15
Nodes (24): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+16 more)

### Community 24 - "parseJson"
Cohesion: 0.18
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.12
Nodes (7): PlannerPreferences, PlannerSnapshot, UserKind, GENERAL, STUDENT, WORKER, DayAdjustments

### Community 27 - "Supabase Auth"
Cohesion: 0.14
Nodes (22): Backend, Server secret store, Analyzer input validation, Entitlement akun dan kuota bulanan, Gemini API Free, GET /auth/session, GET /subscription, Groq Free (+14 more)

### Community 29 - "IntegrationError"
Cohesion: 0.09
Nodes (23): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+15 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (30): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+22 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.12
Nodes (16): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+8 more)

### Community 32 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "TazerViewModel.kt"
Cohesion: 0.11
Nodes (13): AnalysisSource, AI, OFFLINE, SubtaskDraft, ChecklistItem, checklistItem(), AnalysisSuggestion, AnalyzerMode (+5 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.16
Nodes (14): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+6 more)

### Community 37 - "fail"
Cohesion: 0.13
Nodes (20): Account, analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI (+12 more)

### Community 38 - "TasksScreen"
Cohesion: 0.12
Nodes (15): ImageSource, rememberImageSource(), scanFailureMessage(), ScanImageButton(), ScanReview(), SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor() (+7 more)

### Community 39 - "RefinementTest"
Cohesion: 0.16
Nodes (8): FlexibleBlock, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps, RefinementTest

### Community 41 - "AGENTS.md"
Cohesion: 0.13
Nodes (11): Batas modul dan struktur target, Handoff `i-have-adhd`, Pemeriksaan sebelum handoff, Tazer (Task Organizer), Tim Orkestra Claude 5.5, Workflow `graphify`, AGENTS.md import, Tazer · Claude (+3 more)

### Community 42 - "WorkSession"
Cohesion: 0.16
Nodes (16): CalendarEvent, FixedSchedule, Routine, Subtask, Task, TaskStatus, DONE, IN_PROGRESS (+8 more)

### Community 43 - "TaskRepositoryTest.kt"
Cohesion: 0.08
Nodes (3): CalendarRepositoryTest, FocusNotificationTest, SyncConflictTest

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.15
Nodes (21): Android :app, APK Debug, Aturan global, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, i-have-adhd handoff (+13 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "TazerAccent"
Cohesion: 0.10
Nodes (11): tazerColorScheme(), AccentSwatch(), isDark(), TazerAccent, BLUE, GREEN, ORANGE, PURPLE (+3 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.29
Nodes (4): ByokVault, CredentialCipher, AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.21
Nodes (21): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+13 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.09
Nodes (13): CloudSyncTest, Remote, CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED (+5 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 56 - "ReminderSettings"
Cohesion: 0.14
Nodes (11): ReminderSchedule, ReminderSettings, ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE (+3 more)

### Community 57 - "TaskQuery"
Cohesion: 0.14
Nodes (13): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, TaskQuery, TaskSearch (+5 more)

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 62 - "ScheduleDraft"
Cohesion: 0.07
Nodes (17): XlsxReader, PreviewRow, ScheduleDraft, SchedulePreview, ScheduleTable, Columns, TableImport, extractScheduleWithGemini() (+9 more)

### Community 63 - "CourseColors"
Cohesion: 0.21
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 65 - "TazerViewModel"
Cohesion: 0.05
Nodes (6): IntegrationException, ChecklistChange, FocusTarget, rejectsSession(), TaskInput, TazerViewModel

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "TaskRepository"
Cohesion: 0.05
Nodes (23): FixedScheduleKind, BREAK, ROUTINE, WorkSession, FocusChange, PlannerLayers, TaskRepository, continuousWorkMs() (+15 more)

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.16
Nodes (12): ByokCredential, compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.11
Nodes (24): calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput(), ImageMimeType (+16 more)

### Community 73 - "ScheduleRule"
Cohesion: 0.28
Nodes (8): PlannerLayerSource, toSpec(), DailyPlanner, DayLayers, EventSpec, ScheduleRule, SchedulingTask, schedulingTask()

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 98 - ".create"
Cohesion: 0.17
Nodes (3): networkAvailability(), NetworkCallback, Factory

### Community 99 - ".decode"
Cohesion: 0.15
Nodes (4): TaskPackage, TaskPackages, TazerBackup, BackupAndPackageTest

### Community 102 - "Row"
Cohesion: 0.22
Nodes (13): DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes(), FilterButton(), FilterPill() (+5 more)

### Community 105 - "node.ts"
Cohesion: 0.22
Nodes (8): mockDependencies(), bridgeError(), createNodeServer(), loopback, requestBody(), listen(), task, 100 monthly PRO analysis slots by account

### Community 114 - "WorkspaceScreen"
Cohesion: 0.19
Nodes (13): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusPermissionsDialog(), FocusRhythm(), FocusScreen(), isOvertime(), AddFab() (+5 more)

### Community 116 - "ReleaseUpdateSetting"
Cohesion: 0.23
Nodes (10): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, ReleaseNotesView(), ReleaseUpdateSetting() (+2 more)

### Community 120 - "providers.ts"
Cohesion: 0.12
Nodes (28): analysisSchema, Env, realHandler(), imageInstructions(), scheduleInstructions(), NodeEnv, geminiConfig(), geminiImage() (+20 more)

### Community 121 - "FixedSchedulesPage"
Cohesion: 0.14
Nodes (23): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), ColorChoice(), decodeText() (+15 more)

### Community 122 - "supabase.ts"
Cohesion: 0.27
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), integerBetween(), isUtcTimestamp(), object(), taskInput(), httpsOrigin() (+4 more)

### Community 126 - "2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih)"
Cohesion: 0.40
Nodes (5): 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), Aksesibilitas (wajib, `impeccable` craft floor), Tipografi dan hierarki, Token Dark (hitam/charcoal), Token Light (latar putih kebiruan)

### Community 131 - "TazerState"
Cohesion: 0.09
Nodes (24): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+16 more)

### Community 133 - "Rencana eksekusi Tazer"
Cohesion: 0.14
Nodes (16): account_entitlements, analysis_usage, Android Keystore AES-GCM, Atomic quota RPC, BYOK, Kuota bulanan UTC, PostgreSQL, PRO tier (+8 more)

### Community 134 - "ReleaseUiTest.kt"
Cohesion: 0.11
Nodes (5): ActivityMonitor, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO

### Community 135 - "Spesifikasi scheduler dan timer"
Cohesion: 0.18
Nodes (14): Android data layer, Android timer layer, Kotlin domain, Room repository, FREE tier, Analisis offline, Analyzer offline, Android timer dan pemulihan (+6 more)

### Community 137 - "parseReleaseUpdate"
Cohesion: 0.23
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 142 - "RoutineSpec"
Cohesion: 0.24
Nodes (9): toSpec(), DayPart, AFTERNOON, EVENING, MORNING, NIGHT, PlacedRoutine, RoutineDay (+1 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.11
Nodes (11): FocusWidgetTest, FocusLinkKind, ACTIVE, EXTEND, REMINDER, activeWidget(), link(), loadWidgetSnapshot() (+3 more)

### Community 159 - "DailyBriefingAlarms.kt"
Cohesion: 0.29
Nodes (9): BriefingMessage, BriefingSession, BriefingTask, morning(), nextTrigger(), DailyBriefingReceiver, Daily Briefing alarms and channel, Smart Daily Briefing (+1 more)

### Community 163 - "SettingsScreen"
Cohesion: 0.24
Nodes (7): DateSpinner(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField(), parseMinute()

### Community 164 - "NeumorphicTokensTest.kt"
Cohesion: 0.36
Nodes (3): NeumorphicTokensTest, Aksen tema (v2.0.0), Kontras WCAG

### Community 172 - "schedule.test.ts"
Cohesion: 0.29
Nodes (4): MAX_IMAGE_BYTES, scheduleExtractionSchema, body, jpeg

### Community 173 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 174 - "ImportSource"
Cohesion: 0.33
Nodes (6): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX

## Knowledge Gaps
- **200 isolated node(s):** `STUDENT`, `WORKER`, `GENERAL`, `FIXED`, `EVENT` (+195 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 575 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **105 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TazerViewModel` connect `TazerViewModel` to `TazerState`, `RoutineForm`, `WeeklyStatistics.kt`, `TodayScreen`, `FocusRuntime`, `Spesifikasi scheduler dan timer`, `CourseColorStore`, `TaskScreens.kt`, `FocusEvent`, `IcsParser`, `neu`, `PlannerPreferences`, `TazerViewModel.kt`, `SettingsScreen`, `TasksScreen`, `WorkSession`, `CalendarRepository`, `CloudSync`, `ReminderSettings`, `MainActivity.kt`, `TaskRepository`, `.create`, `.decode`, `RoutineRepository`, `WorkspaceScreen`, `SubtaskRepository`, `FixedSchedulesPage`?**
  _High betweenness centrality (0.118) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `STUDENT`, `WORKER`, `GENERAL` to the rest of the system?**
  _200 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `zoneid` be split into smaller, more focused modules?**
  _Cohesion score 0.06531204644412192 - nodes in this community are weakly interconnected._
- **Why does `WorkSession` connect `TaskRepository` to `ReminderAlarms.kt`, `FocusNotifications`, `ReleaseUiTest.kt`, `FocusRuntime`, `TaskScreens.kt`, `ReleaseUiTest`, `FocusEvent`, `TazerDao`, `TazerApp.kt`, `WidgetContent.kt`, `TazerDatabase`, `TazerViewModel.kt`, `FocusNotificationSoundTest.kt`, `WorkSession`, `TaskRepositoryTest.kt`, `ScheduleScreens.kt`, `FocusRuntime.kt`, `CloudSync`, `TodayScreens.kt`, `FocusStartTest.kt`, `.decode`, `WorkspaceScreen`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `FocusRuntime` (e.g. with `FocusAlarms` and `FocusDnd`) actually correct?**
  _`FocusRuntime` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.11264367816091954 - nodes in this community are weakly interconnected._