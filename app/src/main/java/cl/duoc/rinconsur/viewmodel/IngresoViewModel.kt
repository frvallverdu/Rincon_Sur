package cl.duoc.rinconsur.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconsur.data.local.database.AppDatabase
import cl.duoc.rinconsur.data.repository.IngresoRepository
import kotlinx.coroutines.launch

/**
 * IngresoViewModel administra el estado del flujo e historial de ingresos por puerta.
 */
class IngresoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = IngresoRepository(db.ingresoDao())

    init {
        viewModelScope.launch {
            repository.cargarDatosDesdeBD()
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
            repository.registrarIngreso(
                numeroPuerta = numeroPuerta,
                tipoFlujo = tipoFlujo,
                rangoEdad = rangoEdad,
                cantidadAcompanantes = cantidadAcompanantes
            )
        }
    }
}
