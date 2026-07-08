package com.appgym.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad que representa un ejercicio del catálogo.
 *
 * ¿Por qué @Entity? Room usará esta clase para crear la tabla "exercises" en SQLite.
 * Cada instancia es una fila.
 *
 * El campo source distingue ejercicios precargados ("seed") de los que el usuario pueda
 * crear en el futuro (requisito de extensibilidad v2 del catálogo de ejercicios).
 */
// Índice único sobre name para evitar ejercicios duplicados en el catálogo.
@Entity(
    tableName = "exercises",
    indices = {@Index(value = "name", unique = true)}
)
public class Exercise {

    // @PrimaryKey indica la clave primaria; autoGenerate = true le dice a SQLite que use autoincrement.
    @PrimaryKey(autoGenerate = true)
    public Long id;

    // @NonNull garantiza que estos campos no puedan ser nulos ni en Java ni en la base de datos.
    @NonNull
    public String name;

    @NonNull
    public String muscleGroup;

    @NonNull
    public String source;

    public Exercise(@NonNull String name, @NonNull String muscleGroup, @NonNull String source) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.source = source;
    }
}
