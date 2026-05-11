package com.example.danuevasplataformas.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad principal de cada habito.
 */
@Entity(tableName = "habitos")
data class Habito(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val fechaCreacion: String
)

/**
 * Estado de un habito en una fecha concreta.
 * La clave compuesta evita duplicados para el mismo dia.
 */
@Entity(
    tableName = "historial_habitos",
    primaryKeys = ["habitoId", "fecha"],
    foreignKeys = [
        ForeignKey(
            entity = Habito::class,
            parentColumns = ["id"],
            childColumns = ["habitoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitoId"), Index("fecha")]
)
data class HistorialHabito(
    val habitoId: Int,
    val fecha: String,
    val completado: Boolean
)
