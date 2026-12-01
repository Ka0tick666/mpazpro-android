package com.duoc.mpazpro.data.repository

import android.content.Context
import com.duoc.mpazpro.data.local.database.MpazProDatabase
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity
import com.duoc.mpazpro.data.remote.dto.AsignacionDto
import com.duoc.mpazpro.data.remote.dto.MaterialDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class DescargasRepository(
    context: Context
) {
    private val appContext = context.applicationContext

    private val dao = MpazProDatabase
        .obtenerDatabase(appContext)
        .materialDescargadoDao()

    private val estudianteRepository =
        EstudianteRepository()

    fun observarDescargas(usuarioId: Long) =
        dao.observarDescargas(usuarioId)

    suspend fun obtenerDescarga(
        usuarioId: Long,
        materialId: Long
    ): MaterialDescargadoEntity? {
        return dao.obtenerDescarga(
            usuarioId,
            materialId
        )
    }

    suspend fun descargarMaterial(
        usuarioId: Long,
        asignacion: AsignacionDto,
        material: MaterialDto
    ): MaterialDescargadoEntity =
        withContext(Dispatchers.IO) {

            require(usuarioId > 0)
            require(material.id > 0)
            require(asignacion.estudianteId == usuarioId)
            require(material.objetivoId == asignacion.objetivoId)

            val anterior = dao.obtenerDescarga(
                usuarioId,
                material.id
            )

            val carpeta = File(
                appContext.filesDir,
                "descargas/$usuarioId/${material.id}/${UUID.randomUUID()}"
            )

            check(carpeta.mkdirs()) {
                "No se pudo crear la carpeta."
            }

            val descarga = try {

                val imagen = descargarRecurso(
                    material.imagenUrl,
                    carpeta
                )

                val audio = descargarRecurso(
                    material.audioUrl,
                    carpeta
                )

                val entidad = MaterialDescargadoEntity(
                    usuarioId = usuarioId,
                    materialId = material.id,
                    asignacionId = asignacion.id,
                    asignatura = asignacion.asignatura,
                    unidad = asignacion.unidad,
                    titulo = material.titulo,
                    contenido = material.contenido,
                    ejemploGuiado = material.ejemploGuiado,
                    instrucciones = material.instrucciones,
                    imagenLocal = imagen,
                    audioLocal = audio,
                    origenRecurso = material.origenRecurso
                )

                dao.guardar(entidad)

                entidad

            } catch (e: Exception) {
                carpeta.deleteRecursively()
                throw e
            }

            anterior?.let {
                eliminarArchivos(it)
            }

            descarga
        }

    private suspend fun descargarRecurso(
        ruta: String?,
        carpeta: File
    ): String? {

        if (ruta.isNullOrBlank()) return null

        require(ruta.startsWith("/api/archivos/")) {
            "Ruta de recurso no valida."
        }

        val nombre = ruta.removePrefix("/api/archivos/")

        require(
            nombre.matches(
                Regex("[a-zA-Z0-9_-]+\\.[a-zA-Z0-9]+")
            )
        ) {
            "Nombre de archivo no valido."
        }

        val destino = File(carpeta, nombre)

        estudianteRepository
            .descargarArchivo(nombre)
            .use { respuesta ->

                respuesta.byteStream().use { entrada ->

                    destino.outputStream().use { salida ->

                        val buffer = ByteArray(8192)
                        var total = 0L

                        while (true) {
                            val cantidad = entrada.read(buffer)

                            if (cantidad == -1) break

                            total += cantidad

                            check(total <= 20L * 1024 * 1024) {
                                "El archivo supera el limite permitido."
                            }

                            salida.write(buffer, 0, cantidad)
                        }
                    }
                }
            }

        check(destino.length() > 0) {
            "El archivo descargado esta vacio."
        }

        return destino.absolutePath
    }

    suspend fun eliminarDescarga(
        usuarioId: Long,
        materialId: Long
    ) = withContext(Dispatchers.IO) {

        val descarga = dao.obtenerDescarga(
            usuarioId,
            materialId
        ) ?: return@withContext

        dao.eliminar(usuarioId, materialId)

        eliminarArchivos(descarga)
    }

    private fun eliminarArchivos(
        descarga: MaterialDescargadoEntity
    ) {
        val raiz = File(
            appContext.filesDir,
            "descargas/${descarga.usuarioId}/${descarga.materialId}"
        ).canonicalFile

        listOfNotNull(
            descarga.imagenLocal,
            descarga.audioLocal
        ).forEach { ruta ->

            val archivo = File(ruta).canonicalFile

            if (
                archivo.path.startsWith(
                    raiz.path + File.separator
                )
            ) {
                archivo.delete()
                archivo.parentFile?.delete()
            }
        }
    }
}