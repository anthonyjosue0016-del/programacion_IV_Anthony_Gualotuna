package com.ute.techdash.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

// Tabla: tareas
@Entity(tableName = "tareas")
data class TareaEntity(
    @PrimaryKey(autoGenerate = true)
    val id:          Int     = 0,
    val titulo:      String,
    val descripcion: String  = "",
    val completada:  Boolean = false,
    val prioridad:   Int     = 1,        // 1=baja, 2=media, 3=alta
    val creadaEn:    Long    = System.currentTimeMillis(),
    val etiqueta:    String  = ""
)

// Tabla: etiquetas
@Entity(tableName = "etiquetas")
data class EtiquetaEntity(
    @PrimaryKey(autoGenerate = true)
    val id:     Int    = 0,
    val nombre: String,
    val color:  String = "#1976D2"
)

// Relación: tarea con su etiqueta (join)
data class TareaConEtiqueta(
    @Embedded val tarea:     TareaEntity,
    @Relation(
        parentColumn = "etiqueta",
        entityColumn = "nombre"
    )
    val etiquetaObj: EtiquetaEntity?
)
