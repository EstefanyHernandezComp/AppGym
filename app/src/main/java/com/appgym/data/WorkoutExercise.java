package com.appgym.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad que guarda el peso registrado para un ejercicio dentro de una sesión.
 *
 * Cuando se inicia una sesión, Room crea una fila por cada ejercicio de la rutina con
 * weightKg = null y completed = false. A medida que el usuario carga pesos, se actualiza
 * esta tabla.
 */
@Entity(
    tableName = "workout_exercises",
    foreignKeys = {
        @ForeignKey(
            entity = WorkoutSession.class,
            parentColumns = "id",
            childColumns = "sessionId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Exercise.class,
            parentColumns = "id",
            childColumns = "exerciseId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"sessionId"}),
        @Index(value = {"exerciseId"})
    }
)
public class WorkoutExercise {

    @PrimaryKey(autoGenerate = true)
    public Long id;

    // FK a la sesión de entrenamiento.
    public Long sessionId;

    // FK al ejercicio del catálogo.
    public Long exerciseId;

    // Peso registrado en kg. Es Double (objeto) para permitir null cuando aún no se cargó.
    public Double weightKg;

    // Indica si el usuario ya registró un peso para este ejercicio.
    public boolean completed;

    public WorkoutExercise(Long sessionId, Long exerciseId) {
        this.sessionId = sessionId;
        this.exerciseId = exerciseId;
        this.completed = false;
    }
}
