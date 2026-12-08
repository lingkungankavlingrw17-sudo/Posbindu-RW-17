package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthlyReportSummary
import com.example.data.model.Pemeriksaan
import com.example.ui.components.HealthBadge
import com.example.ui.components.StatCard
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg
import com.example.ui.theme.PosbinduCyan
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel
import com.example.util.ReportExporter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanBulananScreen(
    viewModel: PosbinduViewModel,
    onBack: () -> Unit,
    onLihatDetailPemeriksaan: (Long) -> Unit
) {
    val context = LocalContext.current
    val summary by viewModel.monthlyReport.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val availableMonths by viewModel.availableMonths.collectAsState()
    val allPemeriksaan by viewModel.allPemeriksaan.collectAsState()

    val filteredPemeriksaan = allPemeriksaan.filter { it.bulanTahun == selectedMonth }

    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var monthDropdownExpanded by remember { mutableStateOf(false) }
    var pemeriksaanToDelete by remember { mutableStateOf<Pemeriksaan?>(null) }

    if (pemeriksaanToDelete != null) {
        val target = pemeriksaanToDelete!!
        AlertDialog(
            onDismissRequest = { pemeriksaanToDelete = null },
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
                    text = "Hapus Hasil Skrining?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus data hasil skrining warga ini?",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Nama: ${target.namaWarga}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "• Tanggal: ${target.tanggal} ${target.waktu} WIB",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "• Tensi: ${target.sistolik}/${target.diastolik} mmHg | Gula: ${target.gulaDarah}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Data akan terhapus permanen dari perangkat dan cloud database.",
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
                        pemeriksaanToDelete = null
                        viewModel.hapusPemeriksaan(toDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthDanger),
                    modifier = Modifier.testTag("confirm_hapus_skrining_${target.id}")
                ) {
                    Text("Ya, Hapus Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pemeriksaanToDelete = null }) {
                    Text("Batal")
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
                            text = "Laporan Bulanan Posbindu",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Rekapitulasi Otomatis Tenaga Kesehatan",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_laporan")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshData() },
                        modifier = Modifier.testTag("btn_refresh_laporan")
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        val pullToRefreshState = rememberPullToRefreshState()

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshData() },
            state = pullToRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("pull_refresh_laporan"),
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Month Selector & Export Actions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pilih Periode Bulan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PosbinduTealDark
                            )

                            // Dropdown Month
                            ExposedDropdownMenuBox(
                                expanded = monthDropdownExpanded,
                                onExpandedChange = { monthDropdownExpanded = !monthDropdownExpanded }
                            ) {
                                OutlinedTextField(
                                    value = summary?.namaBulanFormatted ?: selectedMonth,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthDropdownExpanded) },
                                    modifier = Modifier
                                        .width(180.dp)
                                        .menuAnchor(),
                                    singleLine = true
                                )
                                ExposedDropdownMenu(
                                    expanded = monthDropdownExpanded,
                                    onDismissRequest = { monthDropdownExpanded = false }
                                ) {
                                    val months = if (availableMonths.contains(selectedMonth)) availableMonths else listOf(selectedMonth) + availableMonths
                                    months.distinct().forEach { m ->
                                        DropdownMenuItem(
                                            text = { Text(m) },
                                            onClick = {
                                                viewModel.selectMonth(m)
                                                monthDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tombol Utama: Unduh Laporan Excel (.xls)
                        Button(
                            onClick = {
                                if (filteredPemeriksaan.isNotEmpty()) {
                                    val namaBulan = summary?.namaBulanFormatted ?: selectedMonth
                                    viewModel.downloadExcelReport(context, filteredPemeriksaan, namaBulan)
                                } else {
                                    Toast.makeText(context, "Tidak ada data pemeriksaan pada bulan ini untuk diunduh", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_download_excel"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unduh Laporan Excel (.xls)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary Actions: Excel Semua Periode, CSV, Salin Teks, Bagikan
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Unduh Semua Excel
                            OutlinedButton(
                                onClick = {
                                    viewModel.downloadAllExcelReport(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_download_all_excel"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text("Semua Periode", fontSize = 11.sp)
                            }

                            // CSV Export
                            OutlinedButton(
                                onClick = {
                                    if (filteredPemeriksaan.isNotEmpty()) {
                                        val csvData = ReportExporter.generateCsvExport(filteredPemeriksaan)
                                        val intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, csvData)
                                            type = "text/csv"
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Ekspor CSV Posbindu"))
                                    } else {
                                        Toast.makeText(context, "Tidak ada data pada bulan ini", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_export_csv"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text("CSV", fontSize = 11.sp)
                            }

                            // Salin Teks
                            OutlinedButton(
                                onClick = {
                                    val sm = summary
                                    if (sm != null) {
                                        val text = ReportExporter.formatLaporanTeksKemenkes(sm)
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Laporan Posbindu", text))
                                        Toast.makeText(context, "Laporan disalin ke clipboard!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_copy_laporan"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text("Salin", fontSize = 11.sp)
                            }

                            // Bagikan
                            OutlinedButton(
                                onClick = {
                                    val sm = summary
                                    if (sm != null) {
                                        val text = ReportExporter.formatLaporanTeksKemenkes(sm)
                                        val intent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, text)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Kirim Laporan Posbindu"))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_share_laporan"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text("Bagikan", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            val s = summary
            if (s != null) {
                // Total Participants & Demographics
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "A. Peserta Skrining & Demografi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatCard(
                                    title = "Total Peserta",
                                    value = "${s.totalPeserta}",
                                    subtitle = "Orang",
                                    icon = Icons.Default.Assessment,
                                    color = PosbinduTealDark,
                                    bgColor = PosbinduTealLight,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Laki-laki",
                                    value = "${s.totalLakiLaki}",
                                    subtitle = "${String.format(Locale.US, "%.0f", s.persentase(s.totalLakiLaki))}%",
                                    icon = Icons.Default.Assessment,
                                    color = Color(0xFF1976D2),
                                    bgColor = Color(0xFFE3F2FD),
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Perempuan",
                                    value = "${s.totalPerempuan}",
                                    subtitle = "${String.format(Locale.US, "%.0f", s.persentase(s.totalPerempuan))}%",
                                    icon = Icons.Default.Assessment,
                                    color = Color(0xFFC2185B),
                                    bgColor = Color(0xFFFCE4EC),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Distribusi Kelompok Usia:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Text("15-29 th: ${s.usia15sd29}", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("30-49 th: ${s.usia30sd49}", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("50-59 th: ${s.usia50sd59}", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text("≥60 th: ${s.usia60Plus}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HealthWarning)
                            }
                        }
                    }
                }

                // Prevalensi Masalah PTM (Hipertensi, Gula, Kolesterol, Asam Urat, Obesitas)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "B. Rekapitulasi Penyakit Tidak Menular (PTM)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Hipertensi
                            IndicatorProgressRow(
                                label = "Hipertensi (Tensi ≥ 140/90)",
                                count = s.kasusHipertensi,
                                percentage = s.persentase(s.kasusHipertensi),
                                barColor = HealthDanger
                            )

                            // Pra-Hipertensi
                            IndicatorProgressRow(
                                label = "Pra-Hipertensi (120-139 / 80-89)",
                                count = s.kasusPraHipertensi,
                                percentage = s.persentase(s.kasusPraHipertensi),
                                barColor = HealthWarning
                            )

                            // Gula Darah Tinggi
                            IndicatorProgressRow(
                                label = "Gula Darah Tinggi (Prediabetes/DM)",
                                count = s.kasusGulaTinggi,
                                percentage = s.persentase(s.kasusGulaTinggi),
                                barColor = HealthDanger
                            )

                            // Kolesterol Tinggi
                            IndicatorProgressRow(
                                label = "Kolesterol Tinggi (≥ 200 mg/dL)",
                                count = s.kasusKolesterolTinggi,
                                percentage = s.persentase(s.kasusKolesterolTinggi),
                                barColor = HealthWarning
                            )

                            // Asam Urat Tinggi
                            IndicatorProgressRow(
                                label = "Asam Urat Tinggi (Hiperurisemia)",
                                count = s.kasusAsamUratTinggi,
                                percentage = s.persentase(s.kasusAsamUratTinggi),
                                barColor = Color(0xFF8E24AA)
                            )

                            // Obesitas IMT
                            IndicatorProgressRow(
                                label = "Obesitas (IMT ≥ 25.0 kg/m²)",
                                count = s.kasusObesitasImt,
                                percentage = s.persentase(s.kasusObesitasImt),
                                barColor = HealthDanger
                            )

                            // Obesitas Sentral
                            IndicatorProgressRow(
                                label = "Obesitas Sentral (LP > 90/80 cm)",
                                count = s.kasusObesitasSentral,
                                percentage = s.persentase(s.kasusObesitasSentral),
                                barColor = HealthWarning
                            )
                        }
                    }
                }

                // Rujukan Puskesmas & Faktor Risiko
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "C. Faktor Risiko & Rujukan Fasilitas Lanjutan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatCard(
                                    title = "Dirujuk Nakes",
                                    value = "${s.totalRujukPuskesmas}",
                                    subtitle = "Ke Puskesmas",
                                    icon = Icons.Default.MedicalServices,
                                    color = HealthDanger,
                                    bgColor = HealthDangerBg,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Perokok Aktif",
                                    value = "${s.kasusMerokok}",
                                    subtitle = "${String.format(Locale.US, "%.0f", s.persentase(s.kasusMerokok))}%",
                                    icon = Icons.Default.Assessment,
                                    color = HealthWarning,
                                    bgColor = HealthWarningBg,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Kurang Gerak",
                                    value = "${s.kasusKurangAktivitas}",
                                    subtitle = "${String.format(Locale.US, "%.0f", s.persentase(s.kasusKurangAktivitas))}%",
                                    icon = Icons.Default.Assessment,
                                    color = Color.Gray,
                                    bgColor = Color(0xFFF5F5F5),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Rincian Data Peserta yang Diperiksa Bulan Ini
            item {
                Text(
                    text = "Daftar Hasil Pemeriksaan (${filteredPemeriksaan.size} Record)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (filteredPemeriksaan.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada catatan pemeriksaan pada periode bulan ini.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredPemeriksaan) { p ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onLihatDetailPemeriksaan(p.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.namaWarga,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "${p.tanggal} • ${p.waktu} WIB | ${if (p.jenisKelamin == "L") "L" else "P"}, ${p.usia} thn",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (p.rujukPuskesmas) {
                                        Box(
                                            modifier = Modifier
                                                .background(HealthDangerBg, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Dirujuk",
                                                color = HealthDanger,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { pemeriksaanToDelete = p },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("btn_hapus_skrining_${p.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Hapus Skrining ${p.namaWarga}",
                                            tint = HealthDanger,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Screening Summary Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (p.sistolik > 0) {
                                    MetricPill(
                                        label = "TD",
                                        value = "${p.sistolik}/${p.diastolik}",
                                        isDanger = p.sistolik >= 140 || p.diastolik >= 90
                                    )
                                }
                                if (p.gulaDarah > 0) {
                                    MetricPill(
                                        label = "Gula",
                                        value = "${p.gulaDarah}",
                                        isDanger = p.gulaDarah >= 200
                                    )
                                }
                                if (p.kolesterol > 0) {
                                    MetricPill(
                                        label = "Kolest",
                                        value = "${p.kolesterol}",
                                        isDanger = p.kolesterol >= 200
                                    )
                                }
                                if (p.asamUrat > 0) {
                                    MetricPill(
                                        label = "As.Urat",
                                        value = "${p.asamUrat}",
                                        isDanger = p.asamUrat > 7.0
                                    )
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
fun IndicatorProgressRow(
    label: String,
    count: Int,
    percentage: Float,
    barColor: Color
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
                text = "$count orang (${String.format(Locale.US, "%.1f", percentage)}%)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = Color(0xFFEEEEEE)
        )
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    isDanger: Boolean
) {
    Box(
        modifier = Modifier
            .background(
                if (isDanger) HealthDangerBg else PosbinduTealLight,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$label: $value",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDanger) HealthDanger else PosbinduTealDark
        )
    }
}
