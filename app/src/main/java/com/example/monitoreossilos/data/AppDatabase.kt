package com.example.monitoreossilos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SiloEntity::class,
        MovimientoEntity::class,
        MedicionEntity::class,
        SesionUsuarioEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun siloDao(): SiloDao
    abstract fun sesionUsuarioDao(): SesionUsuarioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sesion_usuario` (
                        `idLocal` INTEGER NOT NULL,
                        `idUsuario` INTEGER NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `correo` TEXT NOT NULL,
                        `rolCodigo` TEXT NOT NULL,
                        `granjaAsignada` TEXT NOT NULL,
                        `activo` INTEGER NOT NULL,
                        `fechaLogin` INTEGER NOT NULL,
                        PRIMARY KEY(`idLocal`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "silos_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}