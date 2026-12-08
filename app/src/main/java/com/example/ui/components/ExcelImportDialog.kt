package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel
import com.example.util.ExcelImportPreview
import com.example.util.ExcelImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ExcelImportDialog(
    viewModel: PosbinduViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activeKader by viewModel.activeKader.collectAsState()

    var isParsing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var parseError by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<ExcelImportPreview?>(null) }
    var replaceExisting by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isParsing = true
            parseError = null
            preview = null
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    ExcelImporter.parseUri(
                        context = context,
                        uri = uri,
                        defaultPemeriksa = activeKader?.nama ?: "Import Excel Posbindu"
                    )
                }
                isParsing = false
                result.onSuccess { parsed ->
                    preview = parsed
                }.onFailure { err ->
                    parseError = err.message ?: "Gagal membaca file Excel."
                }
            }
        }
    }

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(PosbinduTealLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = PosbinduTealDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Upload Data Excel",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PosbinduTealDark
                            )
                            Text(
                                text = "Buat Database Awal Warga & Cloud",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (!isSaving) onDismiss() },
                        modifier = Modifier.testTag("btn_close_import_excel")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Format & Template Guidance Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PosbinduTealLight.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Format didukung: .xlsx, .xls (XML Posbindu), & .csv",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PosbinduTealDark
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Kolom wajib: Nama Lengkap & NIK (opsional: JK, Usia/Tgl Lahir, Alamat, No HP, Gol. Darah, Riwayat PTM, serta data Tensi/Gula/Kolesterol jika ada).",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.downloadWargaTemplateExcel(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_download_template_excel"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = PosbinduTealDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Unduh Template Excel Warga (.xls)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PosbinduTealDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // File Picker Button
                Button(
                    onClick = {
                        filePickerLauncher.launch(
                            arrayOf(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/vnd.ms-excel",
                                "text/csv",
                                "text/comma-separated-values",
                                "application/csv",
                                "text/plain",
                                "application/xml",
                                "text/xml",
                                "*/*"
                            )
                        )
                    },
                    enabled = !isParsing && !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_pick_excel_file"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isParsing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Membaca File Excel...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (preview == null) "Pilih File Excel / CSV" else "Pilih File Lain",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Error Banner
                if (parseError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = HealthDangerBg),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = HealthDanger,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = parseError ?: "",
                                fontSize = 11.sp,
                                color = HealthDanger,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Preview & Import Mode Options
                preview?.let { data ->
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))

                    // Parsed File Summary
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = HealthNormalBg),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = HealthNormal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${data.fileName} (${data.formatLabel})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                                Text(
                                    text = buildString {
                                        append("Siap impor: ${data.wargaList.size} data warga")
                                        if (data.pemeriksaanList.isNotEmpty()) {
                                            append(" & ${data.pemeriksaanList.size} skrining")
                                        }
                                        if (data.skippedRows > 0) {
                                            append(" (${data.skippedRows} baris dilewati)")
                                        }
                                    },
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }

                    if (data.warnings.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = HealthWarningBg),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = data.warnings.joinToString("\n"),
                                fontSize = 10.sp,
                                color = HealthWarning,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pratinjau Data (${minOf(5, data.wargaList.size)} dari ${data.wargaList.size} warga):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 135.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(data.wargaList.take(5)) { w ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = w.nama,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "NIK: ${w.nik} | ${if (w.jenisKelamin == "L") "L" else "P"}, ${w.usia} th",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (w.alamat.isNotBlank()) {
                                    Text(
                                        text = w.alamat.take(18),
                                        fontSize = 10.sp,
                                        color = PosbinduTealDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Mode Penyimpanan:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Option 1: Merge / Append
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { replaceExisting = false }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !replaceExisting,
                            onClick = { replaceExisting = false },
                            colors = RadioButtonDefaults.colors(selectedColor = PosbinduTealDark)
                        )
                        Column {
                            Text("Tambahkan ke database saat ini", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Tambah warga baru & perbarui jika NIK sama", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Option 2: Replace initial database
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { replaceExisting = true }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = replaceExisting,
                            onClick = { replaceExisting = true },
                            colors = RadioButtonDefaults.colors(selectedColor = HealthDanger)
                        )
                        Column {
                            Text(
                                text = "Buat database awal baru (Hapus data lama)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (replaceExisting) HealthDanger else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hapus data warga/contoh lama, lalu isi bersih dari Excel ini",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (isSaving) return@Button
                            isSaving = true
                            viewModel.importExcelDatabase(
                                wargaList = data.wargaList,
                                pemeriksaanList = data.pemeriksaanList,
                                replaceExisting = replaceExisting
                            ) { success, _ ->
                                isSaving = false
                                if (success) {
                                    onDismiss()
                                }
                            }
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (replaceExisting) HealthDanger else PosbinduTealDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_confirm_import_excel"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyimpan ke Database & Cloud...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                text = if (replaceExisting) "Ganti Database Awal & Sinkronkan" else "Simpan ke Database & Cloud",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
