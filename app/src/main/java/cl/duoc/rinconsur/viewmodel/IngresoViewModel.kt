package cl.duoc.rinconsur.viewmodel

/* Comentario general: Esta clase pide al repositorio los ingresos del servidor y comunica a la pantalla si se guardaron correctamente. */

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconsur.data.local.database.Database
import cl.duoc.rinconsur.data.repository.IngresoRepository
import cl.duoc.rinconsur.data.sync.IngresoSyncScheduler
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException

/**
 * IngresoViewModel administra el estado del flujo e historial de ingresos por puerta.
 */
class IngresoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = IngresoRepository(
        Database.obtenerInstancia(application).ingresoDao()
    )
    private val _mensajeRegistro = MutableStateFlow<String?>(null)
    val mensajeRegistro = _mensajeRegistro.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.observarIngresos()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _mensajeRegistro.value = "No se pudieron cargar los ingresos guardados en el dispositivo."
            }
        }
    }

    // Expone los registros guardados en el Repositorio (Capa de Datos)
    val registrosPorPuerta get() = repository.registrosPorPuerta

    /**
     * Guarda un nuevo ingreso delegándolo al repositorio de datos.
     */
    fun registrarIngreso(
        numeroPuerta: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int = 0
    ) {
        viewModelScope.launch {
            _mensajeRegistro.value = null
            try {
                repository.registrarIngreso(
                    numeroPuerta = numeroPuerta,
                    tipoFlujo = tipoFlujo,
                    rangoEdad = rangoEdad,
                    cantidadAcompanantes = cantidadAcompanantes
                )
                IngresoSyncScheduler.programar(getApplication<Application>())
                _mensajeRegistro.value = "Ingreso guardado en el dispositivo; se enviará cuando haya conexión."
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _mensajeRegistro.value = "No se pudo guardar el ingreso en el dispositivo."
            }
        }
    }
}
