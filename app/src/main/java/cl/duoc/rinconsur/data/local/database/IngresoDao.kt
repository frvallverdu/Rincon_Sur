package cl.duoc.rinconsur.data.local.database
// Este DAO contiene las consultas SQL que Room usa para leer, guardar, editar y marcar ingresos pendientes de sincronización.

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IngresoDao {

    @Query("SELECT * FROM ingresos_locales WHERE eliminadoPendiente = 0 ORDER BY fechaHoraIso DESC")
    fun listarIngresos(): Flow<List<IngresoEntity>>

    @Query("SELECT * FROM ingresos_locales WHERE sincronizado = 0 OR eliminadoPendiente = 1 ORDER BY fechaHoraIso ASC")
    suspend fun obtenerPendientes(): List<IngresoEntity>

    @Query("SELECT * FROM ingresos_locales WHERE idLocal = :idLocal LIMIT 1")
    suspend fun obtenerPorIdLocal(idLocal: String): IngresoEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(ingreso: IngresoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(ingreso: IngresoEntity)

    @Query(
        """
        UPDATE ingresos_locales
        SET numeroEntrada = :numeroEntrada,
            tipoFlujo = :tipoFlujo,
            rangoEdad = :rangoEdad,
            cantidadAcompanantes = :cantidadAcompanantes,
            sincronizado = 0
        WHERE idLocal = :idLocal AND eliminadoPendiente = 0
        """
    )
    suspend fun actualizarLocal(
        idLocal: String,
        numeroEntrada: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int
    )

    @Query("UPDATE ingresos_locales SET eliminadoPendiente = 1, sincronizado = 0 WHERE idLocal = :idLocal")
    suspend fun marcarEliminadoPendiente(idLocal: String)

    @Query("DELETE FROM ingresos_locales WHERE idLocal = :idLocal")
    suspend fun eliminarPorIdLocal(idLocal: String)

    @Query(
        """
        UPDATE ingresos_locales
        SET idServidor = :idServidor,
            sincronizado = CASE
                WHEN numeroEntrada = :numeroEntrada
                    AND tipoFlujo = :tipoFlujo
                    AND rangoEdad = :rangoEdad
                    AND cantidadAcompanantes = :cantidadAcompanantes
                    AND fechaHoraIso = :fechaHoraIso
                    AND eliminadoPendiente = 0
                THEN 1 ELSE 0
            END
        WHERE idLocal = :idLocal
        """
    )
    suspend fun marcarSincronizado(
        idLocal: String,
        idServidor: Long,
        numeroEntrada: Int,
        tipoFlujo: String,
        rangoEdad: String,
        cantidadAcompanantes: Int,
        fechaHoraIso: String
    )
}
