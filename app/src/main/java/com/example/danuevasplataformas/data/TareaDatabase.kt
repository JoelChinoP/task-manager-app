package com.example.danuevasplataformas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos Room para persistir habitos y sus estados por fecha.
 */
@Database(
    entities = [Habito::class, HistorialHabito::class],
    version = 1,
    exportSchema = false
)
abstract class HabitoDatabase : RoomDatabase() {

    abstract fun habitoDao(): HabitoDao

    companion object {
        @Volatile
        private var INSTANCE: HabitoDatabase? = null

        fun getDatabase(context: Context): HabitoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitoDatabase::class.java,
                    "habitos_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
