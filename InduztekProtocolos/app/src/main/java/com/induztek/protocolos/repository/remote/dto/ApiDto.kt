package com.induztek.protocolos.repository.remote.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class UsuarioRequest(
    val name: String,
    val email: String,
    val password: String?,
    val profileImageUri: String?,
    val tipoUsuarioId: Int
)

data class UsuarioResponse(
    val id: Int,
    val name: String,
    val email: String,
    val profileImageUri: String? = null,
    val tipoUsuarioId: Int
)

data class TipoUsuarioRequest(
    val tipoUsuario: String
)

data class TipoUsuarioResponse(
    val id: Int,
    val tipoUsuario: String
)

data class EmpresaRequest(
    val nombre: String
)

data class EmpresaResponse(
    val id: Int,
    val nombre: String
)

data class PruebaRequest(
    val tipoEquipo: String,
    val codigoEquipo: String,
    val clienteInstalacion: String,
    val medicion1: Double,
    val medicion2: Double,
    val observaciones: String?,
    val fechaHora: Long,
    val rutaFoto: String?,
    val latitud: Double?,
    val longitud: Double?,
    val usuarioId: Int
)

data class PruebaResponse(
    val id: Long,
    val tipoEquipo: String,
    val codigoEquipo: String,
    val clienteInstalacion: String,
    val medicion1: Double,
    val medicion2: Double,
    val observaciones: String? = null,
    val fechaHora: Long,
    val rutaFoto: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val usuarioId: Int
)

data class ContadorResponse(
    val total: Long
)

data class ErrorResponse(
    val error: String? = null,
    val errores: Map<String, String>? = null
)
