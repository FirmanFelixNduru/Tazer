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
                                    RoundedRectangle(cornerRadius: 8, style: .continuous)
                                        .fill(pt.minutes > 0 ? neu.fill : neu.recessed)
                                        .frame(height: max(10, ratio * 110))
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
