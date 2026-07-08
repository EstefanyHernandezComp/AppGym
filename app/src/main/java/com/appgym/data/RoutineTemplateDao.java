package com.appgym.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

/**
 * DAO para las rutinas fijas (D1-D4).
 *
 * @Transaction en getAll() es obligatorio cuando una @Query devuelve un POJO con @Relation,
 * para que Room ejecute la consulta principal y las subconsultas en la misma transacción
 * y evite resultados inconsistentes.
 */
@Dao
public interface RoutineTemplateDao {

    /**
     * Devuelve todas las rutinas con sus ejercicios, ordenadas por día.
     * Es el método principal que usa Repository.getRoutines().
     */
    @Transaction
    @Query("SELECT * FROM routine_templates ORDER BY dayNumber ASC")
    LiveData<List<RoutineWithExercises>> getAll();

    /**
     * Consulta síncrona de una rutina por ID, incluyendo sus ejercicios.
     * Room requiere @Transaction para que la relación anidada se resuelva de forma atómica.
     * Repository.startWorkout() la usa para obtener los ejercicios a pre-crear.
     */
    @Transaction
    @Query("SELECT * FROM routine_templates WHERE id = :id")
    RoutineWithExercises getByIdSync(long id);

    /**
     * Inserta las 4 rutinas iniciales y devuelve sus IDs.
     * Usado por SeedData.
     */
    @Insert
    long[] insertAll(List<RoutineTemplate> routines);
}
