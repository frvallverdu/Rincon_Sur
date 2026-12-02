package cl.duoc.rinconsur.data.local.database
// Esta clase configura Room y entrega la instancia compartida de la base de datos local.

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.duoc.rinconsur.data.local.database.entity.IngresoEntity

@androidx.room.Database(
    entities = [IngresoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class Database : RoomDatabase() {

    abstract fun ingresoDao(): IngresoDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE ingresos_locales ADD COLUMN eliminadoPendiente INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: Database? = null

        fun obtenerInstancia(context: Context): Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Database::class.java,
                    "rincon_sur_offline.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
