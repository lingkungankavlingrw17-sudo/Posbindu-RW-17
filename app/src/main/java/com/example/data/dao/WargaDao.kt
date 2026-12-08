package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Warga
import kotlinx.coroutines.flow.Flow

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(warga: Warga): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(wargaList: List<Warga>)

    @Update
    suspend fun update(warga: Warga)

    @Delete
    suspend fun delete(warga: Warga)

    @Query("DELETE FROM warga")
    suspend fun deleteAll()

    @Query("SELECT * FROM warga ORDER BY nama ASC")
    fun getAllWarga(): Flow<List<Warga>>

    @Query("SELECT * FROM warga ORDER BY nama ASC")
    suspend fun getAllWargaList(): List<Warga>

    @Query("SELECT * FROM warga WHERE nik = :nik LIMIT 1")
    suspend fun getWargaByNik(nik: String): Warga?

    @Query("SELECT * FROM warga WHERE id = :id LIMIT 1")
    suspend fun getWargaById(id: Long): Warga?

    @Query("SELECT * FROM warga WHERE nama LIKE '%' || :query || '%' OR nik LIKE '%' || :query || '%' ORDER BY nama ASC")
    fun searchWarga(query: String): Flow<List<Warga>>

    @Query("SELECT COUNT(*) FROM warga")
    fun getCountWarga(): Flow<Int>
}
