import SwiftUI
import Shared
import Domain

struct ContentView: View {
    private let showcase = RecapShowcase()

    var body: some View {
        let stats: RecapStats = showcase.loadStats()

        NavigationStack {
            List {
                Section {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(showcase.eventTitle())
                            .font(.headline)
                        Text(showcase.kotlinVersion())
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                        Text(stats.summaryLine())
                            .font(.caption)
                            .foregroundStyle(.blue)
                            .padding(.top, 2)
                    }
                    .padding(.vertical, 4)
                } header: {
                    Text("From :shared (import Shared)")
                }

                Section {
                    ForEach(Array(stats.topics.enumerated()), id: \.offset) { _, topic in
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text(topic.title)
                                    .font(.headline)
                                Spacer()
                                Text(statusLabel(for: topic.status))
                                    .font(.caption2.bold())
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 3)
                                    .background(statusColor(for: topic.status).opacity(0.15))
                                    .foregroundStyle(statusColor(for: topic.status))
                                    .clipShape(Capsule())
                            }
                            Text(topic.detail)
                                .font(.subheadline)
                                .foregroundStyle(.secondary)
                        }
                        .padding(.vertical, 4)
                    }
                } header: {
                    Text("From :domain (import Domain — Auto-Exported)")
                }
            }
            .navigationTitle("Swift Export Beta")
        }
    }

    private func statusLabel(for status: ExportFeatureStatus) -> String {
        switch status {
        case .ALPHA:
            return "ALPHA"
        case .BETA:
            return "BETA"
        case .STABLE:
            return "STABLE"
        }
    }

    private func statusColor(for status: ExportFeatureStatus) -> Color {
        switch status {
        case .ALPHA:
            return .orange
        case .BETA:
            return .blue
        case .STABLE:
            return .green
        }
    }
}

#Preview {
    ContentView()
}

