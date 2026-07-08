package com.appgym.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad que representa una rutina fija (D1, D2, D3, D4).
 *
 * Room creará la tabla "routine_templates". La relación con los ejercicios se define en
 * RoutineExercise, que actúa como tabla intermedia con campos adicionales (orden, series,
 * repeticiones objetivo).
 */
@Entity(
    tableName = "routine_templates",
    // dayNumber es único porque cada día (1-4) tiene exactamente una rutina en v1.
    indices = {@Index(value = "dayNumber", unique = true)}
)
public class RoutineTemplate {

    @PrimaryKey(autoGenerate = true)
    public Long id;

    @NonNull
    public String name;

    // Número de día 1-4; define el orden de presentación en la lista de rutinas.
    public int dayNumber;

    public RoutineTemplate(@NonNull String name, int dayNumber) {
        this.name = name;
        this.dayNumber = dayNumber;
    }
}
