package cl.duoc.rinconsur.data.repository

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import cl.duoc.rinconsur.data.local.database.IngresoDao
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import cl.duoc.rinconsur.data.remote.api.IngresoApiService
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

    suspend fun sincronizarIngresos(apiService: IngresoApiService) {
        for (ingreso in ingresoDao.obtenerPendientes()) {
            val response = apiService.registrarIngreso(ingreso.toDto())

            if (!response.isSuccessful) {
                throw HttpException(response)
            }

            val idServidor = response.body()?.id
                ?: throw IOException("El servidor no devolvió el ID del ingreso")

            ingresoDao.marcarSincronizado(
                idLocal = ingreso.idLocal,
                idServidor = idServidor
            )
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
