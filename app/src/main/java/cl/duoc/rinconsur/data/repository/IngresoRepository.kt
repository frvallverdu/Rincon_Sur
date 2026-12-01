package cl.duoc.rinconsur.data.repository

/* Comentario general: Este repositorio consulta y registra los ingresos usando la API del monolito. */

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import cl.duoc.rinconsur.data.remote.RetrofitClient
import cl.duoc.rinconsur.data.remote.api.IngresoApiService
import cl.duoc.rinconsur.data.remote.dto.IngresoDto
import cl.duoc.rinconsur.model.IngresoRegistro
import java.io.IOException
import kotlinx.coroutines.CancellationException

class IngresoRepository(
    private val ingresoApiService: IngresoApiService = RetrofitClient.ingresoApiService
) {
    val registrosPorPuerta = mutableStateMapOf<Int, MutableMap<String, MutableList<IngresoRegistro>>>()

    suspend fun cargarIngresos() {
        val response = try {
            ingresoApiService.obtenerIngresos()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw IOException("No fue posible conectar con el servidor", error)
        }
        if (!response.isSuccessful) throw IOException("Error al cargar ingresos (HTTP ${response.code()})")
        registrosPorPuerta.clear()
        response.body().orEmpty().map { ingreso ->
            ingreso.toRegistro()
        }.forEach(::agregarRegistro)
    }

    suspend fun registrarIngreso(
        numeroPuerta: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int
    ) {
        val registro = IngresoRegistro(numeroPuerta, tipoFlujo, rangoEdad, cantidadAcompanantes)
        val dto = IngresoDto(
            numeroEntrada = registro.numeroEntrada,
            tipoFlujo = registro.tipoFlujo,
            rangoEdad = registro.rangoEdad,
            cantidadAcompanantes = registro.cantidadAcompanantes,
            fechaHora = registro.fechaHora
        )
        val response = try {
            ingresoApiService.registrarIngreso(dto)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw IOException("No fue posible conectar con el servidor", error)
        }
        if (!response.isSuccessful) throw IOException("El servidor rechazó el ingreso (HTTP ${response.code()})")
        agregarRegistro((response.body() ?: dto).toRegistro())
    }

    private fun IngresoDto.toRegistro() = IngresoRegistro(
        numeroEntrada, tipoFlujo, rangoEdad, cantidadAcompanantes, fechaHora
    )

    private fun agregarRegistro(registro: IngresoRegistro) {
        val porTipo = registrosPorPuerta.getOrPut(registro.numeroEntrada) {
            mutableMapOf("Cliente" to mutableStateListOf(), "Transeúnte" to mutableStateListOf())
        }
        porTipo[registro.tipoFlujo]?.add(registro)
    }
}
