package com.duoc.mpazpro.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.duoc.mpazpro.data.remote.api.DocenteApi
import com.duoc.mpazpro.data.remote.api.RetrofitClient
import com.duoc.mpazpro.data.remote.dto.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File

class DocenteRepository(
    private val api: DocenteApi =
        RetrofitClient.retrofit.create(
            DocenteApi::class.java
        )
) {

    suspend fun crearUnidad(
        solicitud: UnidadRequestDto
    ) = api.crearUnidad(solicitud)

    suspend fun crearUnidadCompleta(
        solicitud: UnidadCompletaRequestDto
    ) = api.crearUnidadCompleta(solicitud)

    suspend fun obtenerAsignaturas() =
        api.obtenerAsignaturas()

    suspend fun obtenerUnidades(asignaturaId: Long) =
        api.obtenerUnidades(asignaturaId)

    suspend fun obtenerObjetivos(unidadId: Long) =
        api.obtenerObjetivos(unidadId)

    suspend fun obtenerMaterialesObjetivo(
        objetivoId: Long
    ) = api.obtenerMaterialesObjetivo(objetivoId)

    suspend fun obtenerMisMateriales() =
        api.obtenerMisMateriales()

    suspend fun crearMaterial(
        material: MaterialRequestDto
    ) = api.crearMaterial(material)

    suspend fun editarMaterial(
        materialId: Long,
        material: MaterialRequestDto
    ) = api.editarMaterial(materialId, material)

    suspend fun enviarRevision(materialId: Long) =
        api.enviarRevision(materialId)

    suspend fun obtenerEstudiantes() =
        api.obtenerEstudiantes()

    suspend fun obtenerAsignaciones() =
        api.obtenerAsignaciones()

    suspend fun crearAsignacion(
        asignacion: AsignacionRequestDto
    ) = api.crearAsignacion(asignacion)

    suspend fun eliminarAsignacion(asignacionId: Long) {
        val respuesta =
            api.eliminarAsignacion(asignacionId)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }

    suspend fun obtenerProgreso(asignacionId: Long) =
        api.obtenerProgreso(asignacionId)

    suspend fun obtenerIntentos(asignacionId: Long) =
        api.obtenerIntentos(asignacionId)

    suspend fun obtenerInformes(asignacionId: Long) =
        api.obtenerInformes(asignacionId)

    suspend fun generarInforme(intentoId: Long) =
        api.generarInforme(intentoId)

    suspend fun obtenerInforme(informeId: Long) =
        api.obtenerInforme(informeId)

    suspend fun validarInforme(
        informeId: Long,
        observacion: String
    ) = api.validarInforme(
        informeId,
        ValidarInformeDto(observacion)
    )

    suspend fun cargarArchivo(
        context: Context,
        uri: Uri
    ): ArchivoDto = withContext(Dispatchers.IO) {

        require(uri.scheme == "content") {
            "Archivo no valido."
        }

        val resolver = context.contentResolver

        val tipo = resolver.getType(uri)
            ?: throw IllegalArgumentException(
                "No se pudo identificar el archivo."
            )

        val tiposPermitidos = setOf(
            "image/jpeg",
            "image/png",
            "image/webp",
            "audio/mpeg",
            "audio/wav",
            "audio/x-wav",
            "audio/mp4",
            "application/pdf"
        )

        require(tipo in tiposPermitidos) {
            "Formato de archivo no permitido."
        }

        var nombre = "recurso"

        resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {
                nombre = cursor.getString(0) ?: "recurso"
            }
        }

        nombre = nombre.replace(
            Regex("[^a-zA-Z0-9._-]"),
            "_"
        ).take(120).ifBlank { "recurso" }

        val temporal = File.createTempFile(
            "mpazpro_",
            ".tmp",
            context.cacheDir
        )

        try {

            val entrada = resolver.openInputStream(uri)
                ?: throw IllegalArgumentException(
                    "No se pudo abrir el archivo."
                )

            entrada.use { input ->

                temporal.outputStream().use { output ->

                    val buffer = ByteArray(8192)
                    var total = 0L

                    while (true) {

                        val cantidad = input.read(buffer)

                        if (cantidad == -1) break

                        total += cantidad

                        require(
                            total <= 20L * 1024 * 1024
                        ) {
                            "El archivo no puede superar 20 MB."
                        }

                        output.write(
                            buffer,
                            0,
                            cantidad
                        )
                    }
                }
            }

            require(temporal.length() > 0) {
                "El archivo esta vacio."
            }

            val body = temporal.asRequestBody(
                tipo.toMediaType()
            )

            val multipart =
                MultipartBody.Part.createFormData(
                    "archivo",
                    nombre,
                    body
                )

            api.cargarArchivo(multipart)

        } finally {
            temporal.delete()
        }
    }
}