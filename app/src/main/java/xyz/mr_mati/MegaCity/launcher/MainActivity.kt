package xyz.mr_mati.MegaCity.launcher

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ini4j.Wini
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.game.SAMP
import xyz.mr_mati.MegaCity.launcher.config.Config
import xyz.mr_mati.MegaCity.launcher.ui.component.ServerUpdateSyncDialog
import xyz.mr_mati.MegaCity.launcher.ui.downloadScreen.DownloadScreen
import xyz.mr_mati.MegaCity.launcher.ui.downloadScreen.DownloadViewModel
import xyz.mr_mati.MegaCity.launcher.ui.launcherScreen.MainLauncherScreen
import xyz.mr_mati.MegaCity.launcher.ui.settingsScreen.SettingsScreen
import xyz.mr_mati.MegaCity.launcher.ui.settingsScreen.SettingsUiEvent
import xyz.mr_mati.MegaCity.launcher.ui.settingsScreen.SettingsViewModel
import xyz.mr_mati.MegaCity.launcher.ui.supportScreen.SupportScreen
import xyz.mr_mati.MegaCity.launcher.ui.theme.AccentDanger
import xyz.mr_mati.MegaCity.launcher.ui.theme.LauncherTheme
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaDarkSurface
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaGreenPrimary
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaTextMuted
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaTextWhite
import xyz.mr_mati.MegaCity.launcher.util.ConfigValidator
import xyz.mr_mati.MegaCity.launcher.util.DataMigrationManager
import xyz.mr_mati.MegaCity.launcher.util.ModSyncManager
import xyz.mr_mati.MegaCity.launcher.util.ModSyncProgress
import xyz.mr_mati.MegaCity.launcher.util.SAMPServerInfo
import xyz.mr_mati.MegaCity.launcher.util.UpdateManager
import xyz.mr_mati.MegaCity.launcher.util.ClientUpdateInfo
import xyz.mr_mati.MegaCity.launcher.util.DataUpdateInfo
import xyz.mr_mati.MegaCity.launcher.ui.component.UpdateDialog
import xyz.mr_mati.MegaCity.launcher.util.GameDataChecker
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var downloadViewModel: DownloadViewModel

    private var isPermissionsGrantedState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge support for transparent status and navigation bars
        enableEdgeToEdge()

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

        isPermissionsGrantedState = checkLauncherPermissionsGranted()

        // Background automatic data migration & custom mods sync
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
                var currentScreen by remember { mutableIntStateOf(0) } // 0=Home, 1=Settings, 2=Downloads, 3=Support
                var isOnlineState by remember { mutableStateOf(true) }

                var clientUpdateInfo by remember { mutableStateOf<ClientUpdateInfo?>(null) }
                var dataUpdateInfo by remember { mutableStateOf<DataUpdateInfo?>(null) }
                var showMissingDataDialogState by remember { mutableStateOf(isMissingDataFromIntent) }

                val settingsState = settingsViewModel.uiState
                val downloadState = downloadViewModel.uiState

                ServerUpdateSyncDialog(
                    isVisible = isSyncingModsState,
                    progress = syncProgressState
                )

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
                                    currentScreen = 2 // Navigate to Downloads screen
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

                // Periodically check active internet connection and check launcher/data updates
                LaunchedEffect(Unit) {
                    val (client, data) = UpdateManager.checkForUpdates()
                    // Phase A: Evaluate Client Launcher Update FIRST
                    if (UpdateManager.isClientUpdateRequired(applicationContext, client)) {
                        clientUpdateInfo = client
                    }
                    // Phase A: Evaluate Game Data Update SECOND (if Client update is not required)
                    else if (UpdateManager.isDataUpdateRequired(applicationContext, data)) {
                        dataUpdateInfo = data
                    }

                    while (isActive) {
                        isOnlineState = checkInternetAndGoogleConnection(applicationContext)
                        delay(5000)
                    }
                }

                clientUpdateInfo?.let { info ->
                    UpdateDialog(
                        title = if (info.isForced) "بروزرسانی اجباری برنامه" else "نسخه جدید برنامه موجود است",
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = "دانلود بروزرسانی",
                        secondaryButtonText = if (info.isForced) null else "بعداً / شروع بازی",
                        supportButtonText = "پشتیبانی کلاینت",
                        onPrimaryClick = {
                            if (!info.downloadUrl.isNullOrBlank()) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                applicationContext.startActivity(intent)
                            } else {
                                Toast.makeText(applicationContext, "لینک دانلود هنوز در سرور قرار داده نشده است.", Toast.LENGTH_LONG).show()
                            }
                        },
                        onSecondaryClick = {
                            clientUpdateInfo = null
                            // Phase A Rule 4: Proceed to check Game Data Update (Phase C) after optional client update skipped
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
                        title = if (info.isForced) "بروزرسانی اجباری دیتای بازی" else "بروزرسانی دیتای بازی موجود است",
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = "دانلود دیتای بازی",
                        secondaryButtonText = if (info.isForced) null else "رد کردن و شروع بازی",
                        supportButtonText = "پشتیبانی کلاینت",
                        onPrimaryClick = {
                            if (!info.downloadUrl.isNullOrBlank()) {
                                dataUpdateInfo = null
                                currentScreen = 2 // Navigate to Downloads screen
                                downloadViewModel.startDownloadGameData(info.downloadUrl, info.latestVersion)
                            } else {
                                Toast.makeText(applicationContext, "لینک دانلود دیتای بازی در سرور قرار داده نشده است.", Toast.LENGTH_LONG).show()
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

                when (currentScreen) {
                    0 -> MainLauncherScreen(
                        nickname = settingsState.nickname,
                        onNicknameChange = { newNick ->
                            settingsViewModel.onEvent(SettingsUiEvent.ChangeNickname(newNick))
                        },
                        onPlayClicked = {
                            if (clientUpdateInfo?.isForced == true) {
                                Toast.makeText(applicationContext, "برای ورود به بازی، ابتدا باید برنامه را بروزرسانی کنید.", Toast.LENGTH_LONG).show()
                                return@MainLauncherScreen
                            }
                            if (dataUpdateInfo?.isForced == true) {
                                Toast.makeText(applicationContext, "برای ورود به بازی، ابتدا باید دیتای بازی را دانلود کنید.", Toast.LENGTH_LONG).show()
                                return@MainLauncherScreen
                            }

                            val isBusy = downloadState.isDownloading || downloadState.isExtracting
                            lifecycleScope.launch(Dispatchers.IO) {
                                val isDataValid = isGameDataValidAsync()
                                withContext(Dispatchers.Main) {
                                    if (isDataValid && !isBusy) {
                                        startGame()
                                    } else {
                                        downloadViewModel.checkGameDataPresence()
                                        currentScreen = 2 // Navigate to Downloads screen
                                    }
                                }
                            }
                        },
                        onNavigateToSettings = { currentScreen = 1 },
                        onNavigateToDownloads = {
                            downloadViewModel.checkGameDataPresence()
                            currentScreen = 2
                        },
                        onNavigateToSupport = { currentScreen = 3 },
                        onRequestPermissions = { requestLauncherPermissions() },
                        isPermissionsGranted = isPermissionsGrantedState,
                        isOnline = isOnlineState
                    )

                    1 -> SettingsScreen(
                        state = settingsState,
                        onEvent = { event -> settingsViewModel.onEvent(event) },
                        onBack = { currentScreen = 0 }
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

                    3 -> SupportScreen()
                }
            }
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

            // Active HTTP GET request to Google's 204 endpoint to verify real internet access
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

    private fun checkLauncherPermissionsGranted(): Boolean {
        // Scoped Storage (Android/data/xyz.mr_mati.MegaCity/files/) requires 0 storage permissions.
        return true
    }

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
            Toast.makeText(applicationContext, "پشتیبانی: t.me/$username", Toast.LENGTH_LONG).show()
        }
    }

    private fun startGame() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    isSyncingModsStateRef?.invoke(true)
                    syncProgressStateRef?.invoke(ModSyncProgress(statusText = "در حال بررسی بروزرسانی سرور..."))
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
                    Toast.makeText(this@MainActivity, "خطا در اجرای بازی: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    companion object {
        @JvmField
        var mServersList: ArrayList<SAMPServerInfo> = ArrayList()

        @JvmField
        var mFavoriteServersList: ArrayList<SAMPServerInfo> = ArrayList()

        @JvmStatic
        fun hideKeyboard(activity: Activity?) {
            if (activity == null) return
            val inputManager = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            val currentFocusedView = activity.currentFocus
            if (currentFocusedView != null) {
                inputManager?.hideSoftInputFromWindow(currentFocusedView.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
        }
    }

    fun getServerList(): ArrayList<SAMPServerInfo> = mServersList

    fun getFavoriteServerList(): ArrayList<SAMPServerInfo> = mFavoriteServersList

    fun refreshFavoriteServers() {}
}
