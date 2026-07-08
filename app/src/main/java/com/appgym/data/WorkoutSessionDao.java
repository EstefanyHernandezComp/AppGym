package com.appgym.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * DAO para las sesiones de entrenamiento realizadas.
 */
@Dao
public interface WorkoutSessionDao {

    /**
     * Devuelve las sesiones dentro de un rango de fechas (epoch millis), ordenadas de la
     * más reciente a la más antigua. Usado por Repository.getCompletedDays().
     */
    @Query("SELECT * FROM workout_sessions WHERE date BETWEEN :weekStart AND :weekEnd ORDER BY date DESC")
    LiveData<List<WorkoutSession>> getByWeek(long weekStart, long weekEnd);

    /**
     * Devuelve la sesión en progreso, si existe. LiveData para observación reactiva.
     */
    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' LIMIT 1")
    LiveData<WorkoutSession> getInProgress();

    /**
     * Versión síncrona de getInProgress().
     * Útil cuando se necesita leer el estado sin observar cambios (por ejemplo, al iniciar la app).
     */
    @Query("SELECT * FROM workout_sessions WHERE status = 'IN_PROGRESS' LIMIT 1")
    WorkoutSession getInProgressSync();

    /**
     * Devuelve los IDs de rutina completadas dentro de una semana.
     * Mantiene el nombre del diseño original; puede usarse para estadísticas futuras.
     */
    @Query("SELECT DISTINCT routineId FROM workout_sessions WHERE status = 'COMPLETED' AND date BETWEEN :weekStart AND :weekEnd")
    LiveData<List<Long>> getCompletedRoutineIdsByWeek(long weekStart, long weekEnd);

    /**
     * Devuelve todas las sesiones completadas ordenadas por fecha descendente.
     * Usado por Repository.getSessionHistory().
     */
    @Query("SELECT * FROM workout_sessions WHERE status = 'COMPLETED' ORDER BY date DESC")
    LiveData<List<WorkoutSession>> getCompleted();

    /**
     * Consulta síncrona de una sesión por ID.
     * Repository la usa antes de actualizar o borrar una sesión.
     */
    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    WorkoutSession getByIdSync(long id);

    /**
     * Inserta una sesión y devuelve su ID generado.
     */
    @Insert
    long insert(WorkoutSession session);

    /**
     * Actualiza una sesión existente (por ejemplo, cambiar su estado a COMPLETED).
     */
    @Update
    void update(WorkoutSession session);

    /**
     * Elimina una sesión. Las FK en WorkoutExercise tienen CASCADE, así que también se
     * borran los pesos asociados.
     */
    @Delete
    void delete(WorkoutSession session);
}
