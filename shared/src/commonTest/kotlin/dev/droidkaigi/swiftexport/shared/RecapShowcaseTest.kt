package dev.droidkaigi.swiftexport.shared

import dev.droidkaigi.swiftexport.domain.ExportFeatureStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Android Studio 上でブレークポイントを貼って Kotlin ロジックをデバッグ実行するためのテスト。
 * ガターの実行アイコン（Debug）から :shared / :domain の処理をステップ実行できます。
 */
class RecapShowcaseTest {
    @Test
    fun loadStatsReturnsAllBetaTopics() {
        val showcase = RecapShowcase()
        val stats = showcase.loadStats()

        assertEquals(4, stats.topics.size)
        assertEquals(4, stats.betaCount())
        assertTrue(stats.topics.all { it.status == ExportFeatureStatus.BETA })
        assertEquals("4 topics (4 Beta in Kotlin 2.5.0-RC2)", stats.summaryLine())
    }
}

