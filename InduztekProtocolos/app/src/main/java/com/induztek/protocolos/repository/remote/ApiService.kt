package com.induztek.protocolos.repository.remote

import com.induztek.protocolos.repository.remote.dto.ContadorResponse
import com.induztek.protocolos.repository.remote.dto.EmpresaRequest
import com.induztek.protocolos.repository.remote.dto.EmpresaResponse
import com.induztek.protocolos.repository.remote.dto.LoginRequest
import com.induztek.protocolos.repository.remote.dto.PruebaRequest
import com.induztek.protocolos.repository.remote.dto.PruebaResponse
import com.induztek.protocolos.repository.remote.dto.TipoUsuarioRequest
import com.induztek.protocolos.repository.remote.dto.TipoUsuarioResponse
import com.induztek.protocolos.repository.remote.dto.UsuarioRequest
import com.induztek.protocolos.repository.remote.dto.UsuarioResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): UsuarioResponse

    @GET("usuarios")
    suspend fun listarUsuarios(): List<UsuarioResponse>

    @POST("usuarios")
    suspend fun crearUsuario(@Body request: UsuarioRequest): UsuarioResponse

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Int,
        @Body request: UsuarioRequest
    ): UsuarioResponse

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int)

    @GET("tipos-usuario")
    suspend fun listarTiposUsuario(): List<TipoUsuarioResponse>

    @POST("tipos-usuario")
    suspend fun crearTipoUsuario(@Body request: TipoUsuarioRequest): TipoUsuarioResponse

    @PUT("tipos-usuario/{id}")
    suspend fun actualizarTipoUsuario(
        @Path("id") id: Int,
        @Body request: TipoUsuarioRequest
    ): TipoUsuarioResponse

    @DELETE("tipos-usuario/{id}")
    suspend fun eliminarTipoUsuario(@Path("id") id: Int)

    @GET("empresas")
    suspend fun listarEmpresas(): List<EmpresaResponse>

    @POST("empresas")
    suspend fun crearEmpresa(@Body request: EmpresaRequest): EmpresaResponse

    @PUT("empresas/{id}")
    suspend fun actualizarEmpresa(
        @Path("id") id: Int,
        @Body request: EmpresaRequest
    ): EmpresaResponse

    @DELETE("empresas/{id}")
    suspend fun eliminarEmpresa(@Path("id") id: Int)

    @GET("pruebas")
    suspend fun listarPruebas(): List<PruebaResponse>

    @GET("pruebas/contador")
    suspend fun contadorPruebas(): ContadorResponse

    @GET("pruebas/anterior")
    suspend fun pruebaAnterior(
        @Query("codigoEquipo") codigoEquipo: String,
        @Query("fechaHora") fechaHora: Long
    ): PruebaResponse?

    @POST("pruebas")
    suspend fun crearPrueba(@Body request: PruebaRequest): PruebaResponse

    @PUT("pruebas/{id}")
    suspend fun actualizarPrueba(
        @Path("id") id: Long,
        @Body request: PruebaRequest
    ): PruebaResponse

    @DELETE("pruebas/{id}")
    suspend fun eliminarPrueba(@Path("id") id: Long)
}
