import SwiftUI
#if canImport(UIKit)
import UIKit
#endif

/// Tazer v2.2.0 motion tokens (docs/UI_NEUMORPHIC_SPEC.md, bagian Motion), profil A "Tactile Neumorphic Spring".
/// The Compose twins use damping ratio / stiffness; here `response = 2 * pi / sqrt(stiffness)` and
/// `dampingFraction = dampingRatio`. Reduced Motion removes springs and loops and keeps short fades.
public enum TzMotion {
    public static let pressScale: CGFloat = 0.97
    public static let staggerMs = 14
    public static let maxStaggered = 6
    public static let breatheSeconds: Double = 4
    public static let breatheScale: CGFloat = 1.04

    public static let press = Animation.spring(response: 0.17, dampingFraction: 0.90)
    public static let spatial = Animation.spring(response: 0.24, dampingFraction: 0.85)
    public static let spatialSlow = Animation.spring(response: 0.32, dampingFraction: 0.90)
    public static let celebrate = Animation.spring(response: 0.22, dampingFraction: 0.60)
    public static let effects = Animation.easeOut(duration: 0.16)
    public static let effectsSlow = Animation.easeInOut(duration: 0.30)

    // MARK: Pure rules (unit-tested in MotionTests)

    /// Spring response for a Compose stiffness value (mass 1).
    public static func response(forStiffness stiffness: Double) -> Double {
        stiffness > 0 ? 2 * Double.pi / stiffness.squareRoot() : 0
    }

    /// Press scale 1 -> 0.97; Reduced Motion keeps the brightness cue but never scales.
    public static func pressScale(progress: Double, reduced: Bool) -> Double {
        reduced ? 1 : 1 - (1 - Double(pressScale)) * progress
    }

    /// Shadows fade toward 20% while pressed and never go below it on overshoot.
    public static func shadowFactor(progress: Double) -> Double {
        1 - 0.8 * min(max(progress, 0), 1)
    }

    /// Stagger delay for item `index`: 14 ms each, capped at six items, none under Reduced Motion.
    public static func staggerDelayMs(index: Int, reduced: Bool) -> Int {
        reduced ? 0 : min(max(index, 0), maxStaggered) * staggerMs
    }

    /// Two-step sheet direction: +1 when moving forward, -1 when going back.
    public static func stepDirection(from: Int, to: Int) -> Int {
        to >= from ? 1 : -1
    }

    /// Focus ring fill from remaining/total milliseconds, clamped to 0...1; overtime or an empty plan is full.
    public static func ringFraction(remainingMs: Double, totalMs: Double) -> Double {
        totalMs <= 0 ? 1 : min(max(1 - remainingMs / totalMs, 0), 1)
    }

    /// System Reduce Motion, plus the `-UITestReduceMotion` launch flag so XCUITest can exercise that path.
    public static func isReduced(system: Bool) -> Bool {
        system || ProcessInfo.processInfo.arguments.contains("-UITestReduceMotion")
    }

    /// Imperative reads (outside a View): the current system preference.
    public static var reducedNow: Bool {
        #if canImport(UIKit)
        return isReduced(system: UIAccessibility.isReduceMotionEnabled)
        #else
        return isReduced(system: false)
        #endif
    }

    /// Animation or nil under Reduced Motion, for `withAnimation` in event handlers.
    public static func animation(_ animation: Animation) -> Animation? {
        reducedNow ? nil : animation
    }

    /// `withAnimation` that honours Reduced Motion.
    public static func with(_ animation: Animation, _ body: () -> Void) {
        withAnimation(reducedNow ? nil : animation, body)
    }
}

/// Small, meaningful haptics (HIG): tick on press, confirm on check, success on a finished task or session.
/// UIKit generators keep this working on iOS 16; the Pengaturan switch stores `tz.haptics.enabled` (default on).
public enum TzHaptics {
    public static let key = "tz.haptics.enabled"

    public static var enabled: Bool {
        get { UserDefaults.standard.object(forKey: key) as? Bool ?? true }
        set { UserDefaults.standard.set(newValue, forKey: key) }
    }

    public static func tick() { impact(.light) }
    public static func soft() { impact(.soft) }
    public static func confirm() { impact(.medium) }

    public static func success() {
        #if canImport(UIKit)
        guard enabled else { return }
        UINotificationFeedbackGenerator().notificationOccurred(.success)
        #endif
    }

    #if canImport(UIKit)
    private static func impact(_ style: UIImpactFeedbackGenerator.FeedbackStyle) {
        guard enabled else { return }
        UIImpactFeedbackGenerator(style: style).impactOccurred()
    }
    #else
    private static func impact(_ style: Int) {}
    #endif
}

// MARK: - Tactile press

/// Drop-in for `.buttonStyle(.plain)`: scales to 0.97 on the press spring, dims the surface a touch so the
/// shadows read as "pushed in", and ticks once. Observation only, so the button action is untouched.
public struct TzPressStyle: ButtonStyle {
    public init() {}

    public func makeBody(configuration: ButtonStyleConfiguration) -> some View {
        TzPressBody(configuration: configuration)
    }
}

private struct TzPressBody: View {
    let configuration: ButtonStyleConfiguration
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    @Environment(\.neu) private var neu
    @Environment(\.isEnabled) private var isEnabled

    var body: some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        configuration.label
            .scaleEffect(CGFloat(TzMotion.pressScale(progress: configuration.isPressed ? 1 : 0, reduced: reduce)))
            .brightness(configuration.isPressed ? (neu.isDark ? 0.05 : -0.035) : 0)
            .animation(reduce ? nil : TzMotion.press, value: configuration.isPressed)
            .onChange(of: configuration.isPressed) { pressed in
                if pressed && isEnabled { TzHaptics.tick() }
            }
    }
}

// MARK: - Animation helpers

/// `.animation(value:)` that falls back to nil under Reduced Motion.
private struct TzAnimationModifier<Value: Equatable>: ViewModifier {
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    let animation: Animation
    let value: Value

    func body(content: Content) -> some View {
        content.animation(TzMotion.isReduced(system: reduceSystem) ? nil : animation, value: value)
    }
}

public extension View {
    func tzAnimation<Value: Equatable>(_ animation: Animation, value: Value) -> some View {
        modifier(TzAnimationModifier(animation: animation, value: value))
    }
}

/// Runs `content` with `grown == false`, then flips to true on appear and whenever `trigger` changes, after a
/// staggered delay. Bars and fills use it to grow once per tab visit or week change.
public struct TzGrowing<Trigger: Hashable, Content: View>: View {
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    let index: Int
    let trigger: Trigger
    let content: (Bool) -> Content
    @State private var grown = false

    public init(index: Int = 0, trigger: Trigger, @ViewBuilder content: @escaping (Bool) -> Content) {
        self.index = index
        self.trigger = trigger
        self.content = content
    }

    public var body: some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        content(grown || reduce)
            .animation(reduce ? nil : TzMotion.spatial, value: grown)
            .onAppear { run(reduce) }
            .onChange(of: trigger) { _ in run(reduce) }
    }

    private func run(_ reduce: Bool) {
        guard !reduce else { grown = true; return }
        var instant = Transaction()
        instant.disablesAnimations = true
        withTransaction(instant) { grown = false }
        let delay = Double(TzMotion.staggerDelayMs(index: index, reduced: false)) / 1000
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.03 + delay) { grown = true }
    }
}

// MARK: - Completion delight

private struct TzTick: Shape {
    func path(in rect: CGRect) -> Path {
        var p = Path()
        p.move(to: CGPoint(x: rect.width * 0.26, y: rect.height * 0.53))
        p.addLine(to: CGPoint(x: rect.width * 0.43, y: rect.height * 0.70))
        p.addLine(to: CGPoint(x: rect.width * 0.76, y: rect.height * 0.32))
        return p
    }
}

/// Circle check whose tick draws itself and pulses once (spring 0.22 / 0.60) when `done` turns true.
public struct TzCheckMark: View {
    @Environment(\.neu) private var neu
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    let done: Bool
    let size: CGFloat
    @State private var pulse = false

    public init(done: Bool, size: CGFloat = 22) {
        self.done = done
        self.size = size
    }

    public var body: some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        ZStack {
            Circle().fill(done ? neu.accent : Color.clear)
            Circle().stroke(done ? neu.accent : neu.outline, lineWidth: 2)
            TzTick()
                .trim(from: 0, to: done ? 1 : 0)
                .stroke(neu.onAccent, style: StrokeStyle(lineWidth: 2.4, lineCap: .round, lineJoin: .round))
        }
        .frame(width: size, height: size)
        .scaleEffect(pulse ? 1.16 : 1)
        .animation(reduce ? nil : TzMotion.effects, value: done)
        .onChange(of: done) { isDone in
            guard isDone, !reduce else { return }
            var instant = Transaction()
            instant.disablesAnimations = true
            withTransaction(instant) { pulse = true }
            DispatchQueue.main.async {
                withAnimation(TzMotion.celebrate) { pulse = false }
            }
        }
        .accessibilityHidden(true)
    }
}

/// Label with a strikethrough that draws across from the start when `done` turns true.
public struct TzStrikeText: View {
    @Environment(\.neu) private var neu
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    let text: String
    let done: Bool

    public init(_ text: String, done: Bool) {
        self.text = text
        self.done = done
    }

    public var body: some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        Text(text)
            .font(.subheadline)
            .foregroundColor(done ? neu.muted : neu.ink)
            .overlay(
                GeometryReader { proxy in
                    Rectangle()
                        .fill(neu.muted)
                        .frame(width: proxy.size.width, height: 1.5)
                        .scaleEffect(x: done ? 1 : 0, anchor: .leading)
                        .position(x: proxy.size.width / 2, y: proxy.size.height * 0.55)
                }
            )
            .animation(reduce ? nil : TzMotion.effects, value: done)
    }
}

/// One subtask line (Tugas detail and Fokus): animated check, strikethrough and a confirm haptic.
public struct TzSubtaskRow: View {
    let title: String
    let completed: Bool
    let toggle: () -> Void

    public init(title: String, completed: Bool, toggle: @escaping () -> Void) {
        self.title = title
        self.completed = completed
        self.toggle = toggle
    }

    public var body: some View {
        Button {
            if completed { TzHaptics.soft() } else { TzHaptics.confirm() }
            toggle()
        } label: {
            HStack(spacing: 10) {
                TzCheckMark(done: completed)
                TzStrikeText(title, done: completed)
                Spacer()
            }
            .padding(.vertical, 3)
            .frame(minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(title)
        .accessibilityValue(completed ? "Selesai" : "Belum selesai")
        .accessibilityAddTraits(.isButton)
    }
}

// MARK: - Focus timer

/// Thin progress ring drawn behind the clock.
public struct TzProgressRing: View {
    @Environment(\.neu) private var neu
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    let fraction: Double
    let color: Color

    public init(fraction: Double, color: Color) {
        self.fraction = fraction
        self.color = color
    }

    public var body: some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        ZStack {
            Circle().stroke(neu.outline.opacity(0.35), lineWidth: 8)
            Circle()
                .trim(from: 0, to: CGFloat(min(max(fraction, 0), 1)))
                .stroke(color, style: StrokeStyle(lineWidth: 8, lineCap: .round))
                .rotationEffect(.degrees(-90))
        }
        .animation(reduce ? nil : .linear(duration: 0.35), value: fraction)
        .accessibilityHidden(true)
    }
}

/// Breathing scale 1 -> 1.04 -> 1 over four seconds while `active`. Stops under Reduced Motion and when the app is
/// not in the foreground, so it never ticks invisibly or touches the timer notification path.
public struct TzBreathing: ViewModifier {
    @Environment(\.accessibilityReduceMotion) private var reduceSystem
    @Environment(\.scenePhase) private var scenePhase
    let active: Bool
    @State private var expanded = false

    public func body(content: Content) -> some View {
        let reduce = TzMotion.isReduced(system: reduceSystem)
        let running = active && !reduce && scenePhase == .active
        content
            .scaleEffect(running && expanded ? TzMotion.breatheScale : 1)
            .animation(running ? .easeInOut(duration: TzMotion.breatheSeconds / 2).repeatForever(autoreverses: true) : .easeOut(duration: 0.2),
                       value: expanded)
            .onChange(of: running) { isRunning in expanded = isRunning }
            .onAppear { expanded = running }
    }
}

public extension View {
    func tzBreathing(active: Bool) -> some View { modifier(TzBreathing(active: active)) }
}
