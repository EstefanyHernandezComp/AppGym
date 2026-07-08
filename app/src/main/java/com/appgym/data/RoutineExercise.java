package com.appgym.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Tabla intermedia entre rutinas y ejercicios.
 *
 * No es una relación pura N:M porque necesitamos guardar metadatos por cada ejercicio dentro
 * de una rutina: el orden, las series y el rango de repeticiones objetivo.
 *
 * Las @ForeignKey aseguran integridad referencial: si se borra una rutina o un ejercicio,
 * las filas asociadas de esta tabla se eliminan automáticamente (CASCADE).
 */
@Entity(
    tableName = "routine_exercises",
    foreignKeys = {
        @ForeignKey(
            entity = RoutineTemplate.class,
            parentColumns = "id",
            childColumns = "routineId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Exercise.class,
            parentColumns = "id",
            childColumns = "exerciseId",
            onDelete = ForeignKey.CASCADE
        )
    },
    // Índices en las claves foráneas aceleran los JOINs y evitan advertencias de Room.
    indices = {
        @Index(value = {"routineId"}),
        @Index(value = {"exerciseId"})
    }
)
public class RoutineExercise {

    @PrimaryKey(autoGenerate = true)
    public Long id;

    // FK a la rutina a la que pertenece este ejercicio.
    public Long routineId;

    // FK al ejercicio del catálogo.
    public Long exerciseId;

    // Orden de aparición del ejercicio dentro de la rutina (1, 2, 3...).
    public int exerciseOrder;

    // Cantidad de series que el usuario debe realizar.
    public int targetSets;

    // Rango de repeticiones objetivo: mínimo y máximo (p. ej. 8-12).
    // Usamos dos enteros en lugar de un String para poder ordenar/filtrar en consultas futuras.
    public int targetRepsMin;
    public int targetRepsMax;

    public RoutineExercise(Long routineId, Long exerciseId, int exerciseOrder,
                           int targetSets, int targetRepsMin, int targetRepsMax) {
        this.routineId = routineId;
        this.exerciseId = exerciseId;
        this.exerciseOrder = exerciseOrder;
        this.targetSets = targetSets;
        this.targetRepsMin = targetRepsMin;
        this.targetRepsMax = targetRepsMax;
    }
}
