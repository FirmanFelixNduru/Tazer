# Graph Report - Project-B  (2026-12-03)

## Corpus Check
- 161 files · ~137,672 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 26 file(s) not represented in the graph (top: .xml 19, .properties 2, (none) 1)

## Summary
- 2854 nodes · 8887 edges · 203 communities (86 shown, 117 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 784 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f81d8b47`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- IcsParser.kt
- handler.ts
- DailyBriefingAlarms
- RoutineForm
- ReminderAlarms.kt
- WeeklyStatistics.kt
- neu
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
- TazerViewModel
- TazerDao
- neu
- TazerApp.kt
- parseJson
- ByokVault.kt
- PlannerPreferences
- Supabase Auth
- focusDurationMs
- IntegrationError
- WorkSession
- TazerDatabase
- FocusDnd.kt
- PendingAuth
- TazerViewModel.kt
- .runAction
- Signed APK Release
- fail
- TasksScreen
- RefinementTest
- ImageScanTest
- DATA_AND_API_CONTRACT.md
- WorkSession
- assertequals
- AccountScreens.kt
- Claude 5.5 model mapping
- ScheduleScreens.kt
- package.json
- SchedulerTest
- FocusRuntime.kt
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
- XlsxReader.kt
- CourseColors
- public.tazer_sync_pull
- Autentikasi dan endpoint HTTP
- TaskRepository
- HTTP error envelope
- ImageScan.kt
- image.ts
- DayAdjustments
- OfflineAnalyzerTest
- FocusAlarms
- FocusStartTest
- .requireUid
- IcsImportTest.kt
- .create
- .decode
- generate_reminder_sounds.py
- DailyBriefingAlarms.kt
- node.ts
- RoutineRepository
- WorkspaceScreen
- SubtaskRepository
- ReleaseUpdateSetting
- AndroidIntegrationTest.kt
- ReleaseUpdateSetting.kt
- providers.ts
- FixedSchedulesPage
- supabase.ts
- SchedulePages.kt
- FocusPreset
- TazerState
- FocusNotifications
- TaskEditor
- ReleaseUiTest.kt
- ReminderSettings
- TodayScreens.kt
- Spesifikasi scheduler dan timer
- FocusWidgetTest
- RoutineSpec
- focusDndAction
- Referensi visual · Neumorphic biru-putih
- WidgetContent.kt
- ReminderSound
- DailyBriefingTest
- TaskQuery
- SettingsScreen
- NeumorphicTokensTest.kt
- ReminderChannelsTest.kt
- CourseColorStore
- .insideTheGapAfterTheJedaTheRaiseStartsNow
- schedule.test.ts
- ScheduleTable
- TaskSort
- StatisticsScreen
- DurationRange
- .focusAction
- XlsxAndScheduleScanTest.kt
- ScheduleImportTest
- ScheduleDraft
- CalendarRepository.kt
- ScheduleScan.kt
- Tazer (Task Organizer)
- BriefingPreferences

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 140 edges
2. `TaskRepository` - 85 edges
3. `FocusRuntime` - 74 edges
4. `ReleaseUiTest` - 70 edges
5. `FocusMoment` - 62 edges
6. `WorkSession` - 58 edges
7. `AndroidIntegration` - 54 edges
8. `fail()` - 54 edges
9. `neu()` - 50 edges
10. `Row` - 49 edges

## Surprising Connections (you probably didn't know these)
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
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

## Communities (203 total, 117 thin omitted)

### Community 1 - "handler.ts"
Cohesion: 0.12
Nodes (18): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+10 more)

### Community 3 - "RoutineForm"
Cohesion: 0.10
Nodes (17): FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND, CustomValueBox() (+9 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.09
Nodes (10): FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED, PENDING (+2 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.12
Nodes (15): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+7 more)

### Community 6 - "neu"
Cohesion: 0.14
Nodes (36): CalendarBar(), neu(), NeuAccentSquircle(), NeuCard(), NeuFillIconButton(), NeuIconAction(), neumorphicInset(), neumorphicRaised() (+28 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.12
Nodes (6): FocusAlarm, FocusRuntime, FocusSettings, Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, Per-account focus preset controls planning and breaks

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.17
Nodes (4): AndroidIntegration, Session, Tokens, fail()

### Community 10 - "CourseColorStore"
Cohesion: 0.33
Nodes (7): color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot(), CoursePalette, paletteContainer()

### Community 12 - "TaskScreens.kt"
Cohesion: 0.14
Nodes (5): ExportIcsButton(), readDocument(), writeDocument(), formatTimer(), timerText()

### Community 15 - "MinuteBlock"
Cohesion: 0.22
Nodes (4): DailyPlanner, EventSpec, MinuteBlock, DailyPlannerTest

### Community 16 - "FocusEvent"
Cohesion: 0.18
Nodes (8): FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND, REMINDER, START_ALARM

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.11
Nodes (14): IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser, EventLength, EventTime, Property (+6 more)

### Community 21 - "TazerDao"
Cohesion: 0.07
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 22 - "neu"
Cohesion: 0.10
Nodes (20): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+12 more)

### Community 23 - "TazerApp.kt"
Cohesion: 0.08
Nodes (4): Pemetaan layar, Polish v1.9.1, Spesifikasi UI neumorphic biru-putih (v1.9.0), Token

### Community 24 - "parseJson"
Cohesion: 0.20
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 26 - "PlannerPreferences"
Cohesion: 0.12
Nodes (5): PlannerPreferences, UserKind, GENERAL, STUDENT, WORKER

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 29 - "IntegrationError"
Cohesion: 0.08
Nodes (24): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+16 more)

### Community 30 - "WorkSession"
Cohesion: 0.14
Nodes (31): CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2, Migrasi Room v2 ke v3 (+23 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.09
Nodes (16): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Cloud Sync Lamport version and writer tie breaker (+8 more)

### Community 33 - "PendingAuth"
Cohesion: 0.14
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "TazerViewModel.kt"
Cohesion: 0.11
Nodes (11): AnalysisSource, AI, OFFLINE, TaskPackage, TaskPackages, AnalysisSuggestion, AnalyzerMode, BYOK (+3 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.13
Nodes (20): Account, analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI (+12 more)

### Community 38 - "TasksScreen"
Cohesion: 0.14
Nodes (16): SubtaskEditor(), SubtaskProgress(), SubtaskTitleEditor(), FilterButton(), FilteredEmpty(), FilterPill(), SearchPill(), SheetHeading() (+8 more)

### Community 39 - "RefinementTest"
Cohesion: 0.19
Nodes (10): FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan, TimelineGaps (+2 more)

### Community 41 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.10
Nodes (20): Tim Orkestra Claude 5.5, AGENTS.md import, Tazer · Claude, Backup JSON, Catatan rilis, Ekspor .ics, Impor jadwal tetap, Paket tugas kelompok (+12 more)

### Community 42 - "WorkSession"
Cohesion: 0.17
Nodes (16): CalendarEvent, FixedSchedule, Routine, Subtask, Task, TaskStatus, DONE, IN_PROGRESS (+8 more)

### Community 43 - "assertequals"
Cohesion: 0.11
Nodes (3): CalendarRepositoryTest, FocusNotificationTest, SyncConflictTest

### Community 45 - "Claude 5.5 model mapping"
Cohesion: 0.15
Nodes (21): Android :app, APK Debug, Aturan global, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel, Graphify, i-have-adhd handoff (+13 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.25
Nodes (5): ByokCredential, ByokVault, CredentialCipher, AccountUid, ByokSettings

### Community 52 - "Focus timer state machine"
Cohesion: 0.22
Nodes (20): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, Durasi fokus penuh, elapsedRealtime, EXTENDED session (+12 more)

### Community 53 - "tazer-v3.sql"
Cohesion: 0.25
Nodes (13): `CalendarEvent`, `FixedSchedule`, IF, index_CalendarEvent_ownerUid_startEpochDay, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt (+5 more)

### Community 54 - "CloudSync"
Cohesion: 0.08
Nodes (13): CloudSyncTest, Remote, CloudSync, Change, SyncResult, SyncKind, EVENT, FIXED (+5 more)

### Community 55 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, lib, module, noUncheckedIndexedAccess, noUnusedLocals, noUnusedParameters, outDir, rootDir (+5 more)

### Community 57 - "TaskQuery"
Cohesion: 0.18
Nodes (7): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY, TaskSearch

### Community 59 - "20261125000000_entitlement.sql"
Cohesion: 0.24
Nodes (8): Android client, Supabase and providers, Tazer backend, public.account_entitlements, public.analysis_usage, public.tazer_entitlement(), public.tazer_entitlement(), tazer-db

### Community 60 - "tazer-v1.sql"
Cohesion: 0.29
Nodes (11): `FixedSchedule`, IF, index_FixedSchedule_ownerUid_dayOfWeek, index_Task_id_ownerUid, index_Task_ownerUid_status_completedAt, index_WorkSession_ownerUid_state_plannedStartAt, index_WorkSession_taskId_ownerUid, room_master_table (+3 more)

### Community 63 - "CourseColors"
Cohesion: 0.24
Nodes (3): CourseColors, CourseSwatch, CourseTone

### Community 64 - "public.tazer_sync_pull"
Cohesion: 0.22
Nodes (5): public, public.%I, public.tazer_sync_pull(), public.tazer_sync_push(), auth.users

### Community 66 - "Autentikasi dan endpoint HTTP"
Cohesion: 0.22
Nodes (9): Analyzer, Autentikasi dan endpoint HTTP, Envelope error, GEMINI_MODEL, GET /health, Health readiness (ready), Kontrak data dan API, SUPABASE_PUBLISHABLE_KEY (+1 more)

### Community 67 - "TaskRepository"
Cohesion: 0.18
Nodes (4): WorkSession, FocusChange, FocusClock, FocusMoment

### Community 68 - "HTTP error envelope"
Cohesion: 0.29
Nodes (7): AI_UNAVAILABLE, EMAIL_UNVERIFIED, HTTP error envelope, INVALID_AUTH, PRO_REQUIRED, QUOTA_EXHAUSTED, VERIFICATION_UNAVAILABLE

### Community 69 - "ImageScan.kt"
Cohesion: 0.19
Nodes (12): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanBody(), scanInstructions(), scanSampleSize() (+4 more)

### Community 70 - "image.ts"
Cohesion: 0.11
Nodes (24): calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput(), ImageMimeType (+16 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.35
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 92 - ".requireUid"
Cohesion: 0.16
Nodes (4): FixedScheduleKind, BREAK, ROUTINE, TaskRepository

### Community 98 - ".create"
Cohesion: 0.17
Nodes (3): networkAvailability(), NetworkCallback, Factory

### Community 99 - ".decode"
Cohesion: 0.14
Nodes (4): TazerBackup, Routine, BackupAndPackageTest, PlannerDataTest

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.24
Nodes (10): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+2 more)

### Community 105 - "node.ts"
Cohesion: 0.18
Nodes (10): Env, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody(), listen() (+2 more)

### Community 108 - "RoutineRepository"
Cohesion: 0.19
Nodes (3): RoutinePlannerTest, RoutineDraft, RoutineRepository

### Community 114 - "WorkspaceScreen"
Cohesion: 0.13
Nodes (17): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusPermissionsDialog(), FocusRhythm(), FocusScreen(), isOvertime(), AddFab() (+9 more)

### Community 116 - "ReleaseUpdateSetting"
Cohesion: 0.11
Nodes (14): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, parseReleaseUpdate(), ReleaseUpdate (+6 more)

### Community 120 - "providers.ts"
Cohesion: 0.14
Nodes (22): analysisSchema, imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+14 more)

### Community 121 - "FixedSchedulesPage"
Cohesion: 0.12
Nodes (26): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), ColorChoice(), decodeText() (+18 more)

### Community 122 - "supabase.ts"
Cohesion: 0.20
Nodes (16): Analysis, analysisOutput(), analysisSubtasks(), integerBetween(), isUtcTimestamp(), object(), taskInput(), realHandler() (+8 more)

### Community 123 - "SchedulePages.kt"
Cohesion: 0.13
Nodes (8): captureUri(), ImageSource, rememberImageSource(), ScanImageButton(), ScanReview(), readBytes(), Navigasi jadwal dan acara, 3. Perubahan navigasi

### Community 126 - "FocusPreset"
Cohesion: 0.10
Nodes (19): PlannerLayerSource, toSpec(), PlannerLayers, continuousWorkMs(), focusAvailableMs(), remainingAfterInterruption(), FocusPreset, FocusPresetMode (+11 more)

### Community 131 - "TazerState"
Cohesion: 0.11
Nodes (19): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+11 more)

### Community 133 - "TaskEditor"
Cohesion: 0.24
Nodes (8): SubtaskDraft, ChecklistItem, checklistItem(), ImportPackageButton(), TaskEditor(), asDraft(), ChecklistChange, TaskInput

### Community 134 - "ReleaseUiTest.kt"
Cohesion: 0.18
Nodes (3): ActivityMonitor, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity

### Community 135 - "ReminderSettings"
Cohesion: 0.28
Nodes (4): ReminderSchedule, ReminderSettings, ReminderTarget, ReminderScheduleTest

### Community 137 - "TodayScreens.kt"
Cohesion: 0.07
Nodes (3): dashedBorder(), FitColors, layerStripe()

### Community 138 - "Spesifikasi scheduler dan timer"
Cohesion: 0.19
Nodes (13): Android data layer, Android timer layer, Kotlin domain, Room repository, Analisis offline, Analyzer offline, Android timer dan pemulihan, Priority Ranking Engine (+5 more)

### Community 141 - "FocusWidgetTest"
Cohesion: 0.16
Nodes (5): FocusWidgetTest, TazerThemeMode, DARK, LIGHT, SYSTEM

### Community 142 - "RoutineSpec"
Cohesion: 0.12
Nodes (17): toSpec(), DayLayers, DayPart, AFTERNOON, EVENING, MORNING, NIGHT, PlacedRoutine (+9 more)

### Community 154 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "Referensi visual · Neumorphic biru-putih"
Cohesion: 0.17
Nodes (12): 1. Login (mengikuti `login-neumorphic-blue-reference.jpg`), 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), 4. Saran per peran, 5. Filter tugas v1.9.1 (mengikuti `task-filter-dropdown-reference.jpg`), 6. Gerbang persetujuan, Aksesibilitas (wajib, `impeccable` craft floor), Aset, Audit highlight biru (v1.9.1) (+4 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.16
Nodes (11): FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, activeWidget(), link(), loadWidgetSnapshot() (+3 more)

### Community 159 - "ReminderSound"
Cohesion: 0.14
Nodes (8): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT, ReminderPreview

### Community 162 - "TaskQuery"
Cohesion: 0.29
Nodes (3): TaskFacts, TaskQuery, TaskSearchAndColorsTest

### Community 163 - "SettingsScreen"
Cohesion: 0.19
Nodes (11): CategorySetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen(), TimeField(), parseMinute(), TazerState (+3 more)

### Community 164 - "NeumorphicTokensTest.kt"
Cohesion: 0.36
Nodes (3): NeumorphicTokensTest, Aksen tema (v2.0.0), Kontras WCAG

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

### Community 195 - "ScheduleDraft"
Cohesion: 0.50
Nodes (4): PreviewRow, ScheduleDraft, SchedulePreview, TableImport

### Community 196 - "CalendarRepository.kt"
Cohesion: 0.32
Nodes (4): deleteEvent(), IcsImportPreview, observeEvents(), previewIcs()

### Community 197 - "ScheduleScan.kt"
Cohesion: 0.62
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 199 - "Tazer (Task Organizer)"
Cohesion: 0.40
Nodes (5): Batas modul dan struktur target, Handoff `i-have-adhd`, Pemeriksaan sebelum handoff, Tazer (Task Organizer), Workflow `graphify`

### Community 200 - "BriefingPreferences"
Cohesion: 0.50
Nodes (3): BriefingPreferences, BriefingRow(), DailyBriefingSetting()

## Knowledge Gaps
- **200 isolated node(s):** `OVERLAP`, `BUFFER`, `FREE`, `PasswordRecovery`, `EVENT` (+195 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 573 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **117 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TazerViewModel` connect `TazerViewModel` to `TazerState`, `RoutineForm`, `TaskEditor`, `WeeklyStatistics.kt`, `FocusRuntime`, `ReminderSettings`, `Spesifikasi scheduler dan timer`, `ReleaseUiTest.kt`, `neu`, `TaskScreens.kt`, `IcsParser`, `neu`, `.change`, `PlannerPreferences`, `WidgetContent.kt`, `TazerViewModel.kt`, `SettingsScreen`, `.runAction`, `TasksScreen`, `CourseColorStore`, `WorkSession`, `.focusAction`, `CloudSync`, `MainActivity.kt`, `.showMessage`, `CalendarRepository.kt`, `.publishPlanner`, `.requireUid`, `.create`, `.decode`, `RoutineRepository`, `WorkspaceScreen`, `SubtaskRepository`, `FixedSchedulesPage`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `TaskRepository` (e.g. with `.acknowledgementCannotClearAnEditMadeDuringARequest()` and `.queuesOfflineChangesAcrossCloseAndReplaysSixEntityTypesAndTombstones()`) actually correct?**
  _`TaskRepository` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OVERLAP`, `BUFFER`, `FREE` to the rest of the system?**
  _200 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `IcsParser.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13852813852813853 - nodes in this community are weakly interconnected._
- **Why does `Spesifikasi scheduler dan timer` connect `Spesifikasi scheduler dan timer` to `DATA_AND_API_CONTRACT.md`, `Focus timer state machine`, `Claude 5.5 model mapping`, `WorkSession`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `FocusRuntime` (e.g. with `FocusAlarms` and `FocusDnd`) actually correct?**
  _`FocusRuntime` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.12433862433862433 - nodes in this community are weakly interconnected._