package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Pemeriksaan
import kotlinx.coroutines.flow.Flow

@Dao
interface PemeriksaanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pemeriksaan: Pemeriksaan): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Pemeriksaan>)

    @Update
    suspend fun update(pemeriksaan: Pemeriksaan)

    @Delete
    suspend fun delete(pemeriksaan: Pemeriksaan)

    @Query("DELETE FROM pemeriksaan WHERE wargaId = :wargaId OR nik = :nik")
    suspend fun deleteByWarga(wargaId: Long, nik: String)

    @Query("DELETE FROM pemeriksaan")
    suspend fun deleteAll()

    @Query("SELECT * FROM pemeriksaan ORDER BY id DESC")
    fun getAllPemeriksaan(): Flow<List<Pemeriksaan>>

    @Query("SELECT * FROM pemeriksaan ORDER BY id DESC")
    suspend fun getAllPemeriksaanList(): List<Pemeriksaan>

    @Query("SELECT * FROM pemeriksaan WHERE tanggal = :tanggal AND nik = :nik LIMIT 1")
    suspend fun getPemeriksaanByTanggalAndNik(tanggal: String, nik: String): Pemeriksaan?

    @Query("SELECT * FROM pemeriksaan WHERE id = :id LIMIT 1")
    suspend fun getPemeriksaanById(id: Long): Pemeriksaan?

    @Query("SELECT * FROM pemeriksaan WHERE wargaId = :wargaId ORDER BY tanggal DESC, waktu DESC")
    fun getPemeriksaanByWargaId(wargaId: Long): Flow<List<Pemeriksaan>>

    @Query("SELECT * FROM pemeriksaan WHERE tanggal = :tanggal ORDER BY id DESC")
    fun getPemeriksaanByTanggal(tanggal: String): Flow<List<Pemeriksaan>>

    @Query("SELECT * FROM pemeriksaan WHERE bulanTahun = :bulanTahun ORDER BY tanggal DESC, id DESC")
    fun getPemeriksaanByBulan(bulanTahun: String): Flow<List<Pemeriksaan>>

    @Query("SELECT DISTINCT bulanTahun FROM pemeriksaan ORDER BY bulanTahun DESC")
    fun getAvailableMonths(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM pemeriksaan WHERE bulanTahun = :bulanTahun")
    fun getCountPemeriksaanBulan(bulanTahun: String): Flow<Int>
}
