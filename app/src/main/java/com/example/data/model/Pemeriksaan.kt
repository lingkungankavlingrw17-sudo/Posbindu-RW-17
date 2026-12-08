package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pemeriksaan")
data class Pemeriksaan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val wargaId: Long,
    val nik: String,
    val namaWarga: String,
    val jenisKelamin: String,
    val usia: Int,
    val tanggal: String, // Format: YYYY-MM-DD
    val bulanTahun: String, // Format: YYYY-MM
    val waktu: String, // Format: HH:mm

    // 1. Antropometri
    val beratBadan: Double, // kg
    val tinggiBadan: Double, // cm
    val imt: Double, // kg/m^2
    val kategoriImt: String, // Kurus, Normal, Gemuk, Obesitas I, Obesitas II
    val lingkarPinggang: Double, // cm
    val isObesitasSentral: Boolean, // Pria > 90, Wanita > 80

    // 2. Tekanan Darah
    val sistolik: Int, // mmHg
    val diastolik: Int, // mmHg
    val kategoriTensi: String, // Normal, Pra-Hipertensi, Hipertensi Derajat 1, Hipertensi Derajat 2

    // 3. Biokimia Darah
    val gulaDarah: Double, // mg/dL
    val jenisGulaDarah: String, // "Sewaktu (GDS)" atau "Puasa (GDP)"
    val kategoriGula: String, // Normal, Prediabetes, Diabetes Melitus
    val kolesterol: Double, // mg/dL
    val kategoriKolesterol: String, // Normal, Batas Tinggi, Tinggi
    val asamUrat: Double, // mg/dL
    val kategoriAsamUrat: String, // Normal, Tinggi (Hiperurisemia)

    // 4. Faktor Risiko Perilaku
    val merokok: Boolean = false,
    val kurangAktivitasFisik: Boolean = false,
    val kurangSayurBuah: Boolean = false,
    val konsumsiAlkohol: Boolean = false,

    // 5. Catatan & Tindak Lanjut Nakes
    val catatanEdukasi: String = "",
    val rujukPuskesmas: Boolean = false,
    val alasanRujukan: String = "",
    val namaPemeriksa: String = "Tenaga Kesehatan / Kader Posbindu"
)
