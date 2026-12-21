import SwiftUI
import UniformTypeIdentifiers

private struct TodayRow: Identifiable {
    let id: String
    let layer: PlannerLayer
    let title: String
    let start: Int64
    let end: Int64
    let routine: PlacedRoutine?
    let session: WorkSessionItem?
    let category: String?
    let done: Bool
    let detail: String?
    let raised: Bool
    let started: Bool

    var raisable: Bool {
        !done && ((layer == .routine && routine?.pinned == false) || (layer == .task && session?.state == .pending))
    }
}

public struct TodayView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu

    @State private var showAddMenu = false
    @State private var showAddTask = false
    @State private var editingRoutine: RoutineItem? = nil
    @State private var showRoutineSheet = false
    @State private var showEventSheet = false
    @State private var showFixedSheet = false
    @State private var showRescheduleSheet = false
    @State private var showBufferSheet = false
    @State private var showDayControls = false
    @State private var showIcsImporter = false

    // 2-step Naikkan Jadwal Half-Sheet state
    @State private var raiseAnchorRowId: String? = nil
    @State private var raisePickedBlock: FlexibleBlock? = nil

    // Geser sheet state
    @State private var shiftTargetRow: TodayRow? = nil

    public init() {}

    private var day: CivilDate { appStore.selectedDay }
    private var today: CivilDate { appStore.today }
    private var zone: TimeZone { appStore.timeZone }
    private var buffer: Int { appStore.workspace.effectiveBuffer(for: appStore.selectedDay.epochDay) }
    private var adjustments: DayAdjustments { appStore.workspace.adjustments(for: day.epochDay) }

    private var dayStartMs: Int64 { day.startOfDayMs(timeZone: zone) }
    private var dayEndMs: Int64 { day.addingDays(1).startOfDayMs(timeZone: zone) }

    private var layers: DayLayers {
        DailyPlanner.dayLayers(
            day: day,
            rules: appStore.workspace.fixedSchedules.map(\.asRule),
            events: appStore.workspace.events.map(\.asSpec),
            routines: appStore.workspace.routines.map(\.asSpec),
            bufferMinutes: buffer,
            adjustments: adjustments,
            deferLow: appStore.workspace.dayModeParams(for: day.epochDay).deferLowRoutines
        )
    }

    private var rows: [TodayRow] {
        func rangeMs(_ startMin: Int, _ endMin: Int) -> (Int64, Int64) {
            let s = day.epochMs(atLocalMinute: startMin, timeZone: zone)
            let e = endMin >= 1440 ? dayEndMs : day.epochMs(atLocalMinute: endMin, timeZone: zone)
            return (s, e)
        }
        let taskMap = Dictionary(uniqueKeysWithValues: appStore.workspace.tasks.map { ($0.id, $0) })
        var list: [TodayRow] = []

        for (rule, block) in layers.fixed {
            let (s, e) = rangeMs(block.start, block.end)
            list.append(TodayRow(
                id: "fixed-\(rule.id)", layer: .fixed, title: rule.label, start: s, end: e,
                routine: nil, session: nil, category: nil, done: false, detail: nil, raised: false, started: false
            ))
        }
        for (ev, block) in layers.events {
            let (s, e) = rangeMs(block.start, block.end)
            list.append(TodayRow(
                id: "event-\(ev.id)", layer: .event, title: ev.title, start: s, end: e,
                routine: nil, session: nil, category: nil, done: false, detail: nil, raised: false, started: false
            ))
        }
        if let urgent = layers.urgent {
            let (s, e) = rangeMs(urgent.start, urgent.end)
            list.append(TodayRow(
                id: "urgent", layer: .urgent, title: "Urusan mendadak", start: s, end: e,
                routine: nil, session: nil, category: nil, done: false, detail: nil, raised: false, started: false
            ))
        }
        for placed in layers.routines.placed {
            let (s, e) = rangeMs(placed.block.start, placed.block.end)
            let detail: String? = placed.displaced
                ? "Jam \(formatMinuteClock(placed.routine.fixedStartMinute ?? 0)) bentrok, digeser"
                : nil
            list.append(TodayRow(
                id: "routine-\(placed.routine.id)", layer: .routine, title: placed.routine.title, start: s, end: e,
                routine: placed, session: nil, category: placed.routine.category,
                done: adjustments.doneRoutines.contains(placed.routine.id),
                detail: detail, raised: placed.raised,
                started: adjustments.startedRoutines.contains(placed.routine.id)
            ))
        }
        for session in appStore.workspace.sessions where
            (session.state == .pending || session.state.isActiveFocus) &&
            ((session.plannedStartAt < dayEndMs && session.plannedEndAt > dayStartMs) || (session.state.isActiveFocus && day == today)) {
            guard let task = taskMap[session.taskId] else { continue }
            let start = session.startedAt ?? session.plannedStartAt
            let end = session.segmentDeadlineAt ?? session.plannedEndAt
            let subs = appStore.workspace.subtasks.filter { $0.taskId == task.id }
            let detail: String? = subs.isEmpty ? nil : "\(subs.filter(\.completed).count)/\(subs.count) sub-tugas selesai"
            list.append(TodayRow(
                id: "work-\(session.id)", layer: .task, title: task.title, start: start, end: end,
                routine: nil, session: session, category: task.course, done: false, detail: detail,
                raised: adjustments.raisedTasks[task.id] != nil, started: session.state.isActiveFocus
            ))
        }

        return list.sorted { a, b in
            if a.start != b.start { return a.start < b.start }
            if a.layer.rawValue != b.layer.rawValue { return a.layer.rawValue < b.layer.rawValue }
            return a.id < b.id
        }
    }

    private func minuteOf(_ epochMs: Int64) -> Int {
        min(max(Int((epochMs - dayStartMs) / 60_000), 0), 1440)
    }

    private var flexiblePairs: [(FlexibleBlock, TodayRow)] {
        var seen = Set<String>()
        var out: [(FlexibleBlock, TodayRow)] = []
        for row in rows where row.raisable {
            let dur = max(1, minuteOf(row.end) - minuteOf(row.start))
            let block: FlexibleBlock
            if let r = row.routine {
                block = FlexibleBlock(id: r.routine.id, routine: true, startMinute: minuteOf(row.start), durationMinutes: dur)
            } else if let s = row.session {
                block = FlexibleBlock(id: s.taskId, routine: false, startMinute: minuteOf(row.start), durationMinutes: dur)
            } else {
                continue
            }
            if seen.insert(block.uniqueKey).inserted {
                out.append((block, row))
            }
        }
        return out
    }

    private func previousMaxEnds(for list: [TodayRow]) -> [Int64] {
        var acc = Int64.min
        return list.map { row in
            acc = max(acc, row.end)
            return acc
        }
    }

    private func raiseOffer(at index: Int, in list: [TodayRow], prevEnds: [Int64]) -> (slot: FreeSlot, candidates: [FlexibleBlock])? {
        guard index > 0 else { return nil }
        let earliest = TimelineGaps.earliestMinute(day: day, today: today, nowMinute: appStore.nowMinute)
        return TimelineGaps.offer(
            gapStart: minuteOf(prevEnds[index - 1]),
            gapEnd: minuteOf(list[index].start),
            bufferMinutes: buffer,
            earliestMinute: earliest,
            blocks: flexiblePairs.map(\.0)
        )
    }

    public var body: some View {
        let currentRows = rows
        let prevEnds = previousMaxEnds(for: currentRows)

        ZStack(alignment: .bottomTrailing) {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    // Date title + summary + Atur Ulang button
                    HStack(alignment: .center, spacing: 12) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(todayTitle(day, today: today))
                                .font(.headline.weight(.bold))
                                .foregroundColor(neu.ink)
                                .accessibilityIdentifier("today-title")
                            DayCaption(day: day, blocks: currentRows.count, buffer: buffer) { showDayControls = true }
                        }
                        Spacer()
                        DayControlPill(
                            showReschedule: day == today,
                            active: dayControlActive(appStore, day: day, today: today),
                            reschedule: { showRescheduleSheet = true },
                            open: { showDayControls = true }
                        )
                    }

                    // Horizontal Date Strip
                    DateSpinnerStrip(selectedDay: $appStore.selectedDay, today: today)

                    DayStatusRail(day: day, today: today)

                    // v2.2.1: no day cross-slide; the page stays put while the date changes.
                    VStack(alignment: .leading, spacing: 12) {
                    // Focus Rhythm banner
                    HStack(spacing: 6) {
                        Image(systemName: "flame.fill")
                            .font(.caption)
                            .foregroundColor(neu.accent)
                        Text("Fokus: \(appStore.workspace.focusPreset.workMinutes) mnt · istirahat \(appStore.workspace.focusPreset.breakMinutes) mnt")
                            .font(.caption.weight(.medium))
                            .foregroundColor(neu.muted)
                        Spacer()
                    }

                    if adjustments.light || adjustments.urgent != nil {
                        HStack {
                            Text(adjustments.light
                                 ? "Mode Hari Ringan aktif"
                                 : "Urusan mendadak sampai \(formatMinuteClock(adjustments.urgent?.end ?? 0))")
                                .font(.caption.weight(.medium))
                                .foregroundColor(neu.muted)
                            Spacer()
                            if day == today {
                                Button("Susun ulang") { appStore.rescheduleAuto() }
                                    .font(.caption.weight(.bold))
                                    .foregroundColor(neu.accent)
                            }
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    }

                    if !appStore.risks.isEmpty {
                        HStack(spacing: 8) {
                            Image(systemName: "exclamationmark.triangle.fill")
                                .foregroundColor(neu.error)
                            Text("Risiko lewat deadline pada \(appStore.risks.count) tugas. Periksa tab Tugas.")
                                .font(.caption.weight(.semibold))
                                .foregroundColor(neu.error)
                        }
                        .padding(10)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.errorContainer))
                    }

                    if !layers.allDayEvents.isEmpty {
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(layers.allDayEvents, id: \.id) { ev in
                                    let evStyle = neu.layerColors(.event)
                                    Text("Seharian · \(ev.title)")
                                        .font(.caption.weight(.semibold))
                                        .foregroundColor(evStyle.ink)
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 5)
                                        .background(Capsule().fill(evStyle.fill))
                                }
                            }
                        }
                    }

                    // Timeline Header
                    HStack {
                        Text("Jam")
                            .font(.caption.weight(.semibold))
                            .foregroundColor(neu.muted)
                            .frame(width: 58, alignment: .leading)
                        Text("Jadwal")
                            .font(.caption.weight(.semibold))
                            .foregroundColor(neu.muted)
                        Spacer()
                    }
                    .padding(.top, 4)

                    if currentRows.isEmpty {
                        NeuCard {
                            VStack(spacing: 8) {
                                Image(systemName: "calendar.badge.plus")
                                    .font(.title2)
                                    .foregroundColor(neu.accent)
                                Text("Belum ada blok pada tanggal ini.")
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundColor(neu.ink)
                                Text("Ketuk tombol + di kanan bawah untuk menambahkan tugas, rutinitas, acara, atau jadwal tetap.")
                                    .font(.caption)
                                    .foregroundColor(neu.muted)
                                    .multilineTextAlignment(.center)
                            }
                            .frame(maxWidth: .infinity)
                        }
                    } else {
                        ForEach(Array(currentRows.enumerated()), id: \.element.id) { index, row in
                            if index > 0 {
                                let prevEnd = prevEnds[index - 1]
                                let gapMin = Int((row.start - prevEnd) / 60_000)
                                let prevRow = currentRows[index - 1]
                                let jeda = (prevRow.layer == .task && row.layer == .task)
                                    ? max(buffer, appStore.workspace.focusPreset.breakMinutes)
                                    : buffer
                                let canRestore = row.raised && gapMin >= 0

                                if !canRestore && TimelineGaps.kind(gapMinutes: gapMin, jedaMinutes: jeda) == .free {
                                    let free = TimelineGaps.freeMinutes(gapMinutes: gapMin, jedaMinutes: jeda)
                                    let left = TimelineGaps.remaining(
                                        gapStart: minuteOf(prevEnd),
                                        gapEnd: minuteOf(row.start),
                                        bufferMinutes: buffer,
                                        nowMinute: day == today ? appStore.nowMinute : nil
                                    )
                                    let offer = raiseOffer(at: index, in: currentRows, prevEnds: prevEnds)
                                    FreeTimeGapCard(
                                        freeMinutes: free,
                                        remainingMinutes: left,
                                        fromMs: prevEnd,
                                        untilMs: row.start,
                                        nextTitle: row.title,
                                        timeZone: zone,
                                        raisable: offer != nil
                                    ) {
                                        raiseAnchorRowId = row.id
                                        raisePickedBlock = nil
                                    }
                                } else {
                                    JedaGapRow(
                                        gapMinutes: gapMin,
                                        fromMs: prevEnd,
                                        untilMs: row.start,
                                        timeZone: zone,
                                        canRestore: canRestore,
                                        onRestore: {
                                            appStore.restoreRaised(
                                                epochDay: day.epochDay,
                                                routineIds: row.routine.map { Set([$0.routine.id]) } ?? [],
                                                taskIds: row.session.map { Set([$0.taskId]) } ?? []
                                            )
                                        },
                                        onEditBuffer: { showBufferSheet = true }
                                    )
                                }
                            }

                            let isOverflow = row.raised && currentRows.dropFirst(index + 1).contains {
                                $0.start < row.end && $0.end > row.start
                            }
                            TimelineBlockCard(
                                row: row,
                                timeZone: zone,
                                isToday: day == today,
                                isOverflow: isOverflow,
                                courseColors: appStore.workspace.courseColors,
                                onStartFocus: {
                                    if let s = row.session { appStore.startFocusSession(sessionId: s.id) }
                                },
                                onStartRoutine: {
                                    if let r = row.routine {
                                        appStore.markRoutineStarted(epochDay: day.epochDay, routineId: r.routine.id)
                                    }
                                },
                                onToggleRoutineDone: {
                                    if let r = row.routine {
                                        appStore.toggleRoutineDone(epochDay: day.epochDay, routineId: r.routine.id)
                                    }
                                },
                                onEditRoutine: {
                                    if let r = row.routine,
                                       let full = appStore.workspace.routines.first(where: { $0.id == r.routine.id }) {
                                        editingRoutine = full
                                        showRoutineSheet = true
                                    }
                                },
                                onShift: { shiftTargetRow = row }
                            )
                        }
                    }

                    if !layers.routines.unplaced.isEmpty || !layers.routines.deferred.isEmpty {
                        NeuCard {
                            VStack(alignment: .leading, spacing: 8) {
                                if !layers.routines.unplaced.isEmpty {
                                    Text("Tidak muat hari ini")
                                        .font(.subheadline.weight(.bold))
                                        .foregroundColor(neu.ink)
                                    ForEach(layers.routines.unplaced, id: \.id) { rt in
                                        HStack {
                                            Text("\(rt.title) · \(rt.durationMinutes) mnt")
                                                .font(.caption)
                                                .foregroundColor(neu.ink)
                                            Spacer()
                                            if day == today {
                                                Button("Pindah ke besok") {
                                                    appStore.shiftRoutine(epochDay: day.epochDay, routineId: rt.id, afterMinute: 1440, toTomorrow: true)
                                                }
                                                .font(.caption.weight(.semibold))
                                                .foregroundColor(neu.accent)
                                            }
                                        }
                                    }
                                }
                                if !layers.routines.deferred.isEmpty {
                                    Text("Dipindah ke besok (Mode Hari Ringan)")
                                        .font(.subheadline.weight(.bold))
                                        .foregroundColor(neu.ink)
                                    Text(layers.routines.deferred.map(\.title).joined(separator: ", "))
                                        .font(.caption)
                                        .foregroundColor(neu.muted)
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                
                    }
                }
                .padding(.horizontal, 18)
                .padding(.top, 4)
                .padding(.bottom, 150)
                // v2.2.1: switching day never animates the page (innermost, so it wins); only same-day reorders do.
                .animation(nil, value: day.epochDay)
                .tzAnimation(TzMotion.spatial, value: currentRows.map { "\($0.id)@\($0.start)" })
                .tzAnimation(TzMotion.spatial, value: appStore.busyUndo != nil)
            }
            // v2.2.2: no horizontal swipe changes the day; only tapping a date does.

            // Scrim when FAB menu is open
            if showAddMenu {
                neu.canvas.opacity(0.76)
                    .ignoresSafeArea()
                    .onTapGesture { TzMotion.with(TzMotion.spatial) { showAddMenu = false } }
            }

            // Single FAB `+` bottom-right above floating tab bar (and above timer deck if active)
            VStack(alignment: .trailing, spacing: 10) {
                if showAddMenu {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("TAMBAH JADWAL")
                            .font(.caption2.weight(.bold))
                            .foregroundColor(neu.muted)
                            .padding(.horizontal, 6)

                        AddMenuRow(icon: "checkmark.circle.fill", title: "Tugas Fleksibel", subtitle: "Dijadwalkan otomatis ke slot kosong") {
                            showAddMenu = false; showAddTask = true
                        }
                        AddMenuRow(icon: "repeat.circle.fill", title: "Jadwal Rutinitas", subtitle: "Kebiasaan harian otomatis / jam terkunci") {
                            showAddMenu = false; editingRoutine = nil; showRoutineSheet = true
                        }
                        AddMenuRow(icon: "calendar.badge.clock", title: "Acara", subtitle: "Rapat, janji temu, atau agenda seharian") {
                            showAddMenu = false; showEventSheet = true
                        }
                        AddMenuRow(icon: "lock.fill", title: "Jadwal Tetap", subtitle: "Kuliah, jam kerja, atau blok mingguan") {
                            showAddMenu = false; showFixedSheet = true
                        }
                        AddMenuRow(icon: "square.and.arrow.down.fill", title: "Impor Cepat (.ics)", subtitle: "Impor kalender & jadwal mingguan") {
                            showAddMenu = false; showIcsImporter = true
                        }
                    }
                    .padding(14)
                    .frame(width: 280)
                    .background(
                        RoundedRectangle(cornerRadius: 20, style: .continuous)
                            .fill(neu.surface)
                            .shadow(color: neu.shade, radius: 12, x: 0, y: 6)
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 20, style: .continuous)
                            .stroke(neu.outline.opacity(0.5), lineWidth: 1)
                    )
                    .transition(.scale(scale: 0.9, anchor: .bottomTrailing).combined(with: .opacity))
                }

                Button {
                    TzMotion.with(TzMotion.spatial) {
                        showAddMenu.toggle()
                    }
                } label: {
                    Image(systemName: "plus")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundColor(neu.onFill)
                        .rotationEffect(.degrees(showAddMenu ? 45 : 0))
                        .frame(width: 56, height: 56)
                        .background(
                            RoundedRectangle(cornerRadius: 18, style: .continuous)
                                .fill(neu.fill)
                                .shadow(color: neu.shade.opacity(0.9), radius: 8, x: 2, y: 4)
                        )
                }
                .buttonStyle(TzPressStyle())
                .accessibilityLabel(showAddMenu ? "Tutup menu tambah jadwal" : "Tambah jadwal")
                .accessibilityIdentifier("fab-today-add")
            }
            .padding(.trailing, 18)
            .padding(.bottom, appStore.activeFocusSession != nil ? 156 : 88)
        }
        // 2-Step Naikkan Jadwal Half-Sheet
        .sheet(isPresented: Binding(
            get: {
                guard let anchor = raiseAnchorRowId,
                      let idx = currentRows.firstIndex(where: { $0.id == anchor }) else { return false }
                return raiseOffer(at: idx, in: currentRows, prevEnds: prevEnds) != nil
            },
            set: { if !$0 { raiseAnchorRowId = nil; raisePickedBlock = nil } }
        )) {
            if let anchor = raiseAnchorRowId,
               let idx = currentRows.firstIndex(where: { $0.id == anchor }),
               let offer = raiseOffer(at: idx, in: currentRows, prevEnds: prevEnds) {
                let choices: [(FlexibleBlock, TodayRow)] = offer.candidates.compactMap { cand in
                    flexiblePairs.first { $0.0 == cand }
                }
                RaiseTwoStepSheet(
                    day: day,
                    isToday: day == today,
                    slot: offer.slot,
                    choices: choices,
                    allRows: currentRows,
                    dayStartMs: dayStartMs,
                    bufferMinutes: buffer,
                    timeZone: zone,
                    picked: $raisePickedBlock,
                    onConfirm: { block in
                        appStore.raiseSchedule(epochDay: day.epochDay, plan: TimelineGaps.place(slot: offer.slot, block: block))
                        raiseAnchorRowId = nil
                        raisePickedBlock = nil
                    },
                    onClose: {
                        raiseAnchorRowId = nil
                        raisePickedBlock = nil
                    }
                )
                .environment(\.neu, neu)
                .presentationDetents([.medium, .large])
                .presentationDragIndicator(.visible)
            }
        }
        .sheet(isPresented: $showAddTask) {
            TaskFormSheet(editingTask: nil)
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(isPresented: $showRoutineSheet) {
            RoutineFormSheet(editingRoutine: editingRoutine)
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(isPresented: $showEventSheet) {
            EventFormSheet(editingEvent: nil, initialDay: day)
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(isPresented: $showFixedSheet) {
            FixedSchedulesSheet()
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(isPresented: $showRescheduleSheet) {
            RescheduleSheet()
                .environmentObject(appStore)
                .environment(\.neu, neu)
                .presentationDetents([.medium, .large])
        }
        .sheet(isPresented: $showDayControls) {
            AturHariSheet(day: day, today: today)
                .environmentObject(appStore)
                .environment(\.neu, neu)
                .presentationDetents([.medium, .large])
        }
        .sheet(isPresented: $showBufferSheet) {
            BufferEditorSheet()
                .environmentObject(appStore)
                .environment(\.neu, neu)
                .presentationDetents([.medium])
        }
        .confirmationDialog(
            "Geser \(shiftTargetRow?.title ?? "jadwal")",
            isPresented: Binding(get: { shiftTargetRow != nil }, set: { if !$0 { shiftTargetRow = nil } }),
            titleVisibility: .visible
        ) {
            Button("Ke slot berikutnya hari ini") {
                if let r = shiftTargetRow {
                    if let rt = r.routine {
                        appStore.shiftRoutine(epochDay: day.epochDay, routineId: rt.routine.id, afterMinute: rt.block.end, toTomorrow: false)
                    } else if let s = r.session {
                        appStore.shiftTask(epochDay: day.epochDay, taskId: s.taskId, afterEpochMs: r.end, toTomorrow: false)
                    }
                }
                shiftTargetRow = nil
            }
            Button("Pindah ke besok") {
                if let r = shiftTargetRow {
                    if let rt = r.routine {
                        appStore.shiftRoutine(epochDay: day.epochDay, routineId: rt.routine.id, afterMinute: 1440, toTomorrow: true)
                    } else if let s = r.session {
                        appStore.shiftTask(epochDay: day.epochDay, taskId: s.taskId, afterEpochMs: r.end, toTomorrow: true)
                    }
                }
                shiftTargetRow = nil
            }
            Button("Batal", role: .cancel) { shiftTargetRow = nil }
        }
        .fileImporter(
            isPresented: $showIcsImporter,
            allowedContentTypes: [UTType(filenameExtension: "ics") ?? .plainText, .plainText],
            allowsMultipleSelection: false
        ) { result in
            if case .success(let urls) = result, let url = urls.first {
                let accessed = url.startAccessingSecurityScopedResource()
                defer { if accessed { url.stopAccessingSecurityScopedResource() } }
                if let text = try? String(contentsOf: url, encoding: .utf8) {
                    _ = appStore.importICS(text)
                }
            }
        }
    }
}

// MARK: - Hari Ini Subcomponents

/// v2.2.3: the day whose cell is nearest the strip's viewport centre, or nil before the first layout. Display only.
public func visibleCenterDay(centers: [Int64: CGFloat], viewportWidth: CGFloat) -> CivilDate? {
    guard viewportWidth > 0 else { return nil }
    let mid = viewportWidth / 2
    return centers.min { (abs($0.value - mid), $0.key) < (abs($1.value - mid), $1.key) }.map { CivilDate(epochDay: $0.key) }
}

/// The strip's month label no longer names the active day's year, so the title does outside the current one.
public func todayTitle(_ day: CivilDate, today: CivilDate) -> String {
    day.year == today.year ? formattedIndonesianDate(day) : "\(formattedIndonesianDate(day)) \(day.year)"
}

private struct StripCentersKey: PreferenceKey {
    static let defaultValue: [Int64: CGFloat] = [:]
    static func reduce(value: inout [Int64: CGFloat], nextValue: () -> [Int64: CGFloat]) {
        value.merge(nextValue()) { _, new in new }
    }
}

/// Click-to-select strip (v2.2.2): scrolling only browses. Its month label follows the centred day (v2.2.3), and the
/// active day changes only through a tapped date, Hari Ini or the Kalender tab, each of which recentres the strip.
private struct DateSpinnerStrip: View {
    @Environment(\.neu) private var neu
    @Binding var selectedDay: CivilDate
    let today: CivilDate
    @Namespace private var pillSpace
    /// Middle of the browsable range; it only moves when a day near or past the range's end is picked.
    @State private var anchor: Int64
    /// Month at the strip's centre while browsing; nil shows the active day's month.
    @State private var visibleMonth: YearMonth?
    @State private var viewportWidth: CGFloat = 0
    /// False until the strip first sits on the active day, so the label never flashes the range's far end.
    @State private var settled = false

    private static let dayShort = ["", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]
    /// Ten years each way; the lazy stack only builds the visible cells.
    private static let span: Int64 = 3_660

    init(selectedDay: Binding<CivilDate>, today: CivilDate) {
        _selectedDay = selectedDay
        self.today = today
        _anchor = State(initialValue: selectedDay.wrappedValue.epochDay)
    }

    var body: some View {
        ScrollViewReader { proxy in
            VStack(alignment: .leading, spacing: 8) {
                HStack(spacing: 8) {
                    Text(formattedMonthYear(visibleMonth ?? YearMonth(date: selectedDay)))
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(neu.ink)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                        .animation(nil, value: visibleMonth)
                        .accessibilityIdentifier("strip-month-label")
                    Spacer(minLength: 8)
                    NeuOutlineButton("Hari Ini") {
                        if selectedDay == today { recentre(proxy, on: today) } else { selectedDay = today }
                    }
                    .fixedSize()
                    .accessibilityIdentifier("strip-today")
                }
                strip(proxy)
            }
            .onChange(of: selectedDay) { day in
                if abs(day.epochDay - anchor) > Self.span - 60 {
                    anchor = day.epochDay // Rebuilds the scroll view, which centres itself on appear.
                    visibleMonth = nil
                    settled = false
                } else {
                    recentre(proxy, on: day)
                }
            }
        }
    }

    private func strip(_ proxy: ScrollViewProxy) -> some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(spacing: 8) {
                ForEach((anchor - Self.span)...(anchor + Self.span), id: \.self) { epoch in
                    cell(CivilDate(epochDay: epoch))
                        .background(GeometryReader { geo in
                            Color.clear.preference(
                                key: StripCentersKey.self,
                                value: [epoch: geo.frame(in: .named("date-strip")).midX]
                            )
                        })
                }
            }
            .padding(.vertical, 2)
            .tzAnimation(TzMotion.spatial, value: selectedDay)
        }
        .frame(height: 60)
        .coordinateSpace(name: "date-strip")
        .background(GeometryReader { geo in
            Color.clear
                .onAppear { viewportWidth = geo.size.width }
                .onChange(of: geo.size.width) { viewportWidth = $0 }
        })
        .onPreferenceChange(StripCentersKey.self) { showMonth(centers: $0) }
        .task {
            // A lazy stack may ignore scrollTo before its first layout (CI only covers the newest iOS), so make sure it lands.
            for _ in 0..<20 where !settled {
                proxy.scrollTo(selectedDay.epochDay, anchor: .center)
                try? await Task.sleep(nanoseconds: 30_000_000)
            }
            settled = true
        }
        .id("strip-\(anchor)") // Never a bare epoch day: scrollTo would match the scroll view instead of a cell.
    }

    /// Display only: updates the label's month and never touches `selectedDay`.
    private func showMonth(centers: [Int64: CGFloat]) {
        guard let day = visibleCenterDay(centers: centers, viewportWidth: viewportWidth) else { return }
        if !settled {
            guard day == selectedDay else { return }
            settled = true
        }
        let month = YearMonth(date: day)
        if month != visibleMonth { visibleMonth = month }
    }

    /// Glides when the cell is close, jumps when it is far, so months in between never flash by.
    private func recentre(_ proxy: ScrollViewProxy, on day: CivilDate) {
        let shown = visibleMonth ?? YearMonth(date: day)
        let near = abs(shown.atDay(15).epochDay - day.epochDay) <= 20
        withAnimation(near ? TzMotion.animation(TzMotion.spatialSlow) : nil) {
            proxy.scrollTo(day.epochDay, anchor: .center)
        }
    }

    @ViewBuilder
    private func cell(_ d: CivilDate) -> some View {
        let isSelected = d == selectedDay
        let isToday = d == today
        Button {
            if d != selectedDay { TzHaptics.soft() }
            TzMotion.with(TzMotion.spatial) { selectedDay = d }
        } label: {
            VStack(spacing: 3) {
                Text(Self.dayShort[d.isoDayOfWeek])
                    .font(.caption2.weight(.semibold))
                    .foregroundColor(isSelected ? neu.onFill.opacity(0.9) : neu.muted)
                Text("\(d.day)")
                    .font(.subheadline.weight(.bold).monospacedDigit())
                    .foregroundColor(isSelected ? neu.onFill : neu.ink)
            }
            .frame(width: 48, height: 56)
            .background(
                // v2.2.0: one pill glides to the chosen day. It sits above the plain surface (v2.2.3), or the chosen
                // day's light label would vanish on it.
                Group {
                    if isSelected {
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .fill(neu.fill)
                            .matchedGeometryEffect(id: "date-pill", in: pillSpace)
                    }
                }
            )
            .background(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .fill(neu.surface)
            )
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(isSelected ? neu.fill : (isToday ? neu.accent : neu.outline.opacity(0.45)), lineWidth: isToday && !isSelected ? 1.5 : 1)
            )
        }
        .buttonStyle(TzPressStyle())
        .accessibilityLabel("\(formattedIndonesianDate(d)) \(d.year)\(isToday ? ", hari ini" : "")")
        .accessibilityAddTraits(isSelected ? .isSelected : [])
        .accessibilityIdentifier("strip-day-\(d.epochDay)")
    }
}

private struct JedaGapRow: View {
    @Environment(\.neu) private var neu
    let gapMinutes: Int
    let fromMs: Int64
    let untilMs: Int64
    let timeZone: TimeZone
    let canRestore: Bool
    let onRestore: () -> Void
    let onEditBuffer: () -> Void

    var body: some View {
        let label = gapMinutes < 0 ? "Bertumpuk" : (canRestore ? "Jeda aman \(gapMinutes) mnt" : "Jeda \(gapMinutes) mnt")
        HStack(spacing: 10) {
            VStack(alignment: .leading, spacing: 1) {
                if gapMinutes > 0 {
                    Text(formatEpochClock(fromMs, timeZone: timeZone))
                    Text(formatEpochClock(untilMs, timeZone: timeZone))
                }
            }
            .font(.caption2.monospacedDigit())
            .foregroundColor(neu.muted)
            .frame(width: 48, alignment: .leading)

            HStack {
                Text(label)
                    .font(.caption.weight(.semibold))
                    .foregroundColor(gapMinutes < 0 ? neu.error : neu.muted)
                Spacer()
                if canRestore {
                    Button("Kembalikan", action: onRestore)
                        .font(.caption.weight(.bold))
                        .foregroundColor(neu.accent)
                        .accessibilityIdentifier("btn-kembalikan")
                } else {
                    Button("Ubah", action: onEditBuffer)
                        .font(.caption.weight(.bold))
                        .foregroundColor(neu.accent)
                }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(neu.recessed))
            .overlay(RoundedRectangle(cornerRadius: 12, style: .continuous).stroke(neu.outline.opacity(0.4), lineWidth: 1))
        }
    }
}

private struct FreeTimeGapCard: View {
    @Environment(\.neu) private var neu
    let freeMinutes: Int
    let remainingMinutes: Int?
    let fromMs: Int64
    let untilMs: Int64
    let nextTitle: String
    let timeZone: TimeZone
    let raisable: Bool
    let onRaise: () -> Void

    var body: some View {
        let title = "Waktu luang \(TimelineGaps.format(freeMinutes))"
        let subtitle = "\(remainingMinutes != nil ? "Sisa \(remainingMinutes!)" : "Efektif \(freeMinutes)") mnt · sebelum \(nextTitle) \(formatEpochClock(untilMs, timeZone: timeZone))"

        HStack(alignment: .center, spacing: 10) {
            VStack(alignment: .leading, spacing: 1) {
                Text(formatEpochClock(fromMs, timeZone: timeZone))
                Text(formatEpochClock(untilMs, timeZone: timeZone))
            }
            .font(.caption2.monospacedDigit())
            .foregroundColor(neu.muted)
            .frame(width: 48, alignment: .leading)

            VStack(alignment: .leading, spacing: 8) {
                VStack(alignment: .leading, spacing: 3) {
                    Text(title)
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(neu.accent)
                    Text(subtitle)
                        .font(.caption)
                        .foregroundColor(neu.muted)
                        .fixedSize(horizontal: false, vertical: true)
                }
                if raisable {
                    NeuPrimaryButton("↑ Naikkan jadwal?", compact: true, action: onRaise)
                        .accessibilityIdentifier("btn-naikkan-jadwal")
                }
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 11)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(neu.primaryContainer.opacity(neu.isDark ? 0.52 : 0.72))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .stroke(neu.accent, style: StrokeStyle(lineWidth: 1.3, dash: [6, 4]))
            )
        }
    }
}

private struct TimelineBlockCard: View {
    @Environment(\.neu) private var neu
    let row: TodayRow
    let timeZone: TimeZone
    let isToday: Bool
    let isOverflow: Bool
    let courseColors: [String: Int]
    let onStartFocus: () -> Void
    let onStartRoutine: () -> Void
    let onToggleRoutineDone: () -> Void
    let onEditRoutine: () -> Void
    let onShift: () -> Void

    var body: some View {
        let style = neu.layerColors(row.layer)
        let durationMin = max(1, Int((row.end - row.start) / 60_000))

        HStack(alignment: .top, spacing: 10) {
            VStack(alignment: .leading, spacing: 2) {
                Text(formatEpochClock(row.start, timeZone: timeZone))
                    .font(.caption.weight(.bold).monospacedDigit())
                    .foregroundColor(neu.ink)
                Text(formatEpochClock(row.end, timeZone: timeZone))
                    .font(.caption2.monospacedDigit())
                    .foregroundColor(neu.muted)
            }
            .frame(width: 48, alignment: .leading)
            .padding(.top, 12)

            NeuCard(cornerRadius: 18, padding: 14) {
                VStack(alignment: .leading, spacing: 8) {
                    // Tags row (layer, category, Dinaikkan ↑, ⚠ Melebihi slot)
                    HStack(spacing: 6) {
                        Text(row.layer.label)
                            .font(.caption2.weight(.bold))
                            .foregroundColor(style.ink)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 4)
                            .background(RoundedRectangle(cornerRadius: 7, style: .continuous).fill(style.fill))

                        if let cat = row.category, !cat.isEmpty {
                            CourseChip(cat, overrides: courseColors)
                        }

                        Spacer()

                        Text("\(durationMin) mnt")
                            .font(.caption2.weight(.semibold).monospacedDigit())
                            .foregroundColor(neu.muted)
                    }

                    if row.raised || isOverflow {
                        HStack(spacing: 6) {
                            if row.raised {
                                Text("Dinaikkan ↑")
                                    .font(.caption2.weight(.bold))
                                    .foregroundColor(neu.onPrimaryContainer)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 3)
                                    .background(RoundedRectangle(cornerRadius: 7).fill(neu.primaryContainer))
                                    .overlay(RoundedRectangle(cornerRadius: 7).stroke(neu.accent.opacity(0.6), lineWidth: 1))
                            }
                            if isOverflow {
                                FitBadgeView("⚠ Melebihi slot", over: true)
                            }
                        }
                    }

                    Text(row.title)
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(row.done ? neu.muted : neu.ink)
                        .strikethrough(row.done)

                    if let detail = row.detail {
                        Text(detail)
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }

                    // Actions for flexible layers (Routine & Task)
                    if row.layer == .routine {
                        HStack(spacing: 8) {
                            if isToday && !row.done && !row.started {
                                NeuPrimaryButton("Mulai", systemImage: "play.fill", compact: true, action: onStartRoutine)
                            }
                            Button(action: onToggleRoutineDone) {
                                Label(row.done ? "Batal Selesai" : "Selesai", systemImage: row.done ? "arrow.uturn.backward" : "checkmark")
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(neu.accent)
                            }
                            .buttonStyle(TzPressStyle())
                            Spacer()
                            Button("Geser", action: onShift)
                                .font(.caption.weight(.semibold))
                                .foregroundColor(neu.muted)
                            Button(action: onEditRoutine) {
                                Image(systemName: "pencil")
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(neu.muted)
                            }
                            .buttonStyle(TzPressStyle())
                        }
                        .padding(.top, 2)
                    } else if row.layer == .task, let session = row.session {
                        HStack(spacing: 8) {
                            NeuPrimaryButton(
                                session.state.isActiveFocus ? "Buka Timer" : "Fokus",
                                systemImage: "timer",
                                compact: true,
                                action: onStartFocus
                            )
                            if session.state == .pending {
                                Button("Geser", action: onShift)
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(neu.muted)
                            }
                            Spacer()
                        }
                        .padding(.top, 2)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }
}

private struct AddMenuRow: View {
    @Environment(\.neu) private var neu
    let icon: String
    let title: String
    let subtitle: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: icon)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(neu.accent)
                    .frame(width: 36, height: 36)
                    .background(RoundedRectangle(cornerRadius: 11, style: .continuous).fill(neu.primaryContainer))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)
                    Text(subtitle)
                        .font(.caption2)
                        .foregroundColor(neu.muted)
                        .lineLimit(1)
                }
                Spacer()
            }
            .padding(.vertical, 4)
        }
        .buttonStyle(TzPressStyle())
    }
}

// MARK: - 2-Step Naikkan Jadwal Half-Sheet (v2.0.2 + v2.0.3)

private struct RaiseTwoStepSheet: View {
    @Environment(\.neu) private var neu
    let day: CivilDate
    let isToday: Bool
    let slot: FreeSlot
    let choices: [(FlexibleBlock, TodayRow)]
    let allRows: [TodayRow]
    let dayStartMs: Int64
    let bufferMinutes: Int
    let timeZone: TimeZone
    @Binding var picked: FlexibleBlock?
    let onConfirm: (FlexibleBlock) -> Void
    let onClose: () -> Void

    var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                // v2.2.0: step 1 -> step 2 is one shared horizontal slide on the spatial spring.
                ZStack(alignment: .top) {
                    if let block = picked, let pair = choices.first(where: { $0.0 == block }) {
                        stepTwoConfirm(block: block, row: pair.1)
                            .transition(.asymmetric(
                                insertion: .move(edge: .trailing).combined(with: .opacity),
                                removal: .move(edge: .trailing).combined(with: .opacity)))
                    } else {
                        stepOnePicker
                            .transition(.asymmetric(
                                insertion: .move(edge: .leading).combined(with: .opacity),
                                removal: .move(edge: .leading).combined(with: .opacity)))
                    }
                }
                .tzAnimation(TzMotion.spatial, value: picked != nil)
            }
        }
    }

    private var stepOnePicker: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Naikkan Jadwal")
                .font(.title3.weight(.bold))
                .foregroundColor(neu.ink)
                .accessibilityIdentifier("raise-step1-title")

            Text("Pilih jadwal \(isToday ? "hari ini" : "tanggal ini") (\(formattedShortDate(day))) untuk mengisi waktu luang \(formatMinuteClock(slot.target)) – \(formatMinuteClock(slot.gapEnd)) (\(slot.usable) menit):")
                .font(.subheadline)
                .foregroundColor(neu.muted)

            ForEach(Array(choices.enumerated()), id: \.element.0.uniqueKey) { idx, pair in
                let (block, row) = pair
                let over = TimelineGaps.overBy(slot: slot, durationMinutes: block.durationMinutes) > 0
                let label = TimelineGaps.fitLabel(slot: slot, durationMinutes: block.durationMinutes)
                let kind = block.routine ? "Rutinitas" : "Tugas"

                Button {
                    TzMotion.with(TzMotion.spatial) { picked = block }
                } label: {
                    HStack(spacing: 10) {
                        VStack(alignment: .leading, spacing: 3) {
                            Text(row.title)
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                                .multilineTextAlignment(.leading)
                            Text([kind, row.category].compactMap { $0 }.filter { !$0.isEmpty }.joined(separator: " · "))
                                .font(.caption)
                                .foregroundColor(neu.muted)
                            Text("\(block.durationMinutes) mnt · asal \(formatEpochClock(row.start, timeZone: timeZone))")
                                .font(.caption2.monospacedDigit())
                                .foregroundColor(neu.muted)
                        }
                        Spacer()
                        FitBadgeView(label, over: over)
                    }
                    .padding(14)
                    .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(neu.surface))
                    .overlay(RoundedRectangle(cornerRadius: 14, style: .continuous).stroke(neu.outline.opacity(0.55), lineWidth: 1))
                }
                .buttonStyle(TzPressStyle())
                .accessibilityIdentifier("raise-candidate-\(idx)")
            }

            NeuOutlineButton("Tutup", fullWidth: true, action: onClose)
                .padding(.top, 4)
        }
        .padding(20)
    }

    private func stepTwoConfirm(block: FlexibleBlock, row: TodayRow) -> some View {
        let over = TimelineGaps.overBy(slot: slot, durationMinutes: block.durationMinutes)
        let newEnd = min(1440, slot.target + block.durationMinutes)
        let nextBlock = allRows.first { $0.start >= dayStartMs + Int64(slot.gapEnd) * 60_000 && $0.id != row.id }
        let warn = neu.fitColors(over: over > 0)

        return VStack(alignment: .leading, spacing: 14) {
            Text("Ingin menaikkan jadwal?")
                .font(.title3.weight(.bold))
                .foregroundColor(neu.ink)
                .accessibilityIdentifier("raise-step2-title")

            NeuCard(cornerRadius: 16, padding: 14) {
                VStack(alignment: .leading, spacing: 6) {
                    Text(row.title)
                        .font(.headline.weight(.bold))
                        .foregroundColor(neu.ink)
                    HStack(spacing: 6) {
                        Image(systemName: "calendar")
                            .font(.caption)
                            .foregroundColor(neu.accent)
                        Text(formattedLongDate(day))
                            .font(.caption.weight(.medium))
                            .foregroundColor(neu.muted)
                    }
                    HStack(spacing: 6) {
                        Image(systemName: "clock")
                            .font(.caption)
                            .foregroundColor(neu.accent)
                        Text("\(formatMinuteClock(slot.target)) – \(formatMinuteClock(newEnd)) (\(block.durationMinutes) menit)")
                            .font(.subheadline.weight(.semibold).monospacedDigit())
                            .foregroundColor(neu.ink)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }

            // Perlu Diperhatikan box
            VStack(alignment: .leading, spacing: 6) {
                HStack(spacing: 6) {
                    Image(systemName: over > 0 ? "exclamationmark.triangle.fill" : "checkmark.shield.fill")
                        .foregroundColor(warn.text)
                    Text("Perlu Diperhatikan")
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(warn.text)
                }
                if over > 0 {
                    let nextText = nextBlock.map { "\($0.title) (\(formatEpochClock($0.start, timeZone: timeZone)))" } ?? "blok berikutnya"
                    Text("Durasi melebihi waktu luang sebesar +\(over) menit dan akan bersinggungan dengan \(nextText). Jadwal Tetap dan Acara tidak akan digeser.")
                        .font(.caption)
                        .foregroundColor(warn.text)
                } else {
                    Text("Jadwal ini muat rapi di slot waktu luang tanpa menggeser Jadwal Tetap atau Acara (jeda aman \(bufferMinutes) mnt tetap terjaga). Kamu bisa mengembalikannya kapan saja lewat Kembalikan.")
                        .font(.caption)
                        .foregroundColor(warn.text)
                }
            }
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(warn.fill))
            .overlay(RoundedRectangle(cornerRadius: 14, style: .continuous).stroke(warn.border, lineWidth: 1))

            // 50/50 Tidak (outlined) & Ya (solid)
            HStack(spacing: 12) {
                NeuOutlineButton("Tidak", fullWidth: true) {
                    TzMotion.with(TzMotion.spatial) { picked = nil }
                }
                .accessibilityIdentifier("raise-btn-no")

                NeuPrimaryButton("Ya", fullWidth: true) {
                    onConfirm(block)
                }
                .accessibilityIdentifier("raise-btn-yes")
            }
            .padding(.top, 4)
        }
        .padding(20)
    }
}

// MARK: - Focus Timer Sheet

public struct FocusTimerSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let session: WorkSessionItem

    @State private var showExtendOptions = false
    @State private var customExtra = "20"

    public var body: some View {
        let task = appStore.workspace.tasks.first(where: { $0.id == session.taskId })
        let remMs = appStore.remainingMs(for: session)
        let isOver = remMs < 0 || session.state == .overtime
        let absSec = abs(Int(remMs / 1000))
        let clock = String(format: "%@%02d:%02d", isOver ? "+" : "", absSec / 60, absSec % 60)

        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(spacing: 18) {
                    HStack {
                        Text("Timer Fokus")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                    }

                    NeuCard(cornerRadius: 26, borderColor: isOver ? neu.error : nil, padding: 24) {
                        VStack(spacing: 12) {
                            if let course = task?.course {
                                CourseChip(course, overrides: appStore.workspace.courseColors)
                            }
                            Text(task?.title ?? "Sesi Fokus")
                                .font(.title3.weight(.bold))
                                .foregroundColor(neu.ink)
                                .multilineTextAlignment(.center)

                            ZStack {
                                TzProgressRing(
                                    fraction: isOver ? 1 : TzMotion.ringFraction(remainingMs: Double(remMs), totalMs: Double(session.plannedMinutes) * 60_000),
                                    color: isOver ? neu.error : neu.accent
                                )
                                Text(clock)
                                    .font(.system(size: 56, weight: .bold, design: .rounded).monospacedDigit())
                                    .foregroundColor(isOver ? neu.error : neu.accent)
                                    .contentTransition(.numericText(countsDown: true))
                                    .tzAnimation(TzMotion.effects, value: clock)
                                    .minimumScaleFactor(0.6)
                                    .lineLimit(1)
                                    .padding(.horizontal, 28)
                            }
                            .frame(width: 236, height: 236)
                            .tzBreathing(active: (session.state == .running || session.state == .extended) && !isOver)

                            Text(statusLabel(session.state, isOver: isOver))
                                .font(.caption.weight(.semibold))
                                .foregroundColor(isOver ? neu.error : neu.muted)
                        }
                        .frame(maxWidth: .infinity)
                    }

                    // Primary controls
                    HStack(spacing: 12) {
                        if session.state == .paused {
                            NeuPrimaryButton("Lanjutkan", systemImage: "play.fill", fullWidth: true) {
                                appStore.resumeFocusSession(sessionId: session.id)
                            }
                        } else if session.state == .pending {
                            NeuPrimaryButton("Mulai Sesi", systemImage: "play.fill", fullWidth: true) {
                                appStore.startFocusSession(sessionId: session.id)
                            }
                        } else {
                            NeuOutlineButton("Jeda", systemImage: "pause.fill", fullWidth: true) {
                                appStore.pauseFocusSession(sessionId: session.id)
                            }
                        }

                        NeuPrimaryButton("Sudah Selesai", systemImage: "checkmark.circle.fill", fullWidth: true) {
                            TzHaptics.success()
                            if let tid = task?.id {
                                appStore.markTaskDone(id: tid)
                            }
                            dismiss()
                        }
                    }

                    NeuOutlineButton("Belum Selesai / Perpanjang", systemImage: "plus.circle", fullWidth: true) {
                        TzMotion.with(TzMotion.spatial) { showExtendOptions.toggle() }
                    }

                    if showExtendOptions {
                        NeuCard(cornerRadius: 18, padding: 14) {
                            VStack(alignment: .leading, spacing: 10) {
                                Text("Perkirakan sisa waktu dari sekarang:")
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(neu.muted)
                                HStack(spacing: 8) {
                                    ForEach([15, 30, 60], id: \.self) { m in
                                        NeuPrimaryButton("+\(m) mnt", compact: true) {
                                            appStore.extendFocusSession(sessionId: session.id, extraMinutes: m)
                                            showExtendOptions = false
                                        }
                                    }
                                }
                                HStack(spacing: 8) {
                                    TextField("Menit kustom", text: $customExtra)
                                        .keyboardType(.numberPad)
                                        .padding(10)
                                        .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                                    NeuPrimaryButton("Pakai", compact: true) {
                                        if let v = Int(customExtra), v > 0 {
                                            appStore.extendFocusSession(sessionId: session.id, extraMinutes: v)
                                            showExtendOptions = false
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NeuOutlineButton("Hentikan Sesi (Simpan Progres)", fullWidth: true, destructive: true) {
                        appStore.stopFocusSession(sessionId: session.id)
                        dismiss()
                    }

                    // Checklist subtasks for focused task
                    if let tid = task?.id {
                        let subs = appStore.workspace.subtasks.filter { $0.taskId == tid }.sorted { $0.position < $1.position }
                        if !subs.isEmpty {
                            NeuCard {
                                VStack(alignment: .leading, spacing: 8) {
                                    Text("Sub-tugas")
                                        .font(.subheadline.weight(.bold))
                                        .foregroundColor(neu.ink)
                                    ForEach(subs) { st in
                                        TzSubtaskRow(title: st.title, completed: st.completed) {
                                            appStore.toggleSubtask(id: st.id)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                .padding(20)
            }
        }
    }

    private func statusLabel(_ state: WorkSessionState, isOver: Bool) -> String {
        if state == .paused { return "Timer dijeda · waktu jeda tidak dihitung" }
        if isOver { return "Melewati target waktu · bel selesai telah dibunyikan" }
        if state == .extended { return "Perpanjangan fokus sedang berjalan" }
        return "Tetap fokus hingga bel selesai berbunyi"
    }
}

// MARK: - Date Format Helpers (Indonesian)

public func formattedIndonesianDate(_ d: CivilDate) -> String {
    let days = ["", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"]
    let months = ["", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember"]
    return "\(days[d.isoDayOfWeek]), \(d.day) \(months[d.month])"
}

public func formattedShortDate(_ d: CivilDate) -> String {
    let months = ["", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"]
    return "\(d.day) \(months[d.month])"
}

public func formattedLongDate(_ d: CivilDate) -> String {
    let months = ["", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember"]
    return String(format: "%02d %@ %04d", d.day, months[d.month], d.year)
}

public func formattedMonthYear(_ ym: YearMonth) -> String {
    let months = ["", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember"]
    return "\(months[ym.month]) \(ym.year)"
}
