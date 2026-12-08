package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg

data class HealthStatus(
    val label: String,
    val textColor: Color,
    val bgColor: Color,
    val isAbnormal: Boolean
)

object PosbinduStandards {

    /**
     * Hitung Indeks Massa Tubuh (IMT / BMI)
     * Formula: BB (kg) / (TB (m) * TB (m))
     */
    fun hitungImt(beratKg: Double, tinggiCm: Double): Double {
        if (tinggiCm <= 0 || beratKg <= 0) return 0.0
        val tinggiMeter = tinggiCm / 100.0
        val imt = beratKg / (tinggiMeter * tinggiMeter)
        return kotlin.math.round(imt * 10.0) / 10.0
    }

    /**
     * Klasifikasi IMT Standar Kemenkes RI (Kriteria Asia Pasifik)
     */
    fun getStatusImt(imt: Double): HealthStatus {
        return when {
            imt <= 0 -> HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)
            imt < 18.5 -> HealthStatus("Kurus (Kurang BB)", HealthWarning, HealthWarningBg, true)
            imt in 18.5..22.9 -> HealthStatus("Normal (Ideal)", HealthNormal, HealthNormalBg, false)
            imt in 23.0..24.9 -> HealthStatus("Kelebihan BB", HealthWarning, HealthWarningBg, true)
            imt in 25.0..29.9 -> HealthStatus("Obesitas I", HealthDanger, HealthDangerBg, true)
            else -> HealthStatus("Obesitas II", HealthDanger, HealthDangerBg, true)
        }
    }

    /**
     * Deteksi Obesitas Sentral berdasarkan Lingkar Pinggang
     * Laki-laki: > 90 cm
     * Perempuan: > 80 cm
     */
    fun isObesitasSentral(lingkarPinggangCm: Double, jenisKelamin: String): Boolean {
        if (lingkarPinggangCm <= 0) return false
        val threshold = if (jenisKelamin.uppercase() == "L") 90.0 else 80.0
        return lingkarPinggangCm > threshold
    }

    fun getStatusLingkarPinggang(lingkarPinggangCm: Double, jenisKelamin: String): HealthStatus {
        if (lingkarPinggangCm <= 0) return HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)
        val isCentralObese = isObesitasSentral(lingkarPinggangCm, jenisKelamin)
        val threshold = if (jenisKelamin.uppercase() == "L") 90.0 else 80.0
        return if (isCentralObese) {
            HealthStatus("Obesitas Sentral (>${threshold.toInt()} cm)", HealthDanger, HealthDangerBg, true)
        } else {
            HealthStatus("Normal (≤${threshold.toInt()} cm)", HealthNormal, HealthNormalBg, false)
        }
    }

    /**
     * Klasifikasi Tekanan Darah Standar Kemenkes RI / JNC-7
     */
    fun getStatusTensi(sistolik: Int, diastolik: Int): HealthStatus {
        if (sistolik <= 0 || diastolik <= 0) return HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)

        return when {
            sistolik >= 180 || diastolik >= 120 -> {
                HealthStatus("Krisis Hipertensi!", HealthDanger, HealthDangerBg, true)
            }
            sistolik >= 160 || diastolik >= 100 -> {
                HealthStatus("Hipertensi Derajat 2", HealthDanger, HealthDangerBg, true)
            }
            sistolik >= 140 || diastolik >= 90 -> {
                HealthStatus("Hipertensi Derajat 1", HealthWarning, HealthWarningBg, true)
            }
            sistolik in 120..139 || diastolik in 80..89 -> {
                HealthStatus("Pra-Hipertensi", HealthWarning, HealthWarningBg, true)
            }
            sistolik < 120 && diastolik < 80 -> {
                HealthStatus("Normal", HealthNormal, HealthNormalBg, false)
            }
            else -> HealthStatus("Normal", HealthNormal, HealthNormalBg, false)
        }
    }

    /**
     * Klasifikasi Gula Darah:
     * - GDS (Gula Darah Sewaktu): <140 Normal, 140-199 Prediabetes, >=200 Diabetes
     * - GDP (Gula Darah Puasa): <100 Normal, 100-125 Prediabetes, >=126 Diabetes
     */
    fun getStatusGulaDarah(gula: Double, isPuasa: Boolean): HealthStatus {
        if (gula <= 0) return HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)

        return if (isPuasa) {
            when {
                gula < 100 -> HealthStatus("Normal (<100 mg/dL)", HealthNormal, HealthNormalBg, false)
                gula in 100.0..125.0 -> HealthStatus("Prediabetes (GDP 100-125)", HealthWarning, HealthWarningBg, true)
                else -> HealthStatus("Curiga Diabetes (GDP ≥126)", HealthDanger, HealthDangerBg, true)
            }
        } else {
            when {
                gula < 140 -> HealthStatus("Normal (<140 mg/dL)", HealthNormal, HealthNormalBg, false)
                gula in 140.0..199.0 -> HealthStatus("Prediabetes (GDS 140-199)", HealthWarning, HealthWarningBg, true)
                else -> HealthStatus("Curiga Diabetes (GDS ≥200)", HealthDanger, HealthDangerBg, true)
            }
        }
    }

    /**
     * Klasifikasi Kolesterol Total:
     * <200 Normal, 200-239 Batas Tinggi, >=240 Tinggi
     */
    fun getStatusKolesterol(kolesterol: Double): HealthStatus {
        if (kolesterol <= 0) return HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)

        return when {
            kolesterol < 200 -> HealthStatus("Normal (<200 mg/dL)", HealthNormal, HealthNormalBg, false)
            kolesterol in 200.0..239.0 -> HealthStatus("Batas Tinggi (200-239)", HealthWarning, HealthWarningBg, true)
            else -> HealthStatus("Tinggi (≥240 mg/dL)", HealthDanger, HealthDangerBg, true)
        }
    }

    /**
     * Klasifikasi Asam Urat:
     * Laki-laki: 3.4 - 7.0 mg/dL
     * Perempuan: 2.4 - 6.0 mg/dL
     */
    fun getStatusAsamUrat(asamUrat: Double, jenisKelamin: String): HealthStatus {
        if (asamUrat <= 0) return HealthStatus("-", Color.Gray, Color(0xFFF0F0F0), false)
        val maxNormal = if (jenisKelamin.uppercase() == "L") 7.0 else 6.0
        val minNormal = if (jenisKelamin.uppercase() == "L") 3.4 else 2.4

        return when {
            asamUrat > maxNormal -> HealthStatus("Tinggi / Hiperurisemia", HealthDanger, HealthDangerBg, true)
            asamUrat < minNormal -> HealthStatus("Rendah", HealthWarning, HealthWarningBg, false)
            else -> HealthStatus("Normal", HealthNormal, HealthNormalBg, false)
        }
    }

    /**
     * Menentukan apakah warga perlu dirujuk ke Puskesmas berdasarkan hasil skrining
     */
    fun evaluasiRujukanOtomatis(
        sistolik: Int,
        diastolik: Int,
        gula: Double,
        isPuasa: Boolean,
        kolesterol: Double,
        asamUrat: Double,
        jenisKelamin: String
    ): Pair<Boolean, String> {
        val alasan = mutableListOf<String>()

        if (sistolik >= 160 || diastolik >= 100) {
            alasan.add("Tekanan Darah Tinggi Derajat 2 ($sistolik/$diastolik mmHg)")
        } else if (sistolik >= 140 || diastolik >= 90) {
            alasan.add("Tekanan Darah Tinggi Derajat 1 ($sistolik/$diastolik mmHg)")
        }

        if (isPuasa && gula >= 126) {
            alasan.add("Gula Darah Puasa Tinggi ($gula mg/dL)")
        } else if (!isPuasa && gula >= 200) {
            alasan.add("Gula Darah Sewaktu Sangat Tinggi ($gula mg/dL)")
        }

        if (kolesterol >= 240) {
            alasan.add("Kolesterol Total Sangat Tinggi ($kolesterol mg/dL)")
        }

        val maxAsamUrat = if (jenisKelamin.uppercase() == "L") 7.0 else 6.0
        if (asamUrat > maxAsamUrat + 1.0) {
            alasan.add("Asam Urat Tinggi ($asamUrat mg/dL)")
        }

        val perluRujuk = alasan.isNotEmpty()
        return Pair(perluRujuk, alasan.joinToString(", "))
    }
}
