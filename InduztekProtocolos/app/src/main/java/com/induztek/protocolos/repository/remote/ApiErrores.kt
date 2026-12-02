package com.induztek.protocolos.repository.remote

import com.induztek.protocolos.repository.remote.dto.ErrorResponse
import retrofit2.HttpException

fun HttpException.mensajeUsuario(): String {
    val cuerpo = runCatching { response()?.errorBody()?.string() }.getOrNull()

    if (!cuerpo.isNullOrBlank()) {
        val error = runCatching {
            RetrofitClient.gson.fromJson(cuerpo, ErrorResponse::class.java)
        }.getOrNull()

        error?.errores?.values?.firstOrNull()?.let { return it }
        error?.error?.let { return it }
    }

    return when (code()) {
        401 -> "Credenciales inválidas"
        404 -> "El recurso no existe en el servidor"
        else -> "Error del servidor (${code()})"
    }
}
