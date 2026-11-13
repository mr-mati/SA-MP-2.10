package xyz.mr_mati.MegaCity.launcher.ui.downloadScreen

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import xyz.mr_mati.MegaCity.launcher.config.Config
import xyz.mr_mati.MegaCity.launcher.data.DownloadRepository

data class DownloadUiState(
    val isDataInstalled: Boolean = false,
    val installedPath: String = "",
    val isDownloading: Boolean = false,
    val isPaused: Boolean = false,
    val isExtracting: Boolean = false,
    val isTempZipPresent: Boolean = false,
    val progressPercent: Int = 0,
    val downloadedMb: Float = 0f,
    val totalMb: Float = 0f,
    val speedText: String = "",
    val etaText: String = "",
    val statusMessage: String = "آماده دانلود",
    val isUpdateAvailable: Boolean = false,
    val latestVersionName: String = Config.CLIENT_VERSION_NAME,
    val currentVersionName: String = Config.CLIENT_VERSION_NAME,
    val checkUpdateStatus: String = "بررسی نشده"
)

class DownloadViewModel(private val context: Context) : ViewModel() {

    var uiState by mutableStateOf(DownloadRepository.getLatestState())
        private set

    init {
        DownloadRepository.init(context)
        viewModelScope.launch {
            DownloadRepository.uiState.collectLatest { state ->
                uiState = state
            }
        }
    }

    fun checkGameDataPresence() {
        DownloadRepository.checkGameDataPresence(context)
    }

    fun checkForLauncherUpdates() {
        DownloadRepository.checkForLauncherUpdates(context)
    }

    fun startDownloadGameData(customUrl: String? = null, targetVersion: String? = null) {
        DownloadRepository.startDownloadGameData(context, customUrl, targetVersion)
    }

    fun pauseDownload() {
        DownloadRepository.pauseDownload(context)
    }

    fun resumeDownload() {
        DownloadRepository.resumeDownload(context)
    }

    fun resumeExtraction() {
        DownloadRepository.resumeExtraction(context)
    }

    fun deleteGameData() {
        DownloadRepository.deleteGameData(context)
    }

    fun cancelDownload() {
        DownloadRepository.cancelDownload(context)
    }
}
