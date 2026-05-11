package com.example.danuevasplataformas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object): operaciones de Room para habitos e historial.
 */
@Dao
interface HabitoDao {

    @Query("SELECT * FROM habitos ORDER BY id DESC")
    fun observarHabitos(): Flow<List<Habito>>

    @Insert
    suspend fun insertar(habito: Habito)

    @Query("UPDATE habitos SET titulo = :titulo WHERE id = :id")
    suspend fun actualizarTitulo(id: Int, titulo: String)

    @Query("DELETE FROM habitos WHERE id = :id")
    suspend fun eliminar(id: Int)

    @Query("SELECT * FROM historial_habitos")
    fun observarHistorial(): Flow<List<HistorialHabito>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarEstado(registro: HistorialHabito)
}
