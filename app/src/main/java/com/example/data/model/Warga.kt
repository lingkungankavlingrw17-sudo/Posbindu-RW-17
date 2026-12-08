package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "warga",
    indices = [Index(value = ["nik"], unique = true)]
)
data class Warga(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nik: String,
    val nama: String,
    val tanggalLahir: String = "",
    val usia: Int = 0,
    val jenisKelamin: String = "L", // "L" atau "P"
    val alamat: String = "",
    val noHp: String = "",
    val golonganDarah: String = "-",
    val pekerjaan: String = "",
    val riwayatKeluargaPtm: String = "", // misal: "Hipertensi, Diabetes"
    val merokok: Boolean = false,
    val tanggalDaftar: Long = System.currentTimeMillis()
)
