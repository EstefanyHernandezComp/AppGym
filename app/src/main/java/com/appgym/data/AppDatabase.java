package com.appgym.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.appgym.data.seed.SeedData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Base de datos principal de la app.
 *
 * Extiende RoomDatabase. Room genera automáticamente la implementación concreta a partir de
 * esta clase abstracta. La anotación @Database declara las entidades y la versión del esquema.
 */
@Database(
    entities = {
        Exercise.class,
        RoutineTemplate.class,
        RoutineExercise.class,
        WorkoutSession.class,
        WorkoutExercise.class
    },
    version = 1,          // Versión inicial del esquema.
    exportSchema = false  // No exportamos el esquema JSON para mantener el proyecto simple.
)
public abstract class AppDatabase extends RoomDatabase {

    // DAOs abstractos: Room genera su implementación.
    public abstract ExerciseDao exerciseDao();
    public abstract RoutineTemplateDao routineTemplateDao();
    public abstract WorkoutSessionDao workoutSessionDao();
    public abstract WorkoutExerciseDao workoutExerciseDao();

    // Singleton: garantiza una única instancia de base de datos en toda la app.
    private static volatile AppDatabase INSTANCE;

    // Executor de un solo hilo para operaciones de escritura asíncronas (seed).
    private static final ExecutorService databaseWriteExecutor = Executors.newSingleThreadExecutor();

    /**
     * Devuelve la instancia única de la base de datos.
     *
     * ¿Por qué singleton? Crear múltiples instancias de RoomDatabase es costoso y puede
     * causar problemas de concurrencia. El patrón singleton con doble-checked locking es
     * el estándar recomendado.
     */
    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "appgym_database"  // Nombre del archivo SQLite.
                        )
                        .addCallback(roomDatabaseCallback)
                        .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback de Room que se ejecuta la primera vez que se crea la base de datos.
     *
     * Aquí delegamos a SeedData para insertar los 37 ejercicios, 4 rutinas y 24 filas de
     * unión. La inserción se hace en un hilo secundario para no bloquear el hilo principal.
     *
     * Nota: posteamos el seeding a databaseWriteExecutor. Como onCreate se ejecuta de forma
     * síncrona durante build(), pero el runnable del executor corre después de que build()
     * termina y INSTANCE ya está asignada, SeedData puede usar AppDatabase.INSTANCE sin
     * problemas.
     */
    private static final RoomDatabase.Callback roomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                SeedData.seed(INSTANCE);
            });
        }
    };
}
