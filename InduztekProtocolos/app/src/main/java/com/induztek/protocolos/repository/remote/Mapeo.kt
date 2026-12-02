package com.induztek.protocolos.repository.remote

import com.induztek.protocolos.repository.models.Empresa
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.repository.models.TipoUsuario
import com.induztek.protocolos.repository.models.User
import com.induztek.protocolos.repository.remote.dto.EmpresaResponse
import com.induztek.protocolos.repository.remote.dto.PruebaRequest
import com.induztek.protocolos.repository.remote.dto.PruebaResponse
import com.induztek.protocolos.repository.remote.dto.TipoUsuarioResponse
import com.induztek.protocolos.repository.remote.dto.UsuarioResponse

fun UsuarioResponse.aUsuario(password: String) = User(
    id = id,
    name = name,
    email = email,
    password = password,
    profileImageUri = profileImageUri,
    tipoUsuarioId = tipoUsuarioId
)

fun TipoUsuarioResponse.aTipoUsuario() = TipoUsuario(
    id = id,
    tipoUsuario = tipoUsuario
)

fun EmpresaResponse.aEmpresa() = Empresa(
    id = id,
    nombre = nombre
)

fun PruebaResponse.aPrueba() = Prueba(
    id = id,
    tipoEquipo = tipoEquipo,
    codigoEquipo = codigoEquipo,
    clienteInstalacion = clienteInstalacion,
    medicion1 = medicion1,
    medicion2 = medicion2,
    observaciones = observaciones.orEmpty(),
    fechaHora = fechaHora,
    rutaFoto = rutaFoto,
    latitud = latitud,
    longitud = longitud,
    usuarioId = usuarioId
)

fun Prueba.aRequest() = PruebaRequest(
    tipoEquipo = tipoEquipo,
    codigoEquipo = codigoEquipo,
    clienteInstalacion = clienteInstalacion,
    medicion1 = medicion1,
    medicion2 = medicion2,
    observaciones = observaciones,
    fechaHora = fechaHora,
    rutaFoto = rutaFoto,
    latitud = latitud,
    longitud = longitud,
    usuarioId = usuarioId
)
