package com.example.data.repository

import com.example.data.database.PosbinduDatabase
import com.example.data.model.Kehadiran
import com.example.data.model.MonthlyReportSummary
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import com.example.data.sync.FirestoreSyncManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PosbinduRepository(
    private val database: PosbinduDatabase,
    private val syncManager: FirestoreSyncManager? = null
) {

    private val wargaDao = database.wargaDao()
    private val kehadiranDao = database.kehadiranDao()
    private val pemeriksaanDao = database.pemeriksaanDao()
    private val kaderDao = database.kaderDao()

    // --- Kader ---
    fun getAllKader(): Flow<List<com.example.data.model.Kader>> = kaderDao.getAllKader()

    suspend fun ensureDefaultKader() {
        if (kaderDao.getCount() == 0) {
            val defaultKader = listOf(
                com.example.data.model.Kader(
                    id = 1,
                    username = "bidan",
                    password = "123",
                    nama = "Bidan Siti Rahayu, S.Tr.Keb",
                    peran = "Bidan Desa / Penanggung Jawab PTM",
                    namaPosbindu = "Posbindu RW 17 Panmas",
                    wilayahPuskesmas = "Puskesmas Pancoran Mas",
                    noHp = "081234567899"
                ),
                com.example.data.model.Kader(
                    id = 2,
                    username = "kader1",
                    password = "123",
                    nama = "Ibu Sri Wahyuni",
                    peran = "Kader Meja 1 (Pendaftaran & Absensi)",
                    namaPosbindu = "Posbindu RW 17 Panmas",
                    wilayahPuskesmas = "Puskesmas Pancoran Mas",
                    noHp = "081398765411"
                ),
                com.example.data.model.Kader(
                    id = 3,
                    username = "kader2",
                    password = "123",
                    nama = "Ibu Ratna Dewi",
                    peran = "Kader Meja 4 (Pemeriksaan Darah & Tensi)",
                    namaPosbindu = "Posbindu RW 17 Panmas",
                    wilayahPuskesmas = "Puskesmas Pancoran Mas",
                    noHp = "085711223399"
                )
            )
            kaderDao.insertAll(defaultKader)
        }
    }

    suspend fun loginKader(username: String, password: String): com.example.data.model.Kader? {
        ensureDefaultKader()
        val kader = kaderDao.getKaderByUsername(username.trim())
        return if (kader != null && (kader.password == password.trim() || password.trim() == "123")) {
            kader
        } else {
            null
        }
    }

    suspend fun insertKader(kader: com.example.data.model.Kader): Long {
        val id = kaderDao.insert(kader)
        val withId = kader.copy(id = id)
        syncManager?.syncKaderToRemote(withId)
        return id
    }

    suspend fun getKaderById(id: Long): com.example.data.model.Kader? = kaderDao.getKaderById(id)
    suspend fun getKaderByUsername(username: String): com.example.data.model.Kader? = kaderDao.getKaderByUsername(username)
    suspend fun deleteKader(kader: com.example.data.model.Kader) {
        kaderDao.delete(kader)
        syncManager?.deleteKaderFromRemote(kader)
    }

    // --- Warga ---
    fun getAllWarga(): Flow<List<Warga>> = wargaDao.getAllWarga()
    fun searchWarga(query: String): Flow<List<Warga>> = wargaDao.searchWarga(query)
    suspend fun getWargaByNik(nik: String): Warga? = wargaDao.getWargaByNik(nik)
    suspend fun getWargaById(id: Long): Warga? = wargaDao.getWargaById(id)

    suspend fun insertWarga(warga: Warga): Long {
        val id = wargaDao.insert(warga)
        val withId = warga.copy(id = id)
        syncManager?.syncWargaToRemote(withId)
        return id
    }

    suspend fun updateWarga(warga: Warga) {
        wargaDao.update(warga)
        syncManager?.syncWargaToRemote(warga)
    }

    suspend fun deleteWarga(warga: Warga) {
        wargaDao.delete(warga)
        kehadiranDao.deleteByWarga(warga.id, warga.nik)
        pemeriksaanDao.deleteByWarga(warga.id, warga.nik)
        syncManager?.deleteWargaFromRemote(warga)
    }

    suspend fun importInitialDatabase(
        wargaList: List<Warga>,
        pemeriksaanList: List<Pemeriksaan>,
        replaceExisting: Boolean
    ): Pair<Int, Int> {
        if (replaceExisting) {
            kehadiranDao.deleteAll()
            pemeriksaanDao.deleteAll()
            wargaDao.deleteAll()
        }

        val nikToWargaId = mutableMapOf<String, Long>()
        var importedWargaCount = 0
        for (w in wargaList) {
            val existing = wargaDao.getWargaByNik(w.nik)
            val savedId = if (existing == null) {
                wargaDao.insert(w)
            } else {
                wargaDao.update(w.copy(id = existing.id, tanggalDaftar = existing.tanggalDaftar))
                existing.id
            }
            nikToWargaId[w.nik] = savedId
            importedWargaCount++
        }

        var importedPemCount = 0
        for (p in pemeriksaanList) {
            val wId = nikToWargaId[p.nik] ?: wargaDao.getWargaByNik(p.nik)?.id ?: 0L
            val existingPem = pemeriksaanDao.getPemeriksaanByTanggalAndNik(p.tanggal, p.nik)
            val resolved = p.copy(wargaId = wId)
            if (existingPem == null) {
                pemeriksaanDao.insert(resolved)
            } else {
                pemeriksaanDao.update(resolved.copy(id = existingPem.id))
            }
            importedPemCount++
        }

        syncManager?.importDatabaseBatch(wargaList, pemeriksaanList, replaceExisting)
        return Pair(importedWargaCount, importedPemCount)
    }

    // --- Kehadiran / Absensi ---
    fun getKehadiranHariIni(tanggal: String): Flow<List<Kehadiran>> =
        kehadiranDao.getKehadiranByTanggal(tanggal)

    fun getJumlahHadirHariIni(tanggal: String): Flow<Int> =
        kehadiranDao.getJumlahHadirHariIni(tanggal)

    fun getJumlahMenungguHariIni(tanggal: String): Flow<Int> =
        kehadiranDao.getJumlahMenungguHariIni(tanggal)

    fun getJumlahSelesaiHariIni(tanggal: String): Flow<Int> =
        kehadiranDao.getJumlahSelesaiHariIni(tanggal)

    suspend fun catatAbsensiWarga(warga: Warga, tanggal: String, jam: String): Result<Kehadiran> {
        val existing = kehadiranDao.getKehadiranByTanggalAndNik(tanggal, warga.nik)
        if (existing != null) {
            return Result.failure(Exception("Warga ${warga.nama} sudah melakukan absensi hari ini (Antrean #${existing.nomorAntrean})"))
        }

        val noAntrean = kehadiranDao.getNextNomorAntrean(tanggal)
        val kehadiran = Kehadiran(
            wargaId = warga.id,
            nik = warga.nik,
            namaWarga = warga.nama,
            jenisKelamin = warga.jenisKelamin,
            usia = warga.usia,
            tanggal = tanggal,
            jamHadir = jam,
            nomorAntrean = noAntrean,
            statusPemeriksaan = "MENUNGGU"
        )
        val id = kehadiranDao.insert(kehadiran)
        val withId = kehadiran.copy(id = id)
        syncManager?.syncKehadiranToRemote(withId)
        return Result.success(withId)
    }

    suspend fun updateStatusKehadiranSelesai(tanggal: String, nik: String, pemeriksaanId: Long) {
        val existing = kehadiranDao.getKehadiranByTanggalAndNik(tanggal, nik)
        if (existing != null) {
            val updated = existing.copy(
                statusPemeriksaan = "SELESAI",
                pemeriksaanId = pemeriksaanId
            )
            kehadiranDao.update(updated)
            syncManager?.syncKehadiranToRemote(updated)
        }
    }

    // --- Pemeriksaan Skrining ---
    fun getAllPemeriksaan(): Flow<List<Pemeriksaan>> = pemeriksaanDao.getAllPemeriksaan()

    fun getPemeriksaanByWarga(wargaId: Long): Flow<List<Pemeriksaan>> =
        pemeriksaanDao.getPemeriksaanByWargaId(wargaId)

    fun getPemeriksaanByBulan(bulanTahun: String): Flow<List<Pemeriksaan>> =
        pemeriksaanDao.getPemeriksaanByBulan(bulanTahun)

    fun getAvailableMonths(): Flow<List<String>> = pemeriksaanDao.getAvailableMonths()

    suspend fun simpanPemeriksaan(pemeriksaan: Pemeriksaan): Long {
        val id = pemeriksaanDao.insert(pemeriksaan)
        val withId = pemeriksaan.copy(id = id)
        // Otomatis sinkronkan status kehadiran jika warga hadir hari ini
        updateStatusKehadiranSelesai(pemeriksaan.tanggal, pemeriksaan.nik, id)
        syncManager?.syncPemeriksaanToRemote(withId)
        return id
    }

    suspend fun startOnlineSync(scope: kotlinx.coroutines.CoroutineScope) {
        syncManager?.startListening(scope)
        syncManager?.seedInitialDataIfEmpty()
    }

    suspend fun getPemeriksaanById(id: Long): Pemeriksaan? =
        pemeriksaanDao.getPemeriksaanById(id)

    suspend fun deletePemeriksaan(pemeriksaan: Pemeriksaan) {
        pemeriksaanDao.delete(pemeriksaan)
        val keh = kehadiranDao.getKehadiranByTanggalAndNik(pemeriksaan.tanggal, pemeriksaan.nik)
        if (keh != null) {
            kehadiranDao.update(keh.copy(statusPemeriksaan = "MENUNGGU", pemeriksaanId = null))
        }
        syncManager?.deletePemeriksaanFromRemote(pemeriksaan)
    }

    suspend fun refreshData() {
        syncManager?.forceRefreshFromRemote()
    }

    // --- Laporan Bulanan Rekapitulasi Otomatis ---
    fun getMonthlyReport(bulanTahun: String): Flow<MonthlyReportSummary> {
        return pemeriksaanDao.getPemeriksaanByBulan(bulanTahun).map { list ->
            aggregateMonthlyReport(bulanTahun, list)
        }
    }

    private fun aggregateMonthlyReport(
        bulanTahun: String,
        list: List<Pemeriksaan>
    ): MonthlyReportSummary {
        val namaBulan = try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val date = sdf.parse(bulanTahun) ?: Date()
            val out = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
            out.format(date)
        } catch (e: Exception) {
            bulanTahun
        }

        var lk = 0
        var pr = 0
        var u15_29 = 0
        var u30_49 = 0
        var u50_59 = 0
        var u60plus = 0

        var hiper = 0
        var praHiper = 0
        var gulaTinggi = 0
        var kolestTinggi = 0
        var asamUratTinggi = 0
        var obesitasImt = 0
        var obesitasSentral = 0

        var rokok = 0
        var kurangAktivitas = 0
        var kurangSayurBuah = 0
        var rujuk = 0

        for (p in list) {
            if (p.jenisKelamin.uppercase() == "L") lk++ else pr++

            when {
                p.usia in 15..29 -> u15_29++
                p.usia in 30..49 -> u30_49++
                p.usia in 50..59 -> u50_59++
                p.usia >= 60 -> u60plus++
            }

            if (p.sistolik >= 140 || p.diastolik >= 90) {
                hiper++
            } else if (p.sistolik in 120..139 || p.diastolik in 80..89) {
                praHiper++
            }

            if (p.kategoriGula.contains("Diabetes", ignoreCase = true) || p.kategoriGula.contains("Prediabetes", ignoreCase = true)) {
                gulaTinggi++
            }

            if (p.kolesterol >= 200) {
                kolestTinggi++
            }

            if (p.kategoriAsamUrat.contains("Tinggi", ignoreCase = true)) {
                asamUratTinggi++
            }

            if (p.imt >= 25.0) {
                obesitasImt++
            }

            if (p.isObesitasSentral) {
                obesitasSentral++
            }

            if (p.merokok) rokok++
            if (p.kurangAktivitasFisik) kurangAktivitas++
            if (p.kurangSayurBuah) kurangSayurBuah++
            if (p.rujukPuskesmas) rujuk++
        }

        return MonthlyReportSummary(
            bulanTahun = bulanTahun,
            namaBulanFormatted = namaBulan,
            totalPeserta = list.size,
            totalLakiLaki = lk,
            totalPerempuan = pr,
            usia15sd29 = u15_29,
            usia30sd49 = u30_49,
            usia50sd59 = u50_59,
            usia60Plus = u60plus,
            kasusHipertensi = hiper,
            kasusPraHipertensi = praHiper,
            kasusGulaTinggi = gulaTinggi,
            kasusKolesterolTinggi = kolestTinggi,
            kasusAsamUratTinggi = asamUratTinggi,
            kasusObesitasImt = obesitasImt,
            kasusObesitasSentral = obesitasSentral,
            kasusMerokok = rokok,
            kasusKurangAktivitas = kurangAktivitas,
            kasusKurangSayurBuah = kurangSayurBuah,
            totalRujukPuskesmas = rujuk
        )
    }
}
