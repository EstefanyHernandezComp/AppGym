package com.appgym.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

/**
 * DAO para los ejercicios registrados dentro de una sesión de entrenamiento.
 */
@Dao
public interface WorkoutExerciseDao {

    /**
     * Devuelve todos los ejercicios de una sesión con los detalles del catálogo.
     * @Transaction es necesario porque el resultado contiene @Relation.
     */
    @Transaction
    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId ORDER BY id ASC")
    LiveData<List<WorkoutExerciseWithDetails>> getBySession(long sessionId);

    /**
     * Versión síncrona de getBySession().
     * Útil para reanudar una sesión interrumpida sin observadores.
     */
    @Transaction
    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId ORDER BY id ASC")
    List<WorkoutExerciseWithDetails> getBySessionSync(long sessionId);

    /**
     * Inserta varios WorkoutExercise en una sola operación.
     * Repository.startWorkout() lo usa para pre-crear las filas de la sesión.
     */
    @Insert
    void insertAll(List<WorkoutExercise> exercises);

    /**
     * Actualiza el peso registrado y marca el ejercicio como completado.
     * Usamos @Query en lugar de @Update parcial para no tener que leer la fila entera.
     */
    @Query("UPDATE workout_exercises SET weightKg = :weightKg, completed = 1 WHERE id = :id")
    void updateWeight(long id, Double weightKg);
}
