package com.example.util

import com.example.data.model.MonthlyReportSummary
import com.example.data.model.Pemeriksaan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    fun formatLaporanTeksKemenkes(
        summary: MonthlyReportSummary,
        namaPosbindu: String = "Posbindu RW 17 (Rukun · Damai · Sejahtera)",
        namaPuskesmas: String = "Puskesmas Pembina Wilayah"
    ): String {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
        val tanggalCetak = dateFormat.format(Date())

        return buildString {
            appendLine("========================================")
            appendLine("📋 LAPORAN BULANAN SKRINING POSBINDU PTM")
            appendLine("KEMENTERIAN KESEHATAN REPUBLIK INDONESIA")
            appendLine("========================================")
            appendLine("Nama Posbindu : $namaPosbindu")
            appendLine("Puskesmas     : $namaPuskesmas")
            appendLine("Periode Bulan : ${summary.namaBulanFormatted}")
            appendLine("Waktu Cetak   : $tanggalCetak WIB")
            appendLine("----------------------------------------")
            appendLine("A. DATA PESERTA HADIR / DIPERIKSA")
            appendLine("   • Total Peserta  : ${summary.totalPeserta} orang")
            appendLine("   • Laki-laki      : ${summary.totalLakiLaki} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.totalLakiLaki))}%)")
            appendLine("   • Perempuan      : ${summary.totalPerempuan} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.totalPerempuan))}%)")
            appendLine("")
            appendLine("B. DISTRIBUSI KELOMPOK UMUR")
            appendLine("   • Usia 15 - 29 Th : ${summary.usia15sd29} orang")
            appendLine("   • Usia 30 - 49 Th : ${summary.usia30sd49} orang")
            appendLine("   • Usia 50 - 59 Th : ${summary.usia50sd59} orang (Pra-Lansia)")
            appendLine("   • Usia ≥ 60 Th    : ${summary.usia60Plus} orang (Lansia)")
            appendLine("")
            appendLine("C. REKAPITULASI FAKTOR RISIKO & PENYAKIT")
            appendLine("   1. Tekanan Darah Tinggi / Hipertensi:")
            appendLine("      - Hipertensi Derajat 1-2 : ${summary.kasusHipertensi} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusHipertensi))}%)")
            appendLine("      - Pra-Hipertensi         : ${summary.kasusPraHipertensi} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusPraHipertensi))}%)")
            appendLine("")
            appendLine("   2. Gula Darah Tinggi (Prediabetes/DM):")
            appendLine("      - Kasus Gula Tinggi : ${summary.kasusGulaTinggi} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusGulaTinggi))}%)")
            appendLine("")
            appendLine("   3. Kolesterol Tinggi:")
            appendLine("      - Kasus Kolesterol  : ${summary.kasusKolesterolTinggi} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusKolesterolTinggi))}%)")
            appendLine("")
            appendLine("   4. Asam Urat Tinggi:")
            appendLine("      - Kasus Asam Urat   : ${summary.kasusAsamUratTinggi} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusAsamUratTinggi))}%)")
            appendLine("")
            appendLine("   5. Status Gizi & Obesitas:")
            appendLine("      - Obesitas (IMT ≥ 25)   : ${summary.kasusObesitasImt} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusObesitasImt))}%)")
            appendLine("      - Obesitas Sentral (LP) : ${summary.kasusObesitasSentral} orang (${String.format(Locale.US, "%.1f", summary.persentase(summary.kasusObesitasSentral))}%)")
            appendLine("")
            appendLine("   6. Faktor Risiko Perilaku:")
            appendLine("      - Perokok Aktif         : ${summary.kasusMerokok} orang")
            appendLine("      - Kurang Aktivitas      : ${summary.kasusKurangAktivitas} orang")
            appendLine("      - Kurang Buah & Sayur   : ${summary.kasusKurangSayurBuah} orang")
            appendLine("")
            appendLine("D. RUJUKAN KE PUSKESMAS")
            appendLine("   • Jumlah Pasien Dirujuk : ${summary.totalRujukPuskesmas} orang")
            appendLine("----------------------------------------")
            appendLine("Disusun otomatis melalui Sistem Aplikasi Skrining Posbindu Kita.")
            appendLine("========================================")
        }
    }

    fun generateCsvExport(list: List<Pemeriksaan>): String {
        return buildString {
            appendLine("Tanggal,Waktu,NIK,Nama Warga,JK,Usia,BB (kg),TB (cm),IMT,Kategori IMT,Lingkar Pinggang (cm),Obesitas Sentral,Sistolik,Diastolik,Kategori Tensi,Gula Darah (mg/dL),Jenis Gula,Kategori Gula,Kolesterol (mg/dL),Kategori Kolesterol,Asam Urat (mg/dL),Kategori Asam Urat,Merokok,Rujuk Puskesmas,Alasan Rujukan")
            for (p in list) {
                appendLine(
                    listOf(
                        p.tanggal,
                        p.waktu,
                        "'${p.nik}",
                        "\"${p.namaWarga.replace("\"", "\"\"")}\"",
                        p.jenisKelamin,
                        p.usia,
                        p.beratBadan,
                        p.tinggiBadan,
                        p.imt,
                        "\"${p.kategoriImt}\"",
                        p.lingkarPinggang,
                        if (p.isObesitasSentral) "Ya" else "Tidak",
                        p.sistolik,
                        p.diastolik,
                        "\"${p.kategoriTensi}\"",
                        p.gulaDarah,
                        "\"${p.jenisGulaDarah}\"",
                        "\"${p.kategoriGula}\"",
                        p.kolesterol,
                        "\"${p.kategoriKolesterol}\"",
                        p.asamUrat,
                        "\"${p.kategoriAsamUrat}\"",
                        if (p.merokok) "Ya" else "Tidak",
                        if (p.rujukPuskesmas) "Ya" else "Tidak",
                        "\"${p.alasanRujukan.replace("\"", "\"\"")}\""
                    ).joinToString(",")
                )
            }
        }
    }
}
