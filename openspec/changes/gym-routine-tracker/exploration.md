# Exploration: Gym Routine Tracker

> **Change**: gym-routine-tracker
> **Date**: 2026-07-08
> **Status**: Draft
> **Project**: appgym

## Executive Summary

A native Android app for following and logging gym workouts. The user opens the app at the gym, sees their planned exercises for the day, logs sets (reps × weight) in real time with rest timers between sets, and can review past workouts to track progress. First version focuses on the core loop — routine management, workout session logging, and basic history — with optional features like body measurements, charts, and dark mode deferred.

## Core Concept

**"Following a gym routine" means:**

The user has a structured training plan — for example, Push/Pull/Legs, Upper/Lower, or a bro split (Chest/Triceps, Back/Biceps, etc.). Each day maps to a specific workout containing a list of exercises, each with target sets, reps, and weight.

The daily experience:

1. **Arrive at the gym** → open the app → see today's scheduled workout
2. **Start session** → list of exercises with target sets/reps/weight
3. **Log each set** → enter actual reps and weight performed (or use quick +/- buttons)
4. **Rest timer** → auto-starts between sets (configurable duration)
5. **Finish workout** → save session → see summary (total volume, duration, exercises completed)
6. **Later** → browse history, compare performance over time

This is **not** an exercise library, social network, or meal planner — it's a focused session logger.

## Core Features

### Must-Have (v1)

| Feature | Description |
|---------|-------------|
| **Routine Management** | Create, edit, delete workout routines. Each routine has a name and contains ordered exercises. |
| **Exercise Library** | Built-in catalog of common exercises (name, muscle group, optional notes). Users can add custom exercises. |
| **Workout Session** | Start a session from a routine, see exercise list with targets, log sets in sequence. |
| **Set Logging** | Track weight (kg/lbs), reps, and optionally RPE. Quick-increment buttons for common values. |
| **Rest Timer** | Countdown timer between sets. Configurable per-exercise or default. Sound/vibration alert. |
| **Workout History** | Past sessions listed by date. Tap to see full detail: exercises performed, sets logged, total volume. |
| **Progress Overview** | For each exercise, show last 5-10 sessions' weight/reps so user can see if they're progressing. |
| **Offline-First** | All data stored locally. No cloud dependency at all. |
| **Dark Mode** | Gym lighting is often dim — dark theme by default, with light theme option. |

### Nice-to-Have (post-v1)

| Feature | Rationale |
|---------|-----------|
| **Body Measurements** | Weight, body fat, circumference tracking. Not core to the workout loop. |
| **Progressive Overload Suggestions** | Auto-suggest weight increases based on rep targets. Requires logic that needs real usage data. |
| **Warm-Up Sets** | Separate logging for warm-up vs working sets. Adds UI complexity. |
| **Dropsets / Supersets / AMRAP** | Advanced set types. Small user segment, significant complexity in data model and UI. |
| **Charts & Graphs** | Progress visualization. Could be v1.1 but not blocking core functionality. |
| **Data Export (CSV/JSON)** | Useful but not essential for daily use. |
| **Customizable Rest Timer** | Smart timers that adapt based on set difficulty. Overengineering for v1. |
| **Wear OS Companion** | Watch app for quick logging. Entirely separate surface. |
| **Backup / Sync** | No cloud — could do local file backup. Low priority for v1. |
| **BAT Script Web Converter** | Mentioned in config but unclear intent. Separate track — explore later. |

## User Flows

### Flow 1: First Launch & Setup

```
App Launch → Empty State → "Create Your First Routine"
                 ↓
         Routine Name (e.g., "Push Day")
                 ↓
         Add Exercise from Library → Target Sets x Reps x Weight
                 ↓
         Repeat for all exercises → Save Routine
                 ↓
         Return to Home
```

**Home screen**: Shows "Today's Workout" if a routine is scheduled for today, or a list of routines to pick from.

### Flow 2: Training Session (the core loop)

```
Home → Tap "Start" on a Routine
         ↓
    [Workout Active] — Shows ordered exercise list
         ↓
    Tap Exercise → Exercise Detail Screen
         ↓
    Shows: target 3×10 @ 40kg
    Empty slots for sets:
      Set 1: __ reps × __ kg  [✓]
      Set 2: __ reps × __ kg  [✓]
      Set 3: __ reps × __ kg  [✓]
         ↓
    Log Set 1 → Auto-start Rest Timer (90s)
         ↓
    Timer ends (sound) → Log Set 2 → Rest Timer
         ↓
    All sets done → Checkmark → Back to Exercise List
         ↓
    Next exercise → Repeat
         ↓
    Last exercise done → "Finish Workout"
         ↓
    Summary Screen: Duration, total volume, exercises completed
         ↓
    Save → Back to Home
```

### Flow 3: Viewing History

```
Home → "History" tab
         ↓
    List: Date | Routine Name | Duration | Volume
         ↓
    Tap session → Session Detail
         ↓
    For each exercise:
      Exercise Name
      Set 1: 10 reps × 40 kg
      Set 2: 10 reps × 42.5 kg  ← progress visible inline
      Set 3: 8 reps × 42.5 kg
         ↓
    "View Progress" on an exercise → Shows last N sessions' sets
```

## Data Entities

### Entity-Relationship

```
ExerciseCatalog               Routine
┌─────────────────┐           ┌──────────────────────┐
│ id (PK)          │          │ id (PK)               │
│ name             │◄─────────│ name                  │
│ muscle_group     │          │ notes (optional)       │
│ description      │          │ created_at             │
│ created_at       │          │ updated_at             │
└─────────────────┘           └──────────┬───────────┘
       ▲                                 │
       │ Routines_Exercises              │ 1
       │ (join table)                    │
       │ ┌────────────────────┐          │
       └─┤ routine_id (FK)    │          │
         │ exercise_id (FK)   │          │
         │ sort_order         │          │
         │ target_sets (int)  │          │
         │ target_reps (int)  │          │
         │ target_weight (real)│          │
         │ rest_seconds (int) │          │
         └────────┬───────────┘          │
                  │                      │
         ┌────────┴───────────┐          │
         │ WorkoutSession     │          │
         │ ┌──────────────────┴──┐       │
         │ │ id (PK)             │       │
         │ │ routine_id (FK)     │───────┘
         │ │ started_at (datetime)│
         │ │ finished_at (datetime)│
         │ │ notes (optional)    │
         │ └─────────┬───────────┘
         │           │ 1
         │           │
         │ WorkoutSet│
         │ ┌─────────┴───────────┐
         │ │ id (PK)             │
         │ │ session_id (FK)     │
         │ │ exercise_id (FK)    │───→ ExerciseCatalog (for display)
         │ │ set_number (int)    │
         │ │ reps (int)          │
         │ │ weight (real)       │
         │ │ rpe (real, optional)│
         │ │ completed_at (datetime)│
         │ └─────────────────────┘
         │
         └── BodyMeasurement (deferred)
             ┌──────────────────────┐
             │ id (PK)              │
             │ date (datetime)      │
             │ weight_kg (real)     │
             │ body_fat_pct (real)  │
             │ notes (optional)     │
             └──────────────────────┘
```

### Entity Details

| Entity | Key Fields | Notes |
|--------|-----------|-------|
| **ExerciseCatalog** | id, name, muscle_group, description | Seeded with ~50 common exercises. Users can add custom ones. |
| **Routine** | id, name, notes, created_at, updated_at | A workout template (e.g., "Push Day A") |
| **RoutineExercise** | id, routine_id, exercise_id, sort_order, target_sets, target_reps, target_weight, rest_seconds | Join table with target data. Order matters. |
| **WorkoutSession** | id, routine_id, started_at, finished_at, notes | One session = one gym visit following one routine |
| **WorkoutSet** | id, session_id, exercise_id, set_number, reps, weight, rpe, completed_at | Each individual set performed. |
| **BodyMeasurement** | id, date, weight_kg, body_fat_pct, notes | Nice-to-have, deferred to post-v1. |

## Technical Considerations

### Build & SDK

| Concern | Analysis |
|---------|----------|
| **Android SDK** | Not installed. Must install Android SDK (command-line tools) and accept licenses. The `sdkmanager` CLI is the path. |
| **Java version** | OpenJDK 11 or 17. Android supports Java 11 source level with desugaring for some Java 17 features. Target Java 11 for maximum compatibility. |
| **Build System** | **CRITICAL DECISION**: Android's standard build system is **Gradle** with the Android Gradle Plugin (AGP). Maven has an `android-maven-plugin` but it's deprecated and broken for modern Android. **Recommendation**: Use Gradle wrapper even though Maven is installed. The Android ecosystem does not work well with Maven. We'll use `gradlew` (Gradle Wrapper) which self-bootstraps and avoids requiring a system Gradle install. |

### Architecture

```
Presentation Layer (Activities / Fragments)
        │
        ↓
   ViewModel Layer (Android Architecture Components)
        │
        ↓
   Repository Layer (single source of truth)
        │
        ↓
   Room Database (SQLite via Room ORM)
```

- **MVVM** with Android Architecture Components (ViewModel + LiveData/Flow)
- **Repository pattern** to abstract data sources
- **Room** for local persistence (type-safe SQLite wrapper, built-in migration support)
- Single-Activity architecture with Navigation Component for fragment transitions

### Storage

**Room Database** (recommended over raw SQLite):
- Auto-generates DAO implementations
- Compile-time SQL verification
- Built-in migration support (version upgrades)
- Integrates with LiveData/Flow for reactive UI updates
- Minimal boilerplate for CRUD operations

Alternative considered — raw SQLite with `SQLiteOpenHelper`:
- Lower learning curve, no annotations
- But: manual migration management, no compile-time query checking, more boilerplate for CRUD
- **Verdict**: Room wins for maintainability, even for a simple schema.

### Package Structure

```
com.appgym
├── App.kt (or .java)           ← Application class
├── MainActivity.kt              ← Single Activity
├── data/
│   ├── db/
│   │   ├── AppDatabase.java     ← Room database
│   │   └── Migrations.java      ← Migration strategies
│   ├── dao/
│   │   ├── ExerciseDao.java
│   │   ├── RoutineDao.java
│   │   ├── SessionDao.java
│   │   └── WorkoutSetDao.java
│   ├── model/
│   │   ├── ExerciseCatalog.java
│   │   ├── Routine.java
│   │   ├── RoutineExercise.java
│   │   ├── WorkoutSession.java
│   │   ├── WorkoutSet.java
│   │   └── BodyMeasurement.java
│   └── repository/
│       ├── RoutineRepository.java
│       ├── SessionRepository.java
│       └── ExerciseRepository.java
├── ui/
│   ├── home/
│   │   ├── HomeFragment.java
│   │   └── HomeViewModel.java
│   ├── routine/
│   │   ├── RoutineListFragment.java
│   │   ├── RoutineDetailFragment.java
│   │   ├── RoutineEditFragment.java
│   │   └── RoutineViewModel.java
│   ├── workout/
│   │   ├── WorkoutSessionFragment.java
│   │   ├── ExerciseLogFragment.java
│   │   └── WorkoutViewModel.java
│   ├── history/
│   │   ├── HistoryFragment.java
│   │   ├── SessionDetailFragment.java
│   │   └── HistoryViewModel.java
│   └── exercise/
│       ├── ExerciseCatalogFragment.java
│       └── ExerciseViewModel.java
└── util/
    ├── RestTimerHelper.java
    ├── VolumeCalculator.java
    └── DateUtils.java
```

### Screen Map (Navigation)

```
HomeFragment (routines list + today's workout)
  ├── RoutineEditFragment (create/edit routine)
  │     └── ExercisePickerDialog (browse library, add to routine)
  ├── WorkoutSessionFragment (active workout, exercise list)
  │     └── ExerciseLogFragment (log sets for one exercise)
  │           └── RestTimerDialog (countdown overlay)
  ├── HistoryFragment (past sessions list)
  │     └── SessionDetailFragment (full session breakdown)
  │           └── ProgressFragment (exercise progress over time)
  └── SettingsFragment (units, theme, about)
```

### Seeded Exercise Library

Ship with ~50 common exercises pre-populated (via Room `prepackagedDatabase` or SQL asset):
- Push: Bench Press, Incline DB Press, Overhead Press, Dips, Lateral Raises, Triceps Pushdown...
- Pull: Deadlift, Barbell Row, Pull-Ups, Lat Pulldown, Face Pull, Barbell Curl...
- Legs: Squat, Leg Press, RDL, Hamstring Curl, Leg Extension, Calf Raises...
- Accessories: Plank, Crunches, Back Extensions, Farmer Walks...

Users can add custom exercises not in the seed data.

## Scope Boundaries

### What v1 IS

A focused, single-purpose app for logging gym workouts with:
- Pre-built exercise library (50+ exercises)
- Create/Edit/Delete workout routines
- Start a workout session and log sets in real time
- Basic rest timer (configurable default, per-exercise override)
- History with session detail
- Per-exercise progress view (last N sessions)
- Dark theme by default, light theme option
- Metric and imperial units (kg/lbs toggle)
- Fully offline, no network permissions needed

### What v1 IS NOT

- ❌ No user accounts or sync
- ❌ No cloud backup
- ❌ No social features
- ❌ No Wear OS app
- ❌ No meal/nutrition tracking
- ❌ No exercise animations or video
- ❌ No AI/ML features (e.g., auto weight suggestions)
- ❌ No warm-up / dropset / superset distinction (all sets are "working sets")
- ❌ No body measurement tracking
- ❌ No charts/graphs (text-based progress only)
- ❌ No BAT script web conversion (deferred — needs separate exploration)

## Open Questions

The following need clarification from the user before moving forward:

1. **Routine scheduling**: Does the user want a calendar/schedule (e.g., "Push on Mon/Thu, Pull on Tue/Fri") or simply pick a routine manually each session? Calendar adds complexity.

2. **Rest timer default**: What's the default rest time? 90s is standard for hypertrophy, but the user may prefer 60s or 120s.

3. **Units**: kg or lbs? Both? A toggle is easy but needs a default.

4. **Pre-seeded exercises**: Is the user happy with a built-in list of common exercises, or do they want an empty library they populate themselves?

5. **Progress metric**: "Progress" can mean different things — seeing last session's numbers for the same exercise? Total volume over time? Estimated 1RM trends? What matters most to this user?

6. **RPE logging**: Rate of Perceived Exertion (1-10) — useful for intermediate lifters but may be confusing for beginners. Include in v1 or defer?

7. **BAT script web conversion**: The config mentions a BAT-script web conversion. What does that mean? Convert the Android app to a web app via a batch script? That seems like a separate track that needs independent exploration.

8. **Tablet layout**: v1 phone-only, or should we consider tablet layouts from the start?

9. **minSdkVersion**: What's the minimum Android version to support? API 26 (Android 8.0) is a safe minimum in 2026 and covers ~98% of devices.

## Risks

| Risk | Impact | Mitigation |
|------|--------|-----------|
| **Android SDK not installed** | Cannot compile or test. | Install command-line SDK tools via `sdkmanager`. Document setup steps. |
| **Build system mismatch** | Maven is installed but Android needs Gradle/AGP. | Accept Gradle as the build system. Use Gradle wrapper — no system install needed. Document why Maven won't work for Android. Clear this with the user upfront. |
| **No Git repository** | No version control, no rollback, no branching for SDD pipeline. | Init Git repo early. Add `.gitignore` for Android. |
| **Greenfield complexity** | No build files, no project structure, no SDK configured — everything from scratch. | Use `android init` via Android Studio command-line tools or manually scaffold. Document each step. |
| **No device/emulator for testing** | Cannot verify the app works. | Use Android Emulator (via AVD) or connect a physical device via USB. Document setup. |
| **Room/MVVM learning curve** | If the user is new to Android architecture components, Room annotations, ViewModels, and Navigation Component add complexity. | Start simple: basic Activities with manual SQLite if necessary. But recommend Room for maintainability. Tradeoff: initial learning vs long-term benefit. |
| **BAT script web conversion** | If attempted as a side track, it's likely infeasible for a native Android app. | Defer. Explore separately. Don't let it distract from the v1 Android app. |
| **Permission requirements** | None expected for v1 (no network, no camera, no location). Low risk. | Ensure manifest only declares `VIBRATE` for rest timer. |
| **APK distribution** | User needs `.apk` for installation. Must be signed (debug or release). | Configure signing in Gradle. Document `./gradlew assembleRelease` for APK output. |
