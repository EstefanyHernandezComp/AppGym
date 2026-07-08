package com.appgym.data;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

/**
 * POJO de relación que une una rutina con sus ejercicios y metadatos de la rutina.
 *
 * ¿Por qué @Embedded + @Relation? Room necesita @Embedded para "aplanar" los campos de
 * RoutineTemplate directamente en este objeto. Luego @Relation resuelve automáticamente la
 * lista de ejercicios asociados a través de la tabla intermedia RoutineExercise.
 *
 * La relación es de dos niveles:
 * 1) RoutineTemplate -> RoutineExercise (con orden, series, repeticiones)
 * 2) RoutineExercise -> Exercise (nombre, grupo muscular)
 */
public class RoutineWithExercises {

    // Aplana los campos de RoutineTemplate en este POJO.
    @Embedded
    public RoutineTemplate routine;

    // Room resuelve la lista de ejercicios de la rutina a través de RoutineExercise.
    // entity = RoutineExercise.class indica que la tabla intermedia es RoutineExercise.
    // parentColumn = "id" se refiere al id de RoutineTemplate.
    // entityColumn = "routineId" se refiere al FK de RoutineExercise hacia RoutineTemplate.
    @Relation(
        entity = RoutineExercise.class,
        parentColumn = "id",
        entityColumn = "routineId"
    )
    public List<RoutineExerciseWithExercise> routineExercises;

    /**
     * POJO anidado: una fila de RoutineExercise + su Exercise asociado.
     *
     * Es static para que Room pueda instanciarlo sin una instancia de RoutineWithExercises.
     */
    public static class RoutineExerciseWithExercise {

        @Embedded
        public RoutineExercise routineExercise;

        // Relación de RoutineExercise a Exercise.
        // parentColumn = "exerciseId" es el FK en RoutineExercise.
        // entityColumn = "id" es la PK de Exercise.
        @Relation(
            parentColumn = "exerciseId",
            entityColumn = "id"
        )
        public Exercise exercise;
    }
}
