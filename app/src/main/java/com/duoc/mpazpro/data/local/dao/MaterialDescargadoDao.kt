package com.duoc.mpazpro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDescargadoDao {

    @Query("""
        SELECT * FROM materiales_descargados
        WHERE usuarioId = :usuarioId
        ORDER BY fechaDescarga DESC
    """)
    fun observarDescargas(
        usuarioId: Long
    ): Flow<List<MaterialDescargadoEntity>>

    @Query("""
        SELECT * FROM materiales_descargados
        WHERE usuarioId = :usuarioId
        AND materialId = :materialId
        LIMIT 1
    """)
    suspend fun obtenerDescarga(
        usuarioId: Long,
        materialId: Long
    ): MaterialDescargadoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(
        material: MaterialDescargadoEntity
    )

    @Query("""
        DELETE FROM materiales_descargados
        WHERE usuarioId = :usuarioId
        AND materialId = :materialId
    """)
    suspend fun eliminar(
        usuarioId: Long,
        materialId: Long
    )
}