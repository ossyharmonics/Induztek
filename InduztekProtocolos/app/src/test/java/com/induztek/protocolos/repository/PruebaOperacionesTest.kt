package com.induztek.protocolos.repository

import com.induztek.protocolos.repository.data.PruebaDao
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.repository.remote.ApiService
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PruebaOperacionesTest {

    @Test
    fun guardarPruebaNuevaLaEnviaAlServidorYActualizaRoom() = runTest {
        val respuesta = PruebaResponse(
            id = 42L,
            tipoEquipo = "Transformador",
            codigoEquipo = "TR-001",
            clienteInstalacion = "Empresa Demo",
            medicion1 = 1.5,
            medicion2 = 2.5,
            observaciones = "Prueba unitaria",
            fechaHora = 1000L,
            usuarioId = 1
        )

        val api = FakeApiService(respuestaPrueba = respuesta)
        val dao = FakePruebaDao()
        val operaciones = PruebaOperaciones(
            dao = dao,
            api = api,
            io = StandardTestDispatcher(testScheduler)
        )

        operaciones.guardar(pruebaEjemplo())

        assertEquals("TR-001", api.pruebaCreada?.codigoEquipo)
        assertEquals(1, dao.pruebas.size)
        assertEquals(42L, dao.pruebas.first().id)
        assertEquals("TR-001", dao.pruebas.first().codigoEquipo)
    }

    @Test
    fun eliminarPruebaLaBorraDelServidorYDeRoom() = runTest {
        val api = FakeApiService()
        val dao = FakePruebaDao()
        val prueba = pruebaEjemplo(id = 7L)
        dao.pruebas.add(prueba)

        val operaciones = PruebaOperaciones(
            dao = dao,
            api = api,
            io = StandardTestDispatcher(testScheduler)
        )

        operaciones.eliminar(prueba)

        assertEquals(7L, api.idPruebaEliminada ?: -1L)
        assertTrue(dao.pruebas.isEmpty())
    }

    private fun pruebaEjemplo(id: Long = 0L) = Prueba(
        id = id,
        tipoEquipo = "Transformador",
        codigoEquipo = "TR-001",
        clienteInstalacion = "Empresa Demo",
        medicion1 = 1.5,
        medicion2 = 2.5,
        observaciones = "Prueba unitaria",
        fechaHora = 1000L,
        usuarioId = 1
    )

    private class FakeApiService(
        private val respuestaPrueba: PruebaResponse? = null
    ) : ApiService {

        var pruebaCreada: PruebaRequest? = null
        var idPruebaEliminada: Long? = null

        override suspend fun crearPrueba(request: PruebaRequest): PruebaResponse {
            pruebaCreada = request
            return respuestaPrueba ?: error("Respuesta de prueba no configurada")
        }

        override suspend fun eliminarPrueba(id: Long) {
            idPruebaEliminada = id
        }

        override suspend fun actualizarPrueba(
            id: Long,
            request: PruebaRequest
        ): PruebaResponse = error("No se usa en esta prueba")

        override suspend fun login(request: LoginRequest): UsuarioResponse =
            error("No se usa en esta prueba")

        override suspend fun listarUsuarios(): List<UsuarioResponse> =
            error("No se usa en esta prueba")

        override suspend fun crearUsuario(request: UsuarioRequest): UsuarioResponse =
            error("No se usa en esta prueba")

        override suspend fun actualizarUsuario(
            id: Int,
            request: UsuarioRequest
        ): UsuarioResponse = error("No se usa en esta prueba")

        override suspend fun eliminarUsuario(id: Int) {
            error("No se usa en esta prueba")
        }

        override suspend fun listarTiposUsuario(): List<TipoUsuarioResponse> =
            error("No se usa en esta prueba")

        override suspend fun crearTipoUsuario(request: TipoUsuarioRequest): TipoUsuarioResponse =
            error("No se usa en esta prueba")

        override suspend fun actualizarTipoUsuario(
            id: Int,
            request: TipoUsuarioRequest
        ): TipoUsuarioResponse = error("No se usa en esta prueba")

        override suspend fun eliminarTipoUsuario(id: Int) {
            error("No se usa en esta prueba")
        }

        override suspend fun listarEmpresas(): List<EmpresaResponse> =
            error("No se usa en esta prueba")

        override suspend fun crearEmpresa(request: EmpresaRequest): EmpresaResponse =
            error("No se usa en esta prueba")

        override suspend fun actualizarEmpresa(
            id: Int,
            request: EmpresaRequest
        ): EmpresaResponse = error("No se usa en esta prueba")

        override suspend fun eliminarEmpresa(id: Int) {
            error("No se usa en esta prueba")
        }

        override suspend fun listarPruebas(): List<PruebaResponse> =
            error("No se usa en esta prueba")

        override suspend fun contadorPruebas(): ContadorResponse =
            error("No se usa en esta prueba")

        override suspend fun pruebaAnterior(
            codigoEquipo: String,
            fechaHora: Long
        ): PruebaResponse? = error("No se usa en esta prueba")
    }

    private class FakePruebaDao : PruebaDao {

        val pruebas = mutableListOf<Prueba>()

        override suspend fun insertPrueba(prueba: Prueba): Long {
            val id = if (prueba.id == 0L) {
                (pruebas.maxOfOrNull { it.id } ?: 0L) + 1L
            } else {
                prueba.id
            }
            pruebas.add(prueba.copy(id = id))
            return id
        }

        override fun getAllPruebas(): Flow<List<Prueba>> =
            MutableStateFlow(pruebas.toList())

        override fun countPruebas(): Flow<Int> =
            MutableStateFlow(pruebas.size)

        override suspend fun getPruebaById(id: Long): Prueba? =
            pruebas.firstOrNull { it.id == id }

        override suspend fun getPreviousPrueba(
            codigoEquipo: String,
            fechaHora: Long
        ): Prueba? = null

        override suspend fun updatePrueba(prueba: Prueba) {
            val indice = pruebas.indexOfFirst { it.id == prueba.id }
            if (indice >= 0) pruebas[indice] = prueba else pruebas.add(prueba)
        }

        override suspend fun deletePrueba(prueba: Prueba) {
            pruebas.removeAll { it.id == prueba.id }
        }

        override suspend fun upsertPrueba(prueba: Prueba) {
            val indice = pruebas.indexOfFirst { it.id == prueba.id }
            if (indice >= 0) pruebas[indice] = prueba else pruebas.add(prueba)
        }

        override suspend fun upsertAll(pruebas: List<Prueba>) {
            pruebas.forEach { upsertPrueba(it) }
        }
    }
}
