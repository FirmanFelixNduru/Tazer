import SwiftUI

public struct StatisticsView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @State private var weekOffsetDays: Int64 = 0

    public init() {}

    public var body: some View {
        let endDay = appStore.today.addingDays(weekOffsetDays)
        let stats = WeeklyStatistics.compute(
            endDay: endDay,
            tasks: appStore.workspace.tasks,
            sessions: appStore.workspace.sessions,
            timeZone: appStore.timeZone
        )
        let review = appStore.weeklyReview(weekEnd: endDay)
        let maxMinutes = max(30, stats.daily.map(\.minutes).max() ?? 30)
        let shortDays = ["", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]

        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                // Week Navigation
                HStack {
                    NeuIconAction(systemImage: "chevron.left", label: "Minggu sebelumnya") {
                        weekOffsetDays -= 7
                    }
                    Spacer()
                    VStack(spacing: 2) {
                        Text("\(formattedShortDate(endDay.addingDays(-6))) – \(formattedShortDate(endDay))")
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.ink)
                        Text("Ringkasan 7 Hari")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }
                    Spacer()
                    NeuIconAction(systemImage: "chevron.right", label: "Minggu berikutnya") {
                        weekOffsetDays = min(0, weekOffsetDays + 7)
                    }
                }

                // Refleksi Mingguan (v2.1.1): lives here, follows the selected week
                reflectionCard(review)

                // Summary KPI Row
                HStack(spacing: 10) {
                    statBox(title: "Fokus", value: TimelineGaps.format(stats.totalFocusMinutes))
                    statBox(title: "Selesai", value: "\(stats.completedTasks) tugas")
                    statBox(title: "Streak", value: "\(stats.streakDays) hari")
                }

                // Daily Focus Chart
                NeuCard {
                    VStack(alignment: .leading, spacing: 12) {
                        HStack {
                            Text("Fokus Harian")
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Spacer()
                            if let acc = stats.accuracyPercent {
                                Text("Akurasi estimasi \(acc)%")
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(neu.accent)
                            }
                        }

                        HStack(alignment: .bottom, spacing: 8) {
                            ForEach(stats.daily) { pt in
                                let ratio = CGFloat(pt.minutes) / CGFloat(maxMinutes)
                                VStack(spacing: 6) {
                                    Text(pt.minutes > 0 ? "\(pt.minutes)" : "")
                                        .font(.caption2.monospacedDigit())
                                        .foregroundColor(neu.muted)
                                        .frame(height: 14)
                                    // v2.2.0: bars grow from the baseline, staggered 14 ms, once per visit or week change.
                                    TzGrowing(index: Int(pt.day.isoDayOfWeek) - 1, trigger: stats.daily.map(\.minutes)) { grown in
                                        RoundedRectangle(cornerRadius: 8, style: .continuous)
                                            .fill(pt.minutes > 0 ? neu.fill : neu.recessed)
                                            .frame(height: max(10, ratio * 110))
                                            .scaleEffect(y: grown ? 1 : 0.001, anchor: .bottom)
                                    }
                                    Text(shortDays[pt.day.isoDayOfWeek])
                                        .font(.caption2.weight(.semibold))
                                        .foregroundColor(neu.muted)
                                }
                                .frame(maxWidth: .infinity)
                            }
                        }
                        .frame(height: 152, alignment: .bottom)
                    }
                }

                // Jam Produktif Terbaik
                NeuCard {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Jam Produktif Terbaik: \(review.bestPart?.label ?? "belum cukup data")")
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.ink)
                        Text(review.bestPart == nil ? "Selesaikan sesi fokus agar pola muncul." : "Berdasarkan lama sesi fokus nyata.")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .accessibilityElement(children: .combine)
                }

                // Akurasi & Kalibrasi Estimasi
                calibrationCard(review, currentWeek: weekOffsetDays == 0)

                // Category breakdown
                NeuCard {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Durasi per Kategori")
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.ink)
                        if stats.byCourse.isEmpty {
                            Text("Belum ada sesi fokus selesai pada minggu ini.")
                                .font(.caption)
                                .foregroundColor(neu.muted)
                        } else {
                            ForEach(stats.byCourse) { item in
                                HStack {
                                    CourseChip(item.course, overrides: appStore.workspace.courseColors)
                                    Spacer()
                                    Text(TimelineGaps.format(item.minutes))
                                        .font(.subheadline.weight(.semibold).monospacedDigit())
                                        .foregroundColor(neu.ink)
                                }
                            }
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .padding(.horizontal, 18)
            .padding(.top, 4)
            .padding(.bottom, 130)
        }
    }

    private func signed(_ percent: Int) -> String { percent >= 0 ? "+\(percent)" : "\(percent)" }

    private func reflectionCard(_ review: WeeklyReview) -> some View {
        let focusMinutes = Int(review.focusMs / 60_000)
        let targetMinutes = Int(review.targetMs / 60_000)
        return NeuCard {
            VStack(alignment: .leading, spacing: 8) {
                Text("Refleksi Mingguan")
                    .font(.subheadline.weight(.bold))
                    .foregroundColor(neu.ink)
                    .accessibilityAddTraits(.isHeader)
                Text("7 hari pada minggu yang dipilih").font(.caption).foregroundColor(neu.muted)
                Text("Jam fokus: \(focusMinutes / 60) j \(focusMinutes % 60) m dari target \(targetMinutes / 60) j")
                    .font(.subheadline.weight(.semibold))
                    .foregroundColor(neu.ink)
                TzGrowing(trigger: review.progressPercent) { grown in
                    VStack(alignment: .leading, spacing: 8) {
                        GeometryReader { proxy in
                            ZStack(alignment: .leading) {
                                Capsule().fill(neu.recessed)
                                Capsule().fill(neu.accent)
                                    .frame(width: grown ? proxy.size.width * CGFloat(review.progressPercent) / 100 : 0)
                            }
                        }
                        .frame(height: 8)
                        .accessibilityHidden(true)
                        Text("\(grown ? review.progressPercent : 0)% tercapai")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                            .contentTransition(.numericText())
                    }
                }
                Text("\(review.completedTasks) tugas · \(review.completedRoutines) rutinitas selesai")
                    .font(.caption.weight(.semibold))
                    .foregroundColor(neu.ink)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityIdentifier("statistik-refleksi")
    }

    private func calibrationCard(_ review: WeeklyReview, currentWeek: Bool) -> some View {
        NeuCard {
            VStack(alignment: .leading, spacing: 8) {
                Text("Akurasi & Kalibrasi Estimasi")
                    .font(.subheadline.weight(.bold))
                    .foregroundColor(neu.ink)
                    .accessibilityAddTraits(.isHeader)
                if let overall = review.overall {
                    Text("Estimasi meleset rata-rata \(signed(overall.deviationPercent))%")
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)
                    Text("Dari \(overall.samples) tugas selesai.").font(.caption).foregroundColor(neu.muted)
                    ForEach(review.deviationByCategory, id: \.category) { item in
                        Text("\(item.category): \(signed(item.deviationPercent))% (\(item.samples) tugas)")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }
                    if currentWeek {
                        let factor = WeeklyReviews.plannerFactor(overall)
                        NeuPrimaryButton("Terapkan faktor \(Int((factor * 100).rounded()))% ke Auto-Planner", fullWidth: true) {
                            appStore.applyCalibration(factor)
                        }
                        .accessibilityIdentifier("btn-terapkan-kalibrasi")
                    } else {
                        Text("Kalibrasi hanya bisa diterapkan dari minggu berjalan.")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }
                } else {
                    Text("Saran Kalibrasi Estimasi muncul setelah 3 tugas selesai pada minggu ini.")
                        .font(.caption)
                        .foregroundColor(neu.muted)
                }
                if let current = appStore.workspace.calibrationFactor, current != 1.0 {
                    NeuOutlineButton("Matikan kalibrasi (sekarang \(Int((current * 100).rounded()))%)", fullWidth: true) {
                        appStore.applyCalibration(nil)
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    private func statBox(title: String, value: String) -> some View {
        NeuCard(cornerRadius: 16, padding: 12) {
            VStack(spacing: 4) {
                Text(value)
                    .font(.headline.weight(.bold).monospacedDigit())
                    .foregroundColor(neu.accent)
                Text(title)
                    .font(.caption)
                    .foregroundColor(neu.muted)
            }
            .frame(maxWidth: .infinity)
        }
    }
}
