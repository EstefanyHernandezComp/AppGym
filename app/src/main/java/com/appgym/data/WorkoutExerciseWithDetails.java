package com.appgym.data;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * POJO de relación que une una fila de WorkoutExercise con los detalles del ejercicio.
 *
 * Se usa en la pantalla de entrenamiento activo y en el historial: a partir de un
 * WorkoutExercise podemos mostrar el nombre del ejercicio y su grupo muscular sin hacer
 * múltiples consultas manuales.
 */
public class WorkoutExerciseWithDetails {

    // Aplana los campos de WorkoutExercise.
    @Embedded
    public WorkoutExercise workoutExercise;

    // Relación de WorkoutExercise a Exercise.
    // parentColumn = "exerciseId" es el FK en WorkoutExercise.
    // entityColumn = "id" es la PK de Exercise.
    @Relation(
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    public Exercise exercise;
}
