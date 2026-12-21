import SwiftUI

@main
struct TazerApp: App {
    @StateObject private var appStore = AppStore()

    var body: some Scene {
        WindowGroup {
            RootShellView()
                .environmentObject(appStore)
                .onOpenURL { url in appStore.openPackageLink(url) }
        }
    }
}

struct RootShellView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.colorScheme) private var systemScheme

    private var effectiveDark: Bool {
        switch appStore.displayPrefs.themeMode {
        case .light: return false
        case .dark: return true
        case .system: return systemScheme == .dark
        }
    }

    private var preferredScheme: ColorScheme? {
        switch appStore.displayPrefs.themeMode {
        case .light: return .light
        case .dark: return .dark
        case .system: return nil
        }
    }

    var body: some View {
        let palette = NeuPalette.of(dark: effectiveDark, accent: appStore.displayPrefs.accent)
        ZStack(alignment: .bottom) {
            palette.canvas.ignoresSafeArea()

            VStack(spacing: 0) {
                // Top Bar with title and Settings gear button (or Back button in Settings)
                TopHeaderBar(palette: palette)

                Group {
                    if appStore.showSettings {
                        SettingsView()
                    } else {
                        switch appStore.selectedTab {
                        case .today:
                            TodayView().transition(.opacity)
                        case .tasks:
                            TasksView().transition(.opacity)
                        case .calendar:
                            CalendarView().transition(.opacity)
                        case .statistics:
                            StatisticsView().transition(.opacity)
                        }
                    }
                }
                .tzAnimation(TzMotion.effects, value: appStore.selectedTab)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }

            if !appStore.showSettings {
                VStack(spacing: 8) {
                    if let active = appStore.activeFocusSession {
                        FloatingTimerDeck(session: active)
                            .padding(.horizontal, 16)
                    }
                    FloatingTabBar(selected: $appStore.selectedTab)
                        .padding(.horizontal, 14)
                        .padding(.bottom, 6)
                }
            }

            if let toast = appStore.toastMessage {
                Text(toast)
                    .font(.footnote.weight(.semibold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(Capsule().fill(Color(hex: 0x141A2E).opacity(0.92)))
                    .padding(.bottom, appStore.showSettings ? 24 : 92)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .tzAnimation(TzMotion.spatial, value: appStore.toastMessage)
        .environment(\.neu, palette)
        .preferredColorScheme(preferredScheme)
        .sheet(isPresented: $appStore.showPackageForm) {
            TaskFormSheet(editingTask: nil)
                .environmentObject(appStore)
                .environment(\.neu, palette)
        }
        .sheet(isPresented: Binding(
            get: { appStore.focusedSessionId != nil },
            set: { if !$0 { appStore.focusedSessionId = nil } }
        )) {
            if let sid = appStore.focusedSessionId,
               let session = appStore.workspace.sessions.first(where: { $0.id == sid }) {
                FocusTimerSheet(session: session)
                    .environmentObject(appStore)
                    .environment(\.neu, palette)
            }
        }
    }
}

private struct TopHeaderBar: View {
    @EnvironmentObject private var appStore: AppStore
    let palette: NeuPalette

    var body: some View {
        HStack(spacing: 12) {
            if appStore.showSettings {
                NeuFillIconButton(systemImage: "chevron.left", label: "Kembali") {
                    TzMotion.with(TzMotion.spatial) {
                        appStore.showSettings = false
                    }
                }
                .accessibilityIdentifier("nav-back")
                Text("Pengaturan")
                    .font(.title2.weight(.bold))
                    .foregroundColor(palette.ink)
                Spacer()
            } else {
                VStack(alignment: .leading, spacing: 1) {
                    Text(appStore.selectedTab.title)
                        .font(.title2.weight(.bold))
                        .foregroundColor(palette.ink)
                    if let tokens = appStore.cloudTokens {
                        Text(tokens.email ?? "Cloud Aktif")
                            .font(.caption2.weight(.medium))
                            .foregroundColor(palette.muted)
                    }
                }
                Spacer()
                NeuFillIconButton(systemImage: "gearshape.fill", label: "Pengaturan") {
                    TzMotion.with(TzMotion.spatial) {
                        appStore.showSettings = true
                    }
                }
                .accessibilityIdentifier("nav-settings")
            }
        }
        .padding(.horizontal, 18)
        .padding(.top, 8)
        .padding(.bottom, 10)
        .background(palette.canvas)
    }
}

private struct FloatingTabBar: View {
    @Environment(\.neu) private var neu
    @Binding var selected: RootTab
    @Namespace private var pillSpace

    var body: some View {
        HStack(spacing: 4) {
            ForEach(RootTab.allCases) { tab in
                let active = selected == tab
                Button {
                    if selected != tab { TzHaptics.soft() }
                    TzMotion.with(TzMotion.spatial) {
                        selected = tab
                    }
                } label: {
                    VStack(spacing: 3) {
                        Image(systemName: tab.icon)
                            .font(.system(size: 16, weight: active ? .bold : .medium))
                        Text(tab.title)
                            .font(.caption2.weight(active ? .bold : .medium))
                            .lineLimit(1)
                    }
                    .foregroundColor(active ? neu.onFill : neu.muted)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 9)
                    .background(
                        Group {
                            if active {
                                // v2.2.0: one floating pill glides between tabs.
                                RoundedRectangle(cornerRadius: 20, style: .continuous)
                                    .fill(neu.fill)
                                    .matchedGeometryEffect(id: "tab-pill", in: pillSpace)
                            }
                        }
                    )
                }
                .buttonStyle(TzPressStyle())
                .accessibilityIdentifier("tab-\(tab.rawValue)")
            }
        }
        .padding(6)
        .background(
            RoundedRectangle(cornerRadius: 26, style: .continuous)
                .fill(neu.surface)
                .shadow(color: neu.highlight, radius: 4, x: -2, y: -2)
                .shadow(color: neu.shade, radius: 8, x: 0, y: 4)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 26, style: .continuous)
                .stroke(neu.outline.opacity(0.45), lineWidth: 1)
        )
    }
}

private struct FloatingTimerDeck: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    let session: WorkSessionItem

    var body: some View {
        let taskTitle = appStore.workspace.tasks.first(where: { $0.id == session.taskId })?.title ?? "Sesi Fokus"
        let remMs = appStore.remainingMs(for: session)
        let isOver = remMs < 0 || session.state == .overtime
        let absSec = abs(Int(remMs / 1000))
        let clock = String(format: "%@%02d:%02d", isOver ? "+" : "", absSec / 60, absSec % 60)

        Button {
            appStore.focusedSessionId = session.id
        } label: {
            HStack(spacing: 12) {
                Image(systemName: session.state == .paused ? "pause.circle.fill" : "timer")
                    .font(.title3)
                    .foregroundColor(isOver ? neu.error : neu.accent)
                VStack(alignment: .leading, spacing: 2) {
                    Text(taskTitle)
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)
                        .lineLimit(1)
                    Text(session.state == .paused ? "Dijeda" : (isOver ? "Lembur · ketuk untuk keputusan" : "Fokus berjalan"))
                        .font(.caption)
                        .foregroundColor(isOver ? neu.error : neu.muted)
                }
                Spacer()
                Text(clock)
                    .font(.headline.monospacedDigit())
                    .foregroundColor(isOver ? neu.error : neu.accent)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .background(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .fill(neu.surface)
                    .shadow(color: neu.shade, radius: 6, x: 0, y: 3)
            )
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(isOver ? neu.error : neu.outline.opacity(0.6), lineWidth: 1.2)
            )
        }
        .buttonStyle(TzPressStyle())
    }
}
