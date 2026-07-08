# Design: Gym Routine Tracker v1

## Technical Approach

Native Android (Java 11+, API 26+) with MVVM over Room. Single Activity hosts all screens via Navigation Component. ViewModels expose LiveData to Fragments; Repository wraps Room DAOs as single source of truth. No DI framework — manual ViewModelFactory. Foreground Service for background rest timer. All seed data inserted in `RoomDatabase.Callback.onCreate()`.

---

## Architecture Decision Records

| Decision | Choice | Alternatives Considered | Rationale |
|----------|--------|------------------------|-----------|
| **Persistence** | Room | Raw `SQLiteOpenHelper` | Compile-time SQL validation catches query errors at build. `@Dao` auto-generates CRUD. `LiveData` reactive integration is built-in. Raw SQLite means hand-writing Cursor mapping, `ContentObserver`, and manual migration code — more boilerplate for zero benefit. |
| **DI strategy** | Manual `ViewModelFactory` | Hilt / Dagger 2 | Only ~5 ViewModels and 1 Repository. Hilt adds `@Module`, `@HiltAndroidApp`, `@AndroidEntryPoint`, KAPT annotation processing — easily 200+ lines of ceremony. Manual DI = every object graph is explicit and auditable. |
| **Navigation** | Single Activity + NavComponent | Multi-Activity | Navigation Component manages fragment transactions, unified back stack, and Safe Args. Multi-Activity creates separate back stacks and `Intent`-based data passing — harder to reason about. |
| **Seeding** | `RoomDatabase.Callback.onCreate()` | Prepackaged `.db` in `assets/` | Code-based seed is transparent and version-controlled — every insert is visible in Java. Prepackaged DB requires an opaque binary file managed outside the project. |
| **Date storage** | `long` (epoch millis) | `LocalDate` + TypeConverter | Room stores `Long` natively — no `@TypeConverter` needed. Formatting happens at the UI layer via `SimpleDateFormat`. TypeConverters add indirection for minimal gain with only 4 date fields. |
| **WorkoutExercise creation** | All rows inserted at session start | Lazy-create on first weight entry | Pre-creating rows matches the UI model (exercise list with empty weight fields). Lazy creation complicates display logic — you'd need a merge of template exercises + recorded entries. |

---

## Data Model (Room Entities)

```java
// === Exercise.java ===
@Entity(tableName = "exercises")
public class Exercise {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    @NonNull
    @ColumnInfo(name = "muscle_group")
    public String muscleGroup;   // "Pecho","Espalda","Hombro","Pierna","Bíceps","Tríceps","Glúteo"

    @NonNull
    @ColumnInfo(name = "source", defaultValue = "'seed'")
    public String source;        // v2 extensibility: 'seed'|'user'

    public Exercise(@NonNull String name, @NonNull String muscleGroup) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.source = "seed";
    }
}
```

```java
// === RoutineTemplate.java ===
@Entity(tableName = "routine_templates")
public class RoutineTemplate {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String name;
    @ColumnInfo(name = "day_number") public int dayNumber; // 1-4
}
```

```java
// === RoutineExercise.java (join table) ===
@Entity(tableName = "routine_exercises",
        foreignKeys = {
            @ForeignKey(entity = RoutineTemplate.class, parentColumns = "id",
                        childColumns = "routine_id", onDelete = CASCADE),
            @ForeignKey(entity = Exercise.class, parentColumns = "id",
                        childColumns = "exercise_id", onDelete = CASCADE)
        },
        indices = {@Index("routine_id"), @Index("exercise_id")})
public class RoutineExercise {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "routine_id") public long routineId;
    @ColumnInfo(name = "exercise_id") public long exerciseId;
    @ColumnInfo(name = "exercise_order") public int exerciseOrder;  // 1-6
    @ColumnInfo(name = "target_sets")   public int targetSets;
    @ColumnInfo(name = "target_reps")   public int targetReps;
}
```

```java
// === WorkoutSession.java ===
@Entity(tableName = "workout_sessions",
        foreignKeys = @ForeignKey(entity = RoutineTemplate.class,
                        parentColumns = "id", childColumns = "routine_id"),
        indices = @Index("routine_id"))
public class WorkoutSession {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "routine_id") public long routineId;
    @ColumnInfo(name = "date")       public long date;          // epoch millis
    @NonNull public String status;   // "IN_PROGRESS" | "COMPLETED"
}
```

```java
// === WorkoutExercise.java ===
@Entity(tableName = "workout_exercises",
        foreignKeys = {
            @ForeignKey(entity = WorkoutSession.class, parentColumns = "id",
                        childColumns = "session_id", onDelete = CASCADE),
            @ForeignKey(entity = Exercise.class, parentColumns = "id",
                        childColumns = "exercise_id")
        },
        indices = {@Index("session_id"), @Index("exercise_id")})
public class WorkoutExercise {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "session_id") public long sessionId;
    @ColumnInfo(name = "exercise_id") public long exerciseId;
    @ColumnInfo(name = "weight_kg") public Double weightKg;  // nullable until recorded
    @ColumnInfo(name = "completed") public boolean completed; // default false
}
```

```java
// === RoutineWithExercises.java (Room @Relation POJO) ===
public class RoutineWithExercises {
    @Embedded public RoutineTemplate routine;

    @Relation(parentColumn = "id", entityColumn = "routine_id",
              entity = RoutineExercise.class)
    public List<RoutineWithExercises.ExerciseEntry> exercises;

    public static class ExerciseEntry {
        @Embedded public RoutineExercise routineExercise;
        @Relation(parentColumn = "exercise_id", entityColumn = "id")
        public Exercise exercise;
    }
}
```

```java
// === WorkoutExerciseWithDetails.java ===
public class WorkoutExerciseWithDetails {
    @Embedded public WorkoutExercise workoutExercise;

    @Relation(parentColumn = "exercise_id", entityColumn = "id")
    public Exercise exercise;
}
```

---

## DAOs

```java
@Dao
public interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY name")
    LiveData<List<Exercise>> getAll();

    @Query("SELECT * FROM exercises WHERE muscle_group = :group")
    LiveData<List<Exercise>> getByMuscleGroup(String group);
}

@Dao
public interface RoutineTemplateDao {
    @Transaction
    @Query("SELECT * FROM routine_templates ORDER BY day_number")
    LiveData<List<RoutineWithExercises>> getAll();

    @Transaction
    @Query("SELECT * FROM routine_templates WHERE id = :id")
    LiveData<RoutineWithExercises> getById(long id);
}
```

```java
@Dao
public interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE date >= :startOfWeek AND date < :endOfWeek")
    LiveData<List<WorkoutSession>> getByWeek(long startOfWeek, long endOfWeek);

    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' LIMIT 1")
    LiveData<WorkoutSession> getInProgress();

    @Insert long insert(WorkoutSession session);

    @Update void update(WorkoutSession session);

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    void delete(long id);

    @Query("SELECT DISTINCT routine_id FROM workout_sessions WHERE date >= :start AND date < :end AND status = 'COMPLETED'")
    LiveData<List<Long>> getCompletedRoutineIdsByWeek(long start, long end);
}

@Dao
public interface WorkoutExerciseDao {
    @Transaction
    @Query("SELECT * FROM workout_exercises WHERE session_id = :sessionId ORDER BY id")
    LiveData<List<WorkoutExerciseWithDetails>> getBySession(long sessionId);

    @Insert void insertAll(List<WorkoutExercise> exercises);

    @Query("UPDATE workout_exercises SET weight_kg = :weight, completed = 1 WHERE id = :id")
    void updateWeight(long id, double weight);
}
```

---

## Database & Seeding

```java
@Database(entities = {Exercise.class, RoutineTemplate.class, RoutineExercise.class,
                       WorkoutSession.class, WorkoutExercise.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ExerciseDao exerciseDao();
    public abstract RoutineTemplateDao routineTemplateDao();
    public abstract WorkoutSessionDao workoutSessionDao();
    public abstract WorkoutExerciseDao workoutExerciseDao();
}
```

Seeding runs in `Callback.onCreate()`: inserts 37 Exercises (with assigned IDs), 4 RoutineTemplates, then 24 RoutineExercise join rows (6 per template) referencing exercise IDs explicitly. All seed data is hardcoded in a `SeedData.java` class under `com.appgym.data.seed`.

---

## Repository (key methods)

```java
public class Repository {
    private final AppDatabase db;

    // Called from RoutineListViewModel
    public LiveData<List<RoutineWithExercises>> getRoutines() {
        return db.routineTemplateDao().getAll();
    }

    // Called from WorkoutViewModel on "Iniciar entrenamiento"
    public long startWorkout(long routineId) {
        WorkoutSession session = new WorkoutSession(routineId, System.currentTimeMillis(), "IN_PROGRESS");
        long sessionId = db.workoutSessionDao().insert(session);
        // Pre-create WorkoutExercise rows for each exercise in the routine
        // (run synchronously on Room's database writer thread)
        return sessionId;
    }

    // Called from WeekCalendarViewModel
    public LiveData<List<Long>> getCompletedDays(long weekStart, long weekEnd) {
        return db.workoutSessionDao().getCompletedRoutineIdsByWeek(weekStart, weekEnd);
    }

    // Called from WorkoutViewModel on "Finalizar entrenamiento"
    public void completeSession(long sessionId) { /* SET status=COMPLETED */ }

    // Called from WorkoutViewModel on "Descartar"
    public void discardSession(long sessionId) { /* DELETE session + cascade exercises */ }

    // Called from exercises UI
    public void recordWeight(long workoutExerciseId, double weightKg) {
        db.workoutExerciseDao().updateWeight(workoutExerciseId, weightKg);
    }
}
```

---

## ViewModels & UI State

| Screen | ViewModel | LiveData | User Actions |
|--------|-----------|----------|--------------|
| Routine list | `RoutineListViewModel` | `routines` (List\<RoutineWithExercises\>) | `onRoutineSelected(id)` → navigate to workout |
| Calendar | `WeekCalendarViewModel` | `weekProgress` (0-4 counter, day status map) | Observes `getCompletedDays()` |
| Workout | `WorkoutViewModel` | `exercises` (List\<WorkoutExerciseWithDetails\>), `sessionStatus` | `recordWeight(id, kg)`, `completeWorkout()`, `discardWorkout()` |
| Timer | `TimerViewModel` | `remainingSeconds` (Long), `timerState` (IDLE/RUNNING/PAUSED/FINISHED) | `startTimer()`, `cancelTimer()` |
| History | `HistoryViewModel` | `pastSessions` (List\<WorkoutSession\>) | Tap session → detail |

---

## Navigation Graph

Single `MainActivity` → `NavHostFragment`. Destinations:
```
RoutineListFragment (start) ──→ WorkoutFragment(arg: routineId)
                                     ├── TimerFragment (dialog/overlay)
                                     └── SummaryDialogFragment
WeekCalendarFragment (bottom tab)
HistoryFragment (bottom tab) ──→ SessionDetailFragment(arg: sessionId)
```

Bottom bar: "Rutinas", "Calendario", "Historial". Timer is hosted inline within WorkoutFragment (no separate destination).

---

## Sequence Diagrams

### Flow 1: Start Workout → Complete → Calendar Update

```
User           RoutineListFrag    RoutineListVM    Repository    Room        CalendarVM
 │                  │                  │               │           │             │
 │ tap D1 Pierna    │                  │               │           │             │
 │─────────────────→│                  │               │           │             │
 │                  │ onRoutineSelected│               │           │             │
 │                  │─────────────────→│               │           │             │
 │                  │                  │ startWorkout()│           │             │
 │                  │                  │──────────────→│ INSERT    │             │
 │                  │                  │               │──────────→│             │
 │                  │                  │               │ sessionId │             │
 │                  │                  │               │←──────────│             │
 │                  │                  │               │ INSERT    │             │
 │                  │                  │               │ WorkoutEx │             │
 │                  │                  │               │──────────→│             │
 │                  │                  │← sessionId ───│           │             │
 │                  │ navigate(workout)│               │           │             │
 │                  │←─────────────────│               │           │             │
 │ WorkoutFragment  │                  │               │           │             │
 │─────────────────→│                  │               │           │             │
 │  [records weights per exercise]     │               │           │             │
 │                  │                  │ recordWeight()│           │             │
 │                  │                  │──────────────→│ UPDATE    │             │
 │                  │                  │               │──────────→│             │
 │ tap Finalizar    │                  │               │           │             │
 │─────────────────→│ completeWorkout()│               │           │             │
 │                  │─────────────────→│ UPDATE status │           │             │
 │                  │                  │──────────────→│──────────→│             │
 │                  │                  │               │           │ LiveData    │
 │                  │                  │               │           │ invalidates │
 │                  │                  │               │           │────────────→│
 │                  │                  │               │           │ 1/4 update  │
```

### Flow 2: Resume Interrupted Session

```
App returns to foreground
 │
 ├── WorkoutViewModel.init()
 │     └── repository.getInProgress() → LiveData<WorkoutSession>
 │           └── Room query: WHERE status='IN_PROGRESS' LIMIT 1
 │                 └── If found: load exercises with recorded weights
 │                       └── WorkoutFragment shows exercise list at recorded position
 │                             └── User continues from last exercise
 │
 └── If NOT found: show routine list (no interruption)
```

### Flow 3: Timer Background Lifecycle

```
WorkoutFragment  TimerViewModel  RestTimerService  NotificationMgr  AudioMgr
 │                   │                 │                 │              │
 │ startTimer()      │                 │                 │              │
 │──────────────────→│                 │                 │              │
 │                   │ startForeground │                 │              │
 │                   │────────────────→│                 │              │
 │                   │                 │ createChannel    │              │
 │                   │                 │────────────────→│              │
 │                   │                 │ show("00:90")    │              │
 │                   │                 │────────────────→│              │
 │                   │                 │                 │              │
 │  [user presses home — app → background]              │              │
 │                   │                 │ update("00:45") │              │
 │                   │                 │────────────────→│              │
 │                   │                 │ ...             │              │
 │                   │                 │ update("00:00") │              │
 │                   │                 │────────────────→│              │
 │                   │                 │                 │ playAlarm()  │
 │                   │                 │                 │─────────────→│
 │                   │                 │ show("¡Fin!")   │              │
 │                   │                 │────────────────→│              │
 │  [user returns to app]             │                 │              │
 │ observe remaining=0  │             │                 │              │
 │←─────────────────────│             │                 │              │
 │ Timer shows 00:00    │             │                 │              │
```

---

## File Changes (Greenfield — All New)

| File | Description |
|------|-------------|
| `app/build.gradle` | AGP, Room, Navigation, LiveData/ViewModel dependencies |
| `build.gradle` (root) | Google Maven repo, Gradle plugin version |
| `app/src/main/AndroidManifest.xml` | Single Activity, FOREGROUND_SERVICE permission |
| `com.appgym.data.Exercise` | Room entity — exercise catalog |
| `com.appgym.data.RoutineTemplate` | Room entity — routine definition |
| `com.appgym.data.RoutineExercise` | Room entity — join with order/targets |
| `com.appgym.data.WorkoutSession` | Room entity — session state |
| `com.appgym.data.WorkoutExercise` | Room entity — weight per exercise |
| `com.appgym.data.RoutineWithExercises` | Room @Relation POJO |
| `com.appgym.data.WorkoutExerciseWithDetails` | Room @Relation POJO |
| `com.appgym.data.AppDatabase` | Room database + seeding callback |
| `com.appgym.data.dao.ExerciseDao` | Query interface |
| `com.appgym.data.dao.RoutineTemplateDao` | Query interface with @Transaction |
| `com.appgym.data.dao.WorkoutSessionDao` | CRUD + week/status queries |
| `com.appgym.data.dao.WorkoutExerciseDao` | Session exercises + weight update |
| `com.appgym.data.seed.SeedData` | Hardcoded 37 exercises + 4 routines + 24 join rows |
| `com.appgym.data.Repository` | Single source of truth wrapping all DAOs |
| `com.appgym.ui.routines.RoutineListFragment` | RecyclerView of 4 routines |
| `com.appgym.ui.routines.RoutineListViewModel` | Exposes `getRoutines()` |
| `com.appgym.ui.workout.WorkoutFragment` | Exercise list + weight inputs |
| `com.appgym.ui.workout.WorkoutViewModel` | Session state, weight recording, completion |
| `com.appgym.ui.calendar.WeekCalendarFragment` | Horizontal week strip 0/4 counter |
| `com.appgym.ui.calendar.WeekCalendarViewModel` | Week computation, completion query |
| `com.appgym.ui.timer.TimerFragment` | Inline countdown display |
| `com.appgym.ui.timer.TimerViewModel` | Countdown state, service binding |
| `com.appgym.ui.timer.RestTimerService` | Foreground service with notification |
| `com.appgym.ui.history.HistoryFragment` | Session list |
| `com.appgym.ui.history.HistoryViewModel` | Past sessions query |
| `com.appgym.MainActivity` | Single Activity, NavHostFragment, bottom bar |
| `com.appgym.ViewModelFactory` | Manual DI — creates all ViewModels with Repository |
| `res/navigation/nav_graph.xml` | All destinations and actions |
| `res/layout/` | ~8 layout XML files |
| `res/values/strings.xml` | Spanish UI strings |

---

## Testing Strategy

| Layer | What to Test | Approach |
|-------|-------------|----------|
| DAO | Query correctness, FK cascade | Room in-memory DB (`Room.inMemoryDatabaseBuilder`), instrumented or Robolectric |
| Repository | `startWorkout` inserts correct rows, `completeSession` changes status | DAO mocks or in-memory Room |
| ViewModel | State transitions (IDLE→IN_PROGRESS→COMPLETED), weight validation | Mock Repository, `InstantTaskExecutorRule` |
| Timer | Background countdown, notification, alarm | `ShadowForegroundService` (Robolectric), manual with emulator |
| UI | Navigation flow, RecyclerView rendering | Espresso or manual on device |

No build command configured yet. Initial test approach: in-memory Room DB + JUnit 4 + `androidx.arch.core:core-testing`.

---

## Migration / Rollout

No migration required — greenfield v1 with `RoomDatabase` version 1. If schema changes in v2, Room's `Migration` class with `addMigration()` handles column additions without data loss. Rollback: delete `appgym.db` (local-only, no user data risk for v1).

---

## Open Questions

- [ ] **Timer implementation**: `CountDownTimer` (simple, in-process) vs `ScheduledExecutorService` in ForegroundService? CountDownTimer is simpler but ticks drift under load. Decision deferred to implementation — start with `Service` + `Handler.postDelayed()` for reliability.
- [ ] **Calendar week boundary**: midnight crossing while app is open — should the UI auto-refresh or wait for next app open? Auto-refresh is cleaner but adds a midnight-trigger listener. Deferred to implementation.
- [ ] **Audio asset**: Which `.mp3`/`.ogg` file for the timer alarm? Needs to be a short, distinct sound. Default Android notification sound as fallback.
