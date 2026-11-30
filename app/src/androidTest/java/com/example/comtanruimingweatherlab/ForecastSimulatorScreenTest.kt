package com.example.comtanruimingweatherlab

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForecastSimulatorScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun learnerCanPredictAndSeeTheEffectOfChangingTheMiddleHour() {
        tap("Forecast Simulator")
        tap("Move Indoors")
        tap("Check Plan")
        assertPlan("Move Indoors")

        composeRule.onNodeWithTag("forecast-rain-probability-1")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> setProgress(30f) }

        composeRule.onNodeWithText("Best plan: Move Indoors").assertDoesNotExist()
        composeRule.onNodeWithText("Check Plan").assertIsNotEnabled()

        tap("9:00–11:00")
        tap("Check Plan")
        assertPlan("9:00–11:00")
        composeRule.onNodeWithTag("forecast-hour-0").assertIsSelected()
        composeRule.onNodeWithTag("forecast-hour-1").assertIsSelected()
        composeRule.onNodeWithTag("forecast-hour-2").assertIsNotSelected()

        composeRule.activityRule.scenario.recreate()
        assertPlan("9:00–11:00")

        tap("1 hour")
        tap("9:00–10:00")
        tap("Check Plan")
        assertPlan("9:00–10:00")
    }

    private fun assertPlan(plan: String) {
        composeRule.onNodeWithText("Best plan: $plan").performScrollTo().assertIsDisplayed()
    }

    private fun tap(label: String) {
        composeRule.onNode(hasText(label) and hasClickAction()).performScrollTo().performClick()
    }
}
