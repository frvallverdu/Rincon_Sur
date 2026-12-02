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

class IngresoRepositoryTest {

    @Test
    fun registrarIngreso() = runBlocking {
        val daoFalso = IngresoDaoFalso()
        val repository = IngresoRepository(daoFalso)

        repository.registrarIngreso(
            numeroPuerta = 2,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 3
        )

        val ingresoGuardado = daoFalso.ingresoInsertado
            ?: error("El repositorio no insertó el ingreso")

        assertEquals(2, ingresoGuardado.numeroEntrada)
        assertEquals("Cliente", ingresoGuardado.tipoFlujo)
        assertEquals("Adulto", ingresoGuardado.rangoEdad)
        assertEquals(3, ingresoGuardado.cantidadAcompanantes)
        assertFalse(ingresoGuardado.idLocal.isBlank())
        assertFalse(ingresoGuardado.fechaHoraIso.isBlank())
    }

    @Test
    fun actualizarIngreso_guardaLosCambios() = runBlocking {
        val daoFalso = IngresoDaoFalso()
        daoFalso.ingresoExistente = IngresoEntity(
            idLocal = "local-1",
            numeroEntrada = 1,
            tipoFlujo = "Cliente",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 0,
            fechaHoraIso = "2026-12-02T10:00:00"
        )
        val repository = IngresoRepository(daoFalso)

        repository.actualizarIngreso(
            idLocal = "local-1",
            numeroEntrada = 3,
            tipoFlujo = "Transeúnte",
            rangoEdad = "Adulto",
            cantidadAcompanantes = 2
        )

        assertEquals("local-1", daoFalso.idLocalActualizado)
        assertEquals(3, daoFalso.numeroEntradaActualizada)
        assertEquals("Transeúnte", daoFalso.tipoFlujoActualizado)
        assertEquals("Adulto", daoFalso.rangoEdadActualizada)
        assertEquals(2, daoFalso.cantidadAcompanantesActualizada)
    }

    @Test
    fun actualizarIngreso_fallaSiNoExiste() {
        val daoFalso = IngresoDaoFalso()
        val repository = IngresoRepository(daoFalso)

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

        assertEquals("No se encontró el ingreso que quieres editar", error.message)
        assertNull(daoFalso.idLocalActualizado)
    }

    @Test
    fun eliminarIngreso_marcaEliminacionPendiente() = runBlocking {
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

        repository.eliminarIngreso("local-2")

        assertEquals("local-2", daoFalso.idLocalMarcadoEliminacion)
    }

    @Test
    fun actualizarIngreso_fallaSiEstaPendienteDeEliminacion() {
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

        assertEquals("El ingreso ya está pendiente de eliminación", error.message)
        assertNull(daoFalso.idLocalActualizado)
    }

    @Test
    fun eliminarIngreso_noHaceNadaSiNoExiste() = runBlocking {
        val daoFalso = IngresoDaoFalso()
        val repository = IngresoRepository(daoFalso)

        repository.eliminarIngreso("no-existe")

        assertNull(daoFalso.idLocalMarcadoEliminacion)
    }

    @Test
    fun eliminarIngreso_noLoMarcaDosVeces() = runBlocking {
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

        repository.eliminarIngreso("local-4")

        assertNull(daoFalso.idLocalMarcadoEliminacion)
    }
}

private class IngresoDaoFalso : IngresoDao {

    var ingresoInsertado: IngresoEntity? = null
    var ingresoExistente: IngresoEntity? = null
    var idLocalActualizado: String? = null
    var numeroEntradaActualizada: Int? = null
    var tipoFlujoActualizado: String? = null
    var rangoEdadActualizada: String? = null
    var cantidadAcompanantesActualizada: Int? = null
    var idLocalMarcadoEliminacion: String? = null

    override fun listarIngresos(): Flow<List<IngresoEntity>> =
        flowOf(emptyList())

    override suspend fun obtenerPendientes(): List<IngresoEntity> =
        emptyList()

    override suspend fun obtenerPorIdLocal(idLocal: String): IngresoEntity? =
        ingresoExistente

    override suspend fun insertar(ingreso: IngresoEntity) {
        ingresoInsertado = ingreso
    }

    override suspend fun insertarSiNoExiste(ingreso: IngresoEntity) = Unit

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

    override suspend fun marcarEliminadoPendiente(idLocal: String) {
        idLocalMarcadoEliminacion = idLocal
    }

    override suspend fun eliminarPorIdLocal(idLocal: String) = Unit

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
