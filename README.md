# LiftQuest

A gamified gym progress tracker for Android. Log your workouts, earn XP, level up and climb through personal rank tiers, all offline and just for you.

Built with Kotlin and Jetpack Compose for the **Programming Mobile Devices (SOFT7035)** module at Munster Technological University, Cork.

## The problem

Most gym trackers are spreadsheets with a UI. They record numbers but give little reason to come back. LiftQuest keeps the useful part (logging sets, reps and weight, and seeing progress over time) and adds a game layer so consistency feels rewarding.

**Target audience:** beginner to intermediate gym-goers who want motivation and simple progress tracking without social pressure or subscriptions.

## Features

| Feature | Description |
|---|---|
| Exercise library | 19 sample exercises filtered by muscle group, a details screen with your stats, and a form to add (and delete) custom exercises |
| Workout logging | Record sets, reps and weight for each exercise in a session, with a summary of the XP earned and recent workouts on the home screen |
| XP and levels | Earn XP for every set, personal record, finished workout and training streak |
| Personal ranks | Bronze, Silver, Gold, Platinum and Diamond tiers based on your level, each with an animated gem badge and a rank-up celebration |
| Achievements | Five unlockable milestones (first workout, 10 workouts, first personal record, 7-day streak, Silver rank) shown as locked or unlocked |
| Progress chart | Line chart of your best weight per workout for any exercise you have logged |
| Settings | Dark mode switch (remembered between launches) and a reset-all-data option |

## XP and rank system

| Action | XP |
|---|---|
| Completed set | 10 to 30 |
| New personal record | +50 |
| Finished workout | +100 |
| Daily streak bonus | +10 per day in a row, capped at 50 |
| Weight adjustment | Set XP is multiplied by 0.7 to 1.5 compared with your usual weight for that exercise. It only applies once you have logged 6 sets of it, so new users are never penalised |

Level `n` needs `100 x n` XP.

| Rank | Levels |
|---|---|
| Bronze | 1 to 9 |
| Silver | 10 to 19 |
| Gold | 20 to 29 |
| Platinum | 30 to 39 |
| Diamond | 40+ |

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material Design 3 |
| Navigation | Navigation Compose |
| Architecture | MVVM (UI, ViewModel with StateFlow, Repository, Room) |
| Database | Room (SQLite) |
| Settings storage | DataStore (dark mode) |

## Database design

Room entities: `Exercise`, `Workout`, `WorkoutSet`, `UserProfile`, `Achievement`.

- A `Workout` has many `WorkoutSet` rows. Each set belongs to one `Exercise`, and deleting a workout or an exercise cascades to its sets.
- `UserProfile` is a single row holding total XP, current streak and the last workout day. Level and rank are calculated from total XP, never stored.
- `Achievement` rows are seeded as locked and updated when unlocked.
- Sample exercises and the default achievements are seeded on first launch.

## Architecture

```
UI (Compose screens)
        |
   ViewModel (StateFlow)
        |
    Repository
        |
   Room database
```

The `domain` package (`XpEngine`, `Rank`, `StreakEngine`) holds the XP, level and rank rules in plain Kotlin so they stay separate from the UI and can be unit tested.

The streak currently uses a simple rule: a workout on the day after your last one adds 1, a second workout on the same day changes nothing, and a missed day resets it to 1. `StreakEngine` contains the fuller training-schedule and grace-day logic with unit tests, but it is not wired into the app yet (see Future work).

## Screens

- Home: level, animated XP bar, rank gem, streak, recent workouts and the start workout button
- Exercises: list with muscle group filters, exercise details and the add exercise form
- Workout: choose exercises, log sets, finish and see the XP summary
- Progress: weight chart per exercise and the achievements list
- Settings: dark mode and reset data

## Screenshots & Video

<-- see screenshot folder -->
## Getting started

1. Clone the repository.
2. Open the project in Android Studio.
3. Let Gradle sync.
4. Run on an emulator or a physical device (minSdk 35).

Run the unit tests for the XP and streak rules with `./gradlew test`, or right-click the `test` folder in Android Studio and choose Run.

## Future work

- Daily and morning-of-workout reminders using WorkManager
- First-launch onboarding to choose a weekly training schedule, with the full streak and grace-day rules from `StreakEngine`
- Animated exercise demonstrations and remote image loading
- Optional login and an opt-in leaderboard by rank (would need a backend)

## Author

Jakub Orlowski, BSc (Hons) Software Development, MTU Cork.
