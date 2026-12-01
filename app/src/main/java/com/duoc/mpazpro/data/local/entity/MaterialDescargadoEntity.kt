package com.duoc.mpazpro.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "materiales_descargados",
    primaryKeys = ["usuarioId", "materialId"]
)
data class MaterialDescargadoEntity(
    val usuarioId: Long,
    val materialId: Long,
    val asignacionId: Long,
    val asignatura: String,
    val unidad: String,
    val titulo: String,
    val contenido: String,
    val ejemploGuiado: String?,
    val instrucciones: String?,
    val imagenLocal: String?,
    val audioLocal: String?,
    val origenRecurso: String?,
    val fechaDescarga: Long = System.currentTimeMillis()
)