package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.Kader
import com.example.ui.theme.HealthDanger
import com.example.ui.theme.HealthNormal
import com.example.ui.theme.PosbinduCyan
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.theme.PosbinduTealLight
import com.example.ui.viewmodel.PosbinduViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginKaderScreen(
    viewModel: PosbinduViewModel,
    onLoginSuccess: () -> Unit
) {
    val allKader by viewModel.allKaderList.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()

    var usernameInput by remember { mutableStateOf("bidan") }
    var passwordInput by remember { mutableStateOf("123") }
    var passwordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var kaderToDelete by remember { mutableStateOf<com.example.data.model.Kader?>(null) }

    if (kaderToDelete != null) {
        val target = kaderToDelete!!
        AlertDialog(
            onDismissRequest = { kaderToDelete = null },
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
                    text = "Hapus Akun Kader?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus akun login kader berikut?",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Nama: ${target.nama}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "• Username: ${target.username}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "• Peran: ${target.peran}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Akun ini akan dihapus permanen dari sistem login.",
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
                        kaderToDelete = null
                        viewModel.hapusKader(toDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthDanger),
                    modifier = Modifier.testTag("confirm_hapus_kader_${target.username}")
                ) {
                    Text("Ya, Hapus Akun", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { kaderToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showRegisterDialog) {
        DaftarKaderDialog(
            onDismiss = { showRegisterDialog = false },
            onSave = { newKader ->
                viewModel.daftarKader(newKader) { success, msg ->
                    if (success) {
                        showRegisterDialog = false
                        onLoginSuccess()
                    } else {
                        errorMessage = msg
                    }
                }
            }
        )
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshData() },
        state = pullToRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("pull_refresh_login_kader"),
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PosbinduTealDark, Color(0xFF0A4F4F))
                        )
                    )
                    .padding(top = 40.dp, bottom = 30.dp, start = 24.dp, end = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_rw17),
                            contentDescription = "Logo RW 17",
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "POSBINDU RW 17",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )

                    Text(
                        text = "Rukun · Damai · Sejahtera",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFA5E3E7)
                    )

                    Text(
                        text = "Portal Akses Petugas & Kader Kesehatan",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val cloudEmail = remember { com.example.util.GoogleAuthHelper.getCurrentUserEmail() ?: com.example.util.GoogleAuthHelper.OFFICIAL_CLOUD_EMAIL }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(Color(0xFF00E676), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cloud: $cloudEmail",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Form Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(top = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Login Kader Posbindu",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PosbinduTealDark
                    )
                    Text(
                        text = "Masukkan kredensial akun kader untuk memulai sesi",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = {
                            usernameInput = it
                            errorMessage = null
                        },
                        label = { Text("Username") },
                        placeholder = { Text("bidan / kader1 / kader2") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_login_username"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            errorMessage = null
                        },
                        label = { Text("Password / PIN") },
                        placeholder = { Text("Default: 123") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Lihat Password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_login_password"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = HealthDanger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (usernameInput.isBlank()) {
                                errorMessage = "Username tidak boleh kosong"
                                return@Button
                            }
                            viewModel.login(usernameInput, passwordInput) { success, msg ->
                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    errorMessage = msg
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_submit_login"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Masuk ke Sistem", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showRegisterDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("btn_daftar_kader_dialog"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Daftar Akun Kader Baru", fontSize = 13.sp)
                    }
                }
            }
        }

        // Quick 1-Tap Kader Switchers
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 20.dp)
            ) {
                Text(
                    text = "Akses Cepat (1-Ketukan Demo):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pilih petugas untuk langsung masuk tanpa mengetik:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        val displayKaderList = if (allKader.isNotEmpty()) allKader else listOf(
            Kader(
                id = 1,
                username = "bidan",
                password = "123",
                nama = "Bidan Siti Rahayu, S.Tr.Keb",
                peran = "Bidan Desa / Penanggung Jawab PTM"
            ),
            Kader(
                id = 2,
                username = "kader1",
                password = "123",
                nama = "Ibu Sri Wahyuni",
                peran = "Kader Meja 1 (Pendaftaran & Absensi)"
            ),
            Kader(
                id = 3,
                username = "kader2",
                password = "123",
                nama = "Ibu Ratna Dewi",
                peran = "Kader Meja 4 (Pemeriksaan Darah & Tensi)"
            )
        )

        items(displayKaderList) { kader ->
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 4.dp)
                    .clickable {
                        viewModel.loginWithKader(kader)
                        onLoginSuccess()
                    }
                    .testTag("quick_kader_${kader.username}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PosbinduTealLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = PosbinduTealDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = kader.nama,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${kader.peran} • ${kader.namaPosbindu}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Masuk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PosbinduTealDark
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { kaderToDelete = kader },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("btn_hapus_quick_kader_${kader.username}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Akun ${kader.nama}",
                                tint = HealthDanger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarKaderDialog(
    onDismiss: () -> Unit,
    onSave: (Kader) -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("123") }
    var selectedPeran by remember { mutableStateOf("Kader Meja 1 (Pendaftaran & Absensi)") }
    var namaPosbindu by remember { mutableStateOf("Posbindu RW 17 Panmas") }
    var noHp by remember { mutableStateOf("") }

    var peranDropdownExpanded by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    val daftarPeran = listOf(
        "Bidan Desa / Penanggung Jawab PTM",
        "Kader Meja 1 (Pendaftaran & Absensi)",
        "Kader Meja 2 (Wawancara Faktor Risiko)",
        "Kader Meja 3 (Pengukuran Antropometri)",
        "Kader Meja 4 (Pemeriksaan Darah & Tensi)",
        "Kader Meja 5 (Konseling & Edukasi)"
    )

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
                        Text(
                            text = "Pendaftaran Kader Baru",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PosbinduTealDark
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap Petugas / Kader") },
                        placeholder = { Text("Contoh: Ibu Siti Aminah") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_nama_kader"),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.filter { c -> c.isLetterOrDigit() }.lowercase() },
                        label = { Text("Username Login") },
                        placeholder = { Text("Contoh: sitiaminah") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_username_kader"),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password / PIN") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    ExposedDropdownMenuBox(
                        expanded = peranDropdownExpanded,
                        onExpandedChange = { peranDropdownExpanded = !peranDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPeran,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = peranDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            label = { Text("Peran / Tugas di Posbindu") }
                        )

                        ExposedDropdownMenu(
                            expanded = peranDropdownExpanded,
                            onDismissRequest = { peranDropdownExpanded = false }
                        ) {
                            daftarPeran.forEach { peran ->
                                DropdownMenuItem(
                                    text = { Text(peran, fontSize = 12.sp) },
                                    onClick = {
                                        selectedPeran = peran
                                        peranDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = namaPosbindu,
                        onValueChange = { namaPosbindu = it },
                        label = { Text("Nama Posbindu") },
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

                if (err != null) {
                    item {
                        Text(text = err ?: "", color = HealthDanger, fontSize = 12.sp)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            if (nama.isBlank()) {
                                err = "Nama kader wajib diisi"
                                return@Button
                            }
                            if (username.isBlank()) {
                                err = "Username wajib diisi"
                                return@Button
                            }
                            val k = Kader(
                                username = username.trim(),
                                password = password.trim(),
                                nama = nama.trim(),
                                peran = selectedPeran,
                                namaPosbindu = namaPosbindu.trim(),
                                noHp = noHp.trim()
                            )
                            onSave(k)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PosbinduTealDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_simpan_daftar_kader")
                    ) {
                        Text("Daftar & Langsung Masuk", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
