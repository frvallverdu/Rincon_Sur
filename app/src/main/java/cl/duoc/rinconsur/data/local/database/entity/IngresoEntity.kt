package cl.duoc.rinconsur.data.local.database.entity
// Esta entidad describe la tabla local de ingresos y guarda tanto los datos del registro como su estado de sincronización.

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "ingresos_locales")
data class IngresoEntity(
    @PrimaryKey
    val idLocal: String,
    val idServidor: Long? = null,
    val numeroEntrada: Int,
    val tipoFlujo: String,
    val rangoEdad: String,
    val cantidadAcompanantes: Int,
    val fechaHoraIso: String,
    val sincronizado: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val eliminadoPendiente: Boolean = false
)
