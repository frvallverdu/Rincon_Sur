package cl.duoc.rinconsur.data.repository

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import cl.duoc.rinconsur.data.local.database.IngresoDao
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import cl.duoc.rinconsur.data.remote.api.IngresoApiService
import cl.duoc.rinconsur.data.remote.dto.ActualizarIngresoRequestDto
import cl.duoc.rinconsur.data.remote.dto.IngresoDto
import cl.duoc.rinconsur.model.IngresoRegistro
import java.text.SimpleDateFormat
import java.io.IOException
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.collect
import retrofit2.HttpException

class IngresoRepository(
    private val ingresoDao: IngresoDao
) {
    val ingresos = ingresoDao.listarIngresos()

    val registrosPorPuerta =
        mutableStateMapOf<Int, MutableMap<String, MutableList<IngresoRegistro>>>()

    suspend fun observarIngresos() {
        ingresoDao.listarIngresos().collect { ingresos ->
            registrosPorPuerta.clear()
            ingresos
                .map { it.toRegistro() }
                .forEach(::agregarRegistro)
        }
    }

    suspend fun registrarIngreso(
        numeroPuerta: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int
    ) {
        val ingreso = IngresoEntity(
            idLocal = UUID.randomUUID().toString(),
            numeroEntrada = numeroPuerta,
            tipoFlujo = tipoFlujo,
            rangoEdad = rangoEdad,
            cantidadAcompanantes = cantidadAcompanantes,
            fechaHoraIso = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.ROOT
            ).format(Date())
        )

        ingresoDao.insertar(ingreso)
    }

    suspend fun actualizarIngreso(
        idLocal: String,
        numeroEntrada: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int
    ) {
        val ingreso = ingresoDao.obtenerPorIdLocal(idLocal)
            ?: throw IOException("No se encontró el ingreso que quieres editar")

        if (ingreso.eliminadoPendiente) {
            throw IOException("El ingreso ya está pendiente de eliminación")
        }

        ingresoDao.actualizarLocal(
            idLocal = idLocal,
            numeroEntrada = numeroEntrada,
            tipoFlujo = tipoFlujo,
            rangoEdad = rangoEdad,
            cantidadAcompanantes = cantidadAcompanantes
        )
    }

    suspend fun eliminarIngreso(idLocal: String) {
        val ingreso = ingresoDao.obtenerPorIdLocal(idLocal) ?: return
        if (!ingreso.eliminadoPendiente) ingresoDao.marcarEliminadoPendiente(idLocal)
    }

    suspend fun sincronizarIngresos(apiService: IngresoApiService) {
        for (ingreso in ingresoDao.obtenerPendientes()) {
            when {
                ingreso.eliminadoPendiente -> {
                    val idServidor = ingreso.idServidor
                    if (idServidor == null) {
                        ingresoDao.eliminarPorIdLocal(ingreso.idLocal)
                    } else {
                        val response = apiService.eliminarIngreso(idServidor)
                        if (!response.isSuccessful && response.code() != 404) {
                            throw HttpException(response)
                        }
                        ingresoDao.eliminarPorIdLocal(ingreso.idLocal)
                    }
                }

                ingreso.idServidor == null -> {
                    val response = apiService.registrarIngreso(ingreso.toDto())
                    if (!response.isSuccessful) throw HttpException(response)
                    val idServidor = response.body()?.id
                        ?: throw IOException("El servidor no devolvió el ID del ingreso")
                    ingresoDao.marcarSincronizado(
                        idLocal = ingreso.idLocal,
                        idServidor = idServidor,
                        numeroEntrada = ingreso.numeroEntrada,
                        tipoFlujo = ingreso.tipoFlujo,
                        rangoEdad = ingreso.rangoEdad,
                        cantidadAcompanantes = ingreso.cantidadAcompanantes,
                        fechaHoraIso = ingreso.fechaHoraIso
                    )
                }

                else -> {
                    val idServidor = ingreso.idServidor
                    val response = apiService.actualizarIngreso(
                        idServidor,
                        ingreso.toActualizarDto()
                    )
                    if (!response.isSuccessful) throw HttpException(response)
                    ingresoDao.marcarSincronizado(
                        idLocal = ingreso.idLocal,
                        idServidor = idServidor,
                        numeroEntrada = ingreso.numeroEntrada,
                        tipoFlujo = ingreso.tipoFlujo,
                        rangoEdad = ingreso.rangoEdad,
                        cantidadAcompanantes = ingreso.cantidadAcompanantes,
                        fechaHoraIso = ingreso.fechaHoraIso
                    )
                }
            }
        }

        val respuestaServidor = apiService.obtenerIngresos()
        if (!respuestaServidor.isSuccessful) {
            throw HttpException(respuestaServidor)
        }

        val ingresosServidor = respuestaServidor.body()
            ?: throw IOException("El servidor no devolvió la lista de ingresos")

        for (ingresoDto in ingresosServidor) {
            val ingresoLocal = ingresoDto.toEntity() ?: continue
            ingresoDao.insertarSiNoExiste(ingresoLocal)
        }
    }

    private fun IngresoEntity.toDto() = IngresoDto(
        idLocal = idLocal,
        numeroEntrada = numeroEntrada,
        tipoFlujo = tipoFlujo,
        rangoEdad = rangoEdad,
        cantidadAcompanantes = cantidadAcompanantes,
        fechaHora = fechaHoraIso
    )

    private fun IngresoEntity.toActualizarDto() = ActualizarIngresoRequestDto(
        numeroEntrada = numeroEntrada,
        tipoFlujo = tipoFlujo,
        rangoEdad = rangoEdad,
        cantidadAcompanantes = cantidadAcompanantes,
        fechaHora = fechaHoraIso
    )

    private fun IngresoDto.toEntity(): IngresoEntity? {
        val idRemoto = id ?: return null

        return IngresoEntity(
            idLocal = idLocal ?: "servidor-$idRemoto",
            idServidor = idRemoto,
            numeroEntrada = numeroEntrada,
            tipoFlujo = tipoFlujo,
            rangoEdad = rangoEdad,
            cantidadAcompanantes = cantidadAcompanantes,
            fechaHoraIso = fechaHora,
            sincronizado = true
        )
    }

    private fun IngresoEntity.toRegistro(): IngresoRegistro {
        val fechaParseada = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss",
            Locale.ROOT
        ).parse(fechaHoraIso)

        val fechaVisible = fechaParseada?.let {
            SimpleDateFormat(
                "dd/MM/yyyy HH:mm:ss",
                Locale.getDefault()
            ).format(it)
        } ?: fechaHoraIso

        return IngresoRegistro(
            numeroEntrada = numeroEntrada,
            tipoFlujo = tipoFlujo,
            rangoEdad = rangoEdad,
            cantidadAcompanantes = cantidadAcompanantes,
            fechaHora = fechaVisible
        )
    }

    private fun agregarRegistro(registro: IngresoRegistro) {
        val porTipo: MutableMap<String, MutableList<IngresoRegistro>> =
            registrosPorPuerta.getOrPut(registro.numeroEntrada) {
                mutableMapOf(
                    "Cliente" to mutableStateListOf(),
                    "Transeúnte" to mutableStateListOf()
                )
            }

        porTipo[registro.tipoFlujo]?.add(registro)
    }
}
