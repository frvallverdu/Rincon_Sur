package cl.duoc.rinconsur.data.repository
// Este repositorio coordina Room y el backend: guarda ingresos en el teléfono, permite corregirlos y sincroniza los pendientes cuando vuelve internet.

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

    // Room emite la lista cada vez que cambia la base local; con esos datos actualizamos lo que ve la pantalla.
    suspend fun observarIngresos() {
        ingresoDao.listarIngresos().collect { ingresos ->
            registrosPorPuerta.clear()
            ingresos
                .map { it.toRegistro() }
                .forEach(::agregarRegistro)
        }
    }

    // Primero guardamos en Room para que el ingreso quede disponible aunque el teléfono no tenga internet.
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
        // Buscamos el registro local antes de editar para detectar IDs inválidos y eliminaciones pendientes.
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

    // La eliminación queda marcada localmente; el servidor la recibirá en la próxima sincronización.
    suspend fun eliminarIngreso(idLocal: String) {
        // Si no existe no hay nada que marcar; si ya estaba pendiente, evitamos repetir la operación.
        val ingreso = ingresoDao.obtenerPorIdLocal(idLocal) ?: return
        if (!ingreso.eliminadoPendiente) ingresoDao.marcarEliminadoPendiente(idLocal)
    }

    // Se procesan primero los cambios guardados sin conexión y después se descarga la lista del servidor.
    suspend fun sincronizarIngresos(apiService: IngresoApiService) {
        for (ingreso in ingresoDao.obtenerPendientes()) {
            when {
                // Si el registro se eliminó mientras estaba offline, enviamos esa eliminación al backend.
                ingreso.eliminadoPendiente -> {
                    val idServidor = ingreso.idServidor
                    // Sin ID remoto, el registro nunca llegó al servidor y basta con quitarlo de Room.
                    if (idServidor == null) {
                        ingresoDao.eliminarPorIdLocal(ingreso.idLocal)
                    } else {
                        val response = apiService.eliminarIngreso(idServidor)
                        // Si el servidor ya no tiene ese ID, tratamos el DELETE como exitoso para que la cola pueda avanzar.
                        if (!response.isSuccessful && response.code() != 404) {
                            throw HttpException(response)
                        }
                        ingresoDao.eliminarPorIdLocal(ingreso.idLocal)
                    }
                }

                ingreso.idServidor == null -> {
                    // Un ingreso nuevo todavía no tiene ID del servidor, por eso se envía como registro.
                    val response = apiService.registrarIngreso(ingreso.toDto())
                    // Si el servidor rechaza el cambio, lanzamos el error y dejamos el registro pendiente para otro intento.
                    if (!response.isSuccessful) throw HttpException(response)
                    // Guardamos el ID que devuelve el backend para reconocer este ingreso en futuras ediciones.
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
                    // Si ya existe en el servidor, enviamos sus cambios usando el ID remoto.
                    val response = apiService.actualizarIngreso(
                        idServidor,
                        ingreso.toActualizarDto()
                    )
                    // Si el servidor rechaza el cambio, lanzamos el error y dejamos el registro pendiente para otro intento.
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

        // Al terminar de subir cambios, pedimos al backend los ingresos que podrían faltar en el teléfono.
        val respuestaServidor = apiService.obtenerIngresos()
        // No mezclamos una respuesta de error con datos locales: el Worker decidirá si conviene reintentar.
        if (!respuestaServidor.isSuccessful) {
            throw HttpException(respuestaServidor)
        }

        // Un 200 sin cuerpo no trae datos utilizables, así que se informa como error de sincronización.
        val ingresosServidor = respuestaServidor.body()
            ?: throw IOException("El servidor no devolvió la lista de ingresos")

        for (ingresoDto in ingresosServidor) {
            // Se omiten respuestas sin ID porque no se pueden identificar de forma estable en Room.
            val ingresoLocal = ingresoDto.toEntity() ?: continue
            ingresoDao.insertarSiNoExiste(ingresoLocal)
        }
    }

    // Copiamos el ID local para que el backend pueda reconocer una repetición del mismo envío offline.
    private fun IngresoEntity.toDto() = IngresoDto(
        idLocal = idLocal,
        numeroEntrada = numeroEntrada,
        tipoFlujo = tipoFlujo,
        rangoEdad = rangoEdad,
        cantidadAcompanantes = cantidadAcompanantes,
        fechaHora = fechaHoraIso
    )

    // El DTO de actualización lleva solo los campos que el endpoint PUT permite cambiar.
    private fun IngresoEntity.toActualizarDto() = ActualizarIngresoRequestDto(
        numeroEntrada = numeroEntrada,
        tipoFlujo = tipoFlujo,
        rangoEdad = rangoEdad,
        cantidadAcompanantes = cantidadAcompanantes,
        fechaHora = fechaHoraIso
    )

    // Convertimos la respuesta del servidor al formato que Room guarda en el teléfono.
    private fun IngresoDto.toEntity(): IngresoEntity? {
        // Sin ID del servidor no podemos sincronizar ni actualizar este registro de forma confiable.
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

    // La entidad conserva fecha ISO; para la pantalla la presentamos en un formato más fácil de leer.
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
        // Cada puerta separa sus listas por tipo de flujo para que la pantalla filtre los datos fácilmente.
        val porTipo: MutableMap<String, MutableList<IngresoRegistro>> =
            registrosPorPuerta.getOrPut(registro.numeroEntrada) {
                mutableMapOf(
                    "Cliente" to mutableStateListOf(),
                    "Transeúnte" to mutableStateListOf()
                )
            }

        // Si el tipo es Cliente o Transeúnte, agregamos el registro a la lista correspondiente.
        porTipo[registro.tipoFlujo]?.add(registro)
    }
}
