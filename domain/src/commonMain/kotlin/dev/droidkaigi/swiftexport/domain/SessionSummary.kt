package dev.droidkaigi.swiftexport.domain

enum class ExportFeatureStatus {
    ALPHA,
    BETA,
    STABLE,
}

data class SessionTopic(
    val title: String,
    val detail: String,
    val status: ExportFeatureStatus,
)

class RecapStats(
    val topics: List<SessionTopic>,
) {
    fun betaCount(): Int = topics.count { it.status == ExportFeatureStatus.BETA }

    fun summaryLine(): String =
        "${topics.size} topics (${betaCount()} Beta in Kotlin 2.5.0-RC2)"
}

