package com.appgym.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * DAO (Data Access Object) para la tabla de ejercicios.
 *
 * @Dao le dice a Room que genere la implementación de esta interfaz automáticamente.
 * En v1 el catálogo es de solo lectura, por eso solo tenemos métodos de consulta más
 * insertAll() que usa SeedData para poblar la base al crearla.
 */
@Dao
public interface ExerciseDao {

    /**
     * Devuelve todos los ejercicios ordenados alfabéticamente.
     * LiveData hace que la UI se recomponga automáticamente cuando cambian los datos.
     */
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    LiveData<List<Exercise>> getAll();

    /**
     * Filtra ejercicios por grupo muscular (p. ej. "Pecho", "Espalda").
     */
    @Query("SELECT * FROM exercises WHERE muscleGroup = :muscleGroup ORDER BY name ASC")
    LiveData<List<Exercise>> getByMuscleGroup(String muscleGroup);

    /**
     * Inserta una lista de ejercicios y devuelve los IDs generados.
     * Usado por SeedData para poblar el catálogo inicial.
     */
    @Insert
    long[] insertAll(List<Exercise> exercises);
}
