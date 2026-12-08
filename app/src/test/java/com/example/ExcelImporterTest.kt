package com.example

import com.example.data.model.Pemeriksaan
import com.example.util.ExcelExporter
import com.example.util.ExcelImporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ExcelImporterTest {

    @Test
    fun `parse template SpreadsheetML xls produces valid warga`() {
        val xml = ExcelExporter.generateWargaTemplateXml()
        val result = ExcelImporter.parseBytes(
            bytes = xml.toByteArray(Charsets.UTF_8),
            fileName = "Template_Database_Awal_Warga_RW17.xls"
        )
        assertTrue(result.exceptionOrNull()?.message ?: "unknown error", result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(2, preview.wargaList.size)
        assertEquals("3276015508720001", preview.wargaList[0].nik)
        assertEquals("Bpk. Ahmad Fauzi", preview.wargaList[0].nama)
        assertEquals("L", preview.wargaList[0].jenisKelamin)
        assertTrue(preview.wargaList[0].merokok)
        assertEquals("P", preview.wargaList[1].jenisKelamin)
    }

    @Test
    fun `parse exported screening xls produces warga and pemeriksaan`() {
        val samplePem = listOf(
            Pemeriksaan(
                id = 1,
                wargaId = 1,
                nik = "3276015508720001",
                namaWarga = "Bpk. Ahmad Fauzi",
                jenisKelamin = "L",
                usia = 54,
                tanggal = "2026-12-01",
                bulanTahun = "2026-12",
                waktu = "09:00",
                beratBadan = 72.0,
                tinggiBadan = 168.0,
                imt = 25.5,
                kategoriImt = "Obesitas I",
                lingkarPinggang = 92.0,
                isObesitasSentral = true,
                sistolik = 148,
                diastolik = 92,
                kategoriTensi = "Hipertensi Derajat 1",
                gulaDarah = 130.0,
                jenisGulaDarah = "Sewaktu (GDS)",
                kategoriGula = "Normal",
                kolesterol = 210.0,
                kategoriKolesterol = "Batas Tinggi",
                asamUrat = 6.5,
                kategoriAsamUrat = "Normal",
                merokok = true,
                rujukPuskesmas = true,
                alasanRujukan = "Hipertensi",
                namaPemeriksa = "Bidan Siti"
            )
        )
        val xml = ExcelExporter.generateExcelXml(samplePem, "Desember 2026")
        val result = ExcelImporter.parseBytes(
            bytes = xml.toByteArray(Charsets.UTF_8),
            fileName = "Laporan_Posbindu_RW17_Desember_2026.xls"
        )
        assertTrue(result.exceptionOrNull()?.message ?: "unknown error", result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(1, preview.wargaList.size)
        assertEquals(1, preview.pemeriksaanList.size)
        assertEquals(148, preview.pemeriksaanList[0].sistolik)
        assertEquals(92, preview.pemeriksaanList[0].diastolik)
        assertTrue(preview.pemeriksaanList[0].rujukPuskesmas)
    }

    @Test
    fun `parse semicolon csv with BOM`() {
        val csv = "\uFEFFNIK;Nama Lengkap;JK;Usia;Alamat;No HP;Merokok\n" +
            "'3276011122334455;Ibu Sari;Perempuan;47;RT 03 RW 17;08123456789;Tidak\n" +
            "3276019988776655;Bpk. Joko;Laki-laki;58;RT 04 RW 17;08198765432;Ya\n"

        val result = ExcelImporter.parseBytes(
            bytes = csv.toByteArray(Charsets.UTF_8),
            fileName = "warga_rw17.csv"
        )
        assertTrue(result.exceptionOrNull()?.message ?: "unknown error", result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(2, preview.wargaList.size)
        assertEquals("3276011122334455", preview.wargaList[0].nik)
        assertEquals("P", preview.wargaList[0].jenisKelamin)
        assertEquals(47, preview.wargaList[0].usia)
        assertEquals("L", preview.wargaList[1].jenisKelamin)
        assertTrue(preview.wargaList[1].merokok)
    }

    @Test
    fun `parse xlsx zip archive with sharedStrings and sparse columns`() {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("xl/workbook.xml"))
            zos.write(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <workbook xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets><sheet name="Warga" sheetId="1" r:id="rId1"/></sheets>
                </workbook>
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zos.write(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <Relationships>
                  <Relationship Id="rId1" Target="worksheets/sheet1.xml"/>
                </Relationships>
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/sharedStrings.xml"))
            zos.write(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <sst count="6" uniqueCount="6">
                  <si><t>NIK</t></si>
                  <si><t>Nama</t></si>
                  <si><t>JK</t></si>
                  <si><t>Usia</t></si>
                  <si><t>3276014455667788</t></si>
                  <si><t>Ibu Kartini</t></si>
                </sst>
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            zos.write(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <worksheet>
                  <sheetData>
                    <row r="1">
                      <c r="A1" t="s"><v>0</v></c>
                      <c r="B1" t="s"><v>1</v></c>
                      <c r="C1" t="s"><v>2</v></c>
                      <c r="D1" t="s"><v>3</v></c>
                    </row>
                    <row r="2">
                      <c r="A2" t="s"><v>4</v></c>
                      <c r="B2" t="s"><v>5</v></c>
                      <c r="C2" t="inlineStr"><is><t>P</t></is></c>
                      <c r="D2"><v>52</v></c>
                    </row>
                  </sheetData>
                </worksheet>
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()
        }

        val result = ExcelImporter.parseBytes(
            bytes = baos.toByteArray(),
            fileName = "data_warga.xlsx"
        )
        assertTrue(result.exceptionOrNull()?.message ?: "unknown error", result.isSuccess)
        val preview = result.getOrThrow()
        assertEquals(1, preview.wargaList.size)
        assertEquals("3276014455667788", preview.wargaList[0].nik)
        assertEquals("Ibu Kartini", preview.wargaList[0].nama)
        assertEquals("P", preview.wargaList[0].jenisKelamin)
        assertEquals(52, preview.wargaList[0].usia)
    }
}
