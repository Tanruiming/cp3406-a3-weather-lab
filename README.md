# Weather Lab

Weather Lab is a CP3406 Android education app for lower secondary students. Learners read hourly rain probabilities and use them to plan an outdoor class activity in Singapore.

## Learning activity

- **Read the forecast.** Identify an hour with the highest rain probability. Any hour tied for the highest value is accepted.
- **Plan one hour.** Pick the earliest hour with a rain probability of 30% or less.
- **Plan two hours.** Pick the earliest pair of consecutive hours where each hour meets the limit. Selecting a two-hour option highlights both hours on the forecast chart. The planning questions offer **Move Indoors** when no time window qualifies.

Choose **Start Practice** for an offline sample or **Live Forecast Practice** for hourly probabilities from Open-Meteo. Live mode uses the next three complete hours in Singapore local time. If the request fails, retry or switch to the sample. The 30% threshold is a rule for this activity.

**Forecast Simulator** lets learners change each hourly rain probability and choose a one-hour or two-hour activity. They predict the best plan, then select **Check Plan** to reveal the earliest eligible window and its explanation. For example, lowering the middle hour from 40% to 30% connects two previously separated eligible hours. The simulator labels its adjustable values as practice data and works offline. Completed quiz rounds are the source of the statistics.

**Statistics** shows completed rounds and aggregate first-attempt accuracy. A retry gives another chance to learn and preserves the original score. **Settings** lets learners turn answer explanations on or off.

## Run

1. Open the project root in Android Studio and sync Gradle.
2. Install Android SDK 37 and use JDK 25 for the Gradle daemon. The Gradle wrapper is included.
3. Select the **app** configuration and an emulator or device running Android 11 (API 30) or later. Run the app to open **Weather Lab**.

## Implementation

- Kotlin, Jetpack Compose, Material 3, and Navigation Compose implement the four core screens.
- ViewModels receive repositories through factories in `MainActivity`. The forecast repository fetches and validates hourly probabilities. Live practice keeps one forecast snapshot for the round.
- Room stores a round ID and question/correct counts so new three-question rounds can be aggregated with older two-question rounds. Duplicate saves for the same round ID are ignored.
- Preferences DataStore stores the explanation setting. The app uses fixed Singapore coordinates for weather requests and has no device-location permission. It sends no learner scores or preferences to Open-Meteo.
- Forecast rows pair bars and simulator sliders with explicit percentage labels. Choices expose a selected state, and feedback is marked as a polite accessibility live region. The quiz and simulator use the same planning rules.

## Verify

Run these commands from the project root on Windows. Start an emulator or connect a device for the last command.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

Unit tests cover threshold boundaries, ties, consecutive planning windows, midnight, and invalid forecast data. Emulator tests cover first-attempt scoring, both highlighted hours, simulator changes and recreation, settings, and Room persistence. For a live smoke test, open live practice, verify three forecast rows, and confirm that retry and sample practice are available when the network is unavailable.

## Weather data

Hourly data by [Open-Meteo](https://open-meteo.com/en/docs), licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Weather Lab displays each hourly precipitation probability as the time range it represents.
