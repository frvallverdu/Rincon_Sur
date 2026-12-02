package cl.duoc.rinconsur.viewmodel
// Este ViewModel coordina la lista de usuarios y las acciones del administrador, como editar, activar, desactivar o eliminar una cuenta.

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconsur.data.repository.AdminUsuariosRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AdminUsuariosViewModel : ViewModel() {

    private val repository = AdminUsuariosRepository()

    private val _uiState = MutableStateFlow(AdminUsuariosUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, error = null, mensaje = null) }
            try {
                val usuarios = repository.listarUsuarios()
                _uiState.update {
                    it.copy(usuarios = usuarios, estaCargando = false)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(estaCargando = false, error = mensajeError(error))
                }
            }
        }
    }

    fun actualizarUsuario(id: Long, nombre: String, email: String, rol: String) {
        ejecutarAccion("Usuario actualizado") {
            repository.actualizarUsuario(id, nombre.trim(), email.trim(), rol)
        }
    }

    fun desactivarUsuario(id: Long) {
        ejecutarAccion("Usuario desactivado") {
            repository.desactivarUsuario(id)
        }
    }

    fun activarUsuario(id: Long) {
        ejecutarAccion("Usuario activado") {
            repository.activarUsuario(id)
        }
    }

    fun eliminarUsuario(id: Long) {
        ejecutarAccion("Usuario eliminado") {
            repository.eliminarUsuario(id)
        }
    }

    private fun ejecutarAccion(mensajeExito: String, accion: suspend () -> Unit) {
        if (_uiState.value.operacionEnCurso) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(operacionEnCurso = true, error = null, mensaje = null)
            }
            try {
                accion()
                val usuarios = repository.listarUsuarios()
                _uiState.update {
                    it.copy(
                        usuarios = usuarios,
                        mensaje = mensajeExito
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { it.copy(error = mensajeError(error)) }
            } finally {
                _uiState.update { it.copy(operacionEnCurso = false) }
            }
        }
    }

    private fun mensajeError(error: Exception): String = when (error) {
        is HttpException -> when (error.code()) {
            401, 403 -> "Tu sesión no tiene permiso para administrar usuarios."
            404 -> "No se encontró el usuario solicitado."
            409 -> "No se pudo realizar el cambio. Revisa si es el último administrador activo."
            else -> "El servidor respondió con el error ${error.code()}."
        }
        is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "Ocurrió un error al administrar los usuarios."
    }
}
