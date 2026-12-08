package com.example.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

data class ExcelImportPreview(
    val fileName: String,
    val formatLabel: String,
    val wargaList: List<Warga>,
    val pemeriksaanList: List<Pemeriksaan>,
    val skippedRows: Int,
    val warnings: List<String> = emptyList()
)

object ExcelImporter {

    fun getFileName(context: Context, uri: Uri): String {
        var name = "file_excel"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIdx) ?: name
            }
        }
        return name
    }

    fun parseUri(context: Context, uri: Uri, defaultPemeriksa: String = "Import Excel Posbindu"): Result<ExcelImportPreview> {
        return try {
            val fileName = getFileName(context, uri)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(Exception("Tidak dapat membaca file yang dipilih."))

            parseBytes(bytes, fileName, defaultPemeriksa)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memproses file Excel."))
        }
    }

    fun parseBytes(
        bytes: ByteArray,
        fileName: String,
        defaultPemeriksa: String = "Import Excel Posbindu"
    ): Result<ExcelImportPreview> {
        return try {
            if (bytes.isEmpty()) {
                return Result.failure(Exception("File kosong. Pastikan file berisi data warga."))
            }

            // Detect format from magic bytes & extension
            val isZip = bytes.size >= 4 &&
                bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
                bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()

            val isOle2 = bytes.size >= 4 &&
                bytes[0] == 0xD0.toByte() && bytes[1] == 0xCF.toByte() &&
                bytes[2] == 0x11.toByte() && bytes[3] == 0xE0.toByte()

            if (isOle2) {
                return Result.failure(
                    Exception(
                        "Format .xls biner (Excel 97-2003) belum didukung langsung. " +
                            "Silakan buka file di Excel/Google Sheets lalu simpan ulang sebagai .xlsx atau .csv, " +
                            "atau gunakan Template Excel Posbindu."
                    )
                )
            }

            val rows: List<List<String>>
            val formatLabel: String

            if (isZip || fileName.endsWith(".xlsx", ignoreCase = true)) {
                formatLabel = "Excel (.xlsx)"
                rows = parseXlsx(bytes)
            } else {
                val textSample = String(bytes, 0, minOf(bytes.size, 2048), Charsets.UTF_8)
                    .trimStart('\uFEFF', ' ', '\t', '\r', '\n')
                if (textSample.startsWith("<?xml", ignoreCase = true) ||
                    textSample.contains("<Workbook", ignoreCase = true) ||
                    textSample.contains("<Worksheet", ignoreCase = true)
                ) {
                    formatLabel = "Excel XML (.xls)"
                    rows = parseSpreadsheetMl(bytes)
                } else {
                    formatLabel = "CSV / Teks"
                    rows = parseCsv(bytes)
                }
            }

            if (rows.isEmpty()) {
                return Result.failure(Exception("Tidak ada baris data yang ditemukan di dalam file."))
            }

            convertRowsToPreview(fileName, formatLabel, rows, defaultPemeriksa)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memproses file Excel."))
        }
    }

    private fun parseXmlDocument(bytes: ByteArray): Document {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            try {
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            } catch (_: Exception) {
            }
            try {
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            } catch (_: Exception) {
            }
        }
        return factory.newDocumentBuilder().parse(ByteArrayInputStream(bytes))
    }

    private fun parseXlsx(bytes: ByteArray): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()

        // Find the first worksheet path
        val sheetPath = findFirstWorksheetPath(entries)
            ?: entries.keys.sorted().firstOrNull { it.startsWith("xl/worksheets/sheet") && it.endsWith(".xml") }
            ?: throw Exception("Worksheet Excel tidak ditemukan di dalam file .xlsx.")

        val sheetBytes = entries[sheetPath]
            ?: throw Exception("Isi worksheet ($sheetPath) tidak dapat dibaca.")

        return parseSheetXml(sheetBytes, sharedStrings)
    }

    private fun findFirstWorksheetPath(entries: Map<String, ByteArray>): String? {
        val workbookBytes = entries["xl/workbook.xml"] ?: return null
        val relsBytes = entries["xl/_rels/workbook.xml.rels"] ?: return null

        val wbDoc = parseXmlDocument(workbookBytes)
        val sheets = wbDoc.getElementsByTagName("sheet")
        var firstRelId: String? = null
        if (sheets.length > 0) {
            val sheetEl = sheets.item(0) as? Element
            if (sheetEl != null) {
                val attrs = sheetEl.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i)
                    if (attr.nodeName == "r:id" || attr.nodeName.endsWith(":id")) {
                        firstRelId = attr.nodeValue
                        break
                    }
                }
            }
        }
        if (firstRelId == null) return null

        val relDoc = parseXmlDocument(relsBytes)
        val rels = relDoc.getElementsByTagName("Relationship")
        for (i in 0 until rels.length) {
            val relEl = rels.item(i) as? Element ?: continue
            val id = relEl.getAttribute("Id")
            val target = relEl.getAttribute("Target")
            if (id == firstRelId && target.isNotBlank()) {
                val clean = target.trimStart('/')
                return if (clean.startsWith("xl/")) clean else "xl/$clean"
            }
        }
        return null
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val doc = parseXmlDocument(bytes)
        val siNodes = doc.getElementsByTagName("si")
        val strings = ArrayList<String>(siNodes.length)
        for (i in 0 until siNodes.length) {
            val siEl = siNodes.item(i) as? Element ?: continue
            val tNodes = siEl.getElementsByTagName("t")
            val sb = StringBuilder()
            for (j in 0 until tNodes.length) {
                sb.append(tNodes.item(j).textContent ?: "")
            }
            strings.add(sb.toString())
        }
        return strings
    }

    private fun parseSheetXml(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val doc = parseXmlDocument(bytes)
        val rowNodes = doc.getElementsByTagName("row")
        val rows = ArrayList<List<String>>(rowNodes.length)

        for (r in 0 until rowNodes.length) {
            val rowEl = rowNodes.item(r) as? Element ?: continue
            val currentRow = mutableListOf<String>()
            val children = rowEl.childNodes
            for (cIdx in 0 until children.length) {
                val node = children.item(cIdx)
                if (node.nodeType != Node.ELEMENT_NODE) continue
                val cellEl = node as Element
                if (cellEl.tagName.substringAfter(':') != "c") continue

                val cellType = cellEl.getAttribute("t")
                val ref = cellEl.getAttribute("r")
                val colIndex = if (ref.isNotBlank()) colRefToIndex(ref) else currentRow.size

                val rawValue = when (cellType) {
                    "inlineStr" -> {
                        val tNodes = cellEl.getElementsByTagName("t")
                        val sb = StringBuilder()
                        for (k in 0 until tNodes.length) {
                            sb.append(tNodes.item(k).textContent ?: "")
                        }
                        sb.toString()
                    }
                    else -> {
                        val vNodes = cellEl.getElementsByTagName("v")
                        if (vNodes.length > 0) vNodes.item(0).textContent ?: "" else ""
                    }
                }.trim()

                val decoded = when (cellType) {
                    "s" -> {
                        val idx = rawValue.toIntOrNull()
                        if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawValue
                    }
                    "b" -> if (rawValue == "1") "Ya" else "Tidak"
                    "inlineStr", "str", "e" -> rawValue
                    else -> normalizeExcelNumericString(rawValue)
                }

                while (currentRow.size <= colIndex) {
                    currentRow.add("")
                }
                currentRow[colIndex] = decoded.trim()
            }

            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow)
            }
        }
        return rows
    }

    private fun parseSpreadsheetMl(bytes: ByteArray): List<List<String>> {
        val doc = parseXmlDocument(bytes)
        val worksheets = doc.getElementsByTagName("Worksheet")
        val targetRoot: Element = if (worksheets.length > 0) {
            worksheets.item(0) as Element
        } else {
            doc.documentElement
        }

        val rowNodes = targetRoot.getElementsByTagName("Row")
        val rows = ArrayList<List<String>>(rowNodes.length)

        for (r in 0 until rowNodes.length) {
            val rowEl = rowNodes.item(r) as? Element ?: continue
            val currentRow = mutableListOf<String>()
            var nextColIndex = 0
            val children = rowEl.childNodes

            for (cIdx in 0 until children.length) {
                val node = children.item(cIdx)
                if (node.nodeType != Node.ELEMENT_NODE) continue
                val cellEl = node as Element
                if (cellEl.tagName.substringAfter(':') != "Cell") continue

                val indexAttr = getXmlAttributeIgnorePrefix(cellEl, "Index")?.toIntOrNull()
                if (indexAttr != null && indexAttr >= 1) {
                    nextColIndex = indexAttr - 1
                }
                val mergeAcross = getXmlAttributeIgnorePrefix(cellEl, "MergeAcross")?.toIntOrNull() ?: 0

                val dataNodes = cellEl.getElementsByTagName("Data")
                val value = if (dataNodes.length > 0) {
                    dataNodes.item(0).textContent?.trim() ?: ""
                } else {
                    cellEl.textContent?.trim() ?: ""
                }

                while (currentRow.size <= nextColIndex) {
                    currentRow.add("")
                }
                currentRow[nextColIndex] = value
                nextColIndex += 1 + mergeAcross
            }

            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow)
            }
        }
        return rows
    }

    private fun getXmlAttributeIgnorePrefix(element: Element, localName: String): String? {
        val attrs = element.attributes
        for (i in 0 until attrs.length) {
            val attr = attrs.item(i)
            val attrName = attr.nodeName
            if (attrName == localName || attrName.substringAfter(':') == localName) {
                return attr.nodeValue
            }
        }
        return null
    }

    private fun parseCsv(bytes: ByteArray): List<List<String>> {
        var text = String(bytes, Charsets.UTF_8)
        if (text.startsWith("\uFEFF")) {
            text = text.removePrefix("\uFEFF")
        }
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        // Detect delimiter across first few lines
        val sampleLines = lines.take(5).joinToString("\n")
        val semicolonCount = sampleLines.count { it == ';' }
        val commaCount = sampleLines.count { it == ',' }
        val tabCount = sampleLines.count { it == '\t' }
        val delimiter = when {
            tabCount > commaCount && tabCount > semicolonCount -> '\t'
            semicolonCount > commaCount -> ';'
            else -> ','
        }

        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentCell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        currentCell.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    currentCell.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    delimiter -> {
                        currentRow.add(currentCell.toString().trim())
                        currentCell.clear()
                    }
                    '\r' -> { /* ignore CR */ }
                    '\n' -> {
                        currentRow.add(currentCell.toString().trim())
                        currentCell.clear()
                        if (currentRow.any { it.isNotBlank() }) {
                            rows.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    else -> currentCell.append(c)
                }
            }
            i++
        }
        if (currentCell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentCell.toString().trim())
            if (currentRow.any { it.isNotBlank() }) {
                rows.add(currentRow.toList())
            }
        }
        return rows
    }

    private fun colRefToIndex(ref: String): Int {
        var col = 0
        for (ch in ref) {
            if (ch in 'A'..'Z') {
                col = col * 26 + (ch - 'A' + 1)
            } else if (ch in 'a'..'z') {
                col = col * 26 + (ch - 'a' + 1)
            } else {
                break
            }
        }
        return (col - 1).coerceAtLeast(0)
    }

    private fun normalizeExcelNumericString(raw: String): String {
        if (raw.isEmpty()) return ""
        val cleaned = raw.trim()
        // Handle scientific notation (e.g. 3.201015607750001E15) or trailing .0
        if (cleaned.contains('E', ignoreCase = true) || cleaned.endsWith(".0")) {
            return try {
                val bd = BigDecimal(cleaned).stripTrailingZeros()
                bd.toPlainString()
            } catch (_: Exception) {
                cleaned
            }
        }
        return cleaned
    }

    private fun normalizeHeader(h: String): String {
        return h.lowercase(Locale.ROOT)
            .replace(Regex("\\([^)]*\\)"), " ") // remove units like (kg), (thn), (yyyy-mm-dd)
            .replace(Regex("[_\\-./:]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private enum class FieldKey {
        NIK, NAMA, JK, TGL_LAHIR, USIA, ALAMAT, NO_HP, GOL_DARAH, PEKERJAAN, RIWAYAT_PTM, MEROKOK,
        TANGGAL, WAKTU, BB, TB, LP, SISTOLIK, DIASTOLIK, TENSI_GABUNG, GULA, JENIS_GULA, KOLESTEROL, ASAM_URAT,
        KURANG_GERAK, KURANG_SAYUR, CATATAN, PETUGAS
    }

    private fun matchHeader(rawHeader: String): FieldKey? {
        val h = normalizeHeader(rawHeader)
        if (h.isBlank()) return null
        return when {
            h == "nik" || h == "no ktp" || h == "ktp" || h == "nomor induk" || h.contains("nik") -> FieldKey.NIK
            h == "nama" || h == "nama warga" || h == "nama lengkap" || h == "nama peserta" || h == "peserta" -> FieldKey.NAMA
            h == "jk" || h == "jenis kelamin" || h == "kelamin" || h == "gender" || h == "l p" -> FieldKey.JK
            h.contains("tgl lahir") || h.contains("tanggal lahir") || h == "ttl" || h == "dob" -> FieldKey.TGL_LAHIR
            h == "usia" || h == "umur" -> FieldKey.USIA
            h.contains("alamat") || h == "rt rw" || h == "dusun" || h == "domisili" -> FieldKey.ALAMAT
            h.contains("hp") || h.contains("telepon") || h.contains("telp") || h.contains("whatsapp") || h == "wa" -> FieldKey.NO_HP
            h.contains("golongan darah") || h.contains("gol darah") || h == "goldar" -> FieldKey.GOL_DARAH
            h.contains("pekerjaan") || h == "kerja" || h == "profesi" -> FieldKey.PEKERJAAN
            h.contains("riwayat") || h.contains("ptm keluarga") -> FieldKey.RIWAYAT_PTM
            h.contains("merokok") || h == "rokok" || h == "perokok" -> FieldKey.MEROKOK
            h == "tanggal" || h.contains("tgl periksa") || h.contains("tgl skrining") -> FieldKey.TANGGAL
            h == "jam" || h == "waktu" -> FieldKey.WAKTU
            h == "bb" || h.contains("berat badan") || h == "berat" -> FieldKey.BB
            h == "tb" || h.contains("tinggi badan") || h == "tinggi" -> FieldKey.TB
            h == "lp" || h.contains("lingkar pinggang") || h.contains("lingkar perut") -> FieldKey.LP
            h.contains("sistolik") || h == "tds" -> FieldKey.SISTOLIK
            h.contains("diastolik") || h == "tdd" -> FieldKey.DIASTOLIK
            h == "tensi" || h == "td" || h == "tekanan darah" -> FieldKey.TENSI_GABUNG
            h == "gula" || h.contains("gula darah") || h == "gds" || h == "gdp" -> FieldKey.GULA
            h.contains("jenis gula") || h.contains("tipe gula") -> FieldKey.JENIS_GULA
            h.contains("kolesterol") || h == "kolest" -> FieldKey.KOLESTEROL
            h.contains("asam urat") || h.contains("as urat") -> FieldKey.ASAM_URAT
            h.contains("kurang gerak") || h.contains("aktivitas fisik") -> FieldKey.KURANG_GERAK
            h.contains("kurang sayur") || h.contains("sayur buah") -> FieldKey.KURANG_SAYUR
            h.contains("catatan") || h.contains("edukasi") -> FieldKey.CATATAN
            h.contains("petugas") || h.contains("pemeriksa") -> FieldKey.PETUGAS
            else -> null
        }
    }

    private fun convertRowsToPreview(
        fileName: String,
        formatLabel: String,
        rows: List<List<String>>,
        defaultPemeriksa: String
    ): Result<ExcelImportPreview> {
        // Scan first 20 rows for the header row
        var headerRowIdx = -1
        var colMap = mutableMapOf<FieldKey, Int>()

        val scanLimit = minOf(rows.size, 20)
        for (r in 0 until scanLimit) {
            val row = rows[r]
            val candidateMap = mutableMapOf<FieldKey, Int>()
            row.forEachIndexed { idx, cell ->
                val matched = matchHeader(cell)
                if (matched != null && !candidateMap.containsKey(matched)) {
                    candidateMap[matched] = idx
                }
            }
            if (candidateMap.containsKey(FieldKey.NAMA) && candidateMap.size >= 2) {
                headerRowIdx = r
                colMap = candidateMap
                break
            }
        }

        // Fallback: if header contains at least NAMA
        if (headerRowIdx == -1) {
            for (r in 0 until scanLimit) {
                val row = rows[r]
                val candidateMap = mutableMapOf<FieldKey, Int>()
                row.forEachIndexed { idx, cell ->
                    val matched = matchHeader(cell)
                    if (matched != null && !candidateMap.containsKey(matched)) {
                        candidateMap[matched] = idx
                    }
                }
                if (candidateMap.containsKey(FieldKey.NAMA)) {
                    headerRowIdx = r
                    colMap = candidateMap
                    break
                }
            }
        }

        if (headerRowIdx == -1) {
            return Result.failure(
                Exception(
                    "Kolom header tidak dikenali. Pastikan file memiliki baris judul kolom seperti " +
                        "'NIK', 'Nama Lengkap', 'JK', 'Usia', 'Alamat'."
                )
            )
        }

        val wargaByNik = linkedMapOf<String, Warga>()
        val pemeriksaanList = mutableListOf<Pemeriksaan>()
        val warnings = mutableListOf<String>()
        var skippedRows = 0
        var generatedNikCount = 0

        val todayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = todayFormat.format(Date())
        val nowTimeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        fun getCell(row: List<String>, key: FieldKey): String {
            val idx = colMap[key] ?: return ""
            return if (idx in row.indices) row[idx].trim() else ""
        }

        for (r in (headerRowIdx + 1) until rows.size) {
            val row = rows[r]
            val nama = getCell(row, FieldKey.NAMA)
            if (nama.isBlank() ||
                nama.equals("total", ignoreCase = true) ||
                nama.equals("jumlah", ignoreCase = true) ||
                nama.startsWith("contoh", ignoreCase = true)
            ) {
                skippedRows++
                continue
            }

            val rawNik = getCell(row, FieldKey.NIK).removePrefix("'").trim()
            val cleanedDigits = rawNik.filter { it.isDigit() }
            val nik = when {
                cleanedDigits.length >= 6 -> cleanedDigits
                rawNik.isNotBlank() -> rawNik
                else -> {
                    generatedNikCount++
                    val hash = (nama.lowercase(Locale.ROOT).hashCode().toLong() and 0x7FFFFFFFL) % 100000000L
                    String.format(Locale.US, "9917%08d%04d", hash, r)
                }
            }

            val jkRaw = getCell(row, FieldKey.JK).uppercase(Locale.ROOT)
            val jenisKelamin = when {
                jkRaw.startsWith("P") || jkRaw.contains("WANITA") || jkRaw.contains("PEREMPUAN") -> "P"
                else -> "L"
            }

            val tglLahirRaw = getCell(row, FieldKey.TGL_LAHIR)
            val usiaRaw = getCell(row, FieldKey.USIA)
            val usiaParsed = parseDoubleSafe(usiaRaw)?.toInt() ?: 0
            val usia = if (usiaParsed > 0) usiaParsed else computeAgeFromBirthDate(tglLahirRaw)

            val alamat = getCell(row, FieldKey.ALAMAT)
            val noHp = getCell(row, FieldKey.NO_HP).removePrefix("'").trim()
            val goldar = getCell(row, FieldKey.GOL_DARAH).uppercase(Locale.ROOT).ifBlank { "-" }
            val pekerjaan = getCell(row, FieldKey.PEKERJAAN)
            val riwayatPtm = getCell(row, FieldKey.RIWAYAT_PTM)
            val merokok = parseBoolean(getCell(row, FieldKey.MEROKOK))

            val warga = Warga(
                nik = nik,
                nama = nama,
                tanggalLahir = tglLahirRaw,
                usia = usia,
                jenisKelamin = jenisKelamin,
                alamat = alamat,
                noHp = noHp,
                golonganDarah = goldar,
                pekerjaan = pekerjaan,
                riwayatKeluargaPtm = riwayatPtm,
                merokok = merokok
            )
            wargaByNik[nik] = warga

            // Check if row also includes screening measurements
            val bb = parseDoubleSafe(getCell(row, FieldKey.BB)) ?: 0.0
            val tb = parseDoubleSafe(getCell(row, FieldKey.TB)) ?: 0.0
            val lp = parseDoubleSafe(getCell(row, FieldKey.LP)) ?: 0.0
            var sistolik = parseDoubleSafe(getCell(row, FieldKey.SISTOLIK))?.toInt() ?: 0
            var diastolik = parseDoubleSafe(getCell(row, FieldKey.DIASTOLIK))?.toInt() ?: 0
            if (sistolik == 0 && diastolik == 0) {
                val combined = getCell(row, FieldKey.TENSI_GABUNG)
                if (combined.contains("/")) {
                    val parts = combined.split("/")
                    sistolik = parseDoubleSafe(parts.getOrNull(0) ?: "")?.toInt() ?: 0
                    diastolik = parseDoubleSafe(parts.getOrNull(1) ?: "")?.toInt() ?: 0
                }
            }
            val gula = parseDoubleSafe(getCell(row, FieldKey.GULA)) ?: 0.0
            val kolesterol = parseDoubleSafe(getCell(row, FieldKey.KOLESTEROL)) ?: 0.0
            val asamUrat = parseDoubleSafe(getCell(row, FieldKey.ASAM_URAT)) ?: 0.0

            val hasScreeningData = bb > 0 || sistolik > 0 || gula > 0 || kolesterol > 0 || asamUrat > 0
            if (hasScreeningData) {
                val tanggal = normalizeDateString(getCell(row, FieldKey.TANGGAL)) ?: todayStr
                val bulanTahun = if (tanggal.length >= 7) tanggal.substring(0, 7) else todayStr.substring(0, 7)
                val waktu = getCell(row, FieldKey.WAKTU).ifBlank { nowTimeStr }
                val jenisGula = getCell(row, FieldKey.JENIS_GULA).ifBlank { "Sewaktu (GDS)" }
                val isPuasa = jenisGula.contains("puasa", ignoreCase = true) || jenisGula.contains("gdp", ignoreCase = true)

                val imt = PosbinduStandards.hitungImt(bb, tb)
                val kategoriImt = PosbinduStandards.getStatusImt(imt).label
                val isObesitasSentral = PosbinduStandards.isObesitasSentral(lp, jenisKelamin)
                val kategoriTensi = PosbinduStandards.getStatusTensi(sistolik, diastolik).label
                val kategoriGula = PosbinduStandards.getStatusGulaDarah(gula, isPuasa).label
                val kategoriKolest = PosbinduStandards.getStatusKolesterol(kolesterol).label
                val kategoriAsamUrat = PosbinduStandards.getStatusAsamUrat(asamUrat, jenisKelamin).label

                val (perluRujuk, alasanRujuk) = PosbinduStandards.evaluasiRujukanOtomatis(
                    sistolik = sistolik,
                    diastolik = diastolik,
                    gula = gula,
                    isPuasa = isPuasa,
                    kolesterol = kolesterol,
                    asamUrat = asamUrat,
                    jenisKelamin = jenisKelamin
                )

                val kurangGerak = parseBoolean(getCell(row, FieldKey.KURANG_GERAK))
                val kurangSayur = parseBoolean(getCell(row, FieldKey.KURANG_SAYUR))
                val catatan = getCell(row, FieldKey.CATATAN)
                val pemeriksa = getCell(row, FieldKey.PETUGAS).ifBlank { defaultPemeriksa }

                pemeriksaanList.add(
                    Pemeriksaan(
                        wargaId = 0L,
                        nik = nik,
                        namaWarga = nama,
                        jenisKelamin = jenisKelamin,
                        usia = usia,
                        tanggal = tanggal,
                        bulanTahun = bulanTahun,
                        waktu = waktu,
                        beratBadan = bb,
                        tinggiBadan = tb,
                        imt = imt,
                        kategoriImt = kategoriImt,
                        lingkarPinggang = lp,
                        isObesitasSentral = isObesitasSentral,
                        sistolik = sistolik,
                        diastolik = diastolik,
                        kategoriTensi = kategoriTensi,
                        gulaDarah = gula,
                        jenisGulaDarah = jenisGula,
                        kategoriGula = kategoriGula,
                        kolesterol = kolesterol,
                        kategoriKolesterol = kategoriKolest,
                        asamUrat = asamUrat,
                        kategoriAsamUrat = kategoriAsamUrat,
                        merokok = merokok,
                        kurangAktivitasFisik = kurangGerak,
                        kurangSayurBuah = kurangSayur,
                        catatanEdukasi = catatan,
                        rujukPuskesmas = perluRujuk,
                        alasanRujukan = alasanRujuk,
                        namaPemeriksa = pemeriksa
                    )
                )
            }
        }

        if (wargaByNik.isEmpty()) {
            return Result.failure(Exception("Tidak ada baris data warga yang valid untuk diimpor."))
        }

        if (generatedNikCount > 0) {
            warnings.add("$generatedNikCount warga tidak memiliki NIK, sistem membuatkan ID sementara otomatis.")
        }

        return Result.success(
            ExcelImportPreview(
                fileName = fileName,
                formatLabel = formatLabel,
                wargaList = wargaByNik.values.toList(),
                pemeriksaanList = pemeriksaanList,
                skippedRows = skippedRows,
                warnings = warnings
            )
        )
    }

    private fun parseDoubleSafe(raw: String): Double? {
        val cleaned = raw.trim().replace(",", ".")
            .replace(Regex("[^0-9.\\-]"), "")
        if (cleaned.isBlank() || cleaned == "-" || cleaned == ".") return null
        return cleaned.toDoubleOrNull()
    }

    private fun parseBoolean(raw: String): Boolean {
        val v = raw.trim().lowercase(Locale.ROOT)
        return v == "ya" || v == "y" || v == "yes" || v == "true" || v == "1" || v == "aktif"
    }

    private fun computeAgeFromBirthDate(raw: String): Int {
        if (raw.isBlank()) return 0
        val patterns = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "yyyy/MM/dd")
        for (p in patterns) {
            try {
                val sdf = SimpleDateFormat(p, Locale.getDefault())
                sdf.isLenient = false
                val birth = sdf.parse(raw.trim()) ?: continue
                val birthCal = Calendar.getInstance().apply { time = birth }
                val nowCal = Calendar.getInstance()
                var age = nowCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
                if (nowCal.get(Calendar.DAY_OF_YEAR) < birthCal.get(Calendar.DAY_OF_YEAR)) {
                    age--
                }
                if (age in 0..120) return age
            } catch (_: Exception) {
            }
        }
        return 0
    }

    private fun normalizeDateString(raw: String): String? {
        if (raw.isBlank()) return null
        val patterns = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "yyyy/MM/dd")
        val outFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (p in patterns) {
            try {
                val sdf = SimpleDateFormat(p, Locale.getDefault())
                sdf.isLenient = false
                val date = sdf.parse(raw.trim()) ?: continue
                return outFormat.format(date)
            } catch (_: Exception) {
            }
        }
        return null
    }
}
