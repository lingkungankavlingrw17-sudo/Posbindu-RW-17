package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.KaderDao
import com.example.data.dao.KehadiranDao
import com.example.data.dao.PemeriksaanDao
import com.example.data.dao.WargaDao
import com.example.data.model.Kader
import com.example.data.model.Kehadiran
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [Warga::class, Kehadiran::class, Pemeriksaan::class, Kader::class],
    version = 2,
    exportSchema = false
)
abstract class PosbinduDatabase : RoomDatabase() {
    abstract fun wargaDao(): WargaDao
    abstract fun kehadiranDao(): KehadiranDao
    abstract fun pemeriksaanDao(): PemeriksaanDao
    abstract fun kaderDao(): KaderDao

    companion object {
        @Volatile
        private var INSTANCE: PosbinduDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): PosbinduDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PosbinduDatabase::class.java,
                    "posbindu_ptm_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }

            suspend fun populateInitialData(database: PosbinduDatabase) {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val todayStr = dateFormat.format(Date())
                val currentMonthStr = todayStr.substring(0, 7) // "YYYY-MM"

                val sampleWarga = listOf(
                    Warga(
                        id = 1,
                        nik = "3201015607750001",
                        nama = "Bpk. Bambang Sutrisno",
                        tanggalLahir = "1975-07-16",
                        usia = 51,
                        jenisKelamin = "L",
                        alamat = "RT 02 / RW 03, Dusun Melati",
                        noHp = "081234567890",
                        golonganDarah = "O",
                        pekerjaan = "Wiraswasta",
                        riwayatKeluargaPtm = "Hipertensi, Stroke",
                        merokok = true
                    ),
                    Warga(
                        id = 2,
                        nik = "3201016203820002",
                        nama = "Ibu Siti Rohmah",
                        tanggalLahir = "1982-03-22",
                        usia = 44,
                        jenisKelamin = "P",
                        alamat = "RT 01 / RW 03, Dusun Melati",
                        noHp = "081398765432",
                        golonganDarah = "A",
                        pekerjaan = "Ibu Rumah Tangga",
                        riwayatKeluargaPtm = "Diabetes Melitus",
                        merokok = false
                    ),
                    Warga(
                        id = 3,
                        nik = "3201014811630003",
                        nama = "Bpk. H. Supardi",
                        tanggalLahir = "1963-11-08",
                        usia = 62,
                        jenisKelamin = "L",
                        alamat = "RT 03 / RW 04, Dusun Mawar",
                        noHp = "085711223344",
                        golonganDarah = "B",
                        pekerjaan = "Pensiunan",
                        riwayatKeluargaPtm = "Jantung, Hipertensi",
                        merokok = false
                    ),
                    Warga(
                        id = 4,
                        nik = "3201017009900004",
                        nama = "Ibu Nur Hayati",
                        tanggalLahir = "1990-09-30",
                        usia = 36,
                        jenisKelamin = "P",
                        alamat = "RT 02 / RW 04, Dusun Mawar",
                        noHp = "082155667788",
                        golonganDarah = "AB",
                        pekerjaan = "Pedagang",
                        riwayatKeluargaPtm = "Asam Urat",
                        merokok = false
                    ),
                    Warga(
                        id = 5,
                        nik = "3201015005880005",
                        nama = "Bpk. Agus Salim",
                        tanggalLahir = "1988-05-10",
                        usia = 38,
                        jenisKelamin = "L",
                        alamat = "RT 04 / RW 02, Dusun Kenanga",
                        noHp = "087812344321",
                        golonganDarah = "O",
                        pekerjaan = "Karyawan Swasta",
                        riwayatKeluargaPtm = "Tidak Ada",
                        merokok = true
                    ),
                    Warga(
                        id = 6,
                        nik = "3201014502580006",
                        nama = "Ibu Hj. Aminah",
                        tanggalLahir = "1958-02-15",
                        usia = 68,
                        jenisKelamin = "P",
                        alamat = "RT 01 / RW 01, Dusun Dahlia",
                        noHp = "081377889900",
                        golonganDarah = "B",
                        pekerjaan = "Lansia",
                        riwayatKeluargaPtm = "Hipertensi, Asam Urat",
                        merokok = false
                    )
                )

                database.wargaDao().insertAll(sampleWarga)

                // Sample screening records for current month
                val samplePemeriksaan = listOf(
                    Pemeriksaan(
                        id = 1,
                        wargaId = 1,
                        nik = "3201015607750001",
                        namaWarga = "Bpk. Bambang Sutrisno",
                        jenisKelamin = "L",
                        usia = 51,
                        tanggal = todayStr,
                        bulanTahun = currentMonthStr,
                        waktu = "08:35",
                        beratBadan = 78.5,
                        tinggiBadan = 168.0,
                        imt = 27.8,
                        kategoriImt = "Obesitas I",
                        lingkarPinggang = 94.0,
                        isObesitasSentral = true,
                        sistolik = 145,
                        diastolik = 95,
                        kategoriTensi = "Hipertensi Derajat 1",
                        gulaDarah = 135.0,
                        jenisGulaDarah = "Sewaktu (GDS)",
                        kategoriGula = "Normal",
                        kolesterol = 245.0,
                        kategoriKolesterol = "Tinggi",
                        asamUrat = 7.4,
                        kategoriAsamUrat = "Tinggi (Hiperurisemia)",
                        merokok = true,
                        kurangAktivitasFisik = true,
                        kurangSayurBuah = true,
                        catatanEdukasi = "Disarankan kurangi rokok, batasi makanan bersantan & jeroan, perbanyak jalan kaki.",
                        rujukPuskesmas = true,
                        alasanRujukan = "Hipertensi Derajat 1 dan Kolesterol tinggi > 240 mg/dL",
                        namaPemeriksa = "Bidan Siti, S.Tr.Keb"
                    ),
                    Pemeriksaan(
                        id = 2,
                        wargaId = 2,
                        nik = "3201016203820002",
                        namaWarga = "Ibu Siti Rohmah",
                        jenisKelamin = "P",
                        usia = 44,
                        tanggal = todayStr,
                        bulanTahun = currentMonthStr,
                        waktu = "08:50",
                        beratBadan = 56.0,
                        tinggiBadan = 154.0,
                        imt = 23.6,
                        kategoriImt = "Kelebihan BB",
                        lingkarPinggang = 78.0,
                        isObesitasSentral = false,
                        sistolik = 118,
                        diastolik = 78,
                        kategoriTensi = "Normal",
                        gulaDarah = 105.0,
                        jenisGulaDarah = "Puasa (GDP)",
                        kategoriGula = "Prediabetes",
                        kolesterol = 180.0,
                        kategoriKolesterol = "Normal",
                        asamUrat = 4.2,
                        kategoriAsamUrat = "Normal",
                        merokok = false,
                        kurangAktivitasFisik = false,
                        kurangSayurBuah = false,
                        catatanEdukasi = "Pertahankan pola makan sehat, kontrol gula berkala setiap bulan.",
                        rujukPuskesmas = false,
                        alasanRujukan = "",
                        namaPemeriksa = "Perawat Rahmat, S.Kep"
                    ),
                    Pemeriksaan(
                        id = 3,
                        wargaId = 3,
                        nik = "3201014811630003",
                        namaWarga = "Bpk. H. Supardi",
                        jenisKelamin = "L",
                        usia = 62,
                        tanggal = todayStr,
                        bulanTahun = currentMonthStr,
                        waktu = "09:15",
                        beratBadan = 65.0,
                        tinggiBadan = 162.0,
                        imt = 24.8,
                        kategoriImt = "Kelebihan BB",
                        lingkarPinggang = 88.0,
                        isObesitasSentral = false,
                        sistolik = 165,
                        diastolik = 100,
                        kategoriTensi = "Hipertensi Derajat 2",
                        gulaDarah = 210.0,
                        jenisGulaDarah = "Sewaktu (GDS)",
                        kategoriGula = "Diabetes Melitus",
                        kolesterol = 210.0,
                        kategoriKolesterol = "Batas Tinggi",
                        asamUrat = 6.5,
                        kategoriAsamUrat = "Normal",
                        merokok = false,
                        kurangAktivitasFisik = true,
                        kurangSayurBuah = false,
                        catatanEdukasi = "Rujuk segera ke dokter Puskesmas untuk evaluasi obat antihipertensi dan OHO.",
                        rujukPuskesmas = true,
                        alasanRujukan = "Hipertensi Derajat 2 (165/100) dan Gula Darah Sewaktu 210 mg/dL",
                        namaPemeriksa = "Bidan Siti, S.Tr.Keb"
                    )
                )

                database.pemeriksaanDao().insertAll(samplePemeriksaan)

                // Today's attendance queue
                val sampleKehadiran = listOf(
                    Kehadiran(
                        id = 1,
                        wargaId = 1,
                        nik = "3201015607750001",
                        namaWarga = "Bpk. Bambang Sutrisno",
                        jenisKelamin = "L",
                        usia = 51,
                        tanggal = todayStr,
                        jamHadir = "08:15",
                        nomorAntrean = 1,
                        statusPemeriksaan = "SELESAI",
                        pemeriksaanId = 1
                    ),
                    Kehadiran(
                        id = 2,
                        wargaId = 2,
                        nik = "3201016203820002",
                        namaWarga = "Ibu Siti Rohmah",
                        jenisKelamin = "P",
                        usia = 44,
                        tanggal = todayStr,
                        jamHadir = "08:22",
                        nomorAntrean = 2,
                        statusPemeriksaan = "SELESAI",
                        pemeriksaanId = 2
                    ),
                    Kehadiran(
                        id = 3,
                        wargaId = 3,
                        nik = "3201014811630003",
                        namaWarga = "Bpk. H. Supardi",
                        jenisKelamin = "L",
                        usia = 62,
                        tanggal = todayStr,
                        jamHadir = "08:40",
                        nomorAntrean = 3,
                        statusPemeriksaan = "SELESAI",
                        pemeriksaanId = 3
                    ),
                    Kehadiran(
                        id = 4,
                        wargaId = 4,
                        nik = "3201017009900004",
                        namaWarga = "Ibu Nur Hayati",
                        jenisKelamin = "P",
                        usia = 36,
                        tanggal = todayStr,
                        jamHadir = "09:05",
                        nomorAntrean = 4,
                        statusPemeriksaan = "MENUNGGU",
                        pemeriksaanId = null
                    ),
                    Kehadiran(
                        id = 5,
                        wargaId = 5,
                        nik = "3201015005880005",
                        namaWarga = "Bpk. Agus Salim",
                        jenisKelamin = "L",
                        usia = 38,
                        tanggal = todayStr,
                        jamHadir = "09:20",
                        nomorAntrean = 5,
                        statusPemeriksaan = "MENUNGGU",
                        pemeriksaanId = null
                    )
                )

                database.kehadiranDao().insertAll(sampleKehadiran)

                // Pre-seed default Kader Posbindu accounts
                val defaultKader = listOf(
                    Kader(
                        id = 1,
                        username = "bidan",
                        password = "123",
                        nama = "Bidan Siti Rahayu, S.Tr.Keb",
                        peran = "Bidan Desa / Penanggung Jawab PTM",
                        namaPosbindu = "Posbindu RW 17 Panmas",
                        wilayahPuskesmas = "Puskesmas Pancoran Mas",
                        noHp = "081234567899"
                    ),
                    Kader(
                        id = 2,
                        username = "kader1",
                        password = "123",
                        nama = "Ibu Sri Wahyuni",
                        peran = "Kader Meja 1 (Pendaftaran & Absensi)",
                        namaPosbindu = "Posbindu RW 17 Panmas",
                        wilayahPuskesmas = "Puskesmas Pancoran Mas",
                        noHp = "081398765411"
                    ),
                    Kader(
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
                database.kaderDao().insertAll(defaultKader)
            }
        }
    }
}
