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
import android.os.Environment
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ini4j.Wini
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
import xyz.mr_mati.MegaCity.launcher.ui.theme.LauncherTheme
import xyz.mr_mati.MegaCity.launcher.util.ConfigValidator
import xyz.mr_mati.MegaCity.launcher.util.DataMigrationManager
import xyz.mr_mati.MegaCity.launcher.util.ModSyncManager
import xyz.mr_mati.MegaCity.launcher.util.ModSyncProgress
import xyz.mr_mati.MegaCity.launcher.util.SAMPServerInfo
import xyz.mr_mati.MegaCity.launcher.util.UpdateManager
import xyz.mr_mati.MegaCity.launcher.util.ClientUpdateInfo
import xyz.mr_mati.MegaCity.launcher.util.DataUpdateInfo
import xyz.mr_mati.MegaCity.launcher.ui.component.UpdateDialog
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
        try {
            ConfigValidator.validateConfigFiles(this)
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

        setContent {
            LauncherTheme {
                var currentScreen by remember { mutableIntStateOf(0) } // 0=Home, 1=Settings, 2=Downloads, 3=Support
                var isOnlineState by remember { mutableStateOf(true) }

                var clientUpdateInfo by remember { mutableStateOf<ClientUpdateInfo?>(null) }
                var dataUpdateInfo by remember { mutableStateOf<DataUpdateInfo?>(null) }

                val settingsState = settingsViewModel.uiState
                val downloadState = downloadViewModel.uiState

                ServerUpdateSyncDialog(
                    isVisible = isSyncingModsState,
                    progress = syncProgressState
                )

                // Periodically check active internet connection and Google server reachability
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
                        title = if (info.isForced) "بروزرسانی اجباری برنامه" else "نسخه جدید برنامه موجود است",
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = "دانلود بروزرسانی",
                        secondaryButtonText = "بعداً / شروع بازی",
                        onPrimaryClick = {
                            if (!info.downloadUrl.isNullOrEmpty()) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                applicationContext.startActivity(intent)
                            }
                        },
                        onSecondaryClick = {
                            clientUpdateInfo = null
                            // After skipping client update, check data update
                            lifecycleScope.launch(Dispatchers.IO) {
                                val (_, data) = UpdateManager.checkForUpdates()
                                if (UpdateManager.isDataUpdateRequired(applicationContext, data)) {
                                    withContext(Dispatchers.Main) {
                                        dataUpdateInfo = data
                                    }
                                }
                            }
                        },
                        onDismissRequest = {
                            clientUpdateInfo = null
                        }
                    )
                }

                dataUpdateInfo?.let { info ->
                    UpdateDialog(
                        title = if (info.isForced) "بروزرسانی اجباری دیتا" else "بروزرسانی دیتای بازی موجود است",
                        releaseNotes = info.releaseNotes,
                        isForced = info.isForced,
                        primaryButtonText = "دانلود دیتای بازی",
                        secondaryButtonText = "رد کردن و شروع بازی",
                        onPrimaryClick = {
                            dataUpdateInfo = null
                            currentScreen = 2 // Navigate to Downloads screen
                            downloadViewModel.startDownloadGameData(info.downloadUrl, info.latestVersion)
                        },
                        onSecondaryClick = {
                            dataUpdateInfo = null
                        },
                        onDismissRequest = {
                            dataUpdateInfo = null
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
                            startGame()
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
                        onCancelDownloadClicked = { downloadViewModel.cancelDownload() },
                        onBack = { currentScreen = 0 }
                    )

                    3 -> SupportScreen()
                }
            }
        }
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

    private fun startGame() {
        lifecycleScope.launch {
            try {
                isSyncingModsStateRef?.invoke(true)
                syncProgressStateRef?.invoke(ModSyncProgress(statusText = "در حال بررسی بروزرسانی سرور..."))

                ModSyncManager.syncMods(applicationContext) { progress ->
                    runOnUiThread {
                        syncProgressStateRef?.invoke(progress)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isSyncingModsStateRef?.invoke(false)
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

                val sampIntent = Intent(this@MainActivity, SAMP::class.java)
                startActivity(sampIntent)
                finish()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity, "خطا در اجرای بازی: ${e.message}", Toast.LENGTH_LONG).show()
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
