import SwiftUI

public struct CalendarView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu

    @State private var viewMode: CalendarViewMode = .month
    @State private var shownMonth: YearMonth = YearMonth(date: CivilDate(year: 2026, month: 12, day: 1))
    @State private var initializedMonth = false
    @State private var showEventSheet = false
    @State private var editingEvent: CalendarEventItem? = nil
    @State private var showFixedSheet = false

    private let weekdayHeaders = ["Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"]

    public init() {}

    private func buildMonthEntries(for ym: YearMonth) -> [AgendaEntry] {
        var entries: [AgendaEntry] = []
        let rules = appStore.workspace.fixedSchedules.map(\.asRule)
        let events = appStore.workspace.events.map(\.asSpec)
        let routines = appStore.workspace.routines.map(\.asSpec)
        let taskMap = Dictionary(uniqueKeysWithValues: appStore.workspace.tasks.map { ($0.id, $0) })

        for d in 1...ym.lengthOfMonth {
            let date = ym.atDay(d)
            let layers = DailyPlanner.dayLayers(
                day: date,
                rules: rules,
                events: events,
                routines: routines,
                bufferMinutes: appStore.workspace.effectiveBuffer(for: date.epochDay),
                adjustments: appStore.workspace.adjustments(for: date.epochDay),
                deferLow: appStore.workspace.dayModeParams(for: date.epochDay).deferLowRoutines
            )
            for (r, b) in layers.fixed {
                entries.append(AgendaEntry(key: "fx-\(r.id)-\(d)", date: date, kind: .fixed, title: r.label, startMinute: b.start, endMinute: b.end))
            }
            for (e, b) in layers.events {
                entries.append(AgendaEntry(key: "ev-\(e.id)-\(d)", date: date, kind: .event, title: e.title, startMinute: b.start, endMinute: b.end))
            }
            for e in layers.allDayEvents {
                entries.append(AgendaEntry(key: "ev-all-\(e.id)-\(d)", date: date, kind: .event, title: e.title, startMinute: nil, endMinute: nil))
            }
            for p in layers.routines.placed {
                entries.append(AgendaEntry(key: "rt-\(p.routine.id)-\(d)", date: date, kind: .routine, title: p.routine.title, startMinute: p.block.start, endMinute: p.block.end, detail: p.routine.category))
            }
        }

        for s in appStore.workspace.sessions where s.state == .pending || s.state.isActiveFocus {
            let date = CivilDate.from(epochMs: s.plannedStartAt, timeZone: appStore.timeZone)
            guard YearMonth(date: date) == ym, let task = taskMap[s.taskId] else { continue }
            let startMin = CivilDate.localMinute(epochMs: s.plannedStartAt, timeZone: appStore.timeZone)
            let endMin = min(1440, startMin + s.plannedMinutes)
            entries.append(AgendaEntry(key: "ws-\(s.id)", date: date, kind: .task, title: task.title, startMinute: startMin, endMinute: endMin, detail: task.course))
        }

        return CalendarMonth.monthAgenda(month: ym, entries: entries)
    }

    public var body: some View {
        let activeMonth = initializedMonth ? shownMonth : YearMonth(date: appStore.selectedDay)
        let monthEntries = buildMonthEntries(for: activeMonth)
        let entriesByDay = Dictionary(grouping: monthEntries, by: \.date)
        let selectedEntries = entriesByDay[appStore.selectedDay] ?? []

        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                // Control Card (Month header, Hari Ini, Legend, Bulan | Agenda switcher)
                NeuCard(cornerRadius: 20, padding: 14) {
                    VStack(spacing: 12) {
                        HStack {
                            NeuIconAction(systemImage: "chevron.left", label: "Bulan sebelumnya") {
                                shownMonth = activeMonth.addingMonths(-1)
                                initializedMonth = true
                            }
                            Spacer()
                            Text(formattedMonthYear(activeMonth))
                                .font(.headline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Spacer()
                            NeuIconAction(systemImage: "chevron.right", label: "Bulan berikutnya") {
                                shownMonth = activeMonth.addingMonths(1)
                                initializedMonth = true
                            }
                            NeuPrimaryButton("Hari Ini", compact: true) {
                                appStore.selectedDay = appStore.today
                                shownMonth = YearMonth(date: appStore.today)
                                initializedMonth = true
                            }
                        }

                        // Legend dots
                        HStack(spacing: 14) {
                            ForEach(AgendaKind.allCases, id: \.self) { kind in
                                HStack(spacing: 5) {
                                    Circle()
                                        .fill(neu.agendaDotColor(kind))
                                        .frame(width: 8, height: 8)
                                    Text(kind.legend)
                                        .font(.caption2.weight(.semibold))
                                        .foregroundColor(neu.muted)
                                }
                            }
                            Spacer()
                        }

                        NeuSegmented(
                            options: CalendarViewMode.allCases.map(\.rawValue),
                            selected: viewMode == .month ? 0 : 1
                        ) { idx in
                            viewMode = idx == 0 ? .month : .agenda
                        }
                    }
                }

                // Quick manage Acara & Jadwal Tetap bar
                HStack(spacing: 10) {
                    NeuOutlineButton("Tambah Acara", systemImage: "calendar.badge.plus", fullWidth: true) {
                        editingEvent = nil
                        showEventSheet = true
                    }
                    NeuOutlineButton("Jadwal Tetap", systemImage: "lock.fill", fullWidth: true) {
                        showFixedSheet = true
                    }
                }

                if viewMode == .month {
                    // Sunday-first square month grid
                    NeuCard(cornerRadius: 20, padding: 12) {
                        VStack(spacing: 8) {
                            HStack(spacing: 4) {
                                ForEach(Array(weekdayHeaders.enumerated()), id: \.offset) { idx, label in
                                    Text(label)
                                        .font(.caption2.weight(.bold))
                                        .foregroundColor(idx == 0 ? neu.error : neu.muted)
                                        .frame(maxWidth: .infinity)
                                }
                            }

                            let cells = CalendarMonth.cells(month: activeMonth)
                            let columns = Array(repeating: GridItem(.flexible(), spacing: 4), count: 7)
                            LazyVGrid(columns: columns, spacing: 6) {
                                ForEach(Array(cells.enumerated()), id: \.offset) { _, cell in
                                    if let date = cell {
                                        let isSelected = date == appStore.selectedDay
                                        let isToday = date == appStore.today
                                        let kinds = CalendarMonth.dots(kinds: (entriesByDay[date] ?? []).map(\.kind))

                                        Button {
                                            appStore.selectedDay = date
                                        } label: {
                                            VStack(spacing: 4) {
                                                Text("\(date.day)")
                                                    .font(.subheadline.weight(isSelected || isToday ? .bold : .medium).monospacedDigit())
                                                    .foregroundColor(isSelected ? neu.onFill : (date.isoDayOfWeek == 7 ? neu.error : neu.ink))
                                                HStack(spacing: 3) {
                                                    ForEach(kinds, id: \.self) { k in
                                                        Circle()
                                                            .fill(isSelected ? .white : neu.agendaDotColor(k))
                                                            .frame(width: 5, height: 5)
                                                    }
                                                }
                                                .frame(height: 6)
                                            }
                                            .frame(maxWidth: .infinity)
                                            .frame(height: 46)
                                            .background(
                                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                                    .fill(isSelected ? neu.fill : neu.recessed.opacity(0.5))
                                            )
                                            .overlay(
                                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                                    .stroke(isToday && !isSelected ? neu.accent : neu.outline.opacity(0.3), lineWidth: isToday && !isSelected ? 1.5 : 1)
                                            )
                                        }
                                        .buttonStyle(.plain)
                                        .accessibilityIdentifier("calendar-day-\(date.epochDay)")
                                    } else {
                                        Color.clear.frame(height: 46)
                                    }
                                }
                            }
                        }
                    }

                    // Selected date agenda panel
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("Agenda \(formattedIndonesianDate(appStore.selectedDay))")
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Spacer()
                            Button("Buka Hari Ini") {
                                appStore.selectedTab = .today
                            }
                            .font(.caption.weight(.bold))
                            .foregroundColor(neu.accent)
                        }

                        if selectedEntries.isEmpty {
                            NeuCard(padding: 14) {
                                Text("Belum ada jadwal pada tanggal ini. Tambah dari tombol + di Hari Ini atau Tambah Acara di atas.")
                                    .font(.caption)
                                    .foregroundColor(neu.muted)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                            }
                        } else {
                            ForEach(selectedEntries) { entry in
                                AgendaRowCard(entry: entry)
                            }
                        }
                    }
                } else {
                    // Full Month Agenda mode
                    if monthEntries.isEmpty {
                        NeuCard {
                            Text("Belum ada agenda pada \(formattedMonthYear(activeMonth)).")
                                .font(.subheadline)
                                .foregroundColor(neu.muted)
                                .frame(maxWidth: .infinity)
                        }
                    } else {
                        ForEach(monthEntries) { entry in
                            AgendaRowCard(entry: entry, showDate: true)
                                .onTapGesture {
                                    appStore.selectedDay = entry.date
                                    appStore.selectedTab = .today
                                }
                        }
                    }
                }
            }
            .padding(.horizontal, 18)
            .padding(.top, 4)
            .padding(.bottom, 130)
        }
        .onAppear {
            if !initializedMonth {
                shownMonth = YearMonth(date: appStore.selectedDay)
                initializedMonth = true
            }
        }
        .sheet(isPresented: $showEventSheet) {
            EventFormSheet(editingEvent: editingEvent, initialDay: appStore.selectedDay)
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(isPresented: $showFixedSheet) {
            FixedSchedulesSheet()
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
    }
}

private struct AgendaRowCard: View {
    @Environment(\.neu) private var neu
    let entry: AgendaEntry
    var showDate: Bool = false

    var body: some View {
        NeuCard(cornerRadius: 16, padding: 12) {
            HStack(spacing: 10) {
                Circle()
                    .fill(neu.agendaDotColor(entry.kind))
                    .frame(width: 10, height: 10)
                VStack(alignment: .leading, spacing: 2) {
                    Text(entry.title)
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)
                    HStack(spacing: 6) {
                        if showDate {
                            Text(formattedShortDate(entry.date))
                                .font(.caption2.weight(.bold))
                                .foregroundColor(neu.accent)
                        }
                        Text(CalendarMonth.timeLabel(entry))
                            .font(.caption.monospacedDigit())
                            .foregroundColor(neu.muted)
                    }
                }
                Spacer()
                Text(entry.kind.legend)
                    .font(.caption2.weight(.bold))
                    .foregroundColor(neu.muted)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(Capsule().fill(neu.recessed))
            }
        }
    }
}
