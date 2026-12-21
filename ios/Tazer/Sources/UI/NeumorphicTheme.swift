import SwiftUI

public extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }

    static func blendHex(_ from: UInt32, _ to: UInt32, amount: Double) -> Color {
        let r1 = Double((from >> 16) & 0xFF) / 255.0
        let g1 = Double((from >> 8) & 0xFF) / 255.0
        let b1 = Double(from & 0xFF) / 255.0
        let r2 = Double((to >> 16) & 0xFF) / 255.0
        let g2 = Double((to >> 8) & 0xFF) / 255.0
        let b2 = Double(to & 0xFF) / 255.0
        return Color(
            .sRGB,
            red: r1 + (r2 - r1) * amount,
            green: g1 + (g2 - g1) * amount,
            blue: b1 + (b2 - b1) * amount,
            opacity: 1.0
        )
    }
}

/// Exact Light & Dark neumorphic tokens from docs/UI_NEUMORPHIC_SPEC.md.
public struct NeuPalette {
    public let isDark: Bool
    public let accentKind: TazerAccent

    public let canvas: Color
    public let canvasTop: Color
    public let canvasBottom: Color
    public let surface: Color
    public let recessed: Color
    public let highlight: Color
    public let shade: Color
    public let ink: Color
    public let muted: Color
    public let outline: Color
    public let accent: Color
    public let onAccent: Color
    public let fill: Color
    public let onFill: Color
    public let primaryContainer: Color
    public let onPrimaryContainer: Color
    public let error: Color
    public let errorContainer: Color

    public static func of(dark: Bool, accent: TazerAccent) -> NeuPalette {
        if dark {
            return NeuPalette(
                isDark: true,
                accentKind: accent,
                canvas: Color(hex: 0x141923),
                canvasTop: Color(hex: 0x19202C),
                canvasBottom: Color(hex: 0x10141C),
                surface: Color(hex: 0x1A2130),
                recessed: Color(hex: 0x0E1219),
                highlight: Color(hex: 0x222B3D, alpha: 0.90),
                shade: Color(hex: 0x090C12, alpha: 0.85),
                ink: Color(hex: 0xE6EAF2),
                muted: Color(hex: 0x9AA3B5),
                outline: Color(hex: 0x64708A),
                accent: Color(hex: accent.darkTextHex),
                onAccent: Color(hex: 0x08142E),
                fill: Color(hex: accent.darkFillHex),
                onFill: .white,
                primaryContainer: Color.blendHex(accent.darkFillHex, 0x141923, amount: 0.58),
                onPrimaryContainer: Color.blendHex(accent.darkTextHex, 0xFFFFFF, amount: 0.68),
                error: Color(hex: 0xFCA5A5),
                errorContainer: Color(hex: 0x2A1418)
            )
        } else {
            return NeuPalette(
                isDark: false,
                accentKind: accent,
                canvas: Color(hex: 0xEDF2FB),
                canvasTop: Color(hex: 0xF3F7FF),
                canvasBottom: Color(hex: 0xE7EEFB),
                surface: Color(hex: 0xF4F7FD),
                recessed: Color(hex: 0xE1E8F5),
                highlight: Color(hex: 0xFFFFFF, alpha: 0.95),
                shade: Color(hex: 0xA9B9D8, alpha: 0.65),
                ink: Color(hex: 0x141A2E),
                muted: Color(hex: 0x535E77),
                outline: Color(hex: 0x76839F),
                accent: Color(hex: accent.lightHex),
                onAccent: .white,
                fill: Color(hex: accent.lightHex),
                onFill: .white,
                primaryContainer: Color.blendHex(accent.lightHex, 0xFFFFFF, amount: 0.84),
                onPrimaryContainer: Color.blendHex(accent.lightHex, 0x000000, amount: 0.55),
                error: Color(hex: 0xB91C1C),
                errorContainer: Color(hex: 0xFFF5F5)
            )
        }
    }

    public func layerColors(_ layer: PlannerLayer) -> (fill: Color, ink: Color, badge: Color) {
        switch layer {
        case .fixed:
            return isDark
                ? (Color(hex: 0x2A3550), Color(hex: 0xDCE3F6), Color(hex: 0x8BA0D0))
                : (Color(hex: 0xDCE3F6), Color(hex: 0x1B2747), Color(hex: 0x4A5A86))
        case .event:
            return isDark
                ? (Color(hex: 0x3D264F), Color(hex: 0xE9D5FF), Color(hex: 0xC084FC))
                : (Color(hex: 0xF3E8FF), Color(hex: 0x581C87), Color(hex: 0x7E22CE))
        case .routine:
            return (primaryContainer, onPrimaryContainer, accent)
        case .task:
            return isDark
                ? (Color(hex: 0x3D2D14), Color(hex: 0xFDE68A), Color(hex: 0xF59E0B))
                : (Color(hex: 0xFEF3C7), Color(hex: 0x78350F), Color(hex: 0xB45309))
        case .urgent:
            return (errorContainer, error, error)
        }
    }

    public func agendaDotColor(_ kind: AgendaKind) -> Color {
        switch kind {
        case .fixed: return isDark ? Color(hex: 0x94A3B8) : Color(hex: 0x475569)
        case .event: return isDark ? Color(hex: 0xC084FC) : Color(hex: 0x7E22CE)
        case .routine: return isDark ? Color(hex: 0x2DD4BF) : Color(hex: 0x0F766E)
        case .task: return isDark ? Color(hex: 0xFBBF24) : Color(hex: 0xB45309)
        }
    }

    public func fitColors(over: Bool) -> (fill: Color, border: Color, text: Color) {
        if over {
            return isDark
                ? (Color(hex: 0x2A1418), Color(hex: 0x7F1D1D), Color(hex: 0xFCA5A5))
                : (Color(hex: 0xFFF5F5), Color(hex: 0xFECACA), Color(hex: 0xB91C1C))
        } else {
            return isDark
                ? (Color(hex: 0x10261B), Color(hex: 0x166534), Color(hex: 0x86EFAC))
                : (Color(hex: 0xF0FDF4), Color(hex: 0xBBF7D0), Color(hex: 0x166534))
        }
    }
}

private struct NeuPaletteKey: EnvironmentKey {
    static let defaultValue: NeuPalette = .of(dark: false, accent: .blue)
}

public extension EnvironmentValues {
    var neu: NeuPalette {
        get { self[NeuPaletteKey.self] }
        set { self[NeuPaletteKey.self] = newValue }
    }
}

// MARK: - Reusable Neumorphic Views

public struct NeuCard<Content: View>: View {
    @Environment(\.neu) private var neu
    let cornerRadius: CGFloat
    let fillColor: Color?
    let borderColor: Color?
    let padding: CGFloat
    let content: () -> Content

    public init(
        cornerRadius: CGFloat = 20,
        fillColor: Color? = nil,
        borderColor: Color? = nil,
        padding: CGFloat = 16,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.cornerRadius = cornerRadius
        self.fillColor = fillColor
        self.borderColor = borderColor
        self.padding = padding
        self.content = content
    }

    public var body: some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content()
            .padding(padding)
            .background(
                shape
                    .fill(fillColor ?? neu.surface)
                    .shadow(color: neu.highlight, radius: 5, x: -3, y: -3)
                    .shadow(color: neu.shade, radius: 7, x: 4, y: 4)
            )
            .overlay(
                shape.stroke(borderColor ?? neu.outline.opacity(0.35), lineWidth: 1)
            )
    }
}

public struct NeuInsetContainer<Content: View>: View {
    @Environment(\.neu) private var neu
    let cornerRadius: CGFloat
    let content: () -> Content

    public init(cornerRadius: CGFloat = 14, @ViewBuilder content: @escaping () -> Content) {
        self.cornerRadius = cornerRadius
        self.content = content
    }

    public var body: some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content()
            .background(shape.fill(neu.recessed))
            .overlay(
                shape.stroke(neu.outline.opacity(0.45), lineWidth: 1)
            )
    }
}

public struct NeuSegmented: View {
    @Environment(\.neu) private var neu
    let options: [String]
    let selected: Int
    let onSelect: (Int) -> Void

    public init(options: [String], selected: Int, onSelect: @escaping (Int) -> Void) {
        self.options = options
        self.selected = selected
        self.onSelect = onSelect
    }

    public var body: some View {
        HStack(spacing: 4) {
            ForEach(Array(options.enumerated()), id: \.offset) { index, label in
                let active = index == selected
                Button {
                    TzMotion.with(TzMotion.spatial) {
                        onSelect(index)
                    }
                } label: {
                    Text(label)
                        .font(.subheadline.weight(active ? .semibold : .medium))
                        .foregroundColor(active ? neu.onFill : neu.ink)
                        .lineLimit(1)
                        .minimumScaleFactor(0.85)
                        .frame(maxWidth: .infinity)
                        .frame(minHeight: 38)
                        .background(
                            Group {
                                if active {
                                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                                        .fill(neu.fill)
                                        .shadow(color: neu.shade.opacity(0.7), radius: 4, x: 2, y: 2)
                                }
                            }
                        )
                }
                .buttonStyle(TzPressStyle())
            }
        }
        .padding(4)
        .background(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .fill(neu.recessed)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(neu.outline.opacity(0.7), lineWidth: 1)
        )
    }
}

public struct NeuPrimaryButton: View {
    @Environment(\.neu) private var neu
    let title: String
    let systemImage: String?
    let fullWidth: Bool
    let compact: Bool
    let disabled: Bool
    let action: () -> Void

    public init(
        _ title: String,
        systemImage: String? = nil,
        fullWidth: Bool = false,
        compact: Bool = false,
        disabled: Bool = false,
        action: @escaping () -> Void
    ) {
        self.title = title
        self.systemImage = systemImage
        self.fullWidth = fullWidth
        self.compact = compact
        self.disabled = disabled
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if let systemImage {
                    Image(systemName: systemImage)
                        .font(compact ? .caption.weight(.semibold) : .subheadline.weight(.semibold))
                }
                Text(title)
                    .font(compact ? .caption.weight(.semibold) : .subheadline.weight(.semibold))
                    .lineLimit(1)
            }
            .foregroundColor(neu.onFill)
            .padding(.horizontal, compact ? 12 : 16)
            .padding(.vertical, compact ? 9 : 12)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .frame(minHeight: compact ? 38 : 44)
            .background(
                Capsule()
                    .fill(disabled ? neu.muted.opacity(0.45) : neu.fill)
                    .shadow(color: disabled ? .clear : neu.shade.opacity(0.75), radius: 5, x: 2, y: 3)
            )
        }
        .buttonStyle(TzPressStyle())
        .disabled(disabled)
    }
}

public struct NeuOutlineButton: View {
    @Environment(\.neu) private var neu
    let title: String
    let systemImage: String?
    let fullWidth: Bool
    let destructive: Bool
    let action: () -> Void

    public init(
        _ title: String,
        systemImage: String? = nil,
        fullWidth: Bool = false,
        destructive: Bool = false,
        action: @escaping () -> Void
    ) {
        self.title = title
        self.systemImage = systemImage
        self.fullWidth = fullWidth
        self.destructive = destructive
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if let systemImage {
                    Image(systemName: systemImage)
                        .font(.subheadline.weight(.medium))
                }
                Text(title)
                    .font(.subheadline.weight(.semibold))
                    .lineLimit(1)
            }
            .foregroundColor(destructive ? neu.error : neu.ink)
            .padding(.horizontal, 14)
            .padding(.vertical, 11)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .frame(minHeight: 44)
            .background(Capsule().fill(neu.surface))
            .overlay(Capsule().stroke(destructive ? neu.error.opacity(0.7) : neu.outline, lineWidth: 1))
        }
        .buttonStyle(TzPressStyle())
    }
}

public struct NeuFillIconButton: View {
    @Environment(\.neu) private var neu
    let systemImage: String
    let label: String
    let action: () -> Void

    public init(systemImage: String, label: String, action: @escaping () -> Void) {
        self.systemImage = systemImage
        self.label = label
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 18, weight: .semibold))
                .foregroundColor(neu.onFill)
                .frame(width: 44, height: 44)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(neu.fill)
                        .shadow(color: neu.shade.opacity(0.75), radius: 5, x: 2, y: 3)
                )
        }
        .buttonStyle(TzPressStyle())
        .accessibilityLabel(label)
    }
}

public struct NeuIconAction: View {
    @Environment(\.neu) private var neu
    let systemImage: String
    let label: String
    let tint: Color?
    let action: () -> Void

    public init(systemImage: String, label: String, tint: Color? = nil, action: @escaping () -> Void) {
        self.systemImage = systemImage
        self.label = label
        self.tint = tint
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 15, weight: .semibold))
                .foregroundColor(tint ?? neu.ink)
                .frame(width: 38, height: 38)
                .background(
                    Circle()
                        .fill(neu.surface)
                        .shadow(color: neu.highlight, radius: 3, x: -2, y: -2)
                        .shadow(color: neu.shade, radius: 4, x: 2, y: 2)
                )
                .overlay(Circle().stroke(neu.outline.opacity(0.65), lineWidth: 1))
        }
        .buttonStyle(TzPressStyle())
        .accessibilityLabel(label)
    }
}

public struct CourseChip: View {
    @Environment(\.neu) private var neu
    let course: String
    let overrides: [String: Int]

    public init(_ course: String, overrides: [String: Int] = [:]) {
        self.course = course
        self.overrides = overrides
    }

    public var body: some View {
        let tone = CourseColors.swatch(course, overrides: overrides).tone(dark: neu.isDark)
        HStack(spacing: 5) {
            Circle()
                .fill(Color(hex: tone.accentHex))
                .frame(width: 7, height: 7)
            Text(course)
                .font(.caption.weight(.semibold))
                .foregroundColor(Color(hex: tone.inkHex))
                .lineLimit(1)
        }
        .padding(.horizontal, 9)
        .padding(.vertical, 4)
        .background(Capsule().fill(Color(hex: tone.containerHex)))
    }
}

public struct FitBadgeView: View {
    @Environment(\.neu) private var neu
    let text: String
    let over: Bool

    public init(_ text: String, over: Bool) {
        self.text = text
        self.over = over
    }

    public var body: some View {
        let colors = neu.fitColors(over: over)
        Text(text)
            .font(.caption.weight(.bold))
            .foregroundColor(colors.text)
            .padding(.horizontal, 9)
            .padding(.vertical, 5)
            .background(RoundedRectangle(cornerRadius: 8, style: .continuous).fill(colors.fill))
            .overlay(RoundedRectangle(cornerRadius: 8, style: .continuous).stroke(colors.border, lineWidth: 1))
    }
}
