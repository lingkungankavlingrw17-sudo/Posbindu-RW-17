package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Pemeriksaan
import com.example.ui.components.DetailPemeriksaanDialog
import com.example.ui.components.KaderProfileDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.screens.AbsensiScreen
import com.example.ui.screens.GoogleSignInScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InputPemeriksaanScreen
import com.example.ui.screens.LaporanBulananScreen
import com.example.ui.screens.LoginKaderScreen
import com.example.ui.screens.WargaListScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PosbinduTealDark
import com.example.ui.viewmodel.PosbinduViewModel
import com.google.firebase.auth.FirebaseAuth

enum class Screen(val title: String, val icon: ImageVector, val tag: String) {
    HOME("Beranda", Icons.Default.Home, "nav_home"),
    ABSENSI("Skrining", Icons.Default.FactCheck, "nav_skrining"),
    WARGA("Warga", Icons.Default.Groups, "nav_warga"),
    LAPORAN("Laporan", Icons.Default.Assessment, "nav_laporan"),
    INPUT_SKRINING("Input Skrining", Icons.Default.FactCheck, "nav_input")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PosbinduApp()
            }
        }
    }
}

@Composable
fun PosbinduApp(viewModel: PosbinduViewModel = viewModel()) {
    val activeKader by viewModel.activeKader.collectAsState()
    val allKader by viewModel.allKaderList.collectAsState()

    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var inputTargetWargaId by remember { mutableStateOf<Long?>(null) }
    var inputTargetNik by remember { mutableStateOf<String?>(null) }

    var showScannerDialog by remember { mutableStateOf(false) }
    var showKaderProfileDialog by remember { mutableStateOf(false) }
    var detailPemeriksaanToShow by remember { mutableStateOf<Pemeriksaan?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val userMessage by viewModel.userMessage.collectAsState()
    val wargaList by viewModel.wargaList.collectAsState()

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    // Modal QR Scanner
    if (showScannerDialog) {
        QrScannerDialog(
            wargaList = wargaList,
            onDismiss = { showScannerDialog = false },
            onQrScanned = { payload ->
                viewModel.prosesAbsensiQr(payload) { success, _ ->
                    if (success) {
                        currentScreen = Screen.ABSENSI
                    }
                }
            }
        )
    }

    // Modal Profile & Switch Kader
    if (showKaderProfileDialog && activeKader != null) {
        KaderProfileDialog(
            activeKader = activeKader!!,
            allKader = allKader,
            onDismiss = { showKaderProfileDialog = false },
            onSwitchKader = { newKader ->
                viewModel.loginWithKader(newKader)
            },
            onLogout = {
                viewModel.logout()
            },
            onHapusKader = { kader ->
                viewModel.hapusKader(kader)
            },
            onSignOutGoogle = {
                com.example.util.GoogleAuthHelper.signOut()
                viewModel.logout()
            }
        )
    }

    // Modal Detail Pemeriksaan
    detailPemeriksaanToShow?.let { pemeriksaan ->
        DetailPemeriksaanDialog(
            pemeriksaan = pemeriksaan,
            onDismiss = { detailPemeriksaanToShow = null },
            onHapus = { pem ->
                viewModel.hapusPemeriksaan(pem)
            }
        )
    }

    val auth = remember { FirebaseAuth.getInstance() }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { fbAuth ->
            currentUser = fbAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    // Google Sign-In Gate for multi-device cloud sync
    if (currentUser == null) {
        GoogleSignInScreen(
            onSignInSuccess = {
                currentUser = auth.currentUser
                viewModel.refreshCloudSync()
            }
        )
        return
    }

    // If no cadre is logged in, show Login Screen
    if (activeKader == null) {
        LoginKaderScreen(
            viewModel = viewModel,
            onLoginSuccess = {
                currentScreen = Screen.HOME
            }
        )
        return
    }

    // BackHandler for secondary screens
    if (currentScreen != Screen.HOME) {
        BackHandler {
            currentScreen = Screen.HOME
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentScreen != Screen.INPUT_SKRINING) {
                NavigationBar {
                    listOf(Screen.HOME, Screen.ABSENSI, Screen.WARGA, Screen.LAPORAN).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PosbinduTealDark,
                                indicatorColor = PosbinduTealDark.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag(screen.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateToScan = { showScannerDialog = true },
                    onNavigateToAbsensi = { currentScreen = Screen.ABSENSI },
                    onNavigateToInputSkrining = { wargaId, nik ->
                        inputTargetWargaId = wargaId
                        inputTargetNik = nik
                        currentScreen = Screen.INPUT_SKRINING
                    },
                    onNavigateToWarga = { currentScreen = Screen.WARGA },
                    onNavigateToLaporan = { currentScreen = Screen.LAPORAN },
                    onOpenKaderProfile = { showKaderProfileDialog = true }
                )

                Screen.ABSENSI -> AbsensiScreen(
                    viewModel = viewModel,
                    onNavigateToInputSkrining = { wargaId, nik ->
                        inputTargetWargaId = wargaId
                        inputTargetNik = nik
                        currentScreen = Screen.INPUT_SKRINING
                    },
                    onLihatHasilPemeriksaan = { pemId ->
                        val matched = viewModel.allPemeriksaan.value.find { it.id == pemId }
                        if (matched != null) {
                            detailPemeriksaanToShow = matched
                        }
                    }
                )

                Screen.WARGA -> WargaListScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = Screen.HOME },
                    onInputSkrining = { wargaId, nik ->
                        inputTargetWargaId = wargaId
                        inputTargetNik = nik
                        currentScreen = Screen.INPUT_SKRINING
                    }
                )

                Screen.LAPORAN -> LaporanBulananScreen(
                    viewModel = viewModel,
                    onBack = { currentScreen = Screen.HOME },
                    onLihatDetailPemeriksaan = { pemId ->
                        val matched = viewModel.allPemeriksaan.value.find { it.id == pemId }
                        if (matched != null) {
                            detailPemeriksaanToShow = matched
                        }
                    }
                )

                Screen.INPUT_SKRINING -> InputPemeriksaanScreen(
                    viewModel = viewModel,
                    initialWargaId = inputTargetWargaId,
                    initialNik = inputTargetNik,
                    onBack = { currentScreen = Screen.ABSENSI },
                    onSaveSuccess = {
                        currentScreen = Screen.ABSENSI
                    }
                )
            }
        }
    }
}
