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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import com.example.ui.components.HealthBadge
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthDangerBg
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.HealthNormalBg
import com.example.ui.theme.HealthWarning
import com.example.ui.theme.HealthWarningBg
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel
import com.example.util.PosbinduStandards
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputPemeriksaanScreen(
    viewModel: PosbinduViewModel,
    initialWargaId: Long? = null,
    initialNik: String? = null,
    onBack: () -> Unit,
    onSaveSuccess: (Long) -> Unit
) {
    val wargaList by viewModel.wargaList.collectAsState()

    var selectedWarga by remember { mutableStateOf<Warga?>(null) }
    var wargaDropdownExpanded by remember { mutableStateOf(false) }

    // Form Fields
    var beratBadanInput by remember { mutableStateOf("") }
    var tinggiBadanInput by remember { mutableStateOf("") }
    var lingkarPinggangInput by remember { mutableStateOf("") }

    var sistolikInput by remember { mutableStateOf("") }
    var diastolikInput by remember { mutableStateOf("") }

    var gulaDarahInput by remember { mutableStateOf("") }
    var jenisGulaPuasa by remember { mutableStateOf(false) } // false = GDS, true = GDP

    var kolesterolInput by remember { mutableStateOf("") }
    var asamUratInput by remember { mutableStateOf("") }

    var merokok by remember { mutableStateOf(false) }
    var kurangAktivitas by remember { mutableStateOf(false) }
    var kurangSayurBuah by remember { mutableStateOf(false) }
    var konsumsiAlkohol by remember { mutableStateOf(false) }

    val activeKader by viewModel.activeKader.collectAsState()
    var catatanEdukasi by remember { mutableStateOf("") }
    var rujukPuskesmas by remember { mutableStateOf(false) }
    var alasanRujukan by remember { mutableStateOf("") }
    var namaPemeriksa by remember(activeKader) { mutableStateOf(activeKader?.nama ?: "Bidan / Perawat Posbindu") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Auto load initial warga if passed
    LaunchedEffect(wargaList, initialWargaId, initialNik) {
        if (selectedWarga == null) {
            val matched = wargaList.find { it.id == initialWargaId || it.nik == initialNik }
                ?: wargaList.firstOrNull()
            selectedWarga = matched
            if (matched != null) {
                merokok = matched.merokok
            }
        }
    }

    // Dynamic Calculations
    val beratKg = beratBadanInput.toDoubleOrNull() ?: 0.0
    val tinggiCm = tinggiBadanInput.toDoubleOrNull() ?: 0.0
    val lingkarCm = lingkarPinggangInput.toDoubleOrNull() ?: 0.0
    val sistolik = sistolikInput.toIntOrNull() ?: 0
    val diastolik = diastolikInput.toIntOrNull() ?: 0
    val gulaDarah = gulaDarahInput.toDoubleOrNull() ?: 0.0
    val kolesterol = kolesterolInput.toDoubleOrNull() ?: 0.0
    val asamUrat = asamUratInput.toDoubleOrNull() ?: 0.0
    val jk = selectedWarga?.jenisKelamin ?: "L"

    val imt = remember(beratKg, tinggiCm) {
        PosbinduStandards.hitungImt(beratKg, tinggiCm)
    }
    val statusImt = remember(imt) {
        PosbinduStandards.getStatusImt(imt)
    }
    val statusLingkar = remember(lingkarCm, jk) {
        PosbinduStandards.getStatusLingkarPinggang(lingkarCm, jk)
    }
    val statusTensi = remember(sistolik, diastolik) {
        PosbinduStandards.getStatusTensi(sistolik, diastolik)
    }
    val statusGula = remember(gulaDarah, jenisGulaPuasa) {
        PosbinduStandards.getStatusGulaDarah(gulaDarah, jenisGulaPuasa)
    }
    val statusKolesterol = remember(kolesterol) {
        PosbinduStandards.getStatusKolesterol(kolesterol)
    }
    val statusAsamUrat = remember(asamUrat, jk) {
        PosbinduStandards.getStatusAsamUrat(asamUrat, jk)
    }

    // Auto evaluate referral recommendation
    val autoRujukan = remember(sistolik, diastolik, gulaDarah, jenisGulaPuasa, kolesterol, asamUrat, jk) {
        PosbinduStandards.evaluasiRujukanOtomatis(sistolik, diastolik, gulaDarah, jenisGulaPuasa, kolesterol, asamUrat, jk)
    }

    LaunchedEffect(autoRujukan) {
        if (autoRujukan.first && !rujukPuskesmas && alasanRujukan.isBlank()) {
            rujukPuskesmas = true
            alasanRujukan = autoRujukan.second
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Input Skrining Posbindu",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_input")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Data Warga yang Diperiksa
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = PosbinduTealDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1. Identitas Warga / Peserta",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ExposedDropdownMenuBox(
                            expanded = wargaDropdownExpanded,
                            onExpandedChange = { wargaDropdownExpanded = !wargaDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedWarga?.let { "${it.nama} (NIK: ${it.nik})" } ?: "Pilih Warga",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = wargaDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("dropdown_select_warga"),
                                label = { Text("Nama Warga & NIK") }
                            )

                            ExposedDropdownMenu(
                                expanded = wargaDropdownExpanded,
                                onDismissRequest = { wargaDropdownExpanded = false }
                            ) {
                                wargaList.forEach { w ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(w.nama, fontWeight = FontWeight.Bold)
                                                Text("NIK: ${w.nik} • ${if (w.jenisKelamin == "L") "Laki-laki" else "Perempuan"}, ${w.usia} thn", fontSize = 11.sp, color = Color.Gray)
                                            }
                                        },
                                        onClick = {
                                            selectedWarga = w
                                            merokok = w.merokok
                                            wargaDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        selectedWarga?.let { w ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PosbinduTealLight, RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "JK: ${if (w.jenisKelamin == "L") "Laki-laki" else "Perempuan"} | Usia: ${w.usia} thn",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = PosbinduTealDark
                                )
                                Text(
                                    text = "Gol: ${w.golonganDarah.ifBlank { "-" }}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PosbinduTealDark
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Pengukuran Antropometri (BB, TB, IMT, LP)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = PosbinduTealDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "2. Pengukuran Antropometri",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = beratBadanInput,
                                onValueChange = { beratBadanInput = it },
                                label = { Text("Berat Badan") },
                                suffix = { Text("kg") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_berat_badan"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = tinggiBadanInput,
                                onValueChange = { tinggiBadanInput = it },
                                label = { Text("Tinggi Badan") },
                                suffix = { Text("cm") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_tinggi_badan"),
                                singleLine = true
                            )
                        }

                        // Realtime IMT Result Badge
                        if (imt > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "IMT: $imt kg/m²",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                HealthBadge(status = statusImt)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Lingkar Pinggang
                        OutlinedTextField(
                            value = lingkarPinggangInput,
                            onValueChange = { lingkarPinggangInput = it },
                            label = { Text("Lingkar Pinggang") },
                            suffix = { Text("cm") },
                            placeholder = { Text("Batas: L≤90 cm, P≤80 cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_lingkar_pinggang"),
                            singleLine = true
                        )

                        if (lingkarCm > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Status Abdominal:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                HealthBadge(status = statusLingkar)
                            }
                        }
                    }
                }
            }

            // Section 3: Tekanan Darah (Tensi)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = HealthDanger,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3. Tekanan Darah (Tensi)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = sistolikInput,
                                onValueChange = { sistolikInput = it },
                                label = { Text("Sistolik") },
                                suffix = { Text("mmHg") },
                                placeholder = { Text("120") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_sistolik"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = diastolikInput,
                                onValueChange = { diastolikInput = it },
                                label = { Text("Diastolik") },
                                suffix = { Text("mmHg") },
                                placeholder = { Text("80") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_diastolik"),
                                singleLine = true
                            )
                        }

                        if (sistolik > 0 && diastolik > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$sistolik / $diastolik mmHg",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                HealthBadge(status = statusTensi)
                            }
                        }
                    }
                }
            }

            // Section 4: Biokimia Darah (Gula, Kolesterol, Asam Urat)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Bloodtype,
                                contentDescription = null,
                                tint = PosbinduTealDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "4. Pemeriksaan Biokimia Darah",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PosbinduTealDark
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Gula Darah Input
                        Text("Gula Darah", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = !jenisGulaPuasa,
                                onClick = { jenisGulaPuasa = false }
                            )
                            Text("Sewaktu (GDS)", fontSize = 12.sp, modifier = Modifier.clickable { jenisGulaPuasa = false })
                            Spacer(modifier = Modifier.width(16.dp))
                            RadioButton(
                                selected = jenisGulaPuasa,
                                onClick = { jenisGulaPuasa = true }
                            )
                            Text("Puasa (GDP)", fontSize = 12.sp, modifier = Modifier.clickable { jenisGulaPuasa = true })
                        }

                        OutlinedTextField(
                            value = gulaDarahInput,
                            onValueChange = { gulaDarahInput = it },
                            label = { Text("Kadar Gula Darah") },
                            suffix = { Text("mg/dL") },
                            placeholder = { Text(if (jenisGulaPuasa) "<100" else "<140") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_gula_darah"),
                            singleLine = true
                        )

                        if (gulaDarah > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$gulaDarah mg/dL (${if (jenisGulaPuasa) "GDP" else "GDS"})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                HealthBadge(status = statusGula)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Kolesterol Total
                        OutlinedTextField(
                            value = kolesterolInput,
                            onValueChange = { kolesterolInput = it },
                            label = { Text("Kolesterol Total") },
                            suffix = { Text("mg/dL") },
                            placeholder = { Text("Normal: < 200") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_kolesterol"),
                            singleLine = true
                        )

                        if (kolesterol > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$kolesterol mg/dL",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                HealthBadge(status = statusKolesterol)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Asam Urat
                        OutlinedTextField(
                            value = asamUratInput,
                            onValueChange = { asamUratInput = it },
                            label = { Text("Asam Urat") },
                            suffix = { Text("mg/dL") },
                            placeholder = { Text(if (jk == "L") "Normal: 3.4 - 7.0" else "Normal: 2.4 - 6.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_asam_urat"),
                            singleLine = true
                        )

                        if (asamUrat > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$asamUrat mg/dL",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                HealthBadge(status = statusAsamUrat)
                            }
                        }
                    }
                }
            }

            // Section 5: Skrining Faktor Risiko Perilaku
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "5. Faktor Risiko Perilaku PTM",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PosbinduTealDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = merokok,
                                onCheckedChange = { merokok = it },
                                colors = CheckboxDefaults.colors(checkedColor = PosbinduTealDark)
                            )
                            Text("Merokok Aktif", fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = kurangAktivitas,
                                onCheckedChange = { kurangAktivitas = it },
                                colors = CheckboxDefaults.colors(checkedColor = PosbinduTealDark)
                            )
                            Text("Kurang Aktivitas Fisik (<30 menit/hari)", fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = kurangSayurBuah,
                                onCheckedChange = { kurangSayurBuah = it },
                                colors = CheckboxDefaults.colors(checkedColor = PosbinduTealDark)
                            )
                            Text("Kurang Konsumsi Sayur & Buah", fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = konsumsiAlkohol,
                                onCheckedChange = { konsumsiAlkohol = it },
                                colors = CheckboxDefaults.colors(checkedColor = PosbinduTealDark)
                            )
                            Text("Riwayat Konsumsi Alkohol", fontSize = 13.sp)
                        }
                    }
                }
            }

            // Section 6: Catatan Edukasi & Rujukan Puskesmas
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (rujukPuskesmas) HealthDangerBg.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = if (rujukPuskesmas) HealthDanger else PosbinduTealDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "6. Edukasi & Tindak Lanjut Nakes",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (rujukPuskesmas) HealthDanger else PosbinduTealDark
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Alert Rujukan
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rujukPuskesmas,
                                onCheckedChange = { rujukPuskesmas = it },
                                colors = CheckboxDefaults.colors(checkedColor = HealthDanger)
                            )
                            Text(
                                text = "Rujuk ke Puskesmas (Fasilitas Kesehatan Lanjutan)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (rujukPuskesmas) HealthDanger else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (rujukPuskesmas) {
                            OutlinedTextField(
                                value = alasanRujukan,
                                onValueChange = { alasanRujukan = it },
                                label = { Text("Alasan Rujukan Medis") },
                                placeholder = { Text("Contoh: Hipertensi Derajat 2 / GDS tinggi") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                singleLine = false
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = catatanEdukasi,
                            onValueChange = { catatanEdukasi = it },
                            label = { Text("Catatan Konseling / Edukasi Diet & Gaya Hidup") },
                            placeholder = { Text("Contoh: Edukasi diet rendah garam, batasi gorengan, kontrol rutin bulan depan.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = namaPemeriksa,
                            onValueChange = { namaPemeriksa = it },
                            label = { Text("Nama Petugas / Tenaga Kesehatan Pemeriksa") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // Error display if validation fails
            if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage ?: "",
                        color = HealthDanger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Submit Button
            item {
                Button(
                    onClick = {
                        val warga = selectedWarga
                        if (warga == null) {
                            errorMessage = "Pilih data warga terlebih dahulu"
                            return@Button
                        }
                        if (sistolik <= 0 && gulaDarah <= 0 && beratKg <= 0) {
                            errorMessage = "Isi minimal satu hasil pemeriksaan (Tensi, Gula, atau Berat Badan)"
                            return@Button
                        }

                        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val currentTime = timeFormat.format(Date())
                        val todayStr = viewModel.todayDateStr
                        val bulanStr = todayStr.substring(0, 7)

                        val pemeriksaan = Pemeriksaan(
                            wargaId = warga.id,
                            nik = warga.nik,
                            namaWarga = warga.nama,
                            jenisKelamin = warga.jenisKelamin,
                            usia = warga.usia,
                            tanggal = todayStr,
                            bulanTahun = bulanStr,
                            waktu = currentTime,
                            beratBadan = beratKg,
                            tinggiBadan = tinggiCm,
                            imt = imt,
                            kategoriImt = statusImt.label,
                            lingkarPinggang = lingkarCm,
                            isObesitasSentral = PosbinduStandards.isObesitasSentral(lingkarCm, warga.jenisKelamin),
                            sistolik = sistolik,
                            diastolik = diastolik,
                            kategoriTensi = statusTensi.label,
                            gulaDarah = gulaDarah,
                            jenisGulaDarah = if (jenisGulaPuasa) "Puasa (GDP)" else "Sewaktu (GDS)",
                            kategoriGula = statusGula.label,
                            kolesterol = kolesterol,
                            kategoriKolesterol = statusKolesterol.label,
                            asamUrat = asamUrat,
                            kategoriAsamUrat = statusAsamUrat.label,
                            merokok = merokok,
                            kurangAktivitasFisik = kurangAktivitas,
                            kurangSayurBuah = kurangSayurBuah,
                            konsumsiAlkohol = konsumsiAlkohol,
                            catatanEdukasi = catatanEdukasi,
                            rujukPuskesmas = rujukPuskesmas,
                            alasanRujukan = alasanRujukan,
                            namaPemeriksa = namaPemeriksa.ifBlank { "Tenaga Kesehatan Posbindu" }
                        )

                        viewModel.simpanHasilPemeriksaan(pemeriksaan) { id ->
                            onSaveSuccess(id)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_simpan_pemeriksaan"),
                    colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simpan Hasil Skrining Posbindu",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
