package com.example.comtanruimingweatherlab

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForecastPracticeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun resultsUseFirstAttemptsAndStartOverResetsTheScore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settings = SettingsRepository(context.settingsDataStore)
        val savedPreference = runBlocking { settings.showExplanations.first() }
        try {
            runBlocking { settings.setShowExplanations(true) }
            verifyPracticeAndScore()
        } finally {
            runBlocking { settings.setShowExplanations(savedPreference) }
        }
    }

    private fun verifyPracticeAndScore() {
        composeRule.onNodeWithText("Start Practice").performClick()

        answer("9:00–10:00")
        tapPracticeButton("Try Again")
        answer("10:00–11:00")
        tapPracticeButton("Next Step")
        answer("9:00–10:00")
        tapPracticeButton("Next Step")
        tapPracticeButton("9:00–11:00")
        composeRule.onNodeWithTag("forecast-hour-0").assertIsSelected()
        composeRule.onNodeWithTag("forecast-hour-1").assertIsSelected()
        composeRule.onNodeWithTag("forecast-hour-2").assertIsNotSelected()
        tapPracticeButton("Check Answer")
        composeRule.onNodeWithTag("forecast-answer-explanation").performScrollTo()
        composeRule.onNodeWithText("10:00–11:00 is at 40%, above the 30% limit.").assertIsDisplayed()
        tapPracticeButton("Try Again")
        answer("Move Indoors")
        tapPracticeButton("View Results")
        assertScoreDisplayed("1 of 3 correct on the first try")

        tapPracticeButton("Start Over")
        composeRule.onNodeWithText("Step 1 of 3").assertIsDisplayed()

        answer("10:00–11:00")
        tapPracticeButton("Next Step")
        answer("9:00–10:00")
        tapPracticeButton("Next Step")
        answer("Move Indoors")
        tapPracticeButton("View Results")
        assertScoreDisplayed("3 of 3 correct on the first try")
    }

    private fun answer(text: String) {
        tapPracticeButton(text)
        tapPracticeButton("Check Answer")
    }

    private fun assertScoreDisplayed(scoreText: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(scoreText).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(scoreText).assertIsDisplayed()
        composeRule.onNodeWithText("Could not save this score.").assertDoesNotExist()
    }

    private fun tapPracticeButton(text: String) {
        composeRule.onNode(hasText(text) and hasClickAction()).performScrollTo().performClick()
    }
}
