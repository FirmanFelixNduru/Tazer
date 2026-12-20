import SwiftUI

public struct TasksView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu

    @State private var showDoneTab = false
    @State private var query = TaskQuery()
    @State private var showFilterSheet = false
    @State private var showAddSheet = false
    @State private var editingTask: TaskItem? = nil
    @State private var detailTask: TaskItem? = nil
    @State private var reopenTarget: TaskItem? = nil
    @State private var reopenMinutesText = "45"

    public init() {}

    private var activeTasks: [TaskItem] {
        let open = appStore.workspace.tasks.filter { $0.status != .done }
        let subCounts = Dictionary(grouping: appStore.workspace.subtasks.filter { !$0.completed }, by: \.taskId).mapValues(\.count)
        let rankedIds = Scheduler.rank(
            open.map { SchedulingTask(id: $0.id, deadlineAt: $0.deadlineAt, createdAt: $0.createdAt, remainingMinutes: $0.remainingMinutes, difficultyScore: $0.difficultyScore, openSubtasks: subCounts[$0.id] ?? 0) },
            now: appStore.nowMs
        ).map(\.id)
        let orderMap = Dictionary(uniqueKeysWithValues: rankedIds.enumerated().map { ($0.element, $0.offset) })
        let ordered = open.sorted { (orderMap[$0.id] ?? Int.max) < (orderMap[$1.id] ?? Int.max) }
        return applyQuery(ordered, subCounts: subCounts)
    }

    private var doneTasks: [TaskItem] {
        let done = appStore.workspace.tasks
            .filter { $0.status == .done }
            .sorted { a, b in
                let da = a.completedAt ?? 0
                let db = b.completedAt ?? 0
                if da != db { return da > db }
                return a.id < b.id
            }
        let subCounts = Dictionary(grouping: appStore.workspace.subtasks.filter { !$0.completed }, by: \.taskId).mapValues(\.count)
        return applyQuery(done, subCounts: subCounts)
    }

    private func applyQuery(_ list: [TaskItem], subCounts: [String: Int]) -> [TaskItem] {
        let filtered = list.filter { task in
            TaskSearch.matches(query: query, task: task, openSubtasks: subCounts[task.id] ?? 0, now: appStore.nowMs, timeZone: appStore.timeZone)
        }
        switch query.sort {
        case .priority: return filtered
        case .deadline: return filtered.sorted { $0.deadlineAt < $1.deadlineAt }
        case .difficulty: return filtered.sorted { $0.difficultyScore > $1.difficultyScore }
        case .shortest: return filtered.sorted {
            let m1 = $0.status == .done ? $0.initialEstimatedMinutes : $0.remainingMinutes
            let m2 = $1.status == .done ? $1.initialEstimatedMinutes : $1.remainingMinutes
            return m1 < m2
        }
        }
    }

    public var body: some View {
        let displayed = showDoneTab ? doneTasks : activeTasks

        ZStack(alignment: .bottomTrailing) {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    NeuSegmented(
                        options: ["Belum Selesai", "Selesai"],
                        selected: showDoneTab ? 1 : 0
                    ) { idx in
                        showDoneTab = (idx == 1)
                    }

                    // Search + Filter button row
                    HStack(spacing: 10) {
                        NeuInsetContainer(cornerRadius: 22) {
                            HStack(spacing: 8) {
                                Image(systemName: "magnifyingglass")
                                    .font(.subheadline)
                                    .foregroundColor(neu.muted)
                                TextField("Cari judul, kategori, catatan...", text: $query.text)
                                    .font(.subheadline)
                                    .foregroundColor(neu.ink)
                                if !query.text.isEmpty {
                                    Button { query.text = "" } label: {
                                        Image(systemName: "xmark.circle.fill")
                                            .foregroundColor(neu.muted)
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                            .padding(.horizontal, 14)
                            .frame(height: 44)
                        }

                        Button {
                            showFilterSheet = true
                        } label: {
                            HStack(spacing: 5) {
                                Image(systemName: "line.3.horizontal.decrease.circle")
                                Text(query.filterCount > 0 ? "Filter (\(query.filterCount))" : "Filter")
                                    .font(.caption.weight(.bold))
                            }
                            .foregroundColor(query.filterCount > 0 ? neu.onFill : neu.ink)
                            .padding(.horizontal, 12)
                            .frame(height: 44)
                            .background(Capsule().fill(query.filterCount > 0 ? neu.fill : neu.surface))
                            .overlay(Capsule().stroke(query.filterCount > 0 ? neu.fill : neu.outline, lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                    }

                    if query.isActive {
                        HStack {
                            Text("\(displayed.count) tugas cocok")
                                .font(.caption.weight(.medium))
                                .foregroundColor(neu.muted)
                            Spacer()
                            Button("Reset filter") { query = TaskQuery() }
                                .font(.caption.weight(.bold))
                                .foregroundColor(neu.accent)
                        }
                    }

                    if displayed.isEmpty {
                        NeuCard {
                            VStack(spacing: 8) {
                                Image(systemName: showDoneTab ? "checkmark.seal" : "tray")
                                    .font(.title2)
                                    .foregroundColor(neu.accent)
                                Text(query.isActive ? "Tidak ada tugas yang cocok dengan filter." : (showDoneTab ? "Belum ada tugas selesai." : "Belum ada tugas aktif."))
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundColor(neu.ink)
                                if !showDoneTab && !query.isActive {
                                    Text("Ketuk + untuk menambah tugas dan biarkan Auto-Planner menyusun jadwalnya.")
                                        .font(.caption)
                                        .foregroundColor(neu.muted)
                                        .multilineTextAlignment(.center)
                                }
                            }
                            .frame(maxWidth: .infinity)
                        }
                    } else {
                        ForEach(displayed) { task in
                            TaskCardRow(
                                task: task,
                                subtasks: appStore.workspace.subtasks.filter { $0.taskId == task.id }.sorted { $0.position < $1.position },
                                nextSession: appStore.workspace.sessions
                                    .filter { $0.taskId == task.id && ($0.state == .pending || $0.state.isActiveFocus) }
                                    .sorted { $0.plannedStartAt < $1.plannedStartAt }
                                    .first,
                                actualMinutes: Int(appStore.workspace.sessions
                                    .filter { $0.taskId == task.id && $0.state == .done }
                                    .compactMap(\.actualWorkMs)
                                    .reduce(Int64(0), +) / 60_000),
                                nowMs: appStore.nowMs,
                                timeZone: appStore.timeZone,
                                courseColors: appStore.workspace.courseColors,
                                onOpenDetail: { detailTask = task },
                                onEdit: { editingTask = task; showAddSheet = true },
                                onDone: { appStore.markTaskDone(id: task.id) },
                                onReopen: {
                                    reopenMinutesText = "\(max(15, task.initialEstimatedMinutes))"
                                    reopenTarget = task
                                },
                                onDelete: { appStore.deleteTask(id: task.id) },
                                onStartFocus: {
                                    if let s = appStore.workspace.sessions
                                        .filter({ $0.taskId == task.id && ($0.state == .pending || $0.state.isActiveFocus) })
                                        .sorted(by: { $0.plannedStartAt < $1.plannedStartAt })
                                        .first {
                                        appStore.startFocusSession(sessionId: s.id)
                                    }
                                }
                            )
                        }
                    }
                }
                .padding(.horizontal, 18)
                .padding(.top, 4)
                .padding(.bottom, 140)
            }

            // FAB + for Add Task
            Button {
                editingTask = nil
                showAddSheet = true
            } label: {
                Image(systemName: "plus")
                    .font(.system(size: 22, weight: .bold))
                    .foregroundColor(neu.onFill)
                    .frame(width: 56, height: 56)
                    .background(
                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                            .fill(neu.fill)
                            .shadow(color: neu.shade.opacity(0.9), radius: 8, x: 2, y: 4)
                    )
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Tambah tugas")
            .padding(.trailing, 18)
            .padding(.bottom, appStore.activeFocusSession != nil ? 156 : 88)
        }
        .sheet(isPresented: $showAddSheet) {
            TaskFormSheet(editingTask: editingTask)
                .environmentObject(appStore)
                .environment(\.neu, neu)
        }
        .sheet(item: $detailTask) { task in
            TaskDetailSheet(taskId: task.id)
                .environmentObject(appStore)
                .environment(\.neu, neu)
                .presentationDetents([.medium, .large])
        }
        .sheet(isPresented: $showFilterSheet) {
            TaskFilterSheet(
                query: $query,
                availableCourses: TaskSearch.courses(from: appStore.workspace.tasks.map(\.course))
            )
            .environment(\.neu, neu)
            .presentationDetents([.medium, .large])
        }
        .alert("Buka Kembali Tugas", isPresented: Binding(get: { reopenTarget != nil }, set: { if !$0 { reopenTarget = nil } })) {
            TextField("Sisa estimasi (menit)", text: $reopenMinutesText)
                .keyboardType(.numberPad)
            Button("Buka Kembali") {
                if let t = reopenTarget {
                    appStore.reopenTask(id: t.id, remainingMinutes: max(1, Int(reopenMinutesText) ?? 30))
                }
                reopenTarget = nil
            }
            Button("Batal", role: .cancel) { reopenTarget = nil }
        } message: {
            Text("Masukkan estimasi sisa waktu untuk \(reopenTarget?.title ?? "tugas ini").")
        }
    }
}

private struct TaskCardRow: View {
    @Environment(\.neu) private var neu
    @EnvironmentObject private var appStore: AppStore
    let task: TaskItem
    let subtasks: [SubtaskItem]
    let nextSession: WorkSessionItem?
    let actualMinutes: Int
    let nowMs: Int64
    let timeZone: TimeZone
    let courseColors: [String: Int]
    let onOpenDetail: () -> Void
    let onEdit: () -> Void
    let onDone: () -> Void
    let onReopen: () -> Void
    let onDelete: () -> Void
    let onStartFocus: () -> Void

    var body: some View {
        let overdue = task.isOverdue(now: nowMs)
        let deadlineDay = CivilDate.from(epochMs: task.deadlineAt, timeZone: timeZone)

        NeuCard(cornerRadius: 20, borderColor: overdue ? neu.error.opacity(0.65) : nil, padding: 15) {
            VStack(alignment: .leading, spacing: 9) {
                HStack(spacing: 6) {
                    CourseChip(task.course, overrides: courseColors)
                    Text("Kesulitan \(task.difficultyScore)/5")
                        .font(.caption2.weight(.semibold))
                        .foregroundColor(neu.muted)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(Capsule().fill(neu.recessed))
                    Spacer()
                    if overdue {
                        FitBadgeView("TERLAMBAT", over: true)
                    }
                }

                Button(action: onOpenDetail) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(task.title)
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.ink)
                            .multilineTextAlignment(.leading)
                        if !task.description.isEmpty {
                            Text(task.description)
                                .font(.caption)
                                .foregroundColor(neu.muted)
                                .lineLimit(2)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(.plain)

                HStack(spacing: 12) {
                    Label("\(formattedShortDate(deadlineDay)) \(formatEpochClock(task.deadlineAt, timeZone: timeZone))", systemImage: "calendar.badge.exclamationmark")
                        .font(.caption.monospacedDigit())
                        .foregroundColor(overdue ? neu.error : neu.muted)
                    Spacer()
                    if task.status == .done {
                        Text("Aktual \(actualMinutes) mnt / Est \(task.initialEstimatedMinutes) mnt")
                            .font(.caption2.weight(.semibold).monospacedDigit())
                            .foregroundColor(neu.muted)
                    } else {
                        Text("Sisa \(task.remainingMinutes) mnt")
                            .font(.caption.weight(.bold).monospacedDigit())
                            .foregroundColor(neu.accent)
                    }
                }

                if !subtasks.isEmpty {
                    let doneCount = subtasks.filter(\.completed).count
                    HStack(spacing: 6) {
                        Image(systemName: "checklist")
                            .font(.caption2)
                            .foregroundColor(neu.accent)
                        Text("\(doneCount)/\(subtasks.count) sub-tugas selesai")
                            .font(.caption2.weight(.semibold))
                            .foregroundColor(neu.muted)
                    }
                }

                if let next = nextSession, task.status != .done {
                    let nextDay = CivilDate.from(epochMs: next.plannedStartAt, timeZone: timeZone)
                    Text("Dijadwalkan: \(formattedShortDate(nextDay)) · \(formatEpochClock(next.plannedStartAt, timeZone: timeZone))–\(formatEpochClock(next.plannedEndAt, timeZone: timeZone))")
                        .font(.caption2.weight(.medium).monospacedDigit())
                        .foregroundColor(neu.accent)
                }

                HStack(spacing: 10) {
                    if task.status == .done {
                        NeuOutlineButton("Buka Kembali", systemImage: "arrow.uturn.backward", action: onReopen)
                        Spacer()
                        NeuIconAction(systemImage: "trash", label: "Hapus arsip", tint: neu.error, action: onDelete)
                    } else {
                        if nextSession != nil {
                            NeuPrimaryButton("Fokus", systemImage: "timer", compact: true, action: onStartFocus)
                        }
                        Spacer()
                        ShareLink(item: appStore.packageForSharing(task: task)) {
                            Image(systemName: "square.and.arrow.up")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(neu.ink)
                                .frame(width: 38, height: 38)
                                .background(Circle().fill(neu.surface))
                        }
                        .accessibilityLabel("Bagikan tugas")
                        NeuIconAction(systemImage: "pencil", label: "Edit tugas", action: onEdit)
                        NeuIconAction(systemImage: "checkmark", label: "Tandai selesai", tint: neu.accent, action: onDone)
                        NeuIconAction(systemImage: "trash", label: "Hapus tugas", tint: neu.error, action: onDelete)
                    }
                }
                .padding(.top, 2)
            }
        }
    }
}

private struct TaskDetailSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let taskId: String

    var body: some View {
        let task = appStore.workspace.tasks.first(where: { $0.id == taskId })
        let subs = appStore.workspace.subtasks.filter { $0.taskId == taskId }.sorted { $0.position < $1.position }

        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                if let task {
                    VStack(alignment: .leading, spacing: 14) {
                        HStack {
                            CourseChip(task.course, overrides: appStore.workspace.courseColors)
                            Spacer()
                            NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                        }
                        Text(task.title)
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        if !task.description.isEmpty {
                            Text(task.description)
                                .font(.subheadline)
                                .foregroundColor(neu.muted)
                        }

                        NeuCard(cornerRadius: 16, padding: 14) {
                            VStack(alignment: .leading, spacing: 10) {
                                Text("Checklist Sub-tugas (\(subs.filter(\.completed).count)/\(subs.count))")
                                    .font(.subheadline.weight(.bold))
                                    .foregroundColor(neu.ink)
                                if subs.isEmpty {
                                    Text("Belum ada sub-tugas. Edit tugas untuk menambahkan langkah.")
                                        .font(.caption)
                                        .foregroundColor(neu.muted)
                                } else {
                                    ForEach(subs) { st in
                                        Button {
                                            appStore.toggleSubtask(id: st.id)
                                        } label: {
                                            HStack(spacing: 10) {
                                                Image(systemName: st.completed ? "checkmark.circle.fill" : "circle")
                                                    .foregroundColor(st.completed ? neu.accent : neu.outline)
                                                Text(st.title)
                                                    .font(.subheadline)
                                                    .foregroundColor(st.completed ? neu.muted : neu.ink)
                                                    .strikethrough(st.completed)
                                                Spacer()
                                            }
                                            .padding(.vertical, 3)
                                        }
                                        .buttonStyle(.plain)
                                    }
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                    .padding(20)
                }
            }
        }
    }
}

private struct TaskFilterSheet: View {
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    @Binding var query: TaskQuery
    let availableCourses: [String]

    var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    HStack {
                        Text("Filter & Urutkan")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        Button("Reset") { query.resetFilters() }
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.accent)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Urutkan").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                        Picker("Urutkan", selection: $query.sort) {
                            ForEach(TaskSort.allCases, id: \.self) { s in Text(s.rawValue).tag(s) }
                        }
                        .pickerStyle(.menu)
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Batas Deadline").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(DeadlineRange.allCases, id: \.self) { r in
                                    filterChip(r.rawValue, selected: query.deadline == r) { query.deadline = r }
                                }
                            }
                        }
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Durasi").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                        HStack(spacing: 8) {
                            ForEach(DurationRange.allCases, id: \.self) { d in
                                filterChip(d.rawValue, selected: query.duration == d) { query.duration = d }
                            }
                        }
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Kesulitan").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                        HStack(spacing: 8) {
                            ForEach(1...5, id: \.self) { diff in
                                filterChip("Level \(diff)", selected: query.difficulties.contains(diff)) {
                                    if query.difficulties.contains(diff) { query.difficulties.remove(diff) }
                                    else { query.difficulties.insert(diff) }
                                }
                            }
                        }
                    }

                    if !availableCourses.isEmpty {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("Kategori").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 8) {
                                    ForEach(availableCourses, id: \.self) { c in
                                        filterChip(c, selected: query.courses.contains(c)) {
                                            if query.courses.contains(c) { query.courses.remove(c) }
                                            else { query.courses.insert(c) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Toggle("Hanya yang punya sub-tugas terbuka", isOn: $query.openSubtasksOnly)
                        .font(.subheadline.weight(.medium))
                        .foregroundColor(neu.ink)
                        .tint(neu.accent)

                    NeuPrimaryButton("Terapkan", fullWidth: true) { dismiss() }
                }
                .padding(20)
            }
        }
    }

    private func filterChip(_ title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundColor(selected ? neu.onFill : neu.ink)
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(Capsule().fill(selected ? neu.fill : neu.surface))
                .overlay(Capsule().stroke(selected ? neu.fill : neu.outline.opacity(0.6), lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}
