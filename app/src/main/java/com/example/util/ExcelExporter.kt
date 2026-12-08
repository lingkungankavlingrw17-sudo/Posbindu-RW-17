package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Pemeriksaan
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelExporter {

    /**
     * Menghasilkan file Excel SpreadsheetML (.xls) yang dapat langsung dibuka
     * oleh Microsoft Excel, Google Sheets, dan LibreOffice dengan formatting tabel lengkap,
     * header berwarna, dan tipe data numerik.
     */
    fun generateExcelXml(list: List<Pemeriksaan>, namaBulan: String = "Semua"): String {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
        val waktuCetak = dateFormat.format(Date())

        return buildString {
            appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
            appendLine("<?mso-application progid=\"Excel.Sheet\"?>")
            appendLine("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"")
            appendLine(" xmlns:o=\"urn:schemas-microsoft-com:office:office\"")
            appendLine(" xmlns:x=\"urn:schemas-microsoft-com:office:excel\"")
            appendLine(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\"")
            appendLine(" xmlns:html=\"http://www.w3.org/TR/REC-html40\">")

            // Styles
            appendLine(" <Styles>")
            appendLine("  <Style ss:ID=\"Default\" ss:Name=\"Normal\">")
            appendLine("   <Alignment ss:Vertical=\"Center\"/>")
            appendLine("   <Font ss:FontName=\"Calibri\" ss:Size=\"11\" ss:Color=\"#000000\"/>")
            appendLine("  </Style>")
            // Title style
            appendLine("  <Style ss:ID=\"TitleStyle\">")
            appendLine("   <Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/>")
            appendLine("   <Font ss:FontName=\"Calibri\" ss:Size=\"16\" ss:Bold=\"1\" ss:Color=\"#0D6E6E\"/>")
            appendLine("  </Style>")
            // Subtitle style
            appendLine("  <Style ss:ID=\"SubTitleStyle\">")
            appendLine("   <Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/>")
            appendLine("   <Font ss:FontName=\"Calibri\" ss:Size=\"11\" ss:Italic=\"1\" ss:Color=\"#555555\"/>")
            appendLine("  </Style>")
            // Header style
            appendLine("  <Style ss:ID=\"HeaderStyle\">")
            appendLine("   <Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\" ss:WrapText=\"1\"/>")
            appendLine("   <Borders>")
            appendLine("    <Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/>")
            appendLine("    <Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/>")
            appendLine("    <Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/>")
            appendLine("    <Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/>")
            appendLine("   </Borders>")
            appendLine("   <Font ss:FontName=\"Calibri\" ss:Size=\"11\" ss:Bold=\"1\" ss:Color=\"#FFFFFF\"/>")
            appendLine("   <Interior ss:Color=\"#0D6E6E\" ss:Pattern=\"Solid\"/>")
            appendLine("  </Style>")
            // Data style
            appendLine("  <Style ss:ID=\"DataStyle\">")
            appendLine("   <Alignment ss:Vertical=\"Center\"/>")
            appendLine("   <Borders>")
            appendLine("    <Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("   </Borders>")
            appendLine("  </Style>")
            // Center data style
            appendLine("  <Style ss:ID=\"DataCenter\">")
            appendLine("   <Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/>")
            appendLine("   <Borders>")
            appendLine("    <Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("   </Borders>")
            appendLine("  </Style>")
            // Danger data style (merah lembut untuk peringatan rujukan/abnormal)
            appendLine("  <Style ss:ID=\"DangerStyle\">")
            appendLine("   <Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/>")
            appendLine("   <Borders>")
            appendLine("    <Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("    <Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/>")
            appendLine("   </Borders>")
            appendLine("   <Font ss:FontName=\"Calibri\" ss:Size=\"11\" ss:Color=\"#D32F2F\" ss:Bold=\"1\"/>")
            appendLine("   <Interior ss:Color=\"#FFEBEE\" ss:Pattern=\"Solid\"/>")
            appendLine("  </Style>")
            appendLine(" </Styles>")

            // Sheet 1: Data Skrining Posbindu
            appendLine(" <Worksheet ss:Name=\"Data Skrining Posbindu\">")
            appendLine("  <Table ss:DefaultRowHeight=\"20\">")

            // Column widths
            val colWidths = listOf(35, 80, 50, 130, 160, 40, 45, 60, 60, 50, 90, 80, 80, 60, 60, 110, 80, 100, 110, 80, 110, 80, 120, 60, 80, 80, 80, 160, 140)
            for (w in colWidths) {
                appendLine("   <Column ss:Width=\"$w\"/>")
            }

            // Title Row
            appendLine("   <Row ss:Height=\"30\">")
            appendLine("    <Cell ss:MergeAcross=\"28\" ss:StyleID=\"TitleStyle\"><Data ss:Type=\"String\">DATA SKRINING KESEHATAN POSBINDU RW 17</Data></Cell>")
            appendLine("   </Row>")
            appendLine("   <Row ss:Height=\"18\">")
            appendLine("    <Cell ss:MergeAcross=\"28\" ss:StyleID=\"SubTitleStyle\"><Data ss:Type=\"String\">Wilayah RW 17 (Rukun · Damai · Sejahtera) | Periode: $namaBulan | Dicetak: $waktuCetak WIB</Data></Cell>")
            appendLine("   </Row>")
            appendLine("   <Row ss:Height=\"10\"><Cell/></Row>")

            // Header Row
            val headers = listOf(
                "No", "Tanggal", "Jam", "NIK", "Nama Warga", "JK", "Usia",
                "BB (kg)", "TB (cm)", "IMT", "Kategori IMT", "LP (cm)", "Obesitas Sentral",
                "Sistolik (mmHg)", "Diastolik (mmHg)", "Kategori Tensi",
                "Gula Darah (mg/dL)", "Jenis Gula", "Kategori Gula",
                "Kolesterol (mg/dL)", "Kategori Kolesterol",
                "Asam Urat (mg/dL)", "Kategori Asam Urat",
                "Merokok", "Kurang Gerak", "Kurang Sayur",
                "Rujuk Puskesmas", "Alasan Rujukan", "Petugas Pemeriksa"
            )

            appendLine("   <Row ss:Height=\"28\">")
            for (h in headers) {
                appendLine("    <Cell ss:StyleID=\"HeaderStyle\"><Data ss:Type=\"String\">$h</Data></Cell>")
            }
            appendLine("   </Row>")

            // Data Rows
            list.forEachIndexed { index, p ->
                val isRujuk = p.rujukPuskesmas
                appendLine("   <Row>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${index + 1}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${p.tanggal}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${p.waktu}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">'${p.nik}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.namaWarga)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${p.jenisKelamin}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.usia}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.beratBadan}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.tinggiBadan}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.imt}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.kategoriImt)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.lingkarPinggang}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${if (p.isObesitasSentral) "Ya" else "Tidak"}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.sistolik}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.diastolik}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.kategoriTensi)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.gulaDarah}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${escapeXml(p.jenisGulaDarah)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.kategoriGula)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.kolesterol}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.kategoriKolesterol)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"Number\">${p.asamUrat}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.kategoriAsamUrat)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${if (p.merokok) "Ya" else "Tidak"}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${if (p.kurangAktivitasFisik) "Ya" else "Tidak"}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataCenter\"><Data ss:Type=\"String\">${if (p.kurangSayurBuah) "Ya" else "Tidak"}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"${if (isRujuk) "DangerStyle" else "DataCenter"}\"><Data ss:Type=\"String\">${if (isRujuk) "YA (DIRUJUK)" else "Tidak"}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.alasanRujukan)}</Data></Cell>")
                appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"String\">${escapeXml(p.namaPemeriksa)}</Data></Cell>")
                appendLine("   </Row>")
            }

            appendLine("  </Table>")
            appendLine(" </Worksheet>")
            appendLine("</Workbook>")
        }
    }

    /**
     * Menghasilkan file Template Excel (.xls SpreadsheetML) untuk pengisian Database Awal Warga RW 17
     * agar dapat langsung diisi di Microsoft Excel / Google Sheets lalu diupload kembali ke aplikasi.
     */
    fun generateWargaTemplateXml(): String {
        return buildString {
            appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
            appendLine("<?mso-application progid=\"Excel.Sheet\"?>")
            appendLine("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"")
            appendLine(" xmlns:o=\"urn:schemas-microsoft-com:office:office\"")
            appendLine(" xmlns:x=\"urn:schemas-microsoft-com:office:excel\"")
            appendLine(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\"")
            appendLine(" xmlns:html=\"http://www.w3.org/TR/REC-html40\">")
            appendLine(" <Styles>")
            appendLine("  <Style ss:ID=\"TitleStyle\"><Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/><Font ss:FontName=\"Calibri\" ss:Size=\"15\" ss:Bold=\"1\" ss:Color=\"#0D6E6E\"/></Style>")
            appendLine("  <Style ss:ID=\"SubTitleStyle\"><Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\"/><Font ss:FontName=\"Calibri\" ss:Size=\"10\" ss:Italic=\"1\" ss:Color=\"#555555\"/></Style>")
            appendLine("  <Style ss:ID=\"HeaderStyle\"><Alignment ss:Horizontal=\"Center\" ss:Vertical=\"Center\" ss:WrapText=\"1\"/><Borders><Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/><Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/><Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/><Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\"/></Borders><Font ss:FontName=\"Calibri\" ss:Size=\"11\" ss:Bold=\"1\" ss:Color=\"#FFFFFF\"/><Interior ss:Color=\"#0D6E6E\" ss:Pattern=\"Solid\"/></Style>")
            appendLine("  <Style ss:ID=\"DataStyle\"><Alignment ss:Vertical=\"Center\"/><Borders><Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/><Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/><Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/><Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#E0E0E0\"/></Borders></Style>")
            appendLine(" </Styles>")
            appendLine(" <Worksheet ss:Name=\"Template Data Warga RW 17\">")
            appendLine("  <Table ss:DefaultRowHeight=\"20\">")
            val colWidths = listOf(35, 130, 170, 50, 100, 50, 170, 110, 70, 110, 150, 70)
            for (w in colWidths) {
                appendLine("   <Column ss:Width=\"$w\"/>")
            }
            appendLine("   <Row ss:Height=\"28\"><Cell ss:MergeAcross=\"11\" ss:StyleID=\"TitleStyle\"><Data ss:Type=\"String\">TEMPLATE DATABASE AWAL WARGA POSBINDU RW 17</Data></Cell></Row>")
            appendLine("   <Row ss:Height=\"18\"><Cell ss:MergeAcross=\"11\" ss:StyleID=\"SubTitleStyle\"><Data ss:Type=\"String\">Isi data warga di bawah baris header lalu simpan (.xls / .xlsx / .csv) dan upload ke aplikasi Posbindu RW 17</Data></Cell></Row>")
            appendLine("   <Row ss:Height=\"8\"><Cell/></Row>")
            val headers = listOf(
                "No", "NIK", "Nama Lengkap", "JK", "Tanggal Lahir",
                "Usia", "Alamat", "No HP", "Golongan Darah", "Pekerjaan",
                "Riwayat PTM Keluarga", "Merokok"
            )
            appendLine("   <Row ss:Height=\"26\">")
            for (h in headers) {
                appendLine("    <Cell ss:StyleID=\"HeaderStyle\"><Data ss:Type=\"String\">$h</Data></Cell>")
            }
            appendLine("   </Row>")
            val samples = listOf(
                listOf("1", "'3276015508720001", "Bpk. Ahmad Fauzi", "L", "1972-08-15", "54", "RT 01 / RW 17 Panmas", "'081234567801", "O", "Karyawan Swasta", "Hipertensi", "Ya"),
                listOf("2", "'3276016004800002", "Ibu Dewi Sartika", "P", "1980-04-20", "46", "RT 02 / RW 17 Panmas", "'081398765402", "A", "Ibu Rumah Tangga", "Diabetes Melitus", "Tidak")
            )
            for (row in samples) {
                appendLine("   <Row>")
                row.forEachIndexed { idx, cell ->
                    val type = if (idx == 0 || idx == 5) "Number" else "String"
                    appendLine("    <Cell ss:StyleID=\"DataStyle\"><Data ss:Type=\"$type\">${escapeXml(cell)}</Data></Cell>")
                }
                appendLine("   </Row>")
            }
            appendLine("  </Table>")
            appendLine(" </Worksheet>")
            appendLine("</Workbook>")
        }
    }

    private fun escapeXml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    /**
     * Menyimpan file ke folder Download perangkat dan meluncurkan intent agar user
     * dapat langsung membuka file tersebut dengan Microsoft Excel, Google Sheets, atau aplikasi lain.
     */
    fun downloadExcelFile(context: Context, fileName: String, content: String): Uri? {
        val finalFileName = if (fileName.endsWith(".xls")) fileName else "$fileName.xls"

        return try {
            var fileUri: Uri? = null

            // 1. Simpan ke MediaStore Downloads (Android 10+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, finalFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.ms-excel")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(content.toByteArray(Charsets.UTF_8))
                        outputStream.flush()
                    }
                    fileUri = uri
                }
            }

            // 2. Simpan juga salinan ke cache / FileProvider agar bisa langsung dibuka tanpa permission issues
            val cacheFile = File(context.cacheDir, finalFileName)
            FileOutputStream(cacheFile).use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
            }

            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                cacheFile
            )

            // Buka chooser untuk Excel / Sheets
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(shareUri, "application/vnd.ms-excel")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooserIntent = Intent.createChooser(viewIntent, "Buka Laporan Excel Posbindu")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            chooserIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            try {
                context.startActivity(chooserIntent)
            } catch (e: Exception) {
                // Fallback share jika app viewer belum terinstall
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.ms-excel"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Bagikan File Excel Posbindu"))
            }

            Toast.makeText(
                context,
                "File Excel berhasil didownload: $finalFileName",
                Toast.LENGTH_LONG
            ).show()

            fileUri ?: shareUri
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal mendownload Excel: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }
}
