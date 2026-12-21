package com.tazer.taskorganizer.ui

import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tazer.taskorganizer.MainActivity
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.timer.FocusRuntime
import com.tazer.taskorganizer.widget.FocusWidget
import java.time.ZoneId

// Neumorphic palette (docs/UI_NEUMORPHIC_SPEC.md); background and surface are the Neu canvas, primary follows the accent.
internal fun tazerColorScheme(dark: Boolean, accent: TazerAccent): ColorScheme = if (!dark) lightColorScheme(
    primary = accent.light,
    onPrimary = Color.White,
    primaryContainer = blend(accent.light, Color.White, .84f),
    onPrimaryContainer = blend(accent.light, Color.Black, .55f),
    secondary = Color(0xFF4A5A86),
    secondaryContainer = Color(0xFFDCE3F6),
    onSecondaryContainer = Color(0xFF1B2747),
    tertiary = Color(0xFF8A4B14),
    tertiaryContainer = Color(0xFFFFDDBF),
    onTertiaryContainer = Color(0xFF4F2800),
    background = Neu.Light.canvas,
    onBackground = Neu.Light.ink,
    surface = Neu.Light.canvas,
    onSurface = Neu.Light.ink,
    onSurfaceVariant = Neu.Light.muted,
    surfaceVariant = Neu.Light.recessed,
    outline = Neu.Light.outline,
    // Material outlined buttons draw with outlineVariant, so it also keeps 3:1 against the canvas.
    outlineVariant = Color(0xFF7A86A1),
    surfaceContainerLowest = Color(0xFFF7F9FE),
    surfaceContainerLow = Neu.Light.surface,
    surfaceContainer = Color(0xFFE7EDF8),
    surfaceContainerHigh = Color(0xFFE1E8F5),
    surfaceContainerHighest = Color(0xFFDAE2F1),
) else darkColorScheme(
    primary = accent.darkText,
    onPrimary = Neu.Dark.onAccent,
    primaryContainer = blend(accent.darkFill, Neu.Dark.canvas, .55f),
    onPrimaryContainer = blend(accent.darkText, Color.White, .7f),
    secondary = Color(0xFFB4C2E6),
    onSecondary = Color(0xFF1B2747),
    secondaryContainer = Color(0xFF2A3550),
    onSecondaryContainer = Color(0xFFDCE3F6),
    tertiary = Color(0xFFF0BA84),
    tertiaryContainer = Color(0xFF593C20),
    onTertiaryContainer = Color(0xFFFFE0BB),
    background = Neu.Dark.canvas,
    onBackground = Neu.Dark.ink,
    surface = Neu.Dark.canvas,
    onSurface = Neu.Dark.ink,
    onSurfaceVariant = Neu.Dark.muted,
    surfaceVariant = Color(0xFF232B3B),
    outline = Neu.Dark.outline,
    outlineVariant = Color(0xFF616D88),
    surfaceContainerLowest = Neu.Dark.recessed,
    surfaceContainerLow = Neu.Dark.surface,
    surfaceContainer = Color(0xFF1C2433),
    surfaceContainerHigh = Color(0xFF232B3B),
    surfaceContainerHighest = Color(0xFF2A3344),
)

private val Sections = listOf("Tugas", "Hari Ini", "Kalender", "Pengaturan", "Statistik")
private val SectionGlyphs = listOf(TazerGlyph.Tasks, TazerGlyph.Today, TazerGlyph.Calendar, TazerGlyph.Settings, TazerGlyph.Statistics)
private const val SettingsSection = 3
// Bottom bar since v2.0.0: Hari Ini, Tugas, Kalender, Statistik. Pengaturan opens from the gear at the top right.
private val TabOrder = listOf(1, 0, 2, 4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TazerApp(
    model: TazerViewModel, launch: (Intent) -> Unit, requestNotifications: () -> Unit, permissionRefresh: Int,
    scheduleRequest: Int = 0, onScheduleOpened: () -> Unit = {},
) {
    val state by model.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val themePreference = remember(context) { ThemePreference(context.applicationContext) }
    var theme by remember(themePreference) { mutableStateOf(themePreference.read()) }
    var accent by remember(themePreference) { mutableStateOf(themePreference.readAccent()) }
    val motionSettings = remember(themePreference) { TzMotionSettings(themePreference) }
    val reducedMotion = rememberReducedMotion()
    val dark = theme.isDark()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
        model.showMessage(null)
    }
    ThemeSystemBars(dark)
    MaterialTheme(colorScheme = remember(dark, accent) { tazerColorScheme(dark, accent) }) {
        val coursePalette = remember(state.courseColors, dark) { CoursePalette(state.courseColors, dark) }
        CompositionLocalProvider(LocalTazerDark provides dark, LocalTazerAccent provides accent, LocalCoursePalette provides coursePalette,
            LocalTzReducedMotion provides reducedMotion, LocalTzMotionSettings provides motionSettings) {
        val workspace = state.data
        when {
            state.recovery || state.uid == null -> Box(Modifier.fillMaxSize().neuCanvas(neu())) {
                Scaffold(containerColor = Color.Transparent, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
                    LoginScreen(model, state, launch, dark, toggleTheme = {
                        val selected = if (dark) TazerThemeMode.LIGHT else TazerThemeMode.DARK
                        themePreference.save(selected)
                        theme = selected
                        FocusWidget.refresh(context)
                    }, modifier = Modifier.padding(padding))
                }
            }
            workspace == null -> Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.semantics { contentDescription = "Memuat tugas" })
                }
            }
            else -> WorkspaceScreen(state, workspace, model, snackbar, launch, requestNotifications, permissionRefresh,
                theme, accent, scheduleRequest, onScheduleOpened, setAccent = { selected ->
                    themePreference.saveAccent(selected)
                    accent = selected
                    FocusWidget.refresh(context)
                }) { selected ->
                themePreference.save(selected)
                theme = selected
                FocusWidget.refresh(context)
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkspaceScreen(
    state: TazerState, workspace: Workspace, model: TazerViewModel, snackbar: SnackbarHostState,
    launch: (Intent) -> Unit, requestNotifications: () -> Unit, permissionRefresh: Int,
    theme: TazerThemeMode, accent: TazerAccent, scheduleRequest: Int, onScheduleOpened: () -> Unit,
    setAccent: (TazerAccent) -> Unit, setTheme: (TazerThemeMode) -> Unit,
) {
    // Hari Ini is the home tab since v2.0.0.
    var section by rememberSaveable(state.uid) { mutableIntStateOf(1) }
    var lastTab by rememberSaveable(state.uid) { mutableIntStateOf(1) }
    var addMenu by rememberSaveable(state.uid) { mutableStateOf(false) }
    val openSettings = { lastTab = section; section = SettingsSection }
    var taskEditorId by rememberSaveable(state.uid) { mutableStateOf<String?>(null) }
    var archivedTab by rememberSaveable(state.uid) { mutableStateOf(false) }
    var viewDay by rememberSaveable(state.uid) { mutableStateOf<String?>(null) }
    var deferDialog by rememberSaveable(state.uid) { mutableStateOf(false) }
    var permissionDialog by rememberSaveable(state.uid) { mutableStateOf(false) }
    // "events", "fixed" or "routines": full pages opened from the + menus (and edit actions).
    var page by rememberSaveable(state.uid) { mutableStateOf<String?>(null) }
    var pageEventId by rememberSaveable(state.uid) { mutableStateOf<String?>(null) }
    val sectionState = rememberSaveableStateHolder()
    val zone = ZoneId.of(workspace.profile.zoneId)
    val reducedMotion = tzReduced()
    val focusTarget = state.focusTarget
    val inFocus = focusTarget != null
    val focusedSession = workspace.sessions.firstOrNull { it.id == focusTarget?.id }
    val focusedTask = workspace.tasks.firstOrNull { it.id == focusedSession?.taskId }
    val activeSession = workspace.sessions.firstOrNull { it.state in ActiveFocusStates }
    val activeTitle = workspace.tasks.firstOrNull { it.id == activeSession?.taskId }?.title
    val onPage = page != null && !inFocus
    val editing = taskEditorId != null && !inFocus && !onPage
    val openEvents: (String?) -> Unit = { id -> pageEventId = id; page = "events" }
    val openRoutines: (String?) -> Unit = { id -> pageEventId = id; page = "routines" }
    val closePage = { page = null; pageEventId = null }
    val editedTask = workspace.tasks.firstOrNull { it.id == taskEditorId }
    val closeEditor = { taskEditorId = null }
    LaunchedEffect(scheduleRequest) {
        if (scheduleRequest != 0) {
            section = if (scheduleRequest == MainActivity.STATISTICS_REQUEST) 4 else 1
            taskEditorId = null
            viewDay = null
            deferDialog = false
            permissionDialog = false
            onScheduleOpened()
        }
    }
    BackHandler(enabled = addMenu) { addMenu = false }
    BackHandler(enabled = editing, onBack = closeEditor)
    BackHandler(enabled = onPage, onBack = closePage)
    BackHandler(enabled = inFocus, onBack = model::closeFocus)
    BackHandler(enabled = !inFocus && !editing && section != 0) { section = if (section == SettingsSection) lastTab else 0 }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(when {
                        inFocus -> "Timer fokus"
                        onPage -> when (page) {
                            "events" -> "Acara"
                            "routines" -> "Rutinitas"
                            else -> "Jadwal Tetap"
                        }
                        editing -> if (editedTask == null) "Tambah tugas" else "Edit tugas"
                        else -> Sections[section]
                    })
                },
                navigationIcon = {
                    if (editing || inFocus || onPage || section == SettingsSection) {
                        NeuFillIconButton(TazerGlyph.Back, "Kembali", Modifier.padding(start = 8.dp, end = 8.dp)) {
                            when {
                                inFocus -> model.closeFocus()
                                onPage -> closePage()
                                editing -> closeEditor()
                                else -> section = lastTab
                            }
                        }
                    }
                },
                actions = {
                    if (!inFocus && !editing && !onPage && section != SettingsSection) {
                        NeuFillIconButton(TazerGlyph.Gear, "Pengaturan", Modifier.padding(end = 12.dp), onClick = openSettings)
                    }
                },
            )
        },
        bottomBar = {
            if (!inFocus && !editing && !onPage) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (activeSession != null && activeTitle != null) {
                    FloatingTimerDeck(activeSession, activeTitle, model.focus) { model.openFocus(activeSession) }
                }
                // Floating raised bar; the active tab is an accent pill so state never relies on shadow alone.
                val neu = neu()
                val pillPosition = remember { androidx.compose.animation.core.Animatable(TabOrder.indexOf(section).coerceAtLeast(0).toFloat()) }
                val haptics = rememberTzHaptics()
                LaunchedEffect(section, reducedMotion) {
                    val target = TabOrder.indexOf(section)
                    if (target >= 0) pillPosition.animateTo(target.toFloat(), TzMotion.spatial(reducedMotion))
                }
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding().widthIn(max = 720.dp)
                        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp)
                        .neumorphicRaised(neu, 30.dp, fill = neu.surface)
                        .border(1.dp, neu.outline.copy(alpha = .35f), RoundedCornerShape(30.dp))
                        // Inner inset so the first and last tab pills never touch the bar's rounded edge.
                        .padding(horizontal = 10.dp)
                        // v2.2.0: one floating pill glides between the four tabs on the spatial spring.
                        .drawBehind {
                            val slot = size.width / TabOrder.size
                            val pillWidth = 64.dp.toPx()
                            val x = slot * pillPosition.value + (slot - pillWidth) / 2f
                            drawRoundRect(neu.fill, Offset(x, 12.dp.toPx()), Size(pillWidth, 32.dp.toPx()), CornerRadius(16.dp.toPx()))
                        },
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    TabOrder.forEach { index ->
                        NavigationBarItem(
                            selected = section == index,
                            onClick = { if (section != index) haptics.soft(); section = index; addMenu = false },
                            icon = { TazerIcon(SectionGlyphs[index]) },
                            label = { Text(Sections[index], maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent, selectedIconColor = neu.onFill,
                                selectedTextColor = neu.accent, unselectedIconColor = neu.muted, unselectedTextColor = neu.muted,
                            ),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // One + per tab, bottom-right above the bottom bar (and above the Floating Timer Deck, which lives in it).
            if (!inFocus && !editing && !onPage && (section == 0 || section == 1)) {
                val options = if (section == 1) listOf(
                    AddOption("Jadwal Rutinitas", TazerGlyph.Routine, "Gym, belajar, kebiasaan fleksibel") { openRoutines(null) },
                    AddOption("Acara", TazerGlyph.Calendar, "Acara tunggal / multi-hari") { openEvents(null) },
                    AddOption("Jadwal Tetap", TazerGlyph.Timeline, "Kuliah/kerja (Manual, .ics, .csv, .xlsx, Foto)") { page = "fixed" },
                ) else emptyList()
                AddFab(
                    expanded = addMenu, options = options, enabled = !state.busy,
                    description = if (section == 0) "Tambah tugas" else "Tambah ke jadwal",
                    toggle = { if (options.isEmpty()) taskEditorId = "" else addMenu = !addMenu },
                    close = { addMenu = false },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            if (addMenu) Box(Modifier.fillMaxSize().zIndex(1f).background(MaterialTheme.colorScheme.background.copy(alpha = .72f))
                .clickable(interactionSource = null, indication = null, onClickLabel = "Tutup menu tambah") { addMenu = false })
            Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                if (focusTarget != null) {
                    if (focusedSession != null && focusedTask != null) {
                        FocusScreen(focusedSession, focusedTask, focusTarget, zone, state, model) { deferDialog = true }
                    } else {
                        Text("Memuat sesi…", modifier = Modifier.padding(20.dp))
                    }
                } else if (onPage) {
                    when (page) {
                        "events" -> EventsPage(workspace, state, zone, model, pageEventId) { pageEventId = it }
                        "routines" -> RoutinesPage(workspace, state, model, pageEventId) { pageEventId = it }
                        else -> FixedSchedulesPage(workspace, state, zone, model)
                    }
                } else if (editing) {
                    TaskEditor(editedTask, zone, state.subscription?.tier, state.busy, model, categorySuggestions(state, workspace), closeEditor)
                } else AnimatedContent(
                    targetState = section,
                    transitionSpec = {
                        // Fade-through between tabs: a short out, then the new tab rises 8 dp while it fades in.
                        (fadeIn(TzMotion.effects(reducedMotion)) + slideInVertically(TzMotion.spatial(reducedMotion)) { if (reducedMotion) 0 else it / 40 }) togetherWith
                            fadeOut(if (reducedMotion) snap() else tween(90)) using SizeTransform(clip = false) { _, _ -> snap() }
                    },
                    label = "tab-content",
                ) { target -> Column(Modifier.fillMaxSize()) { when (target) {
                    0 -> TasksScreen(workspace, state, zone, archivedTab, { archivedTab = it }, model) {
                        taskEditorId = it.id
                    }
                    1 -> {
                        val today = viewDay?.let(java.time.LocalDate::parse) ?: localDate(state.now, zone)
                        // Day content slides the way the date strip moved (v2.2.0).
                        AnimatedContent(
                            targetState = today,
                            transitionSpec = {
                                val dir = if (targetState >= initialState) 1 else -1
                                (slideInHorizontally(TzMotion.spatial(reducedMotion)) { it * dir / 6 } + fadeIn(TzMotion.effects(reducedMotion))) togetherWith
                                    (slideOutHorizontally(TzMotion.spatial(reducedMotion)) { -it * dir / 6 } + fadeOut(TzMotion.effects(reducedMotion)))
                            },
                            label = "day-content",
                        ) { shownDay ->
                            TodayScreen(
                                workspace, state, zone, shownDay,
                                { viewDay = it.toString() }, model, model::openFocus, openRoutines, model.focus.focusSettings().preset,
                            )
                        }
                    }
                    2 -> sectionState.SaveableStateProvider("calendar") {
                        CalendarScreen(workspace, state, zone, model, openEvents) { date -> viewDay = date.toString(); section = 1 }
                    }
                    3 -> SettingsScreen(workspace, state, model, theme, setTheme, accent, setAccent, permissionRefresh, requestNotifications) {
                        permissionDialog = true
                    }
                    4 -> sectionState.SaveableStateProvider("statistics") { StatisticsScreen(workspace, state, zone, model) }
                } } }
            }
        }
    }
    if (deferDialog) DeferFocusDialog(zone, state.busy, model) { deferDialog = false }
    state.pendingPackage?.let { pack ->
        PackageReviewDialog(pack, zone, state.busy, onSave = { model.importPackage(pack, closeEditor) }, onDismiss = model::dismissPackage)
    }
    if (permissionDialog) FocusPermissionsDialog(model.focus, permissionRefresh, launch, requestNotifications,
        onPresetSaved = model::refreshPlan, close = { permissionDialog = false })
}

@Composable
private fun FloatingTimerDeck(session: WorkSession, title: String, runtime: FocusRuntime, open: () -> Unit) {
    val clock = focusClock(runtime, session)
    val overtime = session.isOvertime(clock)
    val paused = session.state == WorkSessionState.PAUSED
    val colors = MaterialTheme.colorScheme
    val fill = if (paused || overtime) colors.tertiaryContainer else colors.primaryContainer
    val neu = neu()
    Surface(
        onClick = open,
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            .neumorphicRaised(neu, 22.dp, fill = fill)
            .semantics { contentDescription = "Buka timer aktif" },
        shape = RoundedCornerShape(22.dp),
        color = fill,
        contentColor = if (paused || overtime) colors.onTertiaryContainer else colors.onPrimaryContainer,
        border = BorderStroke(1.dp, colors.outline),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TazerIcon(TazerGlyph.Timer)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(when {
                    paused -> "Dijeda"
                    overtime -> "Lembur"
                    else -> "Sedang fokus"
                }, style = MaterialTheme.typography.labelMedium)
            }
            Text(session.timerText(clock, overtime), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"))
            TazerIcon(TazerGlyph.Next)
        }
    }
}

@Composable
internal fun TimerIconButton(label: String, onClick: () -> Unit) {
    val neu = neu()
    OutlinedIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp).tzRaised(neu, 24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) { TazerIcon(TazerGlyph.Timer, label) }
}

internal enum class TazerGlyph { Tasks, Timeline, Calendar, Settings, Statistics, Timer, Previous, Next, Down, Edit, Delete, Check, Add, Camera, Image, Search, Share, CsvFile, ExcelFile,
    Moon, Sun, Mail, Lock, Eye, EyeOff, ArrowRight, Google, Gear, Back, FilterList, Refresh, Play, Today, Palette, Bell, Cloud, Info, Routine }

@Composable
internal fun TazerIcon(glyph: TazerGlyph, description: String? = null) {
    val ink = LocalContentColor.current
    // Spreadsheet green that keeps 3:1 against the Light and Dark canvases.
    val dark = LocalTazerDark.current
    val excel = if (dark) Color(0xFF5CC88A) else Color(0xFF1D6B40)
    val excelMark = if (dark) Color(0xFF0B2A18) else Color.White
    val accessibility = if (description == null) Modifier else Modifier.semantics { contentDescription = description }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(22.dp).then(accessibility)) {
        fun point(x: Float, y: Float) = Offset(size.width * x, size.height * y)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(ink, point(x1, y1), point(x2, y2), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        }
        when (glyph) {
            TazerGlyph.Palette -> {
                // Painter's palette: an open ring with three paint dots.
                drawArc(ink, 40f, 290f, false, point(.14f, .16f), Size(size.width * .72f, size.height * .68f),
                    style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
                listOf(.36f to .34f, .58f to .30f, .32f to .56f).forEach { (x, y) -> drawCircle(ink, 1.9.dp.toPx(), point(x, y)) }
                drawCircle(ink, 2.6.dp.toPx(), point(.64f, .62f), style = Stroke(1.6.dp.toPx()))
            }
            TazerGlyph.Bell -> {
                val w = size.width
                val h = size.height
                drawPath(Path().apply {
                    moveTo(w * .22f, h * .70f)
                    lineTo(w * .28f, h * .60f)
                    lineTo(w * .28f, h * .42f)
                    quadraticTo(w * .30f, h * .18f, w * .5f, h * .17f)
                    quadraticTo(w * .70f, h * .18f, w * .72f, h * .42f)
                    lineTo(w * .72f, h * .60f)
                    lineTo(w * .78f, h * .70f)
                    close()
                }, ink, style = Stroke(1.8.dp.toPx(), join = StrokeJoin.Round))
                line(.44f, .80f, .56f, .80f)
            }
            TazerGlyph.Cloud -> {
                val stroke = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)
                drawArc(ink, 90f, 180f, false, point(.12f, .44f), Size(size.width * .24f, size.height * .28f), style = stroke)
                drawArc(ink, 180f, 150f, false, point(.26f, .26f), Size(size.width * .34f, size.height * .36f), style = stroke)
                drawArc(ink, 230f, 220f, false, point(.50f, .34f), Size(size.width * .36f, size.height * .38f), style = stroke)
                line(.24f, .72f, .70f, .72f)
            }
            TazerGlyph.Info -> {
                drawCircle(ink, size.width * .36f, point(.5f, .5f), style = Stroke(1.8.dp.toPx()))
                drawCircle(ink, 1.5.dp.toPx(), point(.5f, .32f))
                line(.5f, .45f, .5f, .70f)
            }
            TazerGlyph.Routine -> {
                // Repeat arrows: two arcs chasing each other.
                val stroke = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)
                drawArc(ink, 200f, 140f, false, point(.18f, .18f), Size(size.width * .64f, size.height * .64f), style = stroke)
                drawArc(ink, 20f, 140f, false, point(.18f, .18f), Size(size.width * .64f, size.height * .64f), style = stroke)
                line(.78f, .36f, .80f, .50f)
                line(.80f, .50f, .67f, .45f)
                line(.22f, .64f, .20f, .50f)
                line(.20f, .50f, .33f, .55f)
            }
            TazerGlyph.Refresh -> {
                // Open circular arrow (↻) with its head at the top right.
                drawArc(ink, -60f, 290f, false, point(.20f, .20f), Size(size.width * .60f, size.height * .60f),
                    style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
                line(.70f, .14f, .74f, .30f)
                line(.74f, .30f, .58f, .32f)
            }
            TazerGlyph.Play -> {
                drawPath(Path().apply {
                    moveTo(size.width * .34f, size.height * .22f)
                    lineTo(size.width * .78f, size.height * .5f)
                    lineTo(size.width * .34f, size.height * .78f)
                    close()
                }, ink)
            }
            TazerGlyph.Today -> {
                drawRect(ink, point(.16f, .23f), Size(size.width * .68f, size.height * .58f), style = Stroke(1.8.dp.toPx()))
                line(.31f, .15f, .31f, .3f)
                line(.69f, .15f, .69f, .3f)
                drawCircle(ink, radius = 2.6.dp.toPx(), center = point(.5f, .58f))
            }
            TazerGlyph.Tasks, TazerGlyph.Timeline -> {
                if (glyph == TazerGlyph.Timeline) line(.22f, .23f, .22f, .77f)
                listOf(.28f, .5f, .72f).forEach { y ->
                    drawCircle(ink, radius = 1.05.dp.toPx(), center = point(.22f, y))
                    line(.34f, y, .82f, y)
                }
            }
            TazerGlyph.Calendar -> {
                drawRect(ink, point(.16f, .23f), Size(size.width * .68f, size.height * .58f), style = Stroke(1.8.dp.toPx()))
                line(.31f, .15f, .31f, .3f)
                line(.69f, .15f, .69f, .3f)
                line(.16f, .42f, .84f, .42f)
            }
            TazerGlyph.Statistics -> {
                line(.17f, .81f, .84f, .81f)
                line(.28f, .67f, .28f, .51f)
                line(.50f, .67f, .50f, .28f)
                line(.72f, .67f, .72f, .17f)
            }
            TazerGlyph.Settings -> {
                line(.15f, .29f, .85f, .29f)
                line(.15f, .5f, .85f, .5f)
                line(.15f, .71f, .85f, .71f)
                listOf(.36f to .29f, .66f to .5f, .46f to .71f).forEach { (x, y) ->
                    drawCircle(ink, radius = 2.6.dp.toPx(), center = point(x, y))
                }
            }
            TazerGlyph.Timer -> {
                drawCircle(ink, size.width * .31f, point(.5f, .57f), style = Stroke(1.8.dp.toPx()))
                line(.37f, .13f, .63f, .13f)
                line(.5f, .25f, .5f, .13f)
                line(.5f, .57f, .5f, .40f)
                line(.5f, .57f, .62f, .63f)
            }
            TazerGlyph.Previous -> { line(.6f, .24f, .34f, .5f); line(.34f, .5f, .6f, .76f) }
            TazerGlyph.Next -> { line(.4f, .24f, .66f, .5f); line(.66f, .5f, .4f, .76f) }
            TazerGlyph.Down -> { line(.24f, .37f, .5f, .63f); line(.5f, .63f, .76f, .37f) }
            TazerGlyph.Edit -> {
                val w = size.width
                val h = size.height
                drawPath(Path().apply {
                    moveTo(w * .10f, h * .90f)
                    lineTo(w * .15f, h * .65f)
                    lineTo(w * .61f, h * .19f)
                    lineTo(w * .81f, h * .39f)
                    lineTo(w * .35f, h * .85f)
                    close()
                    moveTo(w * .67f, h * .13f)
                    quadraticTo(w * .75f, h * .05f, w * .83f, h * .13f)
                    lineTo(w * .87f, h * .17f)
                    quadraticTo(w * .95f, h * .25f, w * .87f, h * .33f)
                    close()
                }, ink)
            }
            TazerGlyph.Delete -> {
                line(.20f, .30f, .80f, .30f)
                line(.39f, .19f, .61f, .19f)
                line(.28f, .30f, .32f, .81f)
                line(.32f, .81f, .68f, .81f)
                line(.68f, .81f, .72f, .30f)
                line(.43f, .43f, .44f, .68f)
                line(.57f, .43f, .56f, .68f)
            }
            TazerGlyph.Check -> { line(.20f, .51f, .42f, .72f); line(.42f, .72f, .80f, .29f) }
            TazerGlyph.Add -> { line(.22f, .5f, .78f, .5f); line(.5f, .22f, .5f, .78f) }
            TazerGlyph.Camera -> {
                drawRoundRect(ink, point(.12f, .30f), Size(size.width * .76f, size.height * .52f),
                    CornerRadius(3.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                line(.36f, .30f, .42f, .19f)
                line(.42f, .19f, .58f, .19f)
                line(.58f, .19f, .64f, .30f)
                drawCircle(ink, size.width * .14f, point(.5f, .56f), style = Stroke(1.8.dp.toPx()))
            }
            TazerGlyph.CsvFile -> {
                val w = size.width
                val h = size.height
                drawPath(Path().apply {
                    moveTo(w * .20f, h * .07f); lineTo(w * .62f, h * .07f); lineTo(w * .82f, h * .27f)
                    lineTo(w * .82f, h * .93f); lineTo(w * .20f, h * .93f); close()
                }, ink, style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
                line(.62f, .07f, .62f, .27f)
                line(.62f, .27f, .82f, .27f)
                // Comma-separated rows: two values per line split by a comma mark.
                listOf(.47f, .63f, .79f).forEach { y ->
                    line(.31f, y, .44f, y)
                    line(.51f, y - .02f, .49f, y + .05f)
                    line(.57f, y, .71f, y)
                }
            }
            TazerGlyph.ExcelFile -> {
                val stroke = Stroke(1.6.dp.toPx())
                drawRoundRect(excel, point(.34f, .12f), Size(size.width * .56f, size.height * .76f), CornerRadius(2.dp.toPx()), style = stroke)
                line(.62f, .12f, .62f, .88f)
                line(.34f, .37f, .90f, .37f)
                line(.34f, .62f, .90f, .62f)
                drawRoundRect(excel, point(.06f, .24f), Size(size.width * .46f, size.height * .52f), CornerRadius(2.5.dp.toPx()))
                drawLine(excelMark, point(.17f, .35f), point(.41f, .65f), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
                drawLine(excelMark, point(.41f, .35f), point(.17f, .65f), strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
            }
            TazerGlyph.Search -> {
                drawCircle(ink, size.width * .25f, point(.43f, .43f), style = Stroke(1.8.dp.toPx()))
                line(.61f, .61f, .82f, .82f)
            }
            TazerGlyph.Share -> {
                listOf(.72f to .22f, .28f to .5f, .72f to .78f).forEach { (x, y) ->
                    drawCircle(ink, size.width * .1f, point(x, y), style = Stroke(1.8.dp.toPx()))
                }
                line(.37f, .45f, .63f, .28f)
                line(.37f, .55f, .63f, .72f)
            }
            TazerGlyph.Gear -> {
                val center = point(.5f, .5f)
                for (step in 0 until 8) {
                    val angle = Math.toRadians(step * 45.0)
                    val c = Math.cos(angle).toFloat()
                    val sn = Math.sin(angle).toFloat()
                    drawLine(ink, point(.5f + c * .27f, .5f + sn * .27f), point(.5f + c * .42f, .5f + sn * .42f),
                        strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
                }
                // Solid ring with an open hub; no blend modes so it works on any fill.
                drawCircle(ink, size.width * .20f, center, style = Stroke(size.width * .14f))
            }
            TazerGlyph.Back -> {
                // Auto-mirrored: the arrow points to the start edge in both LTR and RTL.
                fun x(value: Float) = if (rtl) 1f - value else value
                line(x(.22f), .5f, x(.80f), .5f)
                line(x(.22f), .5f, x(.46f), .26f)
                line(x(.22f), .5f, x(.46f), .74f)
            }
            TazerGlyph.FilterList -> {
                line(.14f, .30f, .86f, .30f)
                line(.26f, .50f, .74f, .50f)
                line(.39f, .70f, .61f, .70f)
            }
            TazerGlyph.Moon -> {
                val crescent = Path.combine(
                    PathOperation.Difference,
                    Path().apply { addOval(Rect(point(.18f, .18f), Size(size.width * .64f, size.height * .64f))) },
                    Path().apply { addOval(Rect(point(.38f, .06f), Size(size.width * .58f, size.height * .58f))) },
                )
                drawPath(crescent, ink)
            }
            TazerGlyph.Sun -> {
                drawCircle(ink, size.width * .17f, point(.5f, .5f), style = Stroke(1.8.dp.toPx()))
                for (step in 0 until 8) {
                    val angle = Math.toRadians(step * 45.0)
                    val c = Math.cos(angle).toFloat()
                    val sn = Math.sin(angle).toFloat()
                    line(.5f + c * .30f, .5f + sn * .30f, .5f + c * .41f, .5f + sn * .41f)
                }
            }
            TazerGlyph.Mail -> {
                drawRoundRect(ink, point(.12f, .24f), Size(size.width * .76f, size.height * .54f),
                    CornerRadius(2.5.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                line(.16f, .30f, .5f, .55f)
                line(.5f, .55f, .84f, .30f)
            }
            TazerGlyph.Lock -> {
                drawRoundRect(ink, point(.20f, .44f), Size(size.width * .60f, size.height * .42f),
                    CornerRadius(3.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                drawArc(ink, 180f, 180f, false, point(.32f, .16f), Size(size.width * .36f, size.height * .40f),
                    style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
                line(.32f, .36f, .32f, .44f)
                line(.68f, .36f, .68f, .44f)
                line(.5f, .60f, .5f, .70f)
            }
            TazerGlyph.Eye, TazerGlyph.EyeOff -> {
                val w = size.width
                val h = size.height
                drawPath(Path().apply {
                    moveTo(w * .08f, h * .5f)
                    quadraticTo(w * .5f, h * .08f, w * .92f, h * .5f)
                    quadraticTo(w * .5f, h * .92f, w * .08f, h * .5f)
                    close()
                }, ink, style = Stroke(1.8.dp.toPx(), join = StrokeJoin.Round))
                drawCircle(ink, size.width * .12f, point(.5f, .5f), style = Stroke(1.8.dp.toPx()))
                if (glyph == TazerGlyph.EyeOff) line(.16f, .16f, .84f, .84f)
            }
            TazerGlyph.ArrowRight -> {
                line(.20f, .5f, .78f, .5f)
                line(.56f, .28f, .78f, .5f)
                line(.78f, .5f, .56f, .72f)
            }
            TazerGlyph.Google -> {
                // Four-colour "G" mark drawn as arcs; colours are fixed brand colours, not theme ink.
                val stroke = Stroke(size.width * .17f)
                val topLeft = point(.18f, .18f)
                val ring = Size(size.width * .64f, size.height * .64f)
                drawArc(Color(0xFFEA4335), 200f, 120f, false, topLeft, ring, style = stroke)
                drawArc(Color(0xFFFBBC05), 155f, 45f, false, topLeft, ring, style = stroke)
                drawArc(Color(0xFF34A853), 45f, 110f, false, topLeft, ring, style = stroke)
                drawArc(Color(0xFF4285F4), -5f, 50f, false, topLeft, ring, style = stroke)
                drawLine(Color(0xFF4285F4), point(.52f, .5f), point(.90f, .5f), strokeWidth = size.width * .17f)
            }
            TazerGlyph.Image -> {
                drawRoundRect(ink, point(.14f, .18f), Size(size.width * .72f, size.height * .64f),
                    CornerRadius(3.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                line(.20f, .74f, .42f, .50f)
                line(.42f, .50f, .58f, .66f)
                line(.58f, .66f, .67f, .57f)
                line(.67f, .57f, .80f, .70f)
                drawCircle(ink, radius = 1.6.dp.toPx(), center = point(.66f, .36f))
            }
        }
    }
}

internal val NumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

internal data class AddOption(val label: String, val glyph: TazerGlyph, val detail: String? = null, val open: () -> Unit)

/**
 * The floating + (v2.0.0): an accent squircle with a white glyph that turns into × while its menu is open. With
 * options it lifts a column of raised pills above itself; without options it opens the form directly.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun AddFab(
    expanded: Boolean, options: List<AddOption>, enabled: Boolean, description: String, toggle: () -> Unit, close: () -> Unit,
) {
    val neu = neu()
    val rotation by animateFloatAsState(if (expanded) 45f else 0f, TzMotion.spatial(tzReduced()), label = "fab-rotation")
    Column(Modifier.semantics { testTagsAsResourceId = true }, horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // One raised menu card that pops up above the +, headed TAMBAH JADWAL (v2.0.1).
        if (expanded && options.isNotEmpty()) NeuCard(Modifier.widthIn(max = 300.dp).testTag("add-menu"), radius = 20.dp) {
            Column(Modifier.padding(6.dp)) {
                Text("TAMBAH JADWAL", Modifier.padding(start = 10.dp, top = 6.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = androidx.compose.ui.unit.TextUnit(0.06f, androidx.compose.ui.unit.TextUnitType.Em)),
                    color = neu.muted)
                options.forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).heightIn(min = 56.dp)
                            .clickable(role = Role.Button) { close(); option.open() }
                            .semantics(mergeDescendants = true) { contentDescription = option.label }
                            .testTag("add-option-${option.label}")
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center) {
                            CompositionLocalProvider(LocalContentColor provides neu.accent) { TazerIcon(option.glyph) }
                        }
                        Column {
                            Text(option.label, style = MaterialTheme.typography.titleSmall, color = neu.ink)
                            option.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = neu.muted) }
                        }
                    }
                }
            }
        }
        NeuAccentSquircle(
            Modifier.clip(RoundedCornerShape(18.dp))
                .clickable(enabled = enabled, role = Role.Button, onClick = toggle)
                .semantics {
                    contentDescription = if (expanded) "Tutup menu tambah" else description
                    if (options.isNotEmpty()) stateDescription = if (expanded) "Terbuka" else "Tertutup"
                }
                .testTag("add-fab"),
        ) {
            Box(Modifier.rotate(rotation)) {
                CompositionLocalProvider(LocalContentColor provides neu.onFill) { TazerIcon(TazerGlyph.Add) }
            }
        }
    }
}
