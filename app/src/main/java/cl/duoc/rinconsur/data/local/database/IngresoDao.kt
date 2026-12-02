package cl.duoc.rinconsur.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IngresoDao {

    @Query("SELECT * FROM ingresos_locales ORDER BY fechaHoraIso DESC")
    fun listarIngresos(): Flow<List<IngresoEntity>>

    @Query("SELECT * FROM ingresos_locales WHERE sincronizado = 0 ORDER BY fechaHoraIso ASC")
    suspend fun obtenerPendientes(): List<IngresoEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(ingreso: IngresoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(ingreso: IngresoEntity)

    @Query(
        """
        UPDATE ingresos_locales
        SET idServidor = :idServidor, sincronizado = 1
        WHERE idLocal = :idLocal
        """
    )
    suspend fun marcarSincronizado(idLocal: String, idServidor: Long?)
}
