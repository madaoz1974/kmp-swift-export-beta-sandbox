package dev.droidkaigi.swiftexport.shared

import dev.droidkaigi.swiftexport.domain.ExportFeatureStatus
import dev.droidkaigi.swiftexport.domain.RecapStats
import dev.droidkaigi.swiftexport.domain.SessionTopic

class RecapShowcase {
    fun eventTitle(): String = "DroidKaigi.collect #32 — 2026 Recap"

    fun kotlinVersion(): String = "Kotlin 2.5.0-RC2 (Swift export Beta)"

    fun loadStats(): RecapStats {
        val topics = listOf(
            SessionTopic(
                title = "export { swift {} }",
                detail = "旧 swiftExport {} から新しい階層 DSL へ刷新",
                status = ExportFeatureStatus.STABLE,
            ),
            SessionTopic(
                title = "rootPackage",
                detail = "旧 flattenPackage から改名しモジュール単位で定義",
                status = ExportFeatureStatus.BETA,
            ),
            SessionTopic(
                title = "自動サブモジュールエクスポート",
                detail = ":domain を明示 export せずに依存グラフから自動解決",
                status = ExportFeatureStatus.BETA,
            ),
            SessionTopic(
                title = "xcodeIntegration { configure(...) }",
                detail = "依存先ごとの可視性や設定を消費側で柔軟に上書き可能",
                status = ExportFeatureStatus.BETA,
            ),
        )
        return RecapStats(topics)
    }
}

