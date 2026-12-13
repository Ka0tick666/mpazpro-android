package com.duoc.mpazpro.util

import org.json.JSONObject
import retrofit2.HttpException

fun mensajeErrorHttp(e: HttpException): String {

    val mensaje = runCatching {
        val cuerpo = e.response()?.errorBody()?.string()
        if (cuerpo.isNullOrBlank()) {
            ""
        } else {
            JSONObject(cuerpo).optString("message", "")
        }
    }.getOrDefault("")

    if (e.code() in listOf(400, 403, 404, 409, 413)
        && mensaje.isNotBlank()
        && mensaje != "No message available") {
        return mensaje
    }

    return when (e.code()) {
        400 -> "Revisa los datos ingresados."
        401 -> "Sesion no valida. Inicia sesion nuevamente."
        403 -> "No tienes permisos para esta operacion."
        404 -> "Contenido no encontrado."
        409 -> "El estado actual no permite esta operacion."
        413 -> "El archivo supera el tamano permitido."
        else -> "Error del servidor (${e.code()})."
    }
}