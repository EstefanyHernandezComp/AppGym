package com.appgym.data.seed;

import com.appgym.data.AppDatabase;
import com.appgym.data.Exercise;
import com.appgym.data.ExerciseDao;
import com.appgym.data.RoutineExercise;
import com.appgym.data.RoutineExerciseDao;
import com.appgym.data.RoutineTemplate;
import com.appgym.data.RoutineTemplateDao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Clase responsable de poblar la base de datos la primera vez que se crea.
 *
 * Contiene los datos hardcodeados del catálogo de ejercicios y las 4 rutinas fijas.
 * Se ejecuta en un hilo secundario mediante Executors.newSingleThreadExecutor() para no
 * bloquear el hilo principal durante el arranque de la app.
 */
public class SeedData {

    /**
     * Orquesta el seeding en tres pasos secuenciales:
     * 1. Insertar los 37 ejercicios y obtener sus IDs.
     * 2. Insertar las 4 rutinas y obtener sus IDs.
     * 3. Insertar las 24 filas de unión usando los IDs generados.
     */
    public static void seed(AppDatabase database) {
        Executors.newSingleThreadExecutor().execute(() -> {
            ExerciseDao exerciseDao = database.exerciseDao();
            RoutineTemplateDao routineDao = database.routineTemplateDao();
            RoutineExerciseDao routineExerciseDao = database.routineExerciseDao();

            // 1. Ejercicios.
            List<Exercise> exercises = createExercises();
            long[] exerciseIds = exerciseDao.insertAll(exercises);
            Map<String, Long> exerciseIdByName = mapExerciseIds(exercises, exerciseIds);

            // 2. Rutinas.
            List<RoutineTemplate> routines = createRoutines();
            long[] routineIds = routineDao.insertAll(routines);

            // 3. Relaciones rutina-ejercicio.
            List<RoutineExercise> routineExercises = createRoutineExercises(routineIds, exerciseIdByName);
            routineExerciseDao.insertAll(routineExercises);
        });
    }

    /**
     * Crea el catálogo completo de 37 ejercicios.
     * source = "seed" indica que son datos precargados e inmutables en v1.
     */
    private static List<Exercise> createExercises() {
        List<Exercise> list = new ArrayList<>();

        // Ejercicios de rutinas (24).
        list.add(new Exercise("Sentadilla libre", "Pierna", "seed"));
        list.add(new Exercise("Prensa inclinada", "Pierna", "seed"));
        list.add(new Exercise("Peso muerto rumano", "Pierna", "seed"));
        list.add(new Exercise("Extensión de cuádriceps", "Pierna", "seed"));
        list.add(new Exercise("Curl femoral tumbado", "Pierna", "seed"));
        list.add(new Exercise("Gemelos en máquina", "Pierna", "seed"));

        list.add(new Exercise("Press banca plano", "Pecho", "seed"));
        list.add(new Exercise("Press inclinado mancuernas", "Pecho", "seed"));
        list.add(new Exercise("Cruces en polea alta", "Pecho", "seed"));

        list.add(new Exercise("Press militar barra", "Hombro", "seed"));
        list.add(new Exercise("Elevaciones laterales", "Hombro", "seed"));

        list.add(new Exercise("Extensión de tríceps en polea", "Tríceps", "seed"));

        list.add(new Exercise("Jalón al pecho", "Espalda", "seed"));
        list.add(new Exercise("Remo en barra T", "Espalda", "seed"));
        list.add(new Exercise("Remo sentado en polea", "Espalda", "seed"));
        list.add(new Exercise("Pull-over en polea", "Espalda", "seed"));

        list.add(new Exercise("Curl barra recta", "Bíceps", "seed"));
        list.add(new Exercise("Curl martillo mancuernas", "Bíceps", "seed"));

        list.add(new Exercise("Hip thrust barra", "Glúteo", "seed"));
        list.add(new Exercise("Sentadilla búlgara", "Glúteo", "seed"));
        list.add(new Exercise("Patada de glúteo en polea", "Glúteo", "seed"));
        list.add(new Exercise("Abducción en máquina", "Glúteo", "seed"));
        list.add(new Exercise("Puente de glúteo", "Glúteo", "seed"));
        list.add(new Exercise("Peso muerto sumo", "Glúteo", "seed"));

        // Ejercicios adicionales (13) para referencia y extensibilidad futura.
        list.add(new Exercise("Peso muerto convencional", "Espalda", "seed"));
        list.add(new Exercise("Dominadas", "Espalda", "seed"));
        list.add(new Exercise("Remo con barra", "Espalda", "seed"));
        list.add(new Exercise("Fondos en paralelas", "Pecho", "seed"));
        list.add(new Exercise("Press banca declinado", "Pecho", "seed"));
        list.add(new Exercise("Face pull", "Hombro", "seed"));
        list.add(new Exercise("Pájaro mancuernas", "Hombro", "seed"));
        list.add(new Exercise("Curl predicador", "Bíceps", "seed"));
        list.add(new Exercise("Patada de tríceps mancuerna", "Tríceps", "seed"));
        list.add(new Exercise("Zancadas mancuernas", "Pierna", "seed"));
        list.add(new Exercise("Gemelos sentado", "Pierna", "seed"));
        list.add(new Exercise("Encogimientos barra", "Hombro", "seed"));
        list.add(new Exercise("Press Arnold", "Hombro", "seed"));

        return list;
    }

    /**
     * Mapea el nombre de cada ejercicio a su ID autogenerado por Room.
     * Necesario porque las filas de RoutineExercise referencian a los ejercicios por ID.
     */
    private static Map<String, Long> mapExerciseIds(List<Exercise> exercises, long[] ids) {
        Map<String, Long> map = new HashMap<>();
        for (int i = 0; i < exercises.size(); i++) {
            map.put(exercises.get(i).name, ids[i]);
        }
        return map;
    }

    /**
     * Crea las 4 rutinas fijas del split semanal.
     */
    private static List<RoutineTemplate> createRoutines() {
        List<RoutineTemplate> list = new ArrayList<>();
        list.add(new RoutineTemplate("D1 Pierna", 1));
        list.add(new RoutineTemplate("D2 Pecho/Hombro/Tríceps", 2));
        list.add(new RoutineTemplate("D3 Espalda/Bíceps", 3));
        list.add(new RoutineTemplate("D4 Glúteos", 4));
        return list;
    }

    /**
     * Crea las 24 filas de unión entre rutinas y ejercicios.
     *
     * routineIds[0] = D1, [1] = D2, [2] = D3, [3] = D4.
     */
    private static List<RoutineExercise> createRoutineExercises(long[] routineIds,
                                                                 Map<String, Long> exerciseIds) {
        List<RoutineExercise> list = new ArrayList<>();

        // D1 Pierna.
        list.add(routineExercise(routineIds[0], exerciseIds, "Sentadilla libre", 1, 4, 8, 12));
        list.add(routineExercise(routineIds[0], exerciseIds, "Prensa inclinada", 2, 3, 10, 12));
        list.add(routineExercise(routineIds[0], exerciseIds, "Peso muerto rumano", 3, 3, 10, 12));
        list.add(routineExercise(routineIds[0], exerciseIds, "Extensión de cuádriceps", 4, 3, 12, 15));
        list.add(routineExercise(routineIds[0], exerciseIds, "Curl femoral tumbado", 5, 3, 12, 15));
        list.add(routineExercise(routineIds[0], exerciseIds, "Gemelos en máquina", 6, 4, 15, 20));

        // D2 Pecho/Hombro/Tríceps.
        list.add(routineExercise(routineIds[1], exerciseIds, "Press banca plano", 1, 4, 8, 12));
        list.add(routineExercise(routineIds[1], exerciseIds, "Press inclinado mancuernas", 2, 3, 10, 12));
        list.add(routineExercise(routineIds[1], exerciseIds, "Cruces en polea alta", 3, 3, 12, 15));
        list.add(routineExercise(routineIds[1], exerciseIds, "Press militar barra", 4, 3, 8, 12));
        list.add(routineExercise(routineIds[1], exerciseIds, "Elevaciones laterales", 5, 3, 12, 15));
        list.add(routineExercise(routineIds[1], exerciseIds, "Extensión de tríceps en polea", 6, 3, 12, 15));

        // D3 Espalda/Bíceps.
        list.add(routineExercise(routineIds[2], exerciseIds, "Jalón al pecho", 1, 4, 8, 12));
        list.add(routineExercise(routineIds[2], exerciseIds, "Remo en barra T", 2, 3, 10, 12));
        list.add(routineExercise(routineIds[2], exerciseIds, "Remo sentado en polea", 3, 3, 10, 12));
        list.add(routineExercise(routineIds[2], exerciseIds, "Pull-over en polea", 4, 3, 12, 15));
        list.add(routineExercise(routineIds[2], exerciseIds, "Curl barra recta", 5, 3, 10, 12));
        list.add(routineExercise(routineIds[2], exerciseIds, "Curl martillo mancuernas", 6, 3, 12, 15));

        // D4 Glúteos.
        list.add(routineExercise(routineIds[3], exerciseIds, "Hip thrust barra", 1, 4, 8, 12));
        list.add(routineExercise(routineIds[3], exerciseIds, "Sentadilla búlgara", 2, 3, 10, 12));
        list.add(routineExercise(routineIds[3], exerciseIds, "Patada de glúteo en polea", 3, 3, 12, 15));
        list.add(routineExercise(routineIds[3], exerciseIds, "Abducción en máquina", 4, 3, 12, 15));
        list.add(routineExercise(routineIds[3], exerciseIds, "Puente de glúteo", 5, 3, 15, 20));
        list.add(routineExercise(routineIds[3], exerciseIds, "Peso muerto sumo", 6, 3, 10, 12));

        return list;
    }

    /**
     * Helper para crear un RoutineExercise usando nombres en lugar de IDs directos.
     */
    private static RoutineExercise routineExercise(long routineId, Map<String, Long> exerciseIds,
                                                   String exerciseName, int order,
                                                   int sets, int repsMin, int repsMax) {
        return new RoutineExercise(
            routineId,
            exerciseIds.get(exerciseName),
            order,
            sets,
            repsMin,
            repsMax
        );
    }
}
