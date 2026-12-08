package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Warga
import com.example.ui.components.ExcelImportDialog
import com.example.ui.components.WargaDigitalCardDialog
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel
import com.example.util.QrCodeUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WargaListScreen(
    viewModel: PosbinduViewModel,
    onBack: () -> Unit,
    onInputSkrining: (Long, String) -> Unit
) {
    val wargaList by viewModel.wargaList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    var showAddWargaDialog by remember { mutableStateOf(false) }
    var showExcelImportDialog by remember { mutableStateOf(false) }
    var selectedWargaForCard by remember { mutableStateOf<Warga?>(null) }
    var wargaToDelete by remember { mutableStateOf<Warga?>(null) }

    if (showExcelImportDialog) {
        ExcelImportDialog(
            viewModel = viewModel,
            onDismiss = { showExcelImportDialog = false }
        )
    }

    if (wargaToDelete != null) {
        val target = wargaToDelete!!
        AlertDialog(
            onDismissRequest = { wargaToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = HealthDanger,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Hapus Data Warga?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus data warga berikut secara permanen?",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Nama: ${target.nama}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "• NIK: ${target.nik}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "• Usia: ${target.usia} thn | JK: ${if (target.jenisKelamin == "L") "Laki-laki" else "Perempuan"}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Peringatan: Seluruh riwayat skrining kesehatan dan riwayat kehadiran warga ini juga akan terhapus.",
                        fontSize = 12.sp,
                        color = HealthDanger,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = target
                        wargaToDelete = null
                        viewModel.hapusWarga(toDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthDanger),
                    modifier = Modifier.testTag("confirm_hapus_warga_${target.nik}")
                ) {
                    Text("Ya, Hapus Data Warga", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { wargaToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (selectedWargaForCard != null) {
        WargaDigitalCardDialog(
            warga = selectedWargaForCard!!,
            onDismiss = { selectedWargaForCard = null },
            onAbsenkan = { warga ->
                val payload = QrCodeUtil.createPayload(warga.nik, warga.nama)
                viewModel.prosesAbsensiQr(payload) { _, _ -> }
            }
        )
    }

    if (showAddWargaDialog) {
        TambahWargaDialog(
            onDismiss = { showAddWargaDialog = false },
            onSave = { newWarga ->
                viewModel.tambahWarga(newWarga) { saved ->
                    selectedWargaForCard = saved
                }
                showAddWargaDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Data Warga & Kartu QR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_warga")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshData() },
                        modifier = Modifier.testTag("topbar_btn_refresh_warga")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = PosbinduTealDark
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang Data", tint = PosbinduTealDark)
                        }
                    }

                    IconButton(
                        onClick = { showExcelImportDialog = true },
                        modifier = Modifier.testTag("topbar_btn_upload_excel")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Upload Excel Database Awal", tint = PosbinduTealDark)
                    }

                    IconButton(
                        onClick = { showAddWargaDialog = true },
                        modifier = Modifier.testTag("topbar_btn_tambah_warga")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Tambah Warga", tint = PosbinduTealDark)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddWargaDialog = true },
                containerColor = PosbinduTealDark,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_tambah_warga")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Warga")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Cari berdasarkan Nama atau NIK...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("input_search_warga"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Citizens count & quick Upload Excel action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${wargaList.size} Warga Terdaftar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PosbinduTealLight)
                        .clickable { showExcelImportDialog = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("btn_upload_excel_warga"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = PosbinduTealDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Upload Excel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PosbinduTealDark
                    )
                }
            }

            val pullToRefreshState = rememberPullToRefreshState()

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                state = pullToRefreshState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("pull_refresh_warga"),
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = isRefreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                        color = PosbinduTealDark,
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                }
            ) {
                if (wargaList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Warga tidak ditemukan" else "Belum ada warga terdaftar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showAddWargaDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark)
                        ) {
                            Text("Daftarkan Warga Baru")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showExcelImportDialog = true },
                            modifier = Modifier.testTag("empty_btn_upload_excel")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = PosbinduTealDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Excel Database Awal", color = PosbinduTealDark, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    items(wargaList) { warga ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(PosbinduTealLight, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (warga.jenisKelamin == "L") "L" else "P",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = PosbinduTealDark
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = warga.nama,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "NIK: ${warga.nik}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${if (warga.jenisKelamin == "L") "Laki-laki" else "Perempuan"}, ${warga.usia} thn | Gol. ${warga.golonganDarah.ifBlank { "-" }}",
                                            fontSize = 11.sp,
                                            color = PosbinduTealDark,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (warga.alamat.isNotBlank()) {
                                            Text(
                                                text = warga.alamat,
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { wargaToDelete = warga },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("btn_hapus_warga_${warga.nik}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Hapus Data Warga ${warga.nama}",
                                            tint = HealthDanger,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Button Kartu QR
                                    OutlinedButton(
                                        onClick = { selectedWargaForCard = warga },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("btn_qr_warga_${warga.nik}")
                                    ) {
                                        Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Kartu QR", fontSize = 11.sp)
                                    }

                                    // Button Absenkan
                                    OutlinedButton(
                                        onClick = {
                                            val payload = QrCodeUtil.createPayload(warga.nik, warga.nama)
                                            viewModel.prosesAbsensiQr(payload) { _, _ -> }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("btn_absen_warga_${warga.nik}")
                                    ) {
                                        Icon(Icons.Default.HowToReg, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Absenkan", fontSize = 11.sp)
                                    }

                                    // Button Input Skrining
                                    Button(
                                        onClick = { onInputSkrining(warga.id, warga.nik) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("btn_skrining_warga_${warga.nik}")
                                    ) {
                                        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Skrining", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun TambahWargaDialog(
    onDismiss: () -> Unit,
    onSave: (Warga) -> Unit
) {
    var nik by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var usiaInput by remember { mutableStateOf("") }
    var jenisKelamin by remember { mutableStateOf("L") }
    var alamat by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var golonganDarah by remember { mutableStateOf("O") }
    var riwayatKeluarga by remember { mutableStateOf("") }
    var merokok by remember { mutableStateOf(false) }

    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Pendaftaran Warga Baru",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PosbinduTealDark
                    )
                    Text(
                        text = "Data akan dibuatkan QR Barcode kartu Posbindu",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                item {
                    OutlinedTextField(
                        value = nik,
                        onValueChange = { nik = it.filter { c -> c.isDigit() }.take(16) },
                        label = { Text("NIK (16 Digit)") },
                        placeholder = { Text("Contoh: 3201015607750001") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_tambah_nik"),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        placeholder = { Text("Sesuai KTP") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_tambah_nama"),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = usiaInput,
                            onValueChange = { usiaInput = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Usia (thn)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_tambah_usia"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = golonganDarah,
                            onValueChange = { golonganDarah = it.uppercase().take(2) },
                            label = { Text("Gol. Darah") },
                            placeholder = { Text("A/B/AB/O") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    Text("Jenis Kelamin", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = jenisKelamin == "L", onClick = { jenisKelamin = "L" })
                        Text("Laki-laki", fontSize = 12.sp, modifier = Modifier.clickable { jenisKelamin = "L" })
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = jenisKelamin == "P", onClick = { jenisKelamin = "P" })
                        Text("Perempuan", fontSize = 12.sp, modifier = Modifier.clickable { jenisKelamin = "P" })
                    }
                }

                item {
                    OutlinedTextField(
                        value = alamat,
                        onValueChange = { alamat = it },
                        label = { Text("Alamat (RT/RW / Dusun)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = it },
                        label = { Text("Nomor HP / WhatsApp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = riwayatKeluarga,
                        onValueChange = { riwayatKeluarga = it },
                        label = { Text("Riwayat PTM Keluarga (Bila ada)") },
                        placeholder = { Text("Contoh: Hipertensi, Diabetes") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = merokok,
                            onCheckedChange = { merokok = it },
                            colors = CheckboxDefaults.colors(checkedColor = PosbinduTealDark)
                        )
                        Text("Perokok Aktif", fontSize = 13.sp)
                    }
                }

                if (errorMsg != null) {
                    item {
                        Text(text = errorMsg ?: "", color = Color.Red, fontSize = 12.sp)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batal")
                        }
                        Button(
                            onClick = {
                                if (nik.isBlank() || nik.length < 10) {
                                    errorMsg = "NIK harus minimal 10-16 digit"
                                    return@Button
                                }
                                if (nama.isBlank()) {
                                    errorMsg = "Nama wajib diisi"
                                    return@Button
                                }
                                val usia = usiaInput.toIntOrNull() ?: 30
                                val w = Warga(
                                    nik = nik.trim(),
                                    nama = nama.trim(),
                                    usia = usia,
                                    jenisKelamin = jenisKelamin,
                                    alamat = alamat.trim(),
                                    noHp = noHp.trim(),
                                    golonganDarah = golonganDarah.trim(),
                                    riwayatKeluargaPtm = riwayatKeluarga.trim(),
                                    merokok = merokok
                                )
                                onSave(w)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_simpan_warga_baru")
                        ) {
                            Text("Daftar & Buat QR")
                        }
                    }
                }
            }
        }
    }
}
