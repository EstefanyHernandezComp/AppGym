# Tasks: Gym Routine Tracker v1

## Review Workload Forecast

| Field | Value |
|-------|-------|
| Estimated changed lines | ~2200 |
| 400-line budget risk | High |
| Chained PRs recommended | Yes |
| Suggested split | PR 1 → PR 2 → PR 3 → PR 4 |
| Delivery strategy | ask-on-risk |
| Chain strategy | feature-branch-chain |

Decision needed before apply: No
Chained PRs recommended: Yes
Chain strategy: feature-branch-chain
400-line budget risk: High

### Suggested Work Units

| Unit | Goal | Likely PR | Notes |
|------|------|-----------|-------|
| 1 | Project scaffold + Data layer | PR 1 | Base: main. Gradle, entities, DAOs, DB, seeds, Repository |
| 2 | Routines + History UI | PR 2 | Base: main (after PR1). Read-only views, RecyclerViews |
| 3 | Workout logging + Rest Timer | PR 3 | Base: main (after PR2). Core interaction, weight input, timer service |
| 4 | Calendar + Integration polish | PR 4 | Base: main (after PR3). Week strip, bottom nav, final wiring |

## Phase 1: Project Scaffold

- [x] 1.1 Create root + app `build.gradle` with AGP, Room, Navigation, LiveData deps [spec: all; ~80 lines]
- [x] 1.2 Create `AndroidManifest.xml` with Activity + FOREGROUND_SERVICE permission [spec: rest-timer#49-55; ~30 lines]
- [x] 1.3 Create `com.appgym.MainActivity` with NavHostFragment [design: ADR-3; ~40 lines]
- [x] 1.4 Create `com.appgym.ViewModelFactory` for manual DI [design: ADR-2; ~50 lines]

## Phase 2: Data Layer

- [x] 2.1 Create 5 Room entities: Exercise, RoutineTemplate, RoutineExercise, WorkoutSession, WorkoutExercise [design: entities; ~150 lines]
- [x] 2.2 Create 2 @Relation POJOs: RoutineWithExercises, WorkoutExerciseWithDetails [design: relations; ~40 lines]
- [x] 2.3 Create 4 DAOs: ExerciseDao, RoutineTemplateDao, WorkoutSessionDao, WorkoutExerciseDao [design: DAOs; ~80 lines]
- [x] 2.4 Create AppDatabase version 1 with callback [design: DB; ~40 lines]
- [x] 2.5 Create SeedData: 37 exercises, 4 routines, 24 join rows [spec: exercise-catalog#25-81, routine-templates#9-66; ~160 lines]
- [x] 2.6 Create Repository wrapping all DAOs [design: repo; ~60 lines]

## Phase 3: Routines + Exercises UI

- [ ] 3.1 Create RoutineListViewModel exposing getRoutines() [spec: routine-templates#53-73; ~30 lines]
- [ ] 3.2 Create RoutineListFragment + RecyclerView layout with 4 routine cards [spec: routine-templates#53-73; ~80 lines]
- [ ] 3.3 Create routine detail layout: 6 exercises with order, sets, reps, muscle group [spec: routine-templates#60-66; ~60 lines]

## Phase 4: Workout Logging

- [ ] 4.1 Create WorkoutViewModel: startWorkout, recordWeight, completeWorkout, discardWorkout [spec: workout-logging#9-87; ~80 lines]
- [ ] 4.2 Create WorkoutFragment: exercise list + kg weight input fields + validation [spec: workout-logging#32-53; ~90 lines]
- [ ] 4.3 Create session summary showing recorded/null weights [spec: workout-logging#58-73; ~40 lines]
- [ ] 4.4 Implement interrupted session resume: query IN_PROGRESS on init [spec: workout-logging#74-81; ~30 lines]
- [ ] 4.5 Wire navigation RoutineList → Workout via NavComponent [design: nav-graph; ~20 lines]

## Phase 5: Calendar

- [ ] 5.1 Create WeekCalendarViewModel: week computation, getCompletedDays() query [spec: weekly-calendar#9-37; ~50 lines]
- [ ] 5.2 Create WeekCalendarFragment: horizontal Mon-Sun strip + progress counter [spec: weekly-calendar#38-55; ~80 lines]
- [ ] 5.3 Implement unique-day counting: 2 sessions same day = 1/4 [spec: weekly-calendar#56-66; ~20 lines]
- [ ] 5.4 Implement week reset on Monday boundary [spec: weekly-calendar#22-36; ~20 lines]

## Phase 6: Rest Timer

- [ ] 6.1 Create TimerViewModel: countdown, IDLE/RUNNING/FINISHED states [spec: rest-timer#9-19; ~60 lines]
- [ ] 6.2 Create TimerFragment: inline MM:SS display in WorkoutFragment [spec: rest-timer#9-19; ~50 lines]
- [ ] 6.3 Create RestTimerService: foreground service + notification channel + tick updates [spec: rest-timer#47-69, 81-90; ~120 lines]
- [ ] 6.4 Add audio alert (MediaPlayer) on timer expiry [spec: rest-timer#20-25; ~30 lines]
- [ ] 6.5 Implement cancel from notification action [spec: rest-timer#38-43; ~20 lines]

## Phase 7: History

- [ ] 7.1 Create HistoryViewModel: past completed sessions query [spec: workout-logging#88-97; ~30 lines]
- [ ] 7.2 Create HistoryFragment: session list RecyclerView [spec: workout-logging#92-97; ~60 lines]
- [ ] 7.3 Create SessionDetailFragment: per-exercise weights per session [spec: workout-logging#92-97; ~50 lines]

## Phase 8: Polish & Integration

- [ ] 8.1 Create nav_graph.xml with all 7 destinations + actions [design: nav-graph; ~40 lines]
- [ ] 8.2 Add BottomNavigationView: Rutinas, Calendario, Historial tabs [design: nav; ~50 lines]
- [ ] 8.3 Create strings.xml in Spanish [spec: all; ~80 lines]
- [ ] 8.4 Create theme, colors, Material styling [~50 lines]
- [ ] 8.5 Create layout XMLs (~8 files: fragments, items, dialogs) [~300 lines]
- [ ] 8.6 Build and verify APK compiles [~10 lines]
