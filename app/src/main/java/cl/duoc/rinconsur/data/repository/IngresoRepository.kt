package cl.duoc.rinconsur.data.repository

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import cl.duoc.rinconsur.data.local.database.IngresoDao
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import cl.duoc.rinconsur.model.IngresoRegistro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.first

class IngresoRepository(
    private val ingresoDao: IngresoDao
) {
    val registrosPorPuerta =
        mutableStateMapOf<Int, MutableMap<String, MutableList<IngresoRegistro>>>()

    suspend fun cargarIngresos() {
        registrosPorPuerta.clear()

        ingresoDao.listarIngresos()
            .first()
            .map { it.toRegistro() }
            .forEach(::agregarRegistro)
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
        agregarRegistro(ingreso.toRegistro())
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