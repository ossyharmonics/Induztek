package com.induztek.protocolos.repository

import com.induztek.protocolos.repository.data.PruebaDao
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.repository.remote.ApiService
import com.induztek.protocolos.repository.remote.RetrofitClient
import com.induztek.protocolos.repository.remote.aPrueba
import com.induztek.protocolos.repository.remote.aRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PruebaOperaciones(
    private val dao: PruebaDao,
    private val api: ApiService = RetrofitClient.api,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {

    suspend fun guardar(prueba: Prueba) {
        try {
            val respuesta = if (prueba.id == 0L) {
                api.crearPrueba(prueba.aRequest())
            } else {
                api.actualizarPrueba(prueba.id, prueba.aRequest())
            }

            runCatching {
                withContext(io) { dao.upsertPrueba(respuesta.aPrueba()) }
            }
        } catch (e: Exception) {
            runCatching {
                withContext(io) {
                    if (prueba.id == 0L) {
                        dao.insertPrueba(prueba)
                    } else {
                        dao.updatePrueba(prueba)
                    }
                }
            }
        }
    }

    suspend fun eliminar(prueba: Prueba) {
        try {
            api.eliminarPrueba(prueba.id)

            runCatching {
                withContext(io) { dao.deletePrueba(prueba) }
            }
        } catch (e: Exception) {
            runCatching {
                withContext(io) { dao.deletePrueba(prueba) }
            }
        }
    }
}
