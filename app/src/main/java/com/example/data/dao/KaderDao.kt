package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Kader
import kotlinx.coroutines.flow.Flow

@Dao
interface KaderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kader: Kader): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Kader>)

    @Update
    suspend fun update(kader: Kader)

    @androidx.room.Delete
    suspend fun delete(kader: Kader)

    @Query("DELETE FROM kader WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM kader WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getKaderByUsername(username: String): Kader?

    @Query("SELECT * FROM kader WHERE id = :id LIMIT 1")
    suspend fun getKaderById(id: Long): Kader?

    @Query("SELECT * FROM kader ORDER BY nama ASC")
    fun getAllKader(): Flow<List<Kader>>

    @Query("SELECT * FROM kader ORDER BY nama ASC")
    suspend fun getAllKaderList(): List<Kader>

    @Query("SELECT COUNT(*) FROM kader")
    suspend fun getCount(): Int
}
