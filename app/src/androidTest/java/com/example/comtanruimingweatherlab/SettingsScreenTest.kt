package com.example.comtanruimingweatherlab

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun disablingExplanationsPersistsAndKeepsAnswerFeedback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepository(context.settingsDataStore)
        val originalPreference = runBlocking {
            withTimeout(5_000) { repository.showExplanations.first() }
        }
        val explanationSwitch = hasText("Show answer explanations") and isEnabled()

        try {
            if (!originalPreference) {
                runBlocking { repository.setShowExplanations(true) }
            }

            composeRule.onNodeWithText("Settings").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(explanationSwitch and isOn())
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNode(explanationSwitch)
                .performScrollTo()
                .assertIsOn()
                .performSemanticsAction(SemanticsActions.OnClick)
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(explanationSwitch and isOff())
                    .fetchSemanticsNodes().isNotEmpty()
            }
            val persistedPreference = runBlocking {
                withTimeout(5_000) { repository.showExplanations.first() }
            }
            assertFalse(persistedPreference)

            composeRule.activityRule.scenario.recreate()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodes(explanationSwitch and isOff())
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNode(explanationSwitch).assertIsOff()

            composeRule.onNodeWithText("Back to Home").performClick()
            composeRule.onNodeWithText("Start Practice").performClick()
            composeRule.onNode(hasText("9:00–10:00") and hasClickAction()).performScrollTo().performClick()
            composeRule.onNodeWithText("Check Answer").performScrollTo().performClick()
            composeRule.onNodeWithText("Not quite.").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("forecast-answer-explanation").assertDoesNotExist()
        } finally {
            runBlocking { repository.setShowExplanations(originalPreference) }
        }
    }
}
