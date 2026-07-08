package com.appgym.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Repositorio: única fuente de verdad para la capa de UI.
 *
 * ¿Por qué existe? Los ViewModels no acceden directamente a los DAOs. El Repository
 * encapsula el origen de los datos y expone métodos orientados a casos de uso del usuario
 * (iniciar entrenamiento, registrar peso, completar sesión, etc.). Si en el futuro los
 * datos vinieran de red o cache, solo cambiaría aquí.
 */
public class Repository {

    private final ExerciseDao exerciseDao;
    private final RoutineTemplateDao routineTemplateDao;
    private final WorkoutSessionDao workoutSessionDao;
    private final WorkoutExerciseDao workoutExerciseDao;

    public Repository(AppDatabase database) {
        this.exerciseDao = database.exerciseDao();
        this.routineTemplateDao = database.routineTemplateDao();
        this.workoutSessionDao = database.workoutSessionDao();
        this.workoutExerciseDao = database.workoutExerciseDao();
    }

    /**
     * Devuelve las 4 rutinas con sus ejercicios como LiveData.
     * La UI se actualiza automáticamente cuando cambia la base de datos.
     */
    public LiveData<List<RoutineWithExercises>> getRoutines() {
        return routineTemplateDao.getAll();
    }

    /**
     * Inicia una sesión de entrenamiento para la rutina indicada.
     *
     * Pasos:
     * 1. Crea un WorkoutSession con estado IN_PROGRESS y fecha actual.
     * 2. Recupera los ejercicios de la rutina.
     * 3. Pre-crea una fila de WorkoutExercise por cada ejercicio, con peso null.
     *
     * Devuelve el ID de la sesión creada.
     */
    public long startWorkout(long routineId) {
        long now = System.currentTimeMillis();
        WorkoutSession session = new WorkoutSession(routineId, now, "IN_PROGRESS");
        long sessionId = workoutSessionDao.insert(session);

        RoutineWithExercises routine = routineTemplateDao.getByIdSync(routineId);
        if (routine != null && routine.routineExercises != null && !routine.routineExercises.isEmpty()) {
            List<WorkoutExercise> exercises = new ArrayList<>();
            for (RoutineWithExercises.RoutineExerciseWithExercise re : routine.routineExercises) {
                if (re.exercise != null && re.exercise.id != null) {
                    exercises.add(new WorkoutExercise(sessionId, re.exercise.id));
                }
            }
            if (!exercises.isEmpty()) {
                workoutExerciseDao.insertAll(exercises);
            }
        }

        return sessionId;
    }

    /**
     * Devuelve los días (en milisegundos a medianoche) que tienen al menos una sesión
     * COMPLETED dentro del rango de semana indicado.
     *
     * El calendario semanal usa esta lista para contar 0/4 → 4/4 y pintar los puntos.
     */
    public LiveData<List<Long>> getCompletedDays(long weekStart, long weekEnd) {
        return Transformations.map(workoutSessionDao.getByWeek(weekStart, weekEnd), sessions -> {
            Set<Long> uniqueDays = new HashSet<>();
            if (sessions != null) {
                for (WorkoutSession session : sessions) {
                    if ("COMPLETED".equals(session.status)) {
                        uniqueDays.add(midnightMillis(session.date));
                    }
                }
            }
            return new ArrayList<>(uniqueDays);
        });
    }

    /**
     * Marca una sesión como COMPLETED.
     */
    public void completeSession(long sessionId) {
        WorkoutSession session = workoutSessionDao.getByIdSync(sessionId);
        if (session != null) {
            session.status = "COMPLETED";
            workoutSessionDao.update(session);
        }
    }

    /**
     * Elimina una sesión y sus ejercicios asociados (CASCADE en WorkoutExercise).
     */
    public void discardSession(long sessionId) {
        WorkoutSession session = workoutSessionDao.getByIdSync(sessionId);
        if (session != null) {
            workoutSessionDao.delete(session);
        }
    }

    /**
     * Registra el peso de un ejercicio dentro de una sesión y lo marca como completado.
     */
    public void recordWeight(long workoutExerciseId, Double weightKg) {
        workoutExerciseDao.updateWeight(workoutExerciseId, weightKg);
    }

    /**
     * Devuelve el historial de sesiones completadas como LiveData.
     */
    public LiveData<List<WorkoutSession>> getSessionHistory() {
        return workoutSessionDao.getCompleted();
    }

    /**
     * Devuelve la sesión en progreso, si existe.
     */
    public LiveData<WorkoutSession> getInProgressSession() {
        return workoutSessionDao.getInProgress();
    }

    /**
     * Devuelve los ejercicios de una sesión con detalles del catálogo.
     * Método adicional usado por WorkoutViewModel para reanudar o mostrar una sesión.
     */
    public LiveData<List<WorkoutExerciseWithDetails>> getSessionExercises(long sessionId) {
        return workoutExerciseDao.getBySession(sessionId);
    }

    /**
     * Versión síncrona de getSessionExercises, útil al reanudar una sesión interrumpida.
     */
    public List<WorkoutExerciseWithDetails> getSessionExercisesSync(long sessionId) {
        return workoutExerciseDao.getBySessionSync(sessionId);
    }

    /**
     * Calcula el instante de medianoche para una fecha dada.
     * Así dos sesiones del mismo día colapsan en un único valor Long.
     */
    private long midnightMillis(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }
}
