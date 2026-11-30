package com.example.comtanruimingweatherlab

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PracticeStatisticsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun statisticsPageShowsCurrentSavedDataAndReturnsHome() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = PracticeRepository(PracticeDatabase.getInstance(context).practiceRoundDao())
        val stats = readStats(repository)

        composeRule.onNodeWithText("Statistics").performClick()
        if (stats.completedRounds == 0) {
            assertEventuallyDisplayed("Complete a practice round to see your statistics.")
        } else {
            val accuracy = (100.0 * stats.correctAnswers / stats.totalQuestions).roundToInt()
            assertEventuallyDisplayed("Completed rounds: ${stats.completedRounds}")
            composeRule.onNodeWithText("First-attempt accuracy: $accuracy%").assertIsDisplayed()
        }

        composeRule.onNodeWithText("Back to Home").performClick()
        composeRule.onNodeWithText("Start Practice").assertIsDisplayed()
    }

    @Test
    fun roundsSurviveReopeningAndRepeatedSaveDoesNotChangeTheScore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "practice-statistics-test-${UUID.randomUUID()}.db"

        try {
            withTestDatabase(context, databaseName) { repository ->
                assertEquals(PracticeStats(0, 0, 0), readStats(repository))

                runBlocking {
                    repository.saveRound(PracticeRound("first", 1, 2))
                    repository.saveRound(PracticeRound("first", 2, 2))
                    repository.saveRound(PracticeRound("second", 2, 3))
                }
            }

            withTestDatabase(context, databaseName) { repository ->
                assertEquals(PracticeStats(2, 3, 5), readStats(repository))
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    private fun withTestDatabase(
        context: Context,
        databaseName: String,
        block: (PracticeRepository) -> Unit
    ) {
        val database = Room.databaseBuilder(context, PracticeDatabase::class.java, databaseName).build()
        try {
            block(PracticeRepository(database.practiceRoundDao()))
        } finally {
            database.close()
        }
    }

    private fun readStats(repository: PracticeRepository): PracticeStats = runBlocking {
        withTimeout(10_000) { repository.observeStats().first() }
    }

    private fun assertEventuallyDisplayed(text: String) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(text).assertIsDisplayed()
    }
}
