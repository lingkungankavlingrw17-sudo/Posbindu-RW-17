package com.example.data.model

data class MonthlyReportSummary(
    val bulanTahun: String, // "YYYY-MM"
    val namaBulanFormatted: String, // misal "Oktober 2026"
    val totalPeserta: Int,
    val totalLakiLaki: Int,
    val totalPerempuan: Int,

    // Kelompok Usia (Kemenkes PTM)
    val usia15sd29: Int,
    val usia30sd49: Int,
    val usia50sd59: Int, // Pra-lansia
    val usia60Plus: Int, // Lansia

    // Prevalensi Masalah Kesehatan PTM
    val kasusHipertensi: Int,
    val kasusPraHipertensi: Int,
    val kasusGulaTinggi: Int, // Prediabetes & Diabetes
    val kasusKolesterolTinggi: Int, // Batas tinggi & Tinggi
    val kasusAsamUratTinggi: Int,
    val kasusObesitasImt: Int, // IMT >= 25.0
    val kasusObesitasSentral: Int, // Lingkar pinggang melebihi batas

    // Faktor Risiko Perilaku
    val kasusMerokok: Int,
    val kasusKurangAktivitas: Int,
    val kasusKurangSayurBuah: Int,

    // Rujukan
    val totalRujukPuskesmas: Int
) {
    fun persentase(kasus: Int): Float {
        return if (totalPeserta > 0) (kasus.toFloat() / totalPeserta.toFloat()) * 100f else 0f
    }
}
