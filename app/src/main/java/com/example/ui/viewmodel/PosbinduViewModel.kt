package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.PosbinduDatabase
import com.example.data.model.Kehadiran
import com.example.data.model.MonthlyReportSummary
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import com.example.data.repository.PosbinduRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PosbinduViewModel(application: Application) : AndroidViewModel(application) {

    private val firestoreInstance: com.google.firebase.firestore.FirebaseFirestore? = try {
        val databaseId = application.getString(com.example.R.string.firestore_database_id)
        com.google.firebase.firestore.FirebaseFirestore.getInstance(databaseId)
    } catch (e: Exception) {
        null
    }

    private val syncManager: com.example.data.sync.FirestoreSyncManager? = firestoreInstance?.let {
        com.example.data.sync.FirestoreSyncManager(it, PosbinduDatabase.getDatabase(application, viewModelScope))
    }

    private val repository: PosbinduRepository = PosbinduRepository(
        PosbinduDatabase.getDatabase(application, viewModelScope),
        syncManager
    )
    val todayDateStr: String
    private val currentMonthStr: String
    private val prefs = application.getSharedPreferences("posbindu_kader_prefs", android.content.Context.MODE_PRIVATE)

    // --- Active Kader Session ---
    private val _activeKader = MutableStateFlow<com.example.data.model.Kader?>(null)
    val activeKader: StateFlow<com.example.data.model.Kader?> = _activeKader.asStateFlow()

    val allKaderList: StateFlow<List<com.example.data.model.Kader>> = repository
        .getAllKader()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        todayDateStr = dateFormat.format(Date())
        currentMonthStr = todayDateStr.substring(0, 7)

        // Restore saved cadre session or initialize default and start real-time cloud sync
        viewModelScope.launch {
            repository.ensureDefaultKader()
            repository.startOnlineSync(viewModelScope)
            val savedKaderId = prefs.getLong("logged_in_kader_id", -1L)
            if (savedKaderId > 0) {
                val kader = repository.getKaderById(savedKaderId)
                if (kader != null) {
                    _activeKader.value = kader
                }
            }
        }
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refreshCloudSync() {
        viewModelScope.launch {
            repository.startOnlineSync(viewModelScope)
        }
    }

    fun refreshData(showToast: Boolean = true) {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            val startTime = System.currentTimeMillis()
            try {
                repository.startOnlineSync(viewModelScope)
                repository.refreshData()
                val elapsed = System.currentTimeMillis() - startTime
                if (elapsed < 350L) {
                    kotlinx.coroutines.delay(350L - elapsed)
                }
                if (showToast) {
                    _userMessage.value = "Data berhasil dimuat ulang & tersinkronisasi!"
                }
            } catch (e: Exception) {
                if (showToast) {
                    _userMessage.value = "Gagal memuat ulang data: ${e.message}"
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    // --- Search & Warga List ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val wargaList: StateFlow<List<Warga>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllWarga()
            } else {
                repository.searchWarga(query.trim())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Kehadiran / Screening Queue Hari Ini ---
    val kehadiranHariIni: StateFlow<List<Kehadiran>> = repository
        .getKehadiranHariIni(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalHadirHariIni: StateFlow<Int> = repository
        .getJumlahHadirHariIni(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalMenungguHariIni: StateFlow<Int> = repository
        .getJumlahMenungguHariIni(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalSelesaiHariIni: StateFlow<Int> = repository
        .getJumlahSelesaiHariIni(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Pemeriksaan Riwayat ---
    val allPemeriksaan: StateFlow<List<Pemeriksaan>> = repository
        .getAllPemeriksaan()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Laporan Bulanan ---
    private val _selectedMonth = MutableStateFlow(currentMonthStr)
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    val availableMonths: StateFlow<List<String>> = repository
        .getAvailableMonths()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(currentMonthStr))

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyReport: StateFlow<MonthlyReportSummary?> = _selectedMonth
        .flatMapLatest { month ->
            repository.getMonthlyReport(month)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectMonth(month: String) {
        _selectedMonth.value = month
    }

    // --- Notification Messages ---
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun clearUserMessage() {
        _userMessage.value = null
    }

    // --- Actions ---
    fun tambahWarga(
        warga: Warga,
        onSuccess: (Warga) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val existing = repository.getWargaByNik(warga.nik.trim())
                if (existing != null) {
                    _userMessage.value = "NIK ${warga.nik} sudah terdaftar atas nama ${existing.nama}"
                    return@launch
                }
                val id = repository.insertWarga(warga)
                val newWarga = warga.copy(id = id)
                _userMessage.value = "Data warga ${warga.nama} berhasil didaftarkan!"
                onSuccess(newWarga)
            } catch (e: Exception) {
                _userMessage.value = "Gagal mendaftarkan warga: ${e.message}"
            }
        }
    }

    fun prosesAbsensiQr(
        scannedNikOrPayload: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val nik = com.example.util.QrCodeUtil.parsePayloadNik(scannedNikOrPayload)
            if (nik.isNullOrBlank()) {
                onResult(false, "Kode QR tidak valid atau NIK tidak terdeteksi")
                return@launch
            }

            val warga = repository.getWargaByNik(nik)
            if (warga == null) {
                onResult(false, "NIK $nik belum terdaftar di database Posbindu. Silakan daftarkan warga terlebih dahulu.")
                return@launch
            }

            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val jamSekarang = timeFormat.format(Date())

            val res = repository.catatAbsensiWarga(warga, todayDateStr, jamSekarang)
            res.onSuccess { kehadiran ->
                _userMessage.value = "Absensi berhasil: ${warga.nama} (Antrean #${kehadiran.nomorAntrean})"
                onResult(true, "Absensi berhasil! Antrean #${kehadiran.nomorAntrean}: ${warga.nama}")
            }.onFailure { err ->
                onResult(false, err.message ?: "Gagal memproses absensi")
            }
        }
    }

    fun simpanHasilPemeriksaan(
        pemeriksaan: Pemeriksaan,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val id = repository.simpanPemeriksaan(pemeriksaan)
                _userMessage.value = "Hasil pemeriksaan ${pemeriksaan.namaWarga} berhasil disimpan!"
                onSuccess(id)
            } catch (e: Exception) {
                _userMessage.value = "Gagal menyimpan pemeriksaan: ${e.message}"
            }
        }
    }

    // --- Kader Login & Session Methods ---
    fun login(username: String, pinOrPassword: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val kader = repository.loginKader(username, pinOrPassword)
            if (kader != null) {
                _activeKader.value = kader
                prefs.edit().putLong("logged_in_kader_id", kader.id).apply()
                _userMessage.value = "Selamat bertugas, ${kader.nama}!"
                onResult(true, "Login berhasil")
            } else {
                onResult(false, "Username atau Password/PIN salah. (Default: bidan / 123)")
            }
        }
    }

    fun loginWithKader(kader: com.example.data.model.Kader) {
        _activeKader.value = kader
        prefs.edit().putLong("logged_in_kader_id", kader.id).apply()
        _userMessage.value = "Masuk sebagai ${kader.nama} (${kader.peran})"
    }

    fun logout() {
        _activeKader.value = null
        prefs.edit().remove("logged_in_kader_id").apply()
        _userMessage.value = "Kader telah keluar dari sistem"
    }

    fun daftarKader(kader: com.example.data.model.Kader, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val existing = repository.getKaderByUsername(kader.username.trim())
                if (existing != null) {
                    onResult(false, "Username '${kader.username}' sudah digunakan")
                    return@launch
                }
                val id = repository.insertKader(kader)
                val newKader = kader.copy(id = id)
                _activeKader.value = newKader
                prefs.edit().putLong("logged_in_kader_id", id).apply()
                _userMessage.value = "Kader ${newKader.nama} berhasil didaftarkan dan aktif!"
                onResult(true, "Pendaftaran berhasil")
            } catch (e: Exception) {
                onResult(false, "Gagal mendaftarkan kader: ${e.message}")
            }
        }
    }

    // --- Hapus Data Warga & Kader ---
    fun hapusWarga(warga: Warga, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                repository.deleteWarga(warga)
                _userMessage.value = "Data warga ${warga.nama} beserta riwayat skrining berhasil dihapus"
                onResult(true, "Data warga berhasil dihapus")
            } catch (e: Exception) {
                _userMessage.value = "Gagal menghapus warga: ${e.message}"
                onResult(false, e.message ?: "Gagal menghapus warga")
            }
        }
    }

    fun hapusKader(kader: com.example.data.model.Kader, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val list = allKaderList.value
                if (list.size <= 1) {
                    onResult(false, "Tidak dapat menghapus kader terakhir. Minimal harus ada 1 akun kader di sistem.")
                    return@launch
                }

                repository.deleteKader(kader)

                // Jika kader yang sedang aktif dihapus, beralih ke kader lain atau logout
                if (_activeKader.value?.id == kader.id) {
                    val remaining = list.firstOrNull { it.id != kader.id }
                    if (remaining != null) {
                        _activeKader.value = remaining
                        prefs.edit().putLong("logged_in_kader_id", remaining.id).apply()
                    } else {
                        logout()
                    }
                }

                _userMessage.value = "Akun kader ${kader.nama} (${kader.username}) berhasil dihapus"
                onResult(true, "Akun kader berhasil dihapus")
            } catch (e: Exception) {
                _userMessage.value = "Gagal menghapus kader: ${e.message}"
                onResult(false, e.message ?: "Gagal menghapus kader")
            }
        }
    }

    fun hapusPemeriksaan(pemeriksaan: Pemeriksaan, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                repository.deletePemeriksaan(pemeriksaan)
                _userMessage.value = "Hasil pemeriksaan ${pemeriksaan.namaWarga} (${pemeriksaan.tanggal}) berhasil dihapus"
                onResult(true, "Pemeriksaan berhasil dihapus")
            } catch (e: Exception) {
                _userMessage.value = "Gagal menghapus pemeriksaan: ${e.message}"
                onResult(false, e.message ?: "Gagal menghapus pemeriksaan")
            }
        }
    }

    fun downloadExcelReport(context: android.content.Context, list: List<Pemeriksaan>, namaBulan: String) {
        if (list.isEmpty()) {
            _userMessage.value = "Tidak ada data pemeriksaan untuk diunduh"
            return
        }
        val cleanName = "Laporan_Posbindu_RW17_${namaBulan.replace(" ", "_")}"
        val xmlContent = com.example.util.ExcelExporter.generateExcelXml(list, namaBulan)
        com.example.util.ExcelExporter.downloadExcelFile(context, cleanName, xmlContent)
    }

    fun downloadAllExcelReport(context: android.content.Context) {
        val list = allPemeriksaan.value
        if (list.isEmpty()) {
            _userMessage.value = "Belum ada data pemeriksaan untuk diunduh"
            return
        }
        val cleanName = "Laporan_Posbindu_RW17_Semua_Data"
        val xmlContent = com.example.util.ExcelExporter.generateExcelXml(list, "Semua Data Skrining")
        com.example.util.ExcelExporter.downloadExcelFile(context, cleanName, xmlContent)
    }

    fun downloadWargaTemplateExcel(context: android.content.Context) {
        val xmlContent = com.example.util.ExcelExporter.generateWargaTemplateXml()
        com.example.util.ExcelExporter.downloadExcelFile(
            context,
            "Template_Database_Awal_Warga_RW17",
            xmlContent
        )
    }

    fun importExcelDatabase(
        wargaList: List<Warga>,
        pemeriksaanList: List<Pemeriksaan>,
        replaceExisting: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val (wargaCount, pemCount) = repository.importInitialDatabase(
                    wargaList = wargaList,
                    pemeriksaanList = pemeriksaanList,
                    replaceExisting = replaceExisting
                )
                val msg = buildString {
                    append("Berhasil mengimpor $wargaCount data warga")
                    if (pemCount > 0) append(" & $pemCount data skrining")
                    append(" ke database & cloud!")
                }
                _userMessage.value = msg
                onComplete(true, msg)
            } catch (e: Exception) {
                val err = "Gagal mengimpor data Excel: ${e.message}"
                _userMessage.value = err
                onComplete(false, err)
            }
        }
    }

    suspend fun getWargaById(id: Long): Warga? = repository.getWargaById(id)
    suspend fun getWargaByNik(nik: String): Warga? = repository.getWargaByNik(nik)
    suspend fun getPemeriksaanById(id: Long): Pemeriksaan? = repository.getPemeriksaanById(id)
    fun getPemeriksaanByWarga(wargaId: Long) = repository.getPemeriksaanByWarga(wargaId)
}
