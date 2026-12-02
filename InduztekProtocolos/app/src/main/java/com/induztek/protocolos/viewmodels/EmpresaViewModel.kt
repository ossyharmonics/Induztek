package com.induztek.protocolos.viewmodels

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.induztek.protocolos.repository.data.AppDatabase
import com.induztek.protocolos.repository.models.Empresa
import com.induztek.protocolos.repository.remote.RetrofitClient
import com.induztek.protocolos.repository.remote.aEmpresa
import com.induztek.protocolos.repository.remote.dto.EmpresaRequest
import com.induztek.protocolos.repository.remote.mensajeUsuario
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

/**
 * VIEWMODEL DE EMPRESAS (capa ViewModel de MVVM).
 *
 * Se comunica con:
 *   - EmpresaDao: lista reactiva e inserción.
 *   - PruebaFormScreen: muestra las empresas en el desplegable y permite
 *     crear una nueva en el mismo momento.
 *
 * Sigue el patrón simple del profesor: AndroidViewModel + DAO directo,
 * sin repositorio.
 */
class EmpresaViewModel(application: Application) : AndroidViewModel(application) {

    private val empresaDao = AppDatabase.getDatabase(application).empresaDao()
    private val api = RetrofitClient.api

    // READ: lista reactiva para el desplegable de clientes.
    val empresas: StateFlow<List<Empresa>> = empresaDao.getAllEmpresas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mensaje para errores de negocio (nombre vacío o duplicado).
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    // Sincroniza el catálogo del backend hacia Room (caché local).
    suspend fun refrescar(): Boolean {
        return runCatching {
            val remotas = api.listarEmpresas().map { it.aEmpresa() }
            withContext(Dispatchers.IO) { empresaDao.upsertAll(remotas) }
            true
        }.getOrDefault(false)
    }

    /**
     * CREATE: registra una empresa con solo su nombre.
     *
     * onSuccess se ejecuta en el hilo principal para que el formulario pueda
     * seleccionar la empresa recién creada y cerrar el diálogo.
     */
    fun crearEmpresa(nombre: String, onSuccess: () -> Unit) {
        val valor = nombre.trim()

        if (valor.isEmpty()) {
            _message.value = "El nombre de la empresa es obligatorio"
            return
        }

        if (valor.length > Empresa.MAX_LARGO) {
            _message.value = "El nombre no puede superar los ${Empresa.MAX_LARGO} caracteres"
            return
        }

        viewModelScope.launch {
            try {
                // CREATE contra el backend.
                val respuesta = api.crearEmpresa(EmpresaRequest(nombre = valor))

                runCatching {
                    withContext(Dispatchers.IO) { empresaDao.upsert(respuesta.aEmpresa()) }
                }

                _message.value = null
                onSuccess()
            } catch (e: HttpException) {
                _message.value = e.mensajeUsuario()
            } catch (e: IOException) {
                try {
                    withContext(Dispatchers.IO) {
                        empresaDao.insertEmpresa(Empresa(nombre = valor))
                    }

                    _message.value = null
                    onSuccess()
                } catch (e2: SQLiteConstraintException) {
                    _message.value = "La empresa \"$valor\" ya existe"
                }
            }
        }
    }
}
