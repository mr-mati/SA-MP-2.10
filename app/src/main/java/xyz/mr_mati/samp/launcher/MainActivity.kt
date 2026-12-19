package xyz.mr_mati.samp.launcher

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ini4j.Wini
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.game.SAMP
import xyz.mr_mati.samp.launcher.config.Config
import xyz.mr_mati.samp.launcher.data.db.ServerEntity
import xyz.mr_mati.samp.launcher.ui.component.CrashReportDialog
import xyz.mr_mati.samp.launcher.ui.component.ServerUpdateSyncDialog
import xyz.mr_mati.samp.launcher.ui.component.UpdateDialog
import xyz.mr_mati.samp.launcher.ui.downloadScreen.DownloadScreen
import xyz.mr_mati.samp.launcher.ui.downloadScreen.DownloadViewModel
import xyz.mr_mati.samp.launcher.ui.launcherScreen.MainLauncherScreen
import xyz.mr_mati.samp.launcher.ui.serversScreen.ServersScreen
import xyz.mr_mati.samp.launcher.ui.serversScreen.ServersViewModel
import xyz.mr_mati.samp.launcher.ui.settingsScreen.SettingsScreen
import xyz.mr_mati.samp.launcher.ui.settingsScreen.SettingsUiEvent
import xyz.mr_mati.samp.launcher.ui.settingsScreen.SettingsViewModel
import xyz.mr_mati.samp.launcher.ui.supportScreen.SupportScreen
import xyz.mr_mati.samp.launcher.ui.theme.*
import xyz.mr_mati.samp.launcher.util.*
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase))
    }

    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var downloadViewModel: DownloadViewModel
    private lateinit var serversViewModel: ServersViewModel

    private var isPermissionsGrantedState by mutableStateOf(false)

        override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        CrashLogManager.init(applicationContext)

        Config.currentContext = this
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                ConfigValidator.validateConfigFiles(this@MainActivity)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            try {
                val updateFile = File(getExternalFilesDir(null), "download/update.apk")
                if (updateFile.exists()) {
                    updateFile.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        settingsViewModel = SettingsViewModel(applicationContext)
        downloadViewModel = DownloadViewModel(applicationContext)
        serversViewModel = ServersViewModel(applicationContext)

        isPermissionsGrantedState = checkLauncherPermissionsGranted()

        handleDeepLinkIntent(intent)

        lifecycleScope.launch(Dispatchers.IO) {
            DataMigrationManager.migrateLegacyDataIfNeeded(applicationContext)
            ModSyncManager.syncMods(applicationContext)
        }

        var isSyncingModsState by mutableStateOf(false)
        var syncProgressState by mutableStateOf(ModSyncProgress())

        this.isSyncingModsStateRef = { isSyncingModsState = it }
        this.syncProgressStateRef = { syncProgressState = it }

        val isMissingDataFromIntent = intent?.getBooleanExtra("MISSING_DATA", false) == true

        setContent {
            LauncherTheme {
                var currentScreen by rememberSaveable { mutableIntStateOf(intent.getIntExtra("TARGET_SCREEN", 0)) } // 0=Home, 1=Servers, 2=Downloads, 3=Settings
                var isOnlineState by remember { mutableStateOf(true) }

                var clientUpdateInfo by remember { mutableStateOf<ClientUpdateInfo?>(null) }
                var dataUpdateInfo by remember { mutableStateOf<DataUpdateInfo?>(null) }
                var showMissingDataDialogState by remember { mutableStateOf(isMissingDataFromIntent) }

                val settingsState = settingsViewModel.uiState
                val downloadState = downloadViewModel.uiState
                val serversList by serversViewModel.allServers.collectAsStateWithLifecycle()
                val pinnedServer by serversViewModel.pinnedServer.collectAsStateWithLifecycle()
                val isServersRefreshing by serversViewModel.isRefreshing.collectAsStateWithLifecycle()

                ServerUpdateSyncDialog(
                    isVisible = isSyncingModsState,
                    progress = syncProgressState
                )

                var pendingCrashReport by remember { mutableStateOf(CrashLogManager.readPendingCrashReport(applicationContext)) }
                var isUploadingCrashReport by remember { mutableStateOf(false) }

                if (pendingCrashReport != null) {
                    CrashReportDialog(
                        crashType = pendingCrashReport?.crashType ?: "Unknown",
                        crashTime = pendingCrashReport?.timestamp ?: "",
                        deviceInfo = pendingCrashReport?.deviceInfo ?: "",
                        isUploading = isUploadingCrashReport,
                        onSendReport = { userDesc ->
                            isUploadingCrashReport = true
                            lifecycleScope.launch {
                                CrashLogManager.uploadCrashReport(
                                    context = applicationContext,
                                    reportType = "crash",
                                    userDetails = userDesc,
                                    stackTraceContent = pendingCrashReport?.stacktrace ?: "",
                                    onResult = { success, msg ->
                                        isUploadingCrashReport = false
                                        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
                                        CrashLogManager.clearPendingCrashReport(applicationContext)
                                        pendingCrashReport = null
                                    }
                                )
                            }
                        },
                        onDismiss = {
                            CrashLogManager.clearPendingCrashReport(applicationContext)
                            pendingCrashReport = null
                        }
                    )
                }

                if (showMissingDataDialogState) {
                    AlertDialog(
                        onDismissRequest = { showMissingDataDialogState = false },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = AccentDanger,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = stringResource(R.string.dialog_missing_data_title),
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite,
                                    fontSize = 16.sp
                                )
                            }
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.dialog_missing_data_desc),
                                color = MegaTextMuted,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showMissingDataDialogState = false
                                    downloadViewModel.checkGameDataPresence()
                                    currentScreen = 2
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(stringResource(R.string.dialog_btn_download), color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showMissingDataDialogState = false }) {
                                Text(stringResource(R.string.dialog_btn_cancel), color = MegaTextWhite)
                            }
                        },
                        containerColor = MegaDarkSurface,
                        titleContentColor = MegaTextWhite,
                        textContentColor = MegaTextMuted,
                        shape = RoundedCornerShape(18.dp)
                    )
                }

                LaunchedEffect(Unit) {
                    val (client, data) = UpdateManager.checkForUpdates()
                    if (UpdateManager.isClientUpdateRequired(applicationContext, client)) {
                        clientUpdateInfo = client
                    } else if (UpdateManager.isDataUpdateRequired(applicationContext, data)) {
                        dataUpdateInfo = data
                    }

                    while (isActive) {
                        isOnlineState = checkInternetAndGoogleConnection(applicationContext)
                        delay(5000)
                    }
                }

                clientUpdateInfo?.let { info ->
                    UpdateDialog(
                        title = if (info.isForced) getString(R.string.update_app_forced_title) else getString(R.string.update_app_available_title),
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = getString(R.string.update_app_download_btn),
                        secondaryButtonText = if (info.isForced) null else getString(R.string.update_app_later_btn),
                        supportButtonText = getString(R.string.update_app_support_btn),
                        onPrimaryClick = {
                            if (!info.downloadUrl.isNullOrBlank()) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                applicationContext.startActivity(intent)
                            } else {
                                Toast.makeText(applicationContext, getString(R.string.update_app_no_link), Toast.LENGTH_LONG).show()
                            }
                        },
                        onSecondaryClick = {
                            clientUpdateInfo = null
                            lifecycleScope.launch(Dispatchers.IO) {
                                val (_, data) = UpdateManager.checkForUpdates()
                                if (UpdateManager.isDataUpdateRequired(applicationContext, data)) {
                                    withContext(Dispatchers.Main) {
                                        dataUpdateInfo = data
                                    }
                                }
                            }
                        },
                        onSupportClick = {
                            openTelegramSupport("mr_mati")
                        },
                        onDismissRequest = {
                            if (!info.isForced) {
                                clientUpdateInfo = null
                            }
                        }
                    )
                }

                dataUpdateInfo?.let { info ->
                    UpdateDialog(
                        title = if (info.isForced) getString(R.string.update_data_forced_title) else getString(R.string.update_data_available_title),
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = getString(R.string.dialog_btn_download),
                        secondaryButtonText = if (info.isForced) null else getString(R.string.update_app_later_btn),
                        supportButtonText = getString(R.string.update_app_support_btn),
                        onPrimaryClick = {
                            if (!info.downloadUrl.isNullOrBlank()) {
                                dataUpdateInfo = null
                                currentScreen = 2
                                downloadViewModel.startDownloadGameData(info.downloadUrl, info.latestVersion)
                            } else {
                                Toast.makeText(applicationContext, getString(R.string.update_app_no_link), Toast.LENGTH_LONG).show()
                            }
                        },
                        onSecondaryClick = {
                            dataUpdateInfo = null
                        },
                        onSupportClick = {
                            openTelegramSupport("mr_mati")
                        },
                        onDismissRequest = {
                            if (!info.isForced) {
                                dataUpdateInfo = null
                            }
                        }
                    )
                }

                val currentLang = settingsState.selectedLanguage
                val isRtl = currentLang == "fa" || currentLang == "ar" || currentLang == "prs"
                val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

                val localizedContext = remember(currentLang) {
                    LanguageManager.applyLanguage(this@MainActivity, currentLang)
                }

                CompositionLocalProvider(
                    LocalLayoutDirection provides layoutDirection,
                    androidx.compose.ui.platform.LocalContext provides localizedContext
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MegaDarkBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 70.dp)
                        ) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        (slideInHorizontally(
                                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                                            initialOffsetX = { -it }
                                        ) + fadeIn(animationSpec = tween(280)))
                                            .togetherWith(slideOutHorizontally(
                                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                                targetOffsetX = { it / 3 }
                                            ) + fadeOut(animationSpec = tween(220)))
                                    } else {
                                        (slideInHorizontally(
                                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                                            initialOffsetX = { it }
                                        ) + fadeIn(animationSpec = tween(280)))
                                            .togetherWith(slideOutHorizontally(
                                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                                targetOffsetX = { -it / 3 }
                                            ) + fadeOut(animationSpec = tween(220)))
                                    }
                                },
                                label = "screenTransition"
                            ) { targetScreen ->
                                when (targetScreen) {
                                    0 -> MainLauncherScreen(
                                        nickname = settingsState.nickname,
                                        pinnedServer = pinnedServer,
                                        allServers = serversList,
                                        onNicknameChange = { newNick ->
                                            settingsViewModel.onEvent(SettingsUiEvent.ChangeNickname(newNick))
                                        },
                                        onJoinServer = { targetServer ->
                                            launchGameForServer(targetServer, settingsState.nickname)
                                        },
                                        onPinServerToggle = { serverId, isPinned ->
                                            serversViewModel.setPinned(serverId, isPinned)
                                        },
                                        onNavigateToServers = { currentScreen = 1 },
                                        onNavigateToSettings = { currentScreen = 3 },
                                        onNavigateToDownloads = {
                                            downloadViewModel.checkGameDataPresence()
                                            currentScreen = 2
                                        },
                                        onNavigateToSupport = { openTelegramSupport("mr_mati") },
                                        isOnline = isOnlineState
                                    )

                                    1 -> ServersScreen(
                                        serversList = serversList,
                                        pinnedServer = pinnedServer,
                                        isRefreshing = isServersRefreshing,
                                        onRefresh = { serversViewModel.refreshServersFromBackend() },
                                        onAddServer = { name, ip, port, password ->
                                            serversViewModel.addServer(name, ip, port, password)
                                        },
                                        onUpdateServer = { id, name, ip, port, password ->
                                            serversViewModel.updateServer(id, name, ip, port, password)
                                        },
                                        onDeleteServer = { server ->
                                            serversViewModel.deleteServer(server)
                                        },
                                        onPinServerToggle = { serverId, isPinned ->
                                            serversViewModel.setPinned(serverId, isPinned)
                                        },
                                        onJoinServer = { server ->
                                            launchGameForServer(server, settingsState.nickname)
                                        }
                                    )

                                    2 -> DownloadScreen(
                                        state = downloadState,
                                        onCheckUpdateClicked = { downloadViewModel.checkForLauncherUpdates() },
                                        onStartDataDownloadClicked = { downloadViewModel.startDownloadGameData() },
                                        onPauseDownloadClicked = { downloadViewModel.pauseDownload() },
                                        onResumeDownloadClicked = { downloadViewModel.resumeDownload() },
                                        onResumeExtractionClicked = { downloadViewModel.resumeExtraction() },
                                        onDeleteDataClicked = { downloadViewModel.deleteGameData() },
                                        onCancelDownloadClicked = { downloadViewModel.cancelDownload() },
                                        onBack = { currentScreen = 0 }
                                    )

                                    3 -> SettingsScreen(
                                        state = settingsState,
                                        onEvent = { event -> settingsViewModel.onEvent(event) },
                                        onBack = { currentScreen = 0 }
                                    )
                                }
                            }
                        }



                        GlassmorphicBottomBar(
                            selectedIndex = currentScreen,
                            onTabSelected = { index ->
                                if (index == 2) {
                                    downloadViewModel.checkGameDataPresence()
                                }
                                currentScreen = index
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        }
    }

    private fun launchGameForServer(
        server: ServerEntity,
        nickname: String,
        antiCheatSetter: ((xyz.mr_mati.samp.launcher.security.AntiCheatResult?) -> Unit)? = null
    ) {
        if (isPermissionsGrantedState) {
            serversViewModel.prepareAndApplyServerConfig(server, nickname)

            val isBusy = downloadViewModel.uiState.isDownloading || downloadViewModel.uiState.isExtracting
            lifecycleScope.launch(Dispatchers.IO) {
                val acResult = xyz.mr_mati.samp.launcher.security.AntiCheatValidator.verifyGameData(applicationContext)
                withContext(Dispatchers.Main) {
                    if (acResult is xyz.mr_mati.samp.launcher.security.AntiCheatResult.Blocked) {
                        antiCheatSetter?.invoke(acResult)
                        return@withContext
                    }
                    val isDataValid = isGameDataValidAsync()
                    if (isDataValid && !isBusy) {
                        startGame()
                    } else {
                        downloadViewModel.checkGameDataPresence()
                        Toast.makeText(applicationContext, getString(R.string.toast_download_required), Toast.LENGTH_LONG).show()
                    }
                }
            }
        } else {
            requestLauncherPermissions()
        }
    }

    private suspend fun isGameDataValidAsync(): Boolean = withContext(Dispatchers.IO) {
        val candidatePaths = listOfNotNull(
            getExternalFilesDir(null),
            File(filesDir, "")
        )
        GameDataChecker.isAnyGameDataValid(candidatePaths)
    }

    override fun onResume() {
        super.onResume()
        isPermissionsGrantedState = checkLauncherPermissionsGranted()
    }

    private suspend fun checkInternetAndGoogleConnection(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val activeNetwork = cm.activeNetwork ?: return@withContext false
                    val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return@withContext false
                    if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        return@withContext false
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val activeNetworkInfo = cm.activeNetworkInfo
                    @Suppress("DEPRECATION")
                    if (activeNetworkInfo == null || !activeNetworkInfo.isConnected) {
                        return@withContext false
                    }
                }
            } else {
                return@withContext false
            }

            val url = URL("https://clients3.google.com/generate_204")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 2500
            connection.readTimeout = 2500
            connection.useCaches = false
            connection.connect()
            val responseCode = connection.responseCode
            connection.disconnect()
            return@withContext (responseCode == 204 || responseCode == 200)
        } catch (e: Exception) {
            return@withContext false
        }
    }

    private fun checkLauncherPermissionsGranted(): Boolean = true

    private fun requestLauncherPermissions() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.RECORD_AUDIO),
                    1001
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        isPermissionsGrantedState = checkLauncherPermissionsGranted()
    }

    private var isSyncingModsStateRef: ((Boolean) -> Unit)? = null
    private var syncProgressStateRef: ((ModSyncProgress) -> Unit)? = null

    private fun openTelegramSupport(username: String = "mr_mati") {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/$username"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(applicationContext, getString(R.string.toast_support_tg, username), Toast.LENGTH_LONG).show()
        }
    }

    private fun startGame() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    isSyncingModsStateRef?.invoke(true)
                    syncProgressStateRef?.invoke(ModSyncProgress(statusText = getString(R.string.toast_checking_server_update)))
                }

                ModSyncManager.syncMods(applicationContext) { progress ->
                    runOnUiThread {
                        syncProgressStateRef?.invoke(progress)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                withContext(Dispatchers.Main) {
                    isSyncingModsStateRef?.invoke(false)
                }
            }

            try {
                val nick = settingsViewModel.uiState.nickname
                val targetFiles = listOfNotNull(
                    getExternalFilesDir(null)?.let { File(it, "SAMP/settings.ini") },
                    File(filesDir, "SAMP/settings.ini")
                )

                for (file in targetFiles) {
                    try {
                        file.parentFile?.let {
                            if (!it.exists()) it.mkdirs()
                        }
                        if (!file.exists()) {
                            file.createNewFile()
                        }
                        val wini = Wini(file)
                        wini.put("client", "version", Config.CLIENT_VERSION_NAME)
                        if (nick.isNotBlank()) {
                            wini.put("client", "name", nick)
                        }
                        wini.store()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                withContext(Dispatchers.Main) {
                    val sampIntent = Intent(this@MainActivity, SAMP::class.java)
                    startActivity(sampIntent)
                    finish()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, getString(R.string.toast_game_launch_error, e.message ?: ""), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        try {
            var ip = ""
            var port = 7777
            var name = ""
            var password = ""

            if (uri.scheme == "samp") {
                val host = uri.host ?: uri.schemeSpecificPart.trimStart('/')
                if (host.contains(":")) {
                    val parts = host.split(":")
                    ip = parts[0]
                    port = parts.getOrNull(1)?.toIntOrNull() ?: 7777
                } else {
                    ip = host
                }
                name = uri.getQueryParameter("name") ?: uri.getQueryParameter("title") ?: ip
                password = uri.getQueryParameter("password") ?: ""
            } else if (uri.scheme == "http" || uri.scheme == "https") {
                ip = uri.getQueryParameter("ip") ?: uri.getQueryParameter("host") ?: ""
                port = uri.getQueryParameter("port")?.toIntOrNull() ?: 7777
                name = uri.getQueryParameter("name") ?: uri.getQueryParameter("title") ?: ip
                password = uri.getQueryParameter("password") ?: ""
            }

            if (ip.isNotBlank()) {
                val finalName = if (name.isBlank()) ip else name
                val finalPort = port
                val finalPass = password
                lifecycleScope.launch {
                    serversViewModel.addServer(finalName, ip, finalPort, finalPass)
                    Toast.makeText(applicationContext, getString(R.string.toast_server_added, finalName), Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

@Composable
fun GlassmorphicBottomBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(64.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = MegaGreenPrimary),
        shape = RoundedCornerShape(24.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaGreenPrimary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                title = stringResource(R.string.nav_home),
                icon = Icons.Default.Home,
                isSelected = selectedIndex == 0,
                onClick = { onTabSelected(0) }
            )

            BottomNavItem(
                title = stringResource(R.string.nav_servers),
                icon = Icons.Default.Dns,
                isSelected = selectedIndex == 1,
                onClick = { onTabSelected(1) }
            )

            BottomNavItem(
                title = stringResource(R.string.nav_downloads),
                icon = Icons.Default.Download,
                isSelected = selectedIndex == 2,
                onClick = { onTabSelected(2) }
            )

            BottomNavItem(
                title = stringResource(R.string.nav_settings),
                icon = Icons.Default.Settings,
                isSelected = selectedIndex == 3,
                onClick = { onTabSelected(3) }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) MegaGreenLightBg else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) MegaGreenDark else MegaTextMuted,
                modifier = Modifier.size(20.dp)
            )

            if (isSelected) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaGreenDark
                )
            }
        }
    }
}
