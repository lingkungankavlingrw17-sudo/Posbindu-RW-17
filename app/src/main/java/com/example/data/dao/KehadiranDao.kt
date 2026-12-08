package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Kehadiran
import kotlinx.coroutines.flow.Flow

@Dao
interface KehadiranDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kehadiran: Kehadiran): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Kehadiran>)

    @Update
    suspend fun update(kehadiran: Kehadiran)

    @Delete
    suspend fun delete(kehadiran: Kehadiran)

    @Query("DELETE FROM kehadiran WHERE wargaId = :wargaId OR nik = :nik")
    suspend fun deleteByWarga(wargaId: Long, nik: String)

    @Query("DELETE FROM kehadiran")
    suspend fun deleteAll()

    @Query("SELECT * FROM kehadiran WHERE tanggal = :tanggal ORDER BY nomorAntrean ASC")
    fun getKehadiranByTanggal(tanggal: String): Flow<List<Kehadiran>>

    @Query("SELECT * FROM kehadiran WHERE tanggal = :tanggal AND nik = :nik LIMIT 1")
    suspend fun getKehadiranByTanggalAndNik(tanggal: String, nik: String): Kehadiran?

    @Query("SELECT COALESCE(MAX(nomorAntrean), 0) + 1 FROM kehadiran WHERE tanggal = :tanggal")
    suspend fun getNextNomorAntrean(tanggal: String): Int

    @Query("SELECT COUNT(*) FROM kehadiran WHERE tanggal = :tanggal")
    fun getJumlahHadirHariIni(tanggal: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM kehadiran WHERE tanggal = :tanggal AND statusPemeriksaan = 'MENUNGGU'")
    fun getJumlahMenungguHariIni(tanggal: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM kehadiran WHERE tanggal = :tanggal AND statusPemeriksaan = 'SELESAI'")
    fun getJumlahSelesaiHariIni(tanggal: String): Flow<Int>
}
