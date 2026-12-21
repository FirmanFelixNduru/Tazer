# Graph Report - Project-B  (2026-12-21)

## Corpus Check
- 232 files · ~210,842 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 28 file(s) not represented in the graph (top: .xml 19, (none) 2, .properties 2)

## Summary
- 4712 nodes · 13909 edges · 301 communities (134 shown, 167 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1396 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b417bd15`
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
- MinuteBlock
- ReleaseUiTest
- Codable
- .dayLayers
- FocusEvent
- WidgetContent.kt
- TazerGlyph
- IcsParser
- NeuPrimaryButton
- TazerDao
- V210Tests
- CourseDot
- parseJson
- String
- TazerApp.kt
- Supabase Auth
- Int
- IntegrationError
- WorkSession
- TazerDatabase
- neu
- PendingAuth
- ScheduleTable
- Equatable
- Signed APK Release
- fail
- TaskQuery
- RefinementTest
- FocusClock
- ScheduleScan.kt
- WorkSession
- ReleaseUiTest.kt
- PrimaryButton
- DATA_AND_API_CONTRACT.md
- AccountScreens.kt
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
- IntegrationException
- MainActivity.kt
- SettingsView
- CalendarRepository.kt
- .create
- TaskPackage
- generate_assets.py
- DailyBriefingAlarms.kt
- node.ts
- PlannerPreferences
- DayMode
- .planIOSNotifications
- SubtaskRepository
- .runAction
- AndroidIntegrationTest.kt
- FlexibleBlock
- providers.ts
- WorkspaceScreen
- supabase.ts
- RootTab
- AgendaEntry
- XlsxReader.kt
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
- DailyBriefingTest
- TazerScreenshotTests
- generate_altstore_source.py
- focusDndAction
- AgendaKind
- WidgetContent.kt
- SyncJournalState
- Context
- TaskPackage
- .events
- WorkSession
- NoteSpan
- SchedulePages.kt
- CloudSyncTest
- .build
- SchedulePages.kt
- TazerViewModel
- TaskFormSheet
- Foundation
- TazerScreenshotTests
- parseReleaseUpdate
- TodayScreens.kt
- Tazer iOS 2.1.0 (sideload, gratis)
- TazerBackup.kt
- Claude 5.5 model mapping
- zoneid
- ReminderSound
- test_ios_scripts.py
- DeadlineRange
- RaiseVisibilityTest
- Row
- ReminderChannelsTest
- ScheduleDraft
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
- ImageScanTest
- adapters.test.ts
- DurationRange
- Tazer iOS 2.2.1 (sideload, gratis)
- CalendarFeedStore
- .change
- DayPart
- Tazer
- TextExportDocument
- ReminderPreview
- .reminderGroupContent
- Tazer iOS 2.1.1 (sideload, gratis)
- TazerAccent
- CloudClientContractTests
- Tazer iOS 2.2.0 (sideload, gratis)
- 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih)
- TaskSort
- tzReduced
- FocusDnd
- Tazer iOS 2.2.2 (sideload, gratis)
- SettingsView.swift

## God Nodes (most connected - your core abstractions)
1. `TazerViewModel` - 156 edges
2. `AppStore` - 138 edges
3. `WorkspaceData` - 88 edges
4. `TaskRepository` - 85 edges
5. `CivilDate` - 77 edges
6. `FocusRuntime` - 74 edges
7. `ReleaseUiTest` - 72 edges
8. `FocusMoment` - 63 edges
9. `neu()` - 62 edges
10. `Row` - 55 edges

## Surprising Connections (you probably didn't know these)
- `GitHub Releases SemVer checks and signed APK distribution` --references--> `ReleaseUpdate`  [INFERRED]
  docs/WAVE_PLAN.md → android/app/src/main/java/com/tazer/taskorganizer/integration/ReleaseUpdates.kt
- `4. Saran per peran` --references--> `SessionVault`  [INFERRED]
  docs/references/README.md → android/app/src/main/java/com/tazer/taskorganizer/integration/SessionVault.kt
- `Paritas v2.1.0` --references--> `WorkspaceData`  [INFERRED]
  docs/IOS_ARCHITECTURE.md → ios/Tazer/Sources/Domain/Models.swift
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

## Communities (301 total, 167 thin omitted)

### Community 0 - "TazerState"
Cohesion: 0.09
Nodes (22): BriefingRow(), DailyBriefingSetting(), CategorySetting(), HapticSetting(), ProfileForm(), SettingRowTitle(), SettingsGroup(), SettingsScreen() (+14 more)

### Community 1 - "handler.ts"
Cohesion: 0.13
Nodes (17): TaskInput, createHandler(), Dependencies, error(), errors, json(), Readiness, readJson() (+9 more)

### Community 2 - "AppStore"
Cohesion: 0.05
Nodes (9): AppStore, .activeFocusSession, .canUseServerAI, .categorySuggestions, .timeZone, .weeklyReview, BusyUndo, WorkspaceData (+1 more)

### Community 3 - "Scheduler"
Cohesion: 0.20
Nodes (10): continuousWorkMs(), focusAvailableMs(), FocusPreset, PlannedWork, SchedulePlan, Scheduler, Option, Work (+2 more)

### Community 4 - "ReminderAlarms.kt"
Cohesion: 0.05
Nodes (12): FocusDndTest, FocusNotificationSoundTest, WorkSessionState, CANCELLED, DONE, EXTENDED, OVERTIME, PAUSED (+4 more)

### Community 5 - "WeeklyStatistics.kt"
Cohesion: 0.10
Nodes (19): PaceCalibration, PaceSample, civilDate(), CourseFocus, DailyFocus, EstimateAccuracy, onTimeStreak(), StatisticsSession (+11 more)

### Community 6 - "TodayScreen"
Cohesion: 0.12
Nodes (27): formatMinute(), formatTime(), localDate(), accentSwitchColors(), BufferSheet(), DayEntry(), DayRow, FitBadge() (+19 more)

### Community 7 - "FocusRuntime"
Cohesion: 0.10
Nodes (3): FocusAlarm, FocusRuntime, FocusSettings

### Community 9 - "Spesifikasi scheduler dan timer"
Cohesion: 0.17
Nodes (5): AndroidIntegration, Session, Tokens, scanBody(), fail()

### Community 10 - "StatisticsScreen.kt"
Cohesion: 0.32
Nodes (8): CalibrationBlock(), DailyFocusChart(), duration(), Statistic(), StatisticsHeading(), StatisticsScreen(), toMinutes(), WeeklyReflectionCard()

### Community 11 - "Bool"
Cohesion: 0.06
Nodes (22): Motion v2.2.0, TzAnimationModifier, TzBreathing, TzCheckMark, .body, TzGrowing, .body, TzHaptics (+14 more)

### Community 12 - "MinuteBlock"
Cohesion: 0.23
Nodes (3): MinuteBlock, SchedulingTask, DailyPlannerTest

### Community 13 - "ReleaseUiTest"
Cohesion: 0.12
Nodes (4): ReleaseUiTest, progressFraction(), ThemePreference, MotionTest

### Community 14 - "Codable"
Cohesion: 0.05
Nodes (64): BackupData, BackupError, .errorDescription, invalidData, invalidFormat, tooLarge, unsupportedVersion, TazerBackupCodec (+56 more)

### Community 15 - ".dayLayers"
Cohesion: 0.10
Nodes (19): toSpec(), toSpec(), DailyPlanner, DayLayers, DayPart, AFTERNOON, EVENING, MORNING (+11 more)

### Community 16 - "FocusEvent"
Cohesion: 0.09
Nodes (10): FocusStartTest, FocusAlarms, FocusEvent, FocusEventKind, ACTIVE, CUTOFF, DONE, EXTEND (+2 more)

### Community 17 - "WidgetContent.kt"
Cohesion: 0.17
Nodes (3): FocusWidget, Portable WorkSession history and local monotonic timer, Home screen widget follows selected account and focus state

### Community 18 - "TazerGlyph"
Cohesion: 0.05
Nodes (44): ImportSource, CSV, ICS, MANUAL, PHOTO, XLSX, TazerGlyph, Add (+36 more)

### Community 19 - "IcsParser"
Cohesion: 0.10
Nodes (17): deleteEvent(), observeEvents(), previewIcs(), IcsCalendar, IcsItem, Event, WeeklyBlock, IcsParser (+9 more)

### Community 20 - "NeuPrimaryButton"
Cohesion: 0.03
Nodes (75): FloatingTabBar, .body, FloatingTimerDeck, .body, RootShellView, .body, .effectiveDark, .preferredScheme (+67 more)

### Community 21 - "TazerDao"
Cohesion: 0.06
Nodes (4): CalendarDao, OpenSubtasks, RoutineDao, TazerDao

### Community 23 - "CourseDot"
Cohesion: 0.19
Nodes (10): CourseColors, CourseSwatch, CourseTone, color(), CourseChip(), CourseColorSetting(), courseContainer(), CourseDot() (+2 more)

### Community 24 - "parseJson"
Cohesion: 0.16
Nodes (13): analyzeGemini(), analyzeGroq(), analyzeWithProvider(), geminiText(), integerSchema(), schema(), validateByok(), backendJson() (+5 more)

### Community 25 - "String"
Cohesion: 0.08
Nodes (19): AnalyzeTaskRequestDTO, AnalyzeTaskResponseDTO, CloudClient, CloudConfig, .isConfigured, CloudIntegrationError, aiUnavailable, emailUnverified (+11 more)

### Community 26 - "TazerApp.kt"
Cohesion: 0.04
Nodes (4): WeeklyReview, dashedBorder(), RollingClock(), TzStrikeText()

### Community 27 - "Supabase Auth"
Cohesion: 0.09
Nodes (33): Backend, Server secret store, account_entitlements, analysis_usage, Analyzer input validation, Android Keystore AES-GCM, Atomic quota RPC, BYOK (+25 more)

### Community 28 - "Int"
Cohesion: 0.06
Nodes (40): .nowMinute, .today, YearMonth, .lengthOfMonth, DailyPlanner, DayAdjustments, .isEmpty, DayLayers (+32 more)

### Community 29 - "IntegrationError"
Cohesion: 0.09
Nodes (23): IntegrationError, AI_UNAVAILABLE, AUTH_REJECTED, BROWSER_UNAVAILABLE, BYOK_GEMINI_REQUIRED, BYOK_KEY_MISSING, BYOK_REQUIRED, BYOK_STORAGE_UNAVAILABLE (+15 more)

### Community 30 - "WorkSession"
Cohesion: 0.12
Nodes (33): Kotlin domain, CalendarEvent, CalendarEvent(ownerUid,startEpochDay), CalendarEvent.startEpochDay dan endEpochDay, CalendarEvent.startMinute, FixedSchedule, Kalender lokal, Migrasi Room v1 ke v2 (+25 more)

### Community 31 - "TazerDatabase"
Cohesion: 0.13
Nodes (9): SyncCursor, SyncDevice, SyncEntry, SyncJournal, TazerDatabase, Callback, Optional analyzer subtasks negotiation, Room v4 migration and sync journal (+1 more)

### Community 32 - "neu"
Cohesion: 0.12
Nodes (22): agendaColor(), AgendaRow(), CalendarBar(), CalendarScreen(), DateCell(), MonthPicker(), MonthPickerDialog(), neu() (+14 more)

### Community 33 - "PendingAuth"
Cohesion: 0.16
Nodes (9): AuthFlow, GOOGLE, RECOVERY, SIGN_UP, AuthPkce, isAuthCallback(), PendingAuth, AuthPkceTest (+1 more)

### Community 34 - "ScheduleTable"
Cohesion: 0.26
Nodes (3): ScheduleTable, Columns, ScheduleImportTest

### Community 35 - "Equatable"
Cohesion: 0.06
Nodes (52): Foundation, BackendErrorEnvelopeDTO, Body, ImageExtraction, CourseColors, CourseFocusBreakdown, .id, CourseSwatch (+44 more)

### Community 36 - "Signed APK Release"
Cohesion: 0.11
Nodes (20): APK sideload, GitHub Releases gratis, Node.js + TypeScript, Rp 0 free tier, Signed APK Release, Cloudflare Workers Free, Web Fetch API, apksigner verify (+12 more)

### Community 37 - "fail"
Cohesion: 0.13
Nodes (20): Account, analysis(), analysisSubtasks(), AuthCallback, PasswordRecovery, SignedIn, ByokProvider, GEMINI (+12 more)

### Community 38 - "TaskQuery"
Cohesion: 0.19
Nodes (4): TaskFacts, TaskQuery, TaskSearch, TaskSearchAndColorsTest

### Community 39 - "RefinementTest"
Cohesion: 0.17
Nodes (10): DayAdjustments, FlexibleBlock, FreeSlot, GapKind, BUFFER, FREE, OVERLAP, RaisePlan (+2 more)

### Community 40 - "FocusClock"
Cohesion: 0.21
Nodes (4): FocusClock, focusDurationMs(), remainingAfterInterruption(), FocusTest

### Community 41 - "ScheduleScan.kt"
Cohesion: 0.62
Nodes (5): extractScheduleWithGemini(), scheduleInstructions(), ScheduleScan, scheduleScan(), scheduleSchema()

### Community 42 - "WorkSession"
Cohesion: 0.12
Nodes (23): CalendarRepositoryTest, IcsImportPreview, AnalysisSource, AI, OFFLINE, CalendarEvent, FixedSchedule, FixedScheduleKind (+15 more)

### Community 43 - "ReleaseUiTest.kt"
Cohesion: 0.06
Nodes (7): FocusNotificationTest, ActivityMonitor, FocusPresetMode, CUSTOM, DEEP_WORK, POMODORO, SyncConflictTest

### Community 44 - "PrimaryButton"
Cohesion: 0.11
Nodes (19): AccountSettings(), AmbientOrbs(), ByokForm(), LoginScreen(), LogoBadge(), NeuField(), NeuIconButton(), SecretField() (+11 more)

### Community 45 - "DATA_AND_API_CONTRACT.md"
Cohesion: 0.08
Nodes (28): Tim Orkestra Claude 5.5, AGENTS.md import, Tazer · Claude, Backup JSON, Catatan rilis, Ekspor .ics, Impor jadwal tetap, Navigasi jadwal dan acara (+20 more)

### Community 48 - "package.json"
Cohesion: 0.14
Nodes (15): devDependencies, @types/node@^22.0.0, typescript@~5.9.3, engines, node, name, private, scripts (+7 more)

### Community 49 - "View"
Cohesion: 0.08
Nodes (30): AddMenuRow, DateSpinnerStrip, FocusTimerSheet, formattedIndonesianDate(), formattedLongDate(), formattedMonthYear(), formattedShortDate(), FreeTimeGapCard (+22 more)

### Community 51 - "ByokVault.kt"
Cohesion: 0.11
Nodes (7): ByokCredential, ByokVault, CredentialCipher, credentialStorage(), AccountUid, ByokSettings, SessionVault

### Community 52 - "Focus timer state machine"
Cohesion: 0.30
Nodes (15): Belum Selesai and Selesai tabs, OVERDUE display status, Task.status, CANCELLED session, DONE task, EXTENDED session, Focus timer state machine, Hentikan sesi dijeda (+7 more)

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

### Community 62 - "TazerBackup.kt"
Cohesion: 0.16
Nodes (3): TazerBackup, Routine, PlannerDataTest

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
Cohesion: 0.20
Nodes (11): compressForScan(), extractWithGemini(), geminiImageJson(), ImageExtraction, imageExtraction(), scanInstructions(), scanSampleSize(), scanSchema() (+3 more)

### Community 70 - "image.ts"
Cohesion: 0.10
Nodes (26): integerBetween(), calendarDate(), clock(), decodedSize(), ImageExtraction, imageExtractionOutput(), imageExtractionSchema, imageInput() (+18 more)

### Community 73 - "PlannerPreferences"
Cohesion: 0.10
Nodes (11): PlannerSnapshot, CalendarFeedUrl, DayMode, CUSTOM, DEADLINE, WEEKEND, WORKDAY, DayModeParams (+3 more)

### Community 76 - "OfflineAnalyzerTest"
Cohesion: 0.33
Nodes (3): OfflineAnalysis, OfflineAnalyzer, OfflineAnalyzerTest

### Community 78 - "Scheduler"
Cohesion: 0.17
Nodes (10): DeadlineRisk, PlannedWork, SchedulePlan, Scheduler, Option, Work, .placed, ScheduleRule (+2 more)

### Community 80 - "IntegrationException"
Cohesion: 0.16
Nodes (5): IntegrationException, AnalyzerMode, BYOK, CLOUD, OFFLINE

### Community 100 - "generate_assets.py"
Cohesion: 0.25
Nodes (6): tone(), write(), generate_app_icon(), generate_default_sound(), main(), write_png()

### Community 102 - "DailyBriefingAlarms.kt"
Cohesion: 0.14
Nodes (12): BriefingKind, EVENING, MORNING, BriefingMessage, BriefingSession, BriefingSettings, BriefingTask, morning() (+4 more)

### Community 105 - "node.ts"
Cohesion: 0.13
Nodes (13): Env, scheduleExtractionSchema, mockDependencies(), bridgeError(), createNodeServer(), loopback, NodeEnv, requestBody() (+5 more)

### Community 108 - "PlannerPreferences"
Cohesion: 0.11
Nodes (5): PlannerPreferences, UserKind, GENERAL, STUDENT, WORKER

### Community 109 - "DayMode"
Cohesion: 0.14
Nodes (9): DayMode, custom, deadline, .hint, .label, weekend, workday, DayModeParams (+1 more)

### Community 114 - ".planIOSNotifications"
Cohesion: 0.24
Nodes (3): ReminderSchedule, ReminderTarget, RemindersTests

### Community 115 - "SubtaskRepository"
Cohesion: 0.17
Nodes (6): SubtaskDao, SubtaskDraft, SubtaskRepository, ChecklistItem, checklistItem(), asDraft()

### Community 119 - "FlexibleBlock"
Cohesion: 0.12
Nodes (12): FlexibleBlock, .uniqueKey, FreeSlot, .usable, GapKind, buffer, free, overlap (+4 more)

### Community 120 - "providers.ts"
Cohesion: 0.20
Nodes (18): realHandler(), imageInstructions(), scheduleInstructions(), geminiConfig(), geminiImage(), geminiOutput(), geminiSubtaskSchema, groqOutput() (+10 more)

### Community 121 - "WorkspaceScreen"
Cohesion: 0.07
Nodes (30): DeferFocusDialog(), ExtensionDialog(), focusClock(), FocusRhythm(), FocusScreen(), isOvertime(), ImageSource, rememberImageSource() (+22 more)

### Community 122 - "supabase.ts"
Cohesion: 0.24
Nodes (12): Analysis, analysisOutput(), analysisSubtasks(), isUtcTimestamp(), object(), taskInput(), httpsOrigin(), invalidAuthCodes (+4 more)

### Community 123 - "RootTab"
Cohesion: 0.20
Nodes (9): Combine, RootTab, calendar, .icon, .id, statistics, tasks, .title (+1 more)

### Community 124 - "AgendaEntry"
Cohesion: 0.12
Nodes (13): AgendaEntry, AgendaKind, EVENT, FIXED, ROUTINE, TASK, CalendarMonth, CalendarView (+5 more)

### Community 126 - "TaskRepository"
Cohesion: 0.17
Nodes (4): FocusChange, PlannerLayers, TaskRepository, FocusMoment

### Community 131 - "Motion.kt"
Cohesion: 0.07
Nodes (8): readAnimatorScale(), rememberReducedMotion(), ContentObserver, rememberTzHaptics(), TzHaptics, TzMotionSettings, tzPressTracker(), Motion (v2.2.0) — profil A "Tactile Neumorphic Spring"

### Community 133 - "Sendable"
Cohesion: 0.22
Nodes (8): IcsCodec, IcsExportBlock, IcsExportEvent, IcsExportSession, IcsParsedItem, event, weeklyBlock, IcsParseResult

### Community 134 - "LocalStore"
Cohesion: 0.13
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

### Community 145 - "RoutineForm"
Cohesion: 0.09
Nodes (19): CourseColorStore, FormChoices, RepeatChoice, CUSTOM, EVERY_DAY, THRICE, WEEKDAYS, WEEKEND (+11 more)

### Community 147 - "TazerScreenshotTests"
Cohesion: 0.11
Nodes (5): StubURLProtocol, CodecAndBackendDTOTests, TodayNoSwipeDayChangeTests, Tazer, XCTest

### Community 153 - "generate_altstore_source.py"
Cohesion: 0.16
Nodes (13): build_source(), build_version(), check_remote(), cmd_generate(), cmd_validate(), is_https_url(), load_existing_versions(), main() (+5 more)

### Community 154 - "focusDndAction"
Cohesion: 0.27
Nodes (6): FocusDndAction, focusDndAction(), INSTALL, KEEP, WITHDRAW, FocusDndStateTest

### Community 155 - "AgendaKind"
Cohesion: 0.16
Nodes (13): AgendaEntry, .id, AgendaKind, event, fixed, .label, .legend, routine (+5 more)

### Community 156 - "WidgetContent.kt"
Cohesion: 0.13
Nodes (16): FocusWidgetTest, FocusLink, FocusLinkKind, ACTIVE, EXTEND, REMINDER, TazerThemeMode, DARK (+8 more)

### Community 159 - "SyncJournalState"
Cohesion: 0.21
Nodes (5): SyncRowDTO, SyncJournalState, .hasPending, .rows, SyncEngineTests

### Community 162 - "TaskPackage"
Cohesion: 0.17
Nodes (7): TaskPackage, TaskPackageError, corrupt, .errorDescription, newerVersion, notFound, TaskPackages

### Community 164 - "WorkSession"
Cohesion: 0.21
Nodes (15): Android timer layer, Migrasi Room v2 ke v3, WorkSession, WorkSession.continuousWorkBeforeSegmentMs, WorkSession.lastObservedAt, WorkSession.pausedFromState, WorkSession.pausedRemainingMs, WorkSession.state (+7 more)

### Community 166 - "NoteSpan"
Cohesion: 0.23
Nodes (10): NoteBlock, Bullet, Heading, Paragraph, NoteSpan, ReleaseNotes, ReleaseNotesView(), ReleaseUpdateSetting() (+2 more)

### Community 167 - "SchedulePages.kt"
Cohesion: 0.11
Nodes (28): NumberWheel(), PickerButton(), PickerDateButton(), PickerTimeButton(), platformTheme(), TimeSpinner(), FocusPermissionsDialog(), PrimaryButton() (+20 more)

### Community 168 - "CloudSyncTest"
Cohesion: 0.29
Nodes (3): CloudSyncTest, Remote, versionWins()

### Community 169 - ".build"
Cohesion: 0.22
Nodes (5): CalibrationSuggestion, .deviationPercent, WeeklyReview, .progressPercent, WeeklyReviews

### Community 171 - "SchedulePages.kt"
Cohesion: 0.07
Nodes (5): ExportIcsButton(), readDocument(), writeDocument(), captureUri(), readBytes()

### Community 173 - "TaskFormSheet"
Cohesion: 0.09
Nodes (10): PaceCalibration, BufferEditorSheet, .body, EventFormSheet, PackageImportSheet, RescheduleSheet, RoutineFormSheet, TaskFormSheet (+2 more)

### Community 174 - "Foundation"
Cohesion: 0.15
Nodes (9): BusyMode, .label, .minutes, plus15, plus30, plus60, restOfDay, BusyOutcome (+1 more)

### Community 178 - "parseReleaseUpdate"
Cohesion: 0.23
Nodes (4): parseReleaseUpdate(), ReleaseUpdate, SemVer, ReleaseUpdatesTest

### Community 179 - "TodayScreens.kt"
Cohesion: 0.06
Nodes (10): neuCanvas(), NeumorphicTokensTest, Aksen tema (v2.0.0), Hari Ini dan Statistik (v2.1.1), Kontras WCAG, Modifier, Pemetaan layar, Remember Me (+2 more)

### Community 182 - "Tazer iOS 2.1.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.0, Pasang & update (SideStore / AltStore), Tazer iOS 2.1.0 (sideload, gratis)

### Community 184 - "TazerBackup.kt"
Cohesion: 0.19
Nodes (4): BackupCounts, BackupPreview, BackupRepository, Factory

### Community 185 - "Claude 5.5 model mapping"
Cohesion: 0.11
Nodes (27): Android :app, Android data layer, APK Debug, Aturan global, Batas modul dan struktur target, Claude 5.5 model mapping, com.tazer.taskorganizer, Compose UI and ViewModel (+19 more)

### Community 191 - "ReminderSound"
Cohesion: 0.22
Nodes (7): ReminderSound, BELL, CHIME, DEFAULT, MARIMBA, PULSE, SILENT

### Community 196 - "DeadlineRange"
Cohesion: 0.29
Nodes (6): DeadlineRange, ALL, OVERDUE, THIS_WEEK, THREE_DAYS, TODAY

### Community 198 - "Row"
Cohesion: 0.42
Nodes (7): FilterButton(), FilterPill(), SearchPill(), SheetHeading(), TaskFilterBar(), TaskFilterSheet(), Row

### Community 200 - "ScheduleDraft"
Cohesion: 0.50
Nodes (4): PreviewRow, ScheduleDraft, SchedulePreview, TableImport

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

### Community 213 - "RoutineRepository"
Cohesion: 0.14
Nodes (4): RoutinePlannerTest, PlannerLayerSource, RoutineDraft, RoutineRepository

### Community 215 - "adapters.test.ts"
Cohesion: 0.22
Nodes (7): analysisSchema, auth, entitlement, env, input, result, suggested

### Community 216 - "DurationRange"
Cohesion: 0.33
Nodes (5): DurationRange, ALL, LONG, MEDIUM, SHORT

### Community 217 - "Tazer iOS 2.2.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.1, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.1 (sideload, gratis)

### Community 234 - "DayPart"
Cohesion: 0.38
Nodes (3): CalibrationSuggestion, ReviewSession, WeeklyReviewTest

### Community 237 - "Tazer"
Cohesion: 0.33
Nodes (6): Baru di v2.1.0 (Android dan iOS), Baru di v2.2.0 (Android dan iOS), Instalasi Android, Instalasi iOS (sideload, gratis) · update 1 ketukan, Pengembangan lokal, Tazer

### Community 256 - "Tazer iOS 2.1.1 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.1.1 (polish UX), Pasang & update (SideStore / AltStore), Tazer iOS 2.1.1 (sideload, gratis)

### Community 262 - "TazerAccent"
Cohesion: 0.14
Nodes (11): TazerAccent, blue, .darkFillHex, .darkTextHex, green, .label, .lightHex, orange (+3 more)

### Community 263 - "CloudClientContractTests"
Cohesion: 0.16
Nodes (9): Arsitektur Tazer iOS (SwiftUI, v2.1.0), Batasan, Cloud Sync iOS (paritas Android `CloudSync.kt`), Lapisan (`ios/Tazer/Sources`), Paritas v2.1.0, Rilis, Target dan biaya, Verifikasi (`.github/workflows/ios-build.yml`, macOS) (+1 more)

### Community 264 - "Tazer iOS 2.2.0 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Baru di 2.2.0 (sistem animasi, profil Tactile Neumorphic Spring), Pasang & update (SideStore / AltStore), Tazer iOS 2.2.0 (sideload, gratis)

### Community 265 - "2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih)"
Cohesion: 0.40
Nodes (5): 2. Seluruh aplikasi (mengikuti `app-ui-neumorphic-mobile-reference.jpg`, warna diganti biru-putih), Aksesibilitas (wajib, `impeccable` craft floor), Tipografi dan hierarki, Token Dark (hitam/charcoal), Token Light (latar putih kebiruan)

### Community 268 - "TaskSort"
Cohesion: 0.40
Nodes (5): TaskSort, DEADLINE, DIFFICULTY, PRIORITY, SHORTEST

### Community 279 - "tzReduced"
Cohesion: 0.17
Nodes (11): TzMotion, tzReduced(), rememberBreathScale(), rememberCountUp(), rememberGrow(), rememberIsResumed(), TzCheck(), TzProgressRing() (+3 more)

### Community 281 - "FocusDnd"
Cohesion: 0.24
Nodes (6): FocusDnd, Scoped DND rule and rollback on leaving a countdown, Release 1.4.0 gate and signed upgrade, OpenDocument iCalendar import and Room journal, Repeat-safe iCalendar import identity, Per-account focus preset controls planning and breaks

### Community 283 - "Tazer iOS 2.2.2 (sideload, gratis)"
Cohesion: 0.50
Nodes (3): Diperbaiki di 2.2.2, Pasang & update (SideStore / AltStore), Tazer iOS 2.2.2 (sideload, gratis)

## Knowledge Gaps
- **391 isolated node(s):** `Combine`, `today`, `tasks`, `calendar`, `statistics` (+386 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1122 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **167 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppStore` connect `AppStore` to `SyncJournalState`, `String`, `Sendable`, `LocalStore`, `CalendarFeedStore`, `TaskFormSheet`, `Codable`, `SettingsView`, `View`, `NeuPrimaryButton`, `String`, `RootTab`, `Int`, `.reminderGroupContent`, `CivilDate`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `AppStore` (e.g. with `.buildMonthEntries()` and `.body`) actually correct?**
  _`AppStore` has 7 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Combine`, `today`, `tasks` to the rest of the system?**
  _391 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TazerState` be split into smaller, more focused modules?**
  _Cohesion score 0.09047619047619047 - nodes in this community are weakly interconnected._
- **Why does `SubscriptionDTO` connect `String` to `AppStore`, `Equatable`, `Codable`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **Are the 50 inferred relationships involving `WorkspaceData` (e.g. with `Paritas v2.1.0` and `.activeFocusSession`) actually correct?**
  _`WorkspaceData` has 50 INFERRED edges - model-reasoned connections that need verification._
- **Should `handler.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.13105413105413105 - nodes in this community are weakly interconnected._