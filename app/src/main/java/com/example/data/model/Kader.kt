package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kader",
    indices = [Index(value = ["username"], unique = true)]
)
data class Kader(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val password: String, // PIN atau Password
    val nama: String,
    val peran: String, // Misal: "Bidan Desa / PJ", "Kader Pendaftaran (Meja 1)", "Kader Pemeriksaan (Meja 4)"
    val namaPosbindu: String = "Posbindu RW 17 Panmas",
    val wilayahPuskesmas: String = "Puskesmas Pancoran Mas",
    val noHp: String = "",
    val tanggalDaftar: Long = System.currentTimeMillis()
)
