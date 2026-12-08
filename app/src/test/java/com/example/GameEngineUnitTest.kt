package com.example

import com.example.data.BadgeCatalog
import com.example.data.PlayerProgress
import com.example.engine.GameConstants
import com.example.engine.GameEngine
import com.example.engine.GameStatus
import com.example.engine.LevelCatalog
import com.example.notifications.StreakReminderManager
import com.example.ui.theme.GameThemes
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.SoundTimbre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.random.Random

class GameEngineUnitTest {

    @Test
    fun allOneHundredTwentyCampaignLevelsAndTwelveSectorsAreValid() {
        assertEquals(12, LevelCatalog.chapters.size)
        assertEquals(120, LevelCatalog.allMetadata.size)
        for (lvl in 1..120) {
            val def = LevelCatalog.getLevel(lvl)
            assertEquals(lvl, def.meta.number)
            val isBoss = lvl % 10 == 0
            assertEquals(isBoss, def.meta.isBoss)
            assertTrue("Level $lvl must require at least 7 lines", def.meta.targetLines >= 7)
            if (isBoss) {
                assertTrue("Boss level $lvl must have positive bossMaxHp", def.bossMaxHp > 0)
                assertTrue("Boss level $lvl must have seeded obstacle cells", def.seededCells.isNotEmpty())
            }
        }
    }

    @Test
    fun endlessWavesScaleAndHaveMiniBossEveryFiveWaves() {
        val rnd = Random(123)
        val w1 = LevelCatalog.generateEndlessWave(1, rnd)
        val w5 = LevelCatalog.generateEndlessWave(5, rnd)
        assertTrue(w1.meta.targetLines >= 8)
        assertTrue(w5.meta.isBoss)
        assertTrue(w5.bossMaxHp > 0)
        assertTrue(w5.seededCells.isNotEmpty())
    }

    @Test
    fun fifteenVisualThemesScaleUpToThreeSixtyStarsAndFiveAtLaunch() {
        assertEquals(15, GameThemes.all.size)
        assertEquals(15, GameThemes.all.map { it.id }.toSet().size)
        assertEquals(9, SoundTimbre.entries.size)
        assertEquals(10, MusicTrack.entries.size)

        val starterIds = GameThemes.all.filter { it.requiredStars == 0 }.map { it.id }.toSet()
        assertEquals(
            setOf("neon_cyber", "obsidian_glass", "amoled_pure", "pure_light", "material_you"),
            starterIds
        )
        assertEquals(360, GameThemes.all.maxOf { it.requiredStars })
        assertEquals(15, GameThemes.unlockedByStarsCount(360))
        assertTrue(GameThemes.PureLight.isLight)
        assertEquals(androidx.compose.ui.graphics.Color.White, GameThemes.PureLight.bgTop)
        assertEquals(androidx.compose.ui.graphics.Color.White, GameThemes.PureLight.bgBottom)
        assertTrue(GameThemes.all.none { it.id == "mica_liquid_glass" })
    }

    @Test
    fun badgeCatalogTracksStreaksThemesLinesAndAchievementsCorrectly() {
        assertEquals(28, BadgeCatalog.all.size)
        assertEquals(28, BadgeCatalog.all.map { it.id }.toSet().size)

        val emptyBadges = BadgeCatalog.unlockedIds(PlayerProgress())
        assertTrue(emptyBadges.isEmpty())

        val activePlayer = PlayerProgress(
            totalLinesCleared = 1200,
            totalQuadsCleared = 25,
            bestStreakDays = 7,
            maxComboEver = 9,
            bossesDefeated = 12,
            highestUnlockedLevel = 90,
            levelStars = (1..120).associateWith { 3 },
            totalPowerUpsCollected = 120,
            customThemesCreated = 1
        )
        val unlocked = BadgeCatalog.unlockedIds(activePlayer)
        assertTrue(unlocked.contains("first_lines"))
        assertTrue(unlocked.contains("line_hunter"))
        assertTrue(unlocked.contains("line_master"))
        assertTrue(unlocked.contains("quad_virtuoso"))
        assertTrue(unlocked.contains("streak_3"))
        assertTrue(unlocked.contains("streak_7"))
        assertTrue(unlocked.contains("combo_master"))
        assertTrue(unlocked.contains("power_collector"))
        assertTrue(unlocked.contains("boss_slayer"))
        assertTrue(unlocked.contains("boss_legend"))
        assertTrue(unlocked.contains("boss_emperor"))
        assertTrue(unlocked.contains("campaign_40"))
        assertTrue(unlocked.contains("campaign_60"))
        assertTrue(unlocked.contains("campaign_80"))
        assertTrue(unlocked.contains("campaign_100"))
        assertTrue(unlocked.contains("campaign_120"))
        assertTrue(unlocked.contains("stars_360"))
        assertTrue(unlocked.contains("theme_architect"))
        assertTrue(unlocked.contains("themes_6"))
        assertTrue(unlocked.contains("themes_9"))
        assertTrue(unlocked.contains("themes_12"))
        assertTrue(unlocked.contains("themes_14"))
    }

    @Test
    fun firstLaunchProgressDisablesReminderUntilOnboardingAnswered() {
        val fresh = PlayerProgress()
        assertTrue(!fresh.reminderPromptSeen)
        assertTrue(!fresh.streakReminderEnabled)
    }

    @Test
    fun streakReminderSchedulesFutureTimestampAtTargetHourMinute() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 12, 20, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextMillis = StreakReminderManager.computeNextTriggerMillis(
            hour = 19,
            minute = 0,
            nowMillis = now
        )
        assertTrue(nextMillis > now)
        val cal = Calendar.getInstance().apply { timeInMillis = nextMillis }
        assertEquals(19, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(Calendar.MAY, cal.get(Calendar.MONTH))
        assertEquals(13, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun engineSpawnsPieceRotatesHoldsHardDropsAndSupportsTiltSteer() {
        val engine = GameEngine()
        engine.startCampaignLevel(1, 0)
        var snap = engine.snapshot()
        assertEquals(GameStatus.PLAYING, snap.status)
        assertEquals(GameConstants.COLS, snap.visibleGrid.first().size)
        assertEquals(GameConstants.VISIBLE_ROWS, snap.visibleGrid.size)
        assertEquals(3, snap.nextQueue.size)

        val initialPiece = snap.activePiece
        assertNotNull(initialPiece)
        val initialX = initialPiece!!.x

        engine.moveRight()
        snap = engine.snapshot()
        assertTrue(snap.activePiece!!.x >= initialX)

        engine.setTiltInput(-1.0f)
        repeat(20) { engine.step(1f / 60f) }
        snap = engine.snapshot()
        assertTrue(snap.activePiece!!.x <= initialX + 1)
        engine.setTiltInput(0f)

        engine.rotateCW()
        val firstType = engine.snapshot().activePiece!!.type
        engine.holdCurrentPiece()
        snap = engine.snapshot()
        assertEquals(firstType, snap.holdPiece)

        engine.hardDrop()
        snap = engine.snapshot()
        assertTrue("Hard drop must award drop score", snap.score > 0)
        assertTrue("Hard drop must place cells on grid", snap.visibleGrid.any { row -> row.any { it.isOccupied } })
        assertNotEquals(GameStatus.GAME_OVER, snap.status)
    }

    @Test
    fun incrementalStatsDeltaFlushesWithoutDoubleCounting() {
        val engine = GameEngine()
        engine.startEndlessMode(0)
        engine.hardDrop()
        repeat(60) { engine.step(1f / 60f) }

        val firstFlush = engine.consumePendingStatsDelta()
        assertTrue(firstFlush.isEndless)
        val secondFlush = engine.consumePendingStatsDelta()
        assertEquals(0, secondFlush.linesClearedDelta)
        assertEquals(0, secondFlush.quadsDelta)
        assertEquals(0, secondFlush.powerUpsDelta)
    }
}
