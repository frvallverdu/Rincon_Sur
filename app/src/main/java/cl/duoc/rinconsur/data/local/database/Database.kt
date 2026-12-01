package cl.duoc.rinconsur.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity

@androidx.room.Database(
    entities = [IngresoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Database : RoomDatabase() {

    abstract fun ingresoDao(): IngresoDao

    companion object {
        @Volatile
        private var INSTANCE: Database? = null

        fun obtenerInstancia(context: Context): Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Database::class.java,
                    "rincon_sur_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}