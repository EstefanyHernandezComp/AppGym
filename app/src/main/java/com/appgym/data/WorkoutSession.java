package com.appgym.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entidad que representa una sesión de entrenamiento realizada por el usuario.
 *
 * Cada fila guarda qué rutina se hizo, en qué fecha (epoch millis) y su estado:
 * - IN_PROGRESS: sesión iniciada pero no finalizada (borrador, se puede reanudar).
 * - COMPLETED: sesión finalizada y contabilizada en el calendario.
 */
@Entity(
    tableName = "workout_sessions",
    foreignKeys = @ForeignKey(
        entity = RoutineTemplate.class,
        parentColumns = "id",
        childColumns = "routineId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index(value = {"routineId"})}
)
public class WorkoutSession {

    @PrimaryKey(autoGenerate = true)
    public Long id;

    // FK a la rutina que se entrenó en esta sesión.
    public Long routineId;

    // Fecha/hora de inicio en milisegundos desde epoch. Usamos long para evitar TypeConverters.
    public long date;

    // Estado de la sesión. String en lugar de enum para simplificar el almacenamiento en Room.
    @NonNull
    public String status;

    public WorkoutSession(Long routineId, long date, @NonNull String status) {
        this.routineId = routineId;
        this.date = date;
        this.status = status;
    }
}
