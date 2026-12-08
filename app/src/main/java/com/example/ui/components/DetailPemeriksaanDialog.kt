package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.Pemeriksaan
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.util.PosbinduStandards

@Composable
fun DetailPemeriksaanDialog(
    pemeriksaan: Pemeriksaan,
    onDismiss: () -> Unit,
    onHapus: ((Pemeriksaan) -> Unit)? = null
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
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
                        text = "Apakah Anda yakin ingin menghapus data hasil skrining kesehatan berikut?",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Nama: ${pemeriksaan.namaWarga}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "• Tanggal: ${pemeriksaan.tanggal} ${pemeriksaan.waktu} WIB",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "• Tensi: ${pemeriksaan.sistolik}/${pemeriksaan.diastolik} mmHg | Gula: ${pemeriksaan.gulaDarah}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Peringatan: Data pemeriksaan ini akan dihapus permanen dari perangkat dan cloud database.",
                        fontSize = 12.sp,
                        color = HealthDanger,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onHapus?.invoke(pemeriksaan)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthDanger),
                    modifier = Modifier.testTag("confirm_hapus_skrining_dialog")
                ) {
                    Text("Ya, Hapus Data", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "HASIL SKRINING POSBINDU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PosbinduTealDark,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = pemeriksaan.namaWarga,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "NIK: ${pemeriksaan.nik} • ${pemeriksaan.tanggal} ${pemeriksaan.waktu} WIB",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (onHapus != null) {
                                IconButton(
                                    onClick = { showDeleteConfirm = true },
                                    modifier = Modifier.testTag("btn_hapus_skrining_header")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus Hasil Skrining",
                                        tint = HealthDanger
                                    )
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider()
                }

                // Alert Rujukan jika ada
                if (pemeriksaan.rujukPuskesmas) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = HealthDangerBg),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = HealthDanger)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "RUJUK KE PUSKESMAS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = HealthDanger
                                    )
                                    Text(
                                        text = pemeriksaan.alasanRujukan.ifBlank { "Pasien membutuhkan tindak lanjut dokter" },
                                        fontSize = 11.sp,
                                        color = HealthDanger
                                    )
                                }
                            }
                        }
                    }
                }

                // Tekanan Darah
                item {
                    ResultRowItem(
                        label = "Tekanan Darah (Tensi)",
                        value = "${pemeriksaan.sistolik} / ${pemeriksaan.diastolik} mmHg",
                        status = PosbinduStandards.getStatusTensi(pemeriksaan.sistolik, pemeriksaan.diastolik)
                    )
                }

                // Gula Darah
                item {
                    ResultRowItem(
                        label = "Gula Darah (${pemeriksaan.jenisGulaDarah})",
                        value = "${pemeriksaan.gulaDarah} mg/dL",
                        status = PosbinduStandards.getStatusGulaDarah(pemeriksaan.gulaDarah, pemeriksaan.jenisGulaDarah.contains("Puasa"))
                    )
                }

                // Kolesterol
                item {
                    ResultRowItem(
                        label = "Kolesterol Total",
                        value = "${pemeriksaan.kolesterol} mg/dL",
                        status = PosbinduStandards.getStatusKolesterol(pemeriksaan.kolesterol)
                    )
                }

                // Asam Urat
                item {
                    ResultRowItem(
                        label = "Asam Urat",
                        value = "${pemeriksaan.asamUrat} mg/dL",
                        status = PosbinduStandards.getStatusAsamUrat(pemeriksaan.asamUrat, pemeriksaan.jenisKelamin)
                    )
                }

                // Antropometri (BB, TB, IMT, LP)
                item {
                    ResultRowItem(
                        label = "Antropometri (BB: ${pemeriksaan.beratBadan} kg, TB: ${pemeriksaan.tinggiBadan} cm)",
                        value = "IMT: ${pemeriksaan.imt} kg/m²",
                        status = PosbinduStandards.getStatusImt(pemeriksaan.imt)
                    )
                }

                // Lingkar Pinggang
                item {
                    ResultRowItem(
                        label = "Lingkar Pinggang",
                        value = "${pemeriksaan.lingkarPinggang} cm",
                        status = PosbinduStandards.getStatusLingkarPinggang(pemeriksaan.lingkarPinggang, pemeriksaan.jenisKelamin)
                    )
                }

                // Catatan Edukasi & Pemeriksa
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Edukasi & Konseling:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = pemeriksaan.catatanEdukasi.ifBlank { "Pola hidup sehat, kurangi konsumsi gula, garam, dan lemak." },
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pemeriksa: ${pemeriksaan.namaPemeriksa}",
                            fontSize = 11.sp,
                            color = PosbinduTealDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onHapus != null) {
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = HealthDanger),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_hapus_skrining_bottom")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Hapus Hasil Skrining Ini", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Tutup")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultRowItem(
    label: String,
    value: String,
    status: com.example.util.HealthStatus
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PosbinduTealLight.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            HealthBadge(status = status)
        }
    }
}
