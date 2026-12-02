package cl.duoc.rinconsur.data.repository

import cl.duoc.rinconsur.data.local.database.IngresoDao
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/*
 * Estas pruebas revisan el comportamiento de IngresoRepository sin abrir Room ni conectarse al backend.
 * Uso un DAO falso para poder observar qué datos intenta guardar o cambiar el repositorio.
 */
class IngresoRepositoryTest {

    @Test
    fun registrarIngreso() = runBlocking {
        // PREPARAR: creo un DAO falso nuevo para que esta prueba no comparta datos con las otras.
        val daoFalso = IngresoDaoFalso()

        // PREPARAR: conecto el repositorio al DAO falso, igual que la app conecta el repositorio a Room.
        val repository = IngresoRepository(daoFalso)

        // ACTUAR: registro un caso de ejemplo con valores conocidos.
        // La función es suspendida porque en la app la escritura local puede tardar.
        repository.registrarIngreso(
            numeroPuerta = 2,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 3
        )

        // OBSERVAR: el DAO falso guardó la entidad que recibió del repositorio.
        // Si no hay entidad, el repositorio no llamó a insertar y la prueba debe fallar.
        val ingresoGuardado = daoFalso.ingresoInsertado
            ?: error("El repositorio no insertó el ingreso")

        // COMPROBAR: el repositorio conservó cada dato que entregó el formulario.
        assertEquals(2, ingresoGuardado.numeroEntrada)
        assertEquals("Cliente", ingresoGuardado.tipoFlujo)
        assertEquals("Adulto", ingresoGuardado.rangoEdad)
        assertEquals(3, ingresoGuardado.cantidadAcompanantes)

        // COMPROBAR: Room necesita un ID local y una fecha para identificar y ordenar el registro.
        assertFalse(ingresoGuardado.idLocal.isBlank())
        assertFalse(ingresoGuardado.fechaHoraIso.isBlank())
    }

    @Test
    fun actualizarIngreso_guardaLosCambios() = runBlocking {
        // PREPARAR: simulo que Room ya tiene un ingreso que se puede editar.
        val daoFalso = IngresoDaoFalso()
        daoFalso.ingresoExistente = IngresoEntity(
            idLocal = "local-1",
            numeroEntrada = 1,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 0,
            fechaHoraIso = "2026-12-02T10:00:00"
        )

        // PREPARAR: el repositorio usará el DAO falso para buscar y actualizar ese ingreso.
        val repository = IngresoRepository(daoFalso)

        // ACTUAR: cambio la puerta, el tipo de flujo y la cantidad de acompañantes.
        repository.actualizarIngreso(
            idLocal = "local-1",
            numeroEntrada = 3,
            tipoFlujo = "Transeúnte",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 2
        )

        // COMPROBAR: el repositorio envió al DAO el ID y todos los nuevos valores.
        assertEquals("local-1", daoFalso.idLocalActualizado)
        assertEquals(3, daoFalso.numeroEntradaActualizada)
        assertEquals("Transeúnte", daoFalso.tipoFlujoActualizado)
        assertEquals("Adulto", daoFalso.rangoEdadActualizada)
        assertEquals(2, daoFalso.cantidadAcompanantesActualizada)
    }

    @Test
    fun actualizarIngreso_fallaSiNoExiste() {
        // PREPARAR: dejo el DAO sin ingresos; así la búsqueda del ID devolverá null.
        val daoFalso = IngresoDaoFalso()
        val repository = IngresoRepository(daoFalso)

        // ACTUAR Y COMPROBAR: editar un ID inexistente debe producir IOException.
        // assertThrows hace fallar la prueba si no ocurre esa excepción.
        val error = assertThrows(IOException::class.java) {
            runBlocking {
                repository.actualizarIngreso(
                    idLocal = "no-existe",
                    numeroEntrada = 3,
                    tipoFlujo = "Cliente",
                    rangoEdad = "Adulto",
                    cantidadAcompanantes = 0
                )
            }
        }

        // COMPROBAR: el mensaje explica por qué no se pudo editar.
        assertEquals("No se encontró el ingreso que quieres editar", error.message)

        // COMPROBAR: al fallar la búsqueda, el DAO no debe recibir una actualización.
        assertNull(daoFalso.idLocalActualizado)
    }

    @Test
    fun actualizarIngreso_fallaSiEstaPendienteDeEliminacion() {
        // PREPARAR: creo un registro encontrado, pero marcado para borrarse al sincronizar.
        val daoFalso = IngresoDaoFalso()
        daoFalso.ingresoExistente = IngresoEntity(
            idLocal = "local-3",
            numeroEntrada = 1,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 0,
            fechaHoraIso = "2026-12-02T10:00:00",
            eliminadoPendiente = true
        )
        val repository = IngresoRepository(daoFalso)

        // ACTUAR Y COMPROBAR: un registro en cola de eliminación no se debe editar.
        val error = assertThrows(IOException::class.java) {
            runBlocking {
                repository.actualizarIngreso(
                    idLocal = "local-3",
                    numeroEntrada = 2,
                    tipoFlujo = "Cliente",
                    rangoEdad = "Adulto",
                    cantidadAcompanantes = 1
                )
            }
        }

        // COMPROBAR: se devuelve un mensaje que identifica la regla que impidió el cambio.
        assertEquals("El ingreso ya está pendiente de eliminación", error.message)

        // COMPROBAR: la edición no llegó al DAO.
        assertNull(daoFalso.idLocalActualizado)
    }

    @Test
    fun eliminarIngreso_marcaEliminacionPendiente() = runBlocking {
        // PREPARAR: simulo un ingreso que existe y que todavía no está marcado para eliminar.
        val daoFalso = IngresoDaoFalso()
        daoFalso.ingresoExistente = IngresoEntity(
            idLocal = "local-2",
            numeroEntrada = 1,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 0,
            fechaHoraIso = "2026-12-02T10:00:00"
        )
        val repository = IngresoRepository(daoFalso)

        // ACTUAR: pido eliminarlo desde el repositorio.
        repository.eliminarIngreso("local-2")

        // COMPROBAR: la app marca el ingreso para sincronizar la eliminación con el backend.
        assertEquals("local-2", daoFalso.idLocalMarcadoEliminacion)
    }

    @Test
    fun eliminarIngreso_noHaceNadaSiNoExiste() = runBlocking {
        // PREPARAR: no agrego un ingreso al DAO falso, así la búsqueda no encuentra el ID.
        val daoFalso = IngresoDaoFalso()
        val repository = IngresoRepository(daoFalso)

        // ACTUAR: intento eliminar un registro que no está guardado en el teléfono.
        repository.eliminarIngreso("no-existe")

        // COMPROBAR: el repositorio sale sin solicitar que Room marque una eliminación.
        assertNull(daoFalso.idLocalMarcadoEliminacion)
    }

    @Test
    fun eliminarIngreso_noLoMarcaDosVeces() = runBlocking {
        // PREPARAR: el registro ya está en la cola de eliminaciones.
        val daoFalso = IngresoDaoFalso()
        daoFalso.ingresoExistente = IngresoEntity(
            idLocal = "local-4",
            numeroEntrada = 1,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 0,
            fechaHoraIso = "2026-12-02T10:00:00",
            eliminadoPendiente = true
        )
        val repository = IngresoRepository(daoFalso)

        // ACTUAR: vuelvo a pedir la misma eliminación.
        repository.eliminarIngreso("local-4")

        // COMPROBAR: no se repite la escritura de la marca en Room.
        assertNull(daoFalso.idLocalMarcadoEliminacion)
    }
}

/*
 * Este DAO falso cumple la interfaz de Room, pero guarda en memoria las llamadas que nos interesa revisar.
 * Los métodos que una prueba no necesita quedan vacíos para mantener cada caso enfocado.
 */
private class IngresoDaoFalso : IngresoDao {

    // Guarda el último ingreso recibido por insertar para que el test revise sus campos.
    var ingresoInsertado: IngresoEntity? = null

    // El test asigna aquí el resultado que debe devolver la búsqueda por ID local.
    var ingresoExistente: IngresoEntity? = null

    // Estas propiedades registran los argumentos que recibe la operación de edición.
    var idLocalActualizado: String? = null
    var numeroEntradaActualizada: Int? = null
    var tipoFlujoActualizado: String? = null
    var rangoEdadActualizada: String? = null
    var cantidadAcompanantesActualizada: Int? = null

    // Registra qué ID se marcó para eliminar; null significa que el repositorio no hizo esa llamada.
    var idLocalMarcadoEliminacion: String? = null

    // En estos tests no observamos la lista, por eso devolvemos un Flow vacío.
    override fun listarIngresos(): Flow<List<IngresoEntity>> =
        flowOf(emptyList())

    // No estamos probando sincronización todavía, así que no hay pendientes que procesar.
    override suspend fun obtenerPendientes(): List<IngresoEntity> =
        emptyList()

    // Devuelve el registro que preparó el test; si no preparó ninguno, devuelve null.
    override suspend fun obtenerPorIdLocal(idLocal: String): IngresoEntity? =
        ingresoExistente

    // Simula el guardado local y conserva la entidad para que el test la pueda inspeccionar.
    override suspend fun insertar(ingreso: IngresoEntity) {
        ingresoInsertado = ingreso
    }

    // No se usa en estos escenarios; el fake no necesita insertar datos descargados.
    override suspend fun insertarSiNoExiste(ingreso: IngresoEntity) = Unit

    // En vez de ejecutar SQL, conserva los parámetros para comprobar que el repositorio los envió bien.
    override suspend fun actualizarLocal(
        idLocal: String,
        numeroEntrada: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int
    ) {
        idLocalActualizado = idLocal
        numeroEntradaActualizada = numeroEntrada
        tipoFlujoActualizado = tipoFlujo
        rangoEdadActualizada = rangoEdad
        cantidadAcompanantesActualizada = cantidadAcompanantes
    }

    // Simula la marca de eliminación guardando el ID recibido.
    override suspend fun marcarEliminadoPendiente(idLocal: String) {
        idLocalMarcadoEliminacion = idLocal
    }

    // No se usa en los siete casos actuales; no hay eliminación física que comprobar.
    override suspend fun eliminarPorIdLocal(idLocal: String) = Unit

    // No se usa en estos casos; todavía no estamos probando la sincronización con el servidor.
    override suspend fun marcarSincronizado(
        idLocal: String,
        idServidor: Long,
        numeroEntrada: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int,
        fechaHoraIso: String
    ) = Unit
}
