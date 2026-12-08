package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Kehadiran
import com.example.ui.components.HealthBadge
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsensiScreen(
    viewModel: PosbinduViewModel,
    onNavigateToInputSkrining: (wargaId: Long, nik: String) -> Unit,
    onLihatHasilPemeriksaan: (pemeriksaanId: Long) -> Unit
) {
    val kehadiranList by viewModel.kehadiranHariIni.collectAsState()
    val totalHadir by viewModel.totalHadirHariIni.collectAsState()
    val totalMenunggu by viewModel.totalMenungguHariIni.collectAsState()
    val totalSelesai by viewModel.totalSelesaiHariIni.collectAsState()
    val wargaList by viewModel.wargaList.collectAsState()

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    var showScannerDialog by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("SEMUA") } // SEMUA, MENUNGGU, SELESAI

    val todayFormatted = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date())

    if (showScannerDialog) {
        QrScannerDialog(
            wargaList = wargaList,
            onDismiss = { showScannerDialog = false },
            onQrScanned = { payload ->
                viewModel.prosesAbsensiQr(payload) { success, msg ->
                    // message handled by viewModel
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Daftar Skrining & Kehadiran",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = todayFormatted,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshData() },
                        modifier = Modifier.testTag("btn_refresh_absensi")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = PosbinduTealDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat Ulang Data",
                                tint = PosbinduTealDark
                            )
                        }
                    }

                    Button(
                        onClick = { showScannerDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("topbar_btn_scan_qr")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan QR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showScannerDialog = true },
                containerColor = PosbinduTealDark,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_scan_absensi")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan QR Barcode"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Summary Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterStatus == "SEMUA",
                    onClick = { filterStatus = "SEMUA" },
                    label = { Text("Semua ($totalHadir)", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = filterStatus == "MENUNGGU",
                    onClick = { filterStatus = "MENUNGGU" },
                    label = { Text("Menunggu ($totalMenunggu)", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = filterStatus == "SELESAI",
                    onClick = { filterStatus = "SELESAI" },
                    label = { Text("Selesai ($totalSelesai)", fontSize = 12.sp) }
                )
            }

            val displayedList = when (filterStatus) {
                "MENUNGGU" -> kehadiranList.filter { it.statusPemeriksaan == "MENUNGGU" }
                "SELESAI" -> kehadiranList.filter { it.statusPemeriksaan == "SELESAI" }
                else -> kehadiranList
            }

            val pullToRefreshState = rememberPullToRefreshState()

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                state = pullToRefreshState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("pull_refresh_absensi"),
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
                if (displayedList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(PosbinduTealLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HowToReg,
                                contentDescription = null,
                                tint = PosbinduTealDark,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (filterStatus == "MENUNGGU") "Tidak ada antrean yang menunggu"
                            else if (filterStatus == "SELESAI") "Belum ada pemeriksaan yang selesai"
                            else "Belum ada absensi hari ini",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Scan QR Barcode kartu warga untuk memasukkan warga ke dalam daftar skrining hari ini.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showScannerDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mulai Pindai QR Warga")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayedList) { item ->
                            KehadiranItemCard(
                                kehadiran = item,
                                onInputSkrining = { onNavigateToInputSkrining(item.wargaId, item.nik) },
                                onLihatHasil = { item.pemeriksaanId?.let { onLihatHasilPemeriksaan(it) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KehadiranItemCard(
    kehadiran: Kehadiran,
    onInputSkrining: () -> Unit,
    onLihatHasil: () -> Unit
) {
    val isSelesai = kehadiran.statusPemeriksaan == "SELESAI"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Antrean Number Badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            if (isSelesai) HealthNormalBg else HealthWarningBg,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Antrean",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelesai) HealthNormal else HealthWarning
                        )
                        Text(
                            text = String.format(Locale.US, "%02d", kehadiran.nomorAntrean),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelesai) HealthNormal else HealthWarning
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kehadiran.namaWarga,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "NIK: ${kehadiran.nik}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${if (kehadiran.jenisKelamin == "L") "Laki-laki" else "Perempuan"}, ${kehadiran.usia} tahun • Jam ${kehadiran.jamHadir} WIB",
                        fontSize = 11.sp,
                        color = PosbinduTealDark,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Status Badge
                if (isSelesai) {
                    StatusBadge(
                        text = "Selesai",
                        textColor = HealthNormal,
                        bgColor = HealthNormalBg
                    )
                } else {
                    StatusBadge(
                        text = "Menunggu",
                        textColor = HealthWarning,
                        bgColor = HealthWarningBg
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isSelesai) {
                    OutlinedButton(
                        onClick = onLihatHasil,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lihat Hasil Skrining", fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = onInputSkrining,
                        colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_input_skrining_${kehadiran.nik}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Input Pemeriksaan Skrining", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
