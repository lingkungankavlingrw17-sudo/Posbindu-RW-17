package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kehadiran")
data class Kehadiran(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val wargaId: Long,
    val nik: String,
    val namaWarga: String,
    val jenisKelamin: String,
    val usia: Int,
    val tanggal: String, // Format: YYYY-MM-DD
    val jamHadir: String, // Format: HH:mm
    val nomorAntrean: Int,
    val statusPemeriksaan: String = "MENUNGGU", // "MENUNGGU" atau "SELESAI"
    val pemeriksaanId: Long? = null
)
