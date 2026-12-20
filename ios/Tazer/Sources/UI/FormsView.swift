import PhotosUI
import SwiftUI
import UIKit

// MARK: - Task Form Sheet (Add / Edit + OfflineAnalyzer + Checklist Subtasks)

public struct TaskFormSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss

    let editingTask: TaskItem?

    @State private var title = ""
    @State private var course = "Kuliah"
    @State private var customCategory = ""
    @State private var showCustomCategory = false
    @State private var descriptionText = ""
    @State private var deadlineDate = Date().addingTimeInterval(86_400)
    @State private var difficulty = 2
    @State private var estimatedMinutes = 60
    @State private var baselineMinutes: Int? = nil
    @State private var subtaskTitles: [String] = []
    @State private var newSubtask = ""
    @State private var analysisSource: AnalysisSource = .offline
    @State private var isAIBusy = false
    @State private var aiNote: String? = nil
    @State private var pickedPhoto: PhotosPickerItem? = nil
    @State private var showPackageImport = false

    public init(editingTask: TaskItem?) {
        self.editingTask = editingTask
    }

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Text(editingTask == nil ? "Tambah Tugas" : "Edit Tugas")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                    }

                    fieldLabel("Judul tugas")
                    TextField("Contoh: Laporan Praktikum Basis Data", text: $title)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))

                    fieldLabel("Kategori")
                    Menu {
                        ForEach(appStore.categorySuggestions, id: \.self) { cat in
                            Button(cat) { showCustomCategory = false; course = cat }
                        }
                        Button("+ Kustom (isi sendiri)...") { showCustomCategory = true }
                    } label: {
                        HStack {
                            Text(course).foregroundColor(neu.ink)
                            Spacer()
                            Image(systemName: "chevron.down").foregroundColor(neu.accent)
                        }
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    }
                    if showCustomCategory {
                        HStack {
                            TextField("Nama kategori baru", text: $customCategory)
                                .padding(10)
                                .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                            NeuPrimaryButton("Pakai", compact: true) {
                                let t = customCategory.trimmingCharacters(in: .whitespacesAndNewlines)
                                if !t.isEmpty {
                                    course = t
                                    appStore.addCustomCategory(t)
                                    showCustomCategory = false
                                }
                            }
                        }
                    }

                    fieldLabel("Deskripsi (opsional)")
                    TextField("Detail, catatan, atau kriteria tugas...", text: $descriptionText, axis: .vertical)
                        .lineLimit(3...6)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))

                    DatePicker("Deadline", selection: $deadlineDate, displayedComponents: [.date, .hourAndMinute])
                        .font(.subheadline.weight(.medium))
                        .foregroundColor(neu.ink)

                    // Offline Analyzer button
                    NeuOutlineButton("Analisis Estimasi Otomatis (Offline)", systemImage: "sparkles", fullWidth: true) {
                        let deadlineMs = Int64(deadlineDate.timeIntervalSince1970 * 1000)
                        let analysis = OfflineAnalyzer.analyze(
                            title: title,
                            description: descriptionText,
                            deadlineAt: deadlineMs,
                            now: appStore.nowMs
                        )
                        let factor = appStore.paceCalibrationFactor(for: course)
                        difficulty = analysis.difficultyScore
                        baselineMinutes = analysis.estimatedMinutes
                        estimatedMinutes = PaceCalibration.adjustedMinutes(baselineMinutes: analysis.estimatedMinutes, factor: factor)
                        if subtaskTitles.isEmpty {
                            subtaskTitles = analysis.subtasks
                        }
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        if appStore.canUseServerAI {
                            NeuOutlineButton(isAIBusy ? "Menganalisis..." : "Analisis AI (Server · PRO)", systemImage: "wand.and.stars", fullWidth: true) {
                                Task { await runServerAnalysis() }
                            }
                            PhotosPicker(selection: $pickedPhoto, matching: .images) {
                                Label("Scan Foto / Screenshot Tugas", systemImage: "camera.viewfinder")
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundColor(neu.accent)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 12)
                                    .background(RoundedRectangle(cornerRadius: 12).stroke(neu.accent, lineWidth: 1.5))
                            }
                            .accessibilityIdentifier("scan-photo-button")
                        } else {
                            Text("Scan foto dan analisis AI server memerlukan akun PRO. Analisis offline dan impor paket tugas tetap gratis.")
                                .font(.caption2)
                                .foregroundColor(neu.muted)
                        }
                        NeuOutlineButton("Impor Paket Tugas", systemImage: "square.and.arrow.down", fullWidth: true) {
                            showPackageImport = true
                        }
                        if let aiNote {
                            Text(aiNote)
                                .font(.caption)
                                .foregroundColor(neu.accent)
                        }
                    }
                    .onChange(of: pickedPhoto) { item in
                        guard let item else { return }
                        Task { await runScan(item) }
                    }
                    .sheet(isPresented: $showPackageImport) {
                        PackageImportSheet { text in importPackage(text) }
                    }

                    HStack(spacing: 12) {
                        VStack(alignment: .leading, spacing: 4) {
                            fieldLabel("Kesulitan (\(difficulty)/5)")
                            Stepper("\(difficulty)", value: $difficulty, in: 1...5)
                        }
                        VStack(alignment: .leading, spacing: 4) {
                            fieldLabel("Estimasi (\(estimatedMinutes) mnt)")
                            Stepper("\(estimatedMinutes) m", value: $estimatedMinutes, in: 5...10080, step: 15)
                        }
                    }

                    // Checklist subtasks
                    VStack(alignment: .leading, spacing: 8) {
                        fieldLabel("Sub-tugas (Checklist)")
                        ForEach(Array(subtaskTitles.enumerated()), id: \.offset) { idx, st in
                            HStack {
                                Image(systemName: "circle")
                                    .font(.caption)
                                    .foregroundColor(neu.accent)
                                Text(st).font(.subheadline).foregroundColor(neu.ink)
                                Spacer()
                                Button {
                                    subtaskTitles.remove(at: idx)
                                } label: {
                                    Image(systemName: "minus.circle").foregroundColor(neu.error)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        HStack {
                            TextField("Tambah langkah...", text: $newSubtask)
                                .padding(10)
                                .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                            NeuPrimaryButton("+", compact: true) {
                                let t = newSubtask.trimmingCharacters(in: .whitespacesAndNewlines)
                                if !t.isEmpty && subtaskTitles.count < 40 {
                                    subtaskTitles.append(t)
                                    newSubtask = ""
                                }
                            }
                        }
                    }

                    NeuPrimaryButton("Simpan Tugas", fullWidth: true, disabled: title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                        appStore.saveTask(
                            editingId: editingTask?.id,
                            title: title,
                            course: course,
                            description: descriptionText,
                            deadlineAt: Int64(deadlineDate.timeIntervalSince1970 * 1000),
                            difficultyScore: difficulty,
                            estimatedMinutes: estimatedMinutes,
                            analysisSource: analysisSource,
                            baselineMinutes: baselineMinutes,
                            subtaskTitles: subtaskTitles
                        )
                        dismiss()
                    }
                    .padding(.top, 6)
                }
                .padding(20)
            }
        }
        .onAppear {
            if let t = editingTask {
                title = t.title
                course = t.course
                descriptionText = t.description
                deadlineDate = Date(timeIntervalSince1970: Double(t.deadlineAt) / 1000.0)
                difficulty = t.difficultyScore
                estimatedMinutes = t.remainingMinutes
                baselineMinutes = t.analyzerBaselineMinutes
                subtaskTitles = appStore.workspace.subtasks
                    .filter { $0.taskId == t.id }
                    .sorted { $0.position < $1.position }
                    .map(\.title)
            } else {
                course = appStore.categorySuggestions.first ?? "Kuliah"
                if let pending = appStore.pendingPackageText {
                    appStore.pendingPackageText = nil
                    aiNote = importPackage(pending)
                }
            }
        }
    }

    private func applyEstimate(_ minutes: Int) {
        baselineMinutes = minutes
        let factor = appStore.paceCalibrationFactor(for: course)
        estimatedMinutes = PaceCalibration.adjustedMinutes(baselineMinutes: minutes, factor: factor)
    }

    private func runServerAnalysis() async {
        guard !isAIBusy else { return }
        let trimmed = title.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, !course.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            aiNote = "Isi judul dan kategori terlebih dahulu."
            return
        }
        isAIBusy = true
        defer { isAIBusy = false }
        do {
            let result = try await appStore.analyzeWithServer(
                title: trimmed,
                course: course,
                description: descriptionText,
                deadlineAt: Int64(deadlineDate.timeIntervalSince1970 * 1000)
            )
            difficulty = result.difficultyScore
            applyEstimate(result.estimatedMinutes)
            if subtaskTitles.isEmpty, let steps = result.subtasks {
                subtaskTitles = Array(steps.prefix(40))
            }
            analysisSource = .ai
            aiNote = "Estimasi AI diterapkan. Tinjau lalu simpan."
        } catch {
            aiNote = error.localizedDescription
        }
    }

    private func runScan(_ item: PhotosPickerItem) async {
        guard !isAIBusy else { return }
        isAIBusy = true
        defer {
            isAIBusy = false
            pickedPhoto = nil
        }
        do {
            guard let data = try await item.loadTransferable(type: Data.self) else {
                aiNote = "Gambar tidak dapat dibaca."
                return
            }
            let result = try await appStore.scanTaskImage(imageData: data)
            title = result.title
            if !result.course.isEmpty { course = result.course }
            descriptionText = result.description
            if let local = result.deadlineLocal, let ms = ImageScan.epochMs(fromLocal: local, timeZone: appStore.timeZone) {
                deadlineDate = Date(timeIntervalSince1970: Double(ms) / 1000.0)
            }
            difficulty = result.difficultyScore
            applyEstimate(result.estimatedMinutes)
            subtaskTitles = result.subtasks
            analysisSource = .ai
            aiNote = result.warnings.isEmpty
                ? "Hasil scan mengisi formulir. Tinjau lalu simpan."
                : result.warnings.joined(separator: " ")
        } catch {
            aiNote = error.localizedDescription
        }
    }

    /// Mengisi formulir dari paket tugas; mengembalikan pesan galat atau nil bila berhasil.
    private func importPackage(_ text: String) -> String? {
        do {
            let pack = try TaskPackages.decode(text)
            title = pack.title
            course = pack.course
            descriptionText = pack.description
            deadlineDate = Date(timeIntervalSince1970: Double(pack.deadlineAt) / 1000.0)
            difficulty = pack.difficultyScore
            estimatedMinutes = pack.estimatedMinutes
            baselineMinutes = pack.estimatedMinutes
            subtaskTitles = pack.subtasks
            aiNote = "Paket tugas dimuat. Tinjau lalu simpan."
            return nil
        } catch {
            return error.localizedDescription
        }
    }

    private func fieldLabel(_ text: String) -> some View {
        Text(text).font(.caption.weight(.bold)).foregroundColor(neu.muted)
    }
}

// MARK: - Routine Form Sheet

public struct RoutineFormSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss

    let editingRoutine: RoutineItem?

    @State private var title = ""
    @State private var category = "Pribadi"
    @State private var durationMinutes = 30
    @State private var daysMask = RoutineSpec.everyDay
    @State private var dayPart: DayPart = .morning
    @State private var useFixedTime = false
    @State private var fixedMinute = 7 * 60
    @State private var priority = RoutineSpec.priorityMedium

    private let dayShorts = ["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]

    public init(editingRoutine: RoutineItem?) {
        self.editingRoutine = editingRoutine
    }

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Text(editingRoutine == nil ? "Tambah Rutinitas" : "Edit Rutinitas")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                    }

                    TextField("Judul rutinitas (mis. Olahraga, Baca Buku)", text: $title)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))

                    Menu {
                        ForEach(appStore.categorySuggestions, id: \.self) { cat in
                            Button(cat) { category = cat }
                        }
                    } label: {
                        HStack {
                            Text("Kategori: \(category)").foregroundColor(neu.ink)
                            Spacer()
                            Image(systemName: "chevron.down").foregroundColor(neu.accent)
                        }
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    }

                    Stepper("Durasi: \(durationMinutes) menit", value: $durationMinutes, in: 5...720, step: 5)
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)

                    Text("Hari Pengulangan").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                    HStack(spacing: 6) {
                        ForEach(0..<7, id: \.self) { idx in
                            let bit = 1 << idx
                            let on = (daysMask & bit) != 0
                            Button {
                                if on && daysMask != bit { daysMask &= ~bit }
                                else { daysMask |= bit }
                            } label: {
                                Text(dayShorts[idx])
                                    .font(.caption2.weight(.bold))
                                    .foregroundColor(on ? neu.onFill : neu.ink)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 36)
                                    .background(RoundedRectangle(cornerRadius: 10).fill(on ? neu.fill : neu.recessed))
                            }
                            .buttonStyle(.plain)
                        }
                    }

                    Toggle("Jam spesifik terkunci", isOn: $useFixedTime)
                        .font(.subheadline.weight(.medium))
                        .tint(neu.accent)

                    if useFixedTime {
                        Stepper("Jam mulai: \(formatMinuteClock(fixedMinute))", value: $fixedMinute, in: 0...1410, step: 15)
                            .font(.subheadline.weight(.semibold).monospacedDigit())
                    } else {
                        Text("Bagian Hari").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                        NeuSegmented(
                            options: DayPart.allCases.map(\.label),
                            selected: DayPart.allCases.firstIndex(of: dayPart) ?? 0
                        ) { idx in dayPart = DayPart.allCases[idx] }
                    }

                    Text("Prioritas").font(.caption.weight(.bold)).foregroundColor(neu.muted)
                    NeuSegmented(options: ["Rendah", "Sedang", "Tinggi"], selected: priority - 1) { idx in
                        priority = idx + 1
                    }

                    HStack(spacing: 10) {
                        if let existing = editingRoutine {
                            NeuOutlineButton("Hapus", fullWidth: true, destructive: true) {
                                appStore.deleteRoutine(id: existing.id)
                                dismiss()
                            }
                        }
                        NeuPrimaryButton("Simpan Rutinitas", fullWidth: true, disabled: title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                            let item = RoutineItem(
                                id: editingRoutine?.id ?? UUID().uuidString.lowercased(),
                                ownerUid: appStore.workspace.profile.ownerUid,
                                title: title.trimmingCharacters(in: .whitespacesAndNewlines),
                                category: category,
                                durationMinutes: durationMinutes,
                                daysMask: max(1, daysMask),
                                dayPart: dayPart,
                                fixedStartMinute: useFixedTime ? fixedMinute : nil,
                                priority: priority,
                                active: true,
                                createdAt: editingRoutine?.createdAt ?? appStore.nowMs
                            )
                            appStore.saveRoutine(item)
                            dismiss()
                        }
                    }
                    .padding(.top, 6)
                }
                .padding(20)
            }
        }
        .onAppear {
            if let r = editingRoutine {
                title = r.title
                category = r.category
                durationMinutes = r.durationMinutes
                daysMask = r.daysMask
                dayPart = r.dayPart
                useFixedTime = r.fixedStartMinute != nil
                fixedMinute = r.fixedStartMinute ?? 7 * 60
                priority = r.priority
            }
        }
    }
}

// MARK: - Event Form Sheet

public struct EventFormSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss

    let editingEvent: CalendarEventItem?
    let initialDay: CivilDate

    @State private var title = ""
    @State private var startDate = Date()
    @State private var endDate = Date()
    @State private var allDay = false
    @State private var startMinute = 9 * 60
    @State private var endMinute = 10 * 60
    @State private var notes = ""

    public init(editingEvent: CalendarEventItem?, initialDay: CivilDate) {
        self.editingEvent = editingEvent
        self.initialDay = initialDay
    }

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Text(editingEvent == nil ? "Tambah Acara" : "Edit Acara")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                    }

                    TextField("Judul acara", text: $title)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))

                    DatePicker("Tanggal mulai", selection: $startDate, displayedComponents: .date)
                    DatePicker("Tanggal selesai", selection: $endDate, in: startDate..., displayedComponents: .date)

                    Toggle("Seharian (tidak memblokir jam)", isOn: $allDay)
                        .tint(neu.accent)

                    if !allDay {
                        Stepper("Mulai: \(formatMinuteClock(startMinute))", value: $startMinute, in: 0...1410, step: 15)
                            .font(.subheadline.weight(.semibold).monospacedDigit())
                        Stepper("Selesai: \(formatMinuteClock(endMinute))", value: $endMinute, in: min(1440, startMinute + 15)...1440, step: 15)
                            .font(.subheadline.weight(.semibold).monospacedDigit())
                    }

                    TextField("Catatan (opsional)", text: $notes, axis: .vertical)
                        .lineLimit(2...4)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))

                    NeuPrimaryButton("Simpan Acara", fullWidth: true, disabled: title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                        let tz = appStore.timeZone
                        let sDay = CivilDate.from(epochMs: Int64(startDate.timeIntervalSince1970 * 1000), timeZone: tz)
                        let eDay = max(sDay, CivilDate.from(epochMs: Int64(endDate.timeIntervalSince1970 * 1000), timeZone: tz))
                        let item = CalendarEventItem(
                            id: editingEvent?.id ?? UUID().uuidString.lowercased(),
                            ownerUid: appStore.workspace.profile.ownerUid,
                            title: title.trimmingCharacters(in: .whitespacesAndNewlines),
                            startEpochDay: sDay.epochDay,
                            endEpochDay: eDay.epochDay,
                            startMinute: allDay ? nil : startMinute,
                            description: notes.trimmingCharacters(in: .whitespacesAndNewlines),
                            endMinute: allDay ? nil : max(startMinute + 15, endMinute),
                            colorIndex: editingEvent?.colorIndex
                        )
                        appStore.saveEvent(item)
                        dismiss()
                    }
                }
                .padding(20)
            }
        }
        .onAppear {
            if let e = editingEvent {
                title = e.title
                startDate = CivilDate(epochDay: e.startEpochDay).toDate(timeZone: appStore.timeZone)
                endDate = CivilDate(epochDay: e.endEpochDay).toDate(timeZone: appStore.timeZone)
                allDay = e.startMinute == nil
                startMinute = e.startMinute ?? 9 * 60
                endMinute = e.endMinute ?? 10 * 60
                notes = e.description
            } else {
                startDate = initialDay.toDate(timeZone: appStore.timeZone)
                endDate = startDate
            }
        }
    }
}

// MARK: - Fixed Schedules Sheet

public struct FixedSchedulesSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss

    @State private var label = ""
    @State private var dayOfWeek = 1
    @State private var startMinute = 8 * 60
    @State private var endMinute = 10 * 60

    private let dayNames = ["", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"]

    public init() {}

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack {
                        Text("Jadwal Tetap Mingguan")
                            .font(.title3.weight(.bold))
                            .foregroundColor(neu.ink)
                        Spacer()
                        NeuIconAction(systemImage: "xmark", label: "Tutup") { dismiss() }
                    }

                    NeuCard(padding: 14) {
                        VStack(alignment: .leading, spacing: 10) {
                            TextField("Nama blok (mis. Kuliah, Jam Kerja)", text: $label)
                                .padding(10)
                                .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))

                            Picker("Hari", selection: $dayOfWeek) {
                                ForEach(1...7, id: \.self) { d in Text(dayNames[d]).tag(d) }
                            }
                            .pickerStyle(.menu)

                            Stepper("Mulai: \(formatMinuteClock(startMinute))", value: $startMinute, in: 0...1410, step: 15)
                                .font(.subheadline.monospacedDigit())
                            Stepper("Selesai: \(formatMinuteClock(endMinute))", value: $endMinute, in: min(1440, startMinute + 15)...1440, step: 15)
                                .font(.subheadline.monospacedDigit())

                            NeuPrimaryButton("Tambah Jadwal Tetap", fullWidth: true, disabled: label.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                                let item = FixedScheduleItem(
                                    ownerUid: appStore.workspace.profile.ownerUid,
                                    label: label.trimmingCharacters(in: .whitespacesAndNewlines),
                                    kind: .routine,
                                    dayOfWeek: dayOfWeek,
                                    startMinute: startMinute,
                                    endMinute: max(startMinute + 15, endMinute)
                                )
                                appStore.saveFixedSchedule(item)
                                label = ""
                            }
                        }
                    }

                    Text("Tersimpan (\(appStore.workspace.fixedSchedules.count))")
                        .font(.caption.weight(.bold))
                        .foregroundColor(neu.muted)

                    ForEach(appStore.workspace.fixedSchedules.sorted {
                        if $0.dayOfWeek != $1.dayOfWeek { return $0.dayOfWeek < $1.dayOfWeek }
                        return $0.startMinute < $1.startMinute
                    }) { item in
                        NeuCard(cornerRadius: 14, padding: 12) {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(item.label).font(.subheadline.weight(.bold)).foregroundColor(neu.ink)
                                    Text("\(dayNames[item.dayOfWeek]) · \(formatMinuteClock(item.startMinute))–\(formatMinuteClock(item.endMinute))")
                                        .font(.caption.monospacedDigit())
                                        .foregroundColor(neu.muted)
                                }
                                Spacer()
                                NeuIconAction(systemImage: "trash", label: "Hapus", tint: neu.error) {
                                    appStore.deleteFixedSchedule(id: item.id)
                                }
                            }
                        }
                    }
                }
                .padding(20)
            }
        }
    }
}

// MARK: - Atur Ulang & Buffer Editor Sheets

public struct RescheduleSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    @State private var urgentMinutes = 60

    public init() {}

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    Text("Atur Ulang Jadwal Hari Ini")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)

                    NeuCard(padding: 14) {
                        VStack(alignment: .leading, spacing: 10) {
                            Text("1. Ada Urusan Mendadak")
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Text("Blokir waktu dari sekarang dan geser rutinitas serta tugas secara otomatis.")
                                .font(.caption)
                                .foregroundColor(neu.muted)
                            Stepper("Durasi sibuk: \(urgentMinutes) menit", value: $urgentMinutes, in: 15...360, step: 15)
                                .font(.subheadline.weight(.semibold))
                            NeuPrimaryButton("Terapkan Urusan Mendadak", fullWidth: true) {
                                appStore.rescheduleUrgent(untilMinute: min(1440, appStore.nowMinute + urgentMinutes))
                                dismiss()
                            }
                        }
                    }

                    NeuCard(padding: 14) {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("2. Mode Hari Ringan")
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Text("Pindahkan rutinitas non-kritis dan tugas longgar ke besok.")
                                .font(.caption)
                                .foregroundColor(neu.muted)
                            NeuOutlineButton("Aktifkan Mode Hari Ringan", fullWidth: true) {
                                appStore.enableLightDayMode()
                                dismiss()
                            }
                        }
                    }

                    NeuCard(padding: 14) {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("3. Susun Ulang Otomatis")
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Text("Reset penyesuaian hari ini (tetap simpan rutinitas yang sudah selesai) dan jadwalkan ulang mulai sekarang.")
                                .font(.caption)
                                .foregroundColor(neu.muted)
                            NeuOutlineButton("Susun Ulang Otomatis", fullWidth: true) {
                                appStore.rescheduleAuto()
                                dismiss()
                            }
                        }
                    }
                }
                .padding(20)
            }
        }
    }
}

public struct BufferEditorSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    @State private var customText = ""

    public init() {}

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            VStack(alignment: .leading, spacing: 14) {
                Text("Edit Lama Jeda Antar-Lapisan")
                    .font(.title3.weight(.bold))
                    .foregroundColor(neu.ink)
                Text("Jeda transisi berlaku di antara blok fleksibel dan jadwal di sekitarnya.")
                    .font(.caption)
                    .foregroundColor(neu.muted)

                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 4), spacing: 8) {
                    ForEach(DailyPlanner.bufferPresets, id: \.self) { m in
                        let active = appStore.workspace.bufferMinutes == m
                        Button {
                            appStore.saveBufferMinutes(m)
                            dismiss()
                        } label: {
                            Text("\(m) mnt")
                                .font(.subheadline.weight(.semibold))
                                .foregroundColor(active ? neu.onFill : neu.ink)
                                .frame(maxWidth: .infinity)
                                .frame(height: 40)
                                .background(RoundedRectangle(cornerRadius: 12).fill(active ? neu.fill : neu.surface))
                                .overlay(RoundedRectangle(cornerRadius: 12).stroke(active ? neu.fill : neu.outline.opacity(0.5), lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                    }
                }

                HStack {
                    TextField("Kustom (0–180 mnt)", text: $customText)
                        .keyboardType(.numberPad)
                        .padding(10)
                        .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                    NeuPrimaryButton("Terapkan", compact: true) {
                        if let v = Int(customText), DailyPlanner.bufferRange.contains(v) {
                            appStore.saveBufferMinutes(v)
                            dismiss()
                        }
                    }
                }

                Spacer()
            }
            .padding(20)
        }
    }
}


// MARK: - Impor Paket Tugas (tempel pesan teman kelompok)

private struct PackageImportSheet: View {
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let onPreview: (String) -> String?

    @State private var text = ""
    @State private var error: String? = nil

    init(onPreview: @escaping (String) -> String?) {
        self.onPreview = onPreview
    }

    var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            VStack(alignment: .leading, spacing: 12) {
                Text("Impor paket tugas")
                    .font(.title3.weight(.bold))
                    .foregroundColor(neu.ink)
                Text("Tempel pesan dari teman kelompok. Tazer mencari kode TAZER-TASK-V1 atau tautan tazer://import-task.")
                    .font(.caption)
                    .foregroundColor(neu.muted)
                TextEditor(text: $text)
                    .frame(minHeight: 120)
                    .padding(8)
                    .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    .accessibilityLabel("Teks atau kode paket")
                if let error {
                    Text(error).font(.caption).foregroundColor(neu.error)
                }
                HStack(spacing: 10) {
                    NeuOutlineButton("Tempel dari clipboard", fullWidth: true) {
                        if let pasted = UIPasteboard.general.string {
                            text = String(pasted.prefix(48_000))
                            error = nil
                        }
                    }
                    NeuPrimaryButton("Pratinjau", fullWidth: true, disabled: text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                        error = onPreview(text)
                        if error == nil { dismiss() }
                    }
                }
                Spacer()
            }
            .padding(20)
        }
    }
}
