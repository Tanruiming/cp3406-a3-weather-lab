package com.example.comtanruimingweatherlab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForecastPracticeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun resultsUseFirstAttemptsAndStartOverResetsTheScore() {
        composeRule.onNodeWithText("Start Practice").performClick()

        tapPracticeButton("9–10 am")
        tapPracticeButton("Try Again")
        tapPracticeButton("10–11 am")
        tapPracticeButton("Next Question")
        tapPracticeButton("9–10 am")
        tapPracticeButton("View Results")
        assertScoreDisplayed("1 of 2 correct on the first try")

        tapPracticeButton("Start Over")
        composeRule.onNodeWithText("Question 1 of 2").assertIsDisplayed()

        tapPracticeButton("10–11 am")
        tapPracticeButton("Next Question")
        tapPracticeButton("9–10 am")
        tapPracticeButton("View Results")
        assertScoreDisplayed("2 of 2 correct on the first try")
    }

    private fun assertScoreDisplayed(scoreText: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(scoreText).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(scoreText).assertIsDisplayed()
        composeRule.onNodeWithText("Could not save this score.").assertDoesNotExist()
    }

    private fun tapPracticeButton(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
    }
}
