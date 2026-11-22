package xyz.mr_mati.samp.launcher.data

import android.content.Context
import com.downloader.Error
import com.downloader.OnDownloadListener
import com.downloader.PRDownloader
import com.downloader.PRDownloaderConfig
import com.downloader.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.launcher.config.Config
import xyz.mr_mati.samp.launcher.service.DownloadServiceListener
import xyz.mr_mati.samp.launcher.service.GameDataDownloadService
import xyz.mr_mati.samp.launcher.ui.downloadScreen.DownloadUiState
import xyz.mr_mati.samp.launcher.util.GameDataChecker
import xyz.mr_mati.samp.launcher.util.UpdateManager
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

object DownloadRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _uiState = MutableStateFlow(DownloadUiState())
    val uiState: StateFlow<DownloadUiState> = _uiState.asStateFlow()

    private var activeDownloadId: Int = -1
    private var pendingDataVersion: String? = null
    private var isInitialized = false

    private var lastUiUpdateTime = 0L
    private var lastSpeedCalcTime = 0L
    private var lastBytesCount = 0L

    fun init(context: Context) {
        if (isInitialized) return
        isInitialized = true

        try {
            val config = PRDownloaderConfig.newBuilder()
                .setDatabaseEnabled(true)
                .setReadTimeout(30000)
                .setConnectTimeout(30000)
                .build()
            PRDownloader.initialize(context.applicationContext, config)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        DownloadServiceListener.onPauseRequested = { pauseDownload(context) }
        DownloadServiceListener.onResumeRequested = { resumeDownload(context) }
        DownloadServiceListener.onCancelRequested = { cancelDownload(context) }

        checkGameDataPresence(context)
        checkCurrentAppVersion(context)
    }

    fun getLatestState(): DownloadUiState = _uiState.value

    private fun updateState(transform: (DownloadUiState) -> DownloadUiState) {
        val currentState = _uiState.value
        val newState = transform(currentState)
        _uiState.value = newState
    }

    private fun notifyServiceProgressThrottled(context: Context, force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && (now - lastUiUpdateTime < 350)) {
            return
        }
        lastUiUpdateTime = now

        val state = _uiState.value
        if (state.isDownloading || state.isPaused || state.isExtracting) {
            GameDataDownloadService.updateProgress(
                context = context,
                statusMsg = state.statusMessage,
                percent = state.progressPercent,
                downloadedMb = state.downloadedMb,
                totalMb = state.totalMb,
                speed = state.speedText,
                isPaused = state.isPaused,
                isExtracting = state.isExtracting
            )
        } else {
            GameDataDownloadService.stopService(context)
        }
    }

    private fun sanitizeZipEntryName(rawName: String): String {
        var name = rawName.replace('\\', '/')
        val prefixesToStrip = listOf(
            "com.rockstargames.gtasa/files/",
            "com.rockstargames.gtasa/",
            "MegaCity/files/",
            "MegaCity/",
            "cache/files/",
            "cache/",
            "files/"
        )
        var changed = true
        while (changed) {
            changed = false
            for (prefix in prefixesToStrip) {
                if (name.startsWith(prefix, ignoreCase = true)) {
                    name = name.substring(prefix.length)
                    changed = true
                    break
                }
            }
        }
        return name
    }

    private fun fixNestedFilesDirectory(baseDir: File?) {
        if (baseDir == null || !baseDir.exists()) return
        try {
            val folderNamesToFlatten = listOf("files", "cache", "MegaCity", "com.rockstargames.gtasa")
            for (folderName in folderNamesToFlatten) {
                val nestedDir = File(baseDir, folderName)
                if (nestedDir.exists() && nestedDir.isDirectory) {
                    val children = nestedDir.listFiles()
                    if (children != null && children.isNotEmpty()) {
                        for (child in children) {
                            val targetFile = File(baseDir, child.name)
                            if (child.isDirectory) {
                                child.copyRecursively(targetFile, overwrite = true)
                            } else {
                                child.copyTo(targetFile, overwrite = true)
                            }
                        }
                    }
                    nestedDir.deleteRecursively()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun checkGameDataPresence(context: Context) {
        repositoryScope.launch(Dispatchers.IO) {
            val extDir = context.getExternalFilesDir(null)
            fixNestedFilesDirectory(extDir)
            fixNestedFilesDirectory(context.filesDir)

            val candidatePaths = listOfNotNull(
                extDir,
                File(context.filesDir, "")
            )

            val validDir = GameDataChecker.findValidGameDataDir(candidatePaths)
            val isInstalled = validDir != null
            val foundPath = validDir?.absolutePath ?: ""

            val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
            val hasTempZip = zipFile.exists() && zipFile.length() > 0

            val defaultPath = (extDir ?: context.filesDir).absolutePath

            updateState { state ->
                state.copy(
                    isDataInstalled = isInstalled,
                    installedPath = if (isInstalled) foundPath else defaultPath,
                    isTempZipPresent = hasTempZip && !isInstalled,
                    statusMessage = when {
                        isInstalled -> context.getString(R.string.download_status_installed)
                        hasTempZip -> context.getString(R.string.download_status_temp_zip)
                        state.isDownloading -> state.statusMessage
                        state.isExtracting -> state.statusMessage
                        state.isPaused -> state.statusMessage
                        else -> context.getString(R.string.download_status_missing)
                    }
                )
            }
        }
    }

    fun checkCurrentAppVersion(context: Context) {
        repositoryScope.launch(Dispatchers.IO) {
            val versionName = try {
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                pInfo.versionName ?: Config.CLIENT_VERSION_NAME
            } catch (e: Exception) {
                Config.CLIENT_VERSION_NAME
            }
            updateState { it.copy(currentVersionName = versionName) }
        }
    }

    fun checkForLauncherUpdates(context: Context) {
        updateState { it.copy(checkUpdateStatus = context.getString(R.string.download_status_checking_server)) }
        repositoryScope.launch(Dispatchers.IO) {
            try {
                val (client, _) = UpdateManager.checkForUpdates()
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                val currentVersionCode = pInfo.versionCode

                if (client != null) {
                    val isNewer = client.versionCode > currentVersionCode
                    val latestVer = if (isNewer) (client.latestVersion ?: context.getString(R.string.download_status_unknown)) else (pInfo.versionName ?: Config.CLIENT_VERSION_NAME)
                    val statusStr = if (isNewer) context.getString(R.string.download_status_new_version) else context.getString(R.string.download_status_latest_version, pInfo.versionName ?: Config.CLIENT_VERSION_NAME)

                    updateState {
                        it.copy(
                            isUpdateAvailable = isNewer,
                            latestVersionName = latestVer,
                            checkUpdateStatus = statusStr
                        )
                    }
                } else {
                    updateState { it.copy(checkUpdateStatus = context.getString(R.string.download_status_conn_error)) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                updateState { it.copy(checkUpdateStatus = context.getString(R.string.download_status_check_error)) }
            }
        }
    }

    fun startDownloadGameData(context: Context, customUrl: String? = null, targetVersion: String? = null) {
        val state = _uiState.value
        if (state.isDownloading || state.isExtracting) return

        if (customUrl == null && state.isDataInstalled) {
            updateState { it.copy(statusMessage = context.getString(R.string.download_status_already_installed)) }
            return
        }

        val targetDir = context.getExternalFilesDir(null) ?: context.filesDir
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        // Require minimum 1.5 GB free space
        val minFreeSpaceBytes = (1.5 * 1024 * 1024 * 1024).toLong()
        if (targetDir.freeSpace < minFreeSpaceBytes) {
            val freeMb = targetDir.freeSpace / (1024 * 1024)
            updateState {
                it.copy(
                    statusMessage = context.getString(R.string.download_status_insufficient_storage, freeMb)
                )
            }
            return
        }

        pendingDataVersion = targetVersion
        val downloadUrl = customUrl ?: "http://185.204.170.199:8080/downloads/cache.zip"
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")

        if (activeDownloadId != -1 && PRDownloader.getStatus(activeDownloadId) == Status.PAUSED) {
            PRDownloader.resume(activeDownloadId)
            updateState {
                it.copy(
                    isDownloading = true,
                    isPaused = false,
                    statusMessage = context.getString(R.string.download_status_resuming)
                )
            }
            notifyServiceProgressThrottled(context, force = true)
            return
        }

        updateState {
            it.copy(
                isDownloading = true,
                isPaused = false,
                isExtracting = false,
                progressPercent = 0,
                downloadedMb = 0f,
                totalMb = 0f,
                speedText = "",
                statusMessage = context.getString(R.string.download_status_starting)
            )
        }
        notifyServiceProgressThrottled(context, force = true)

        lastSpeedCalcTime = System.currentTimeMillis()
        lastBytesCount = 0L

        activeDownloadId = PRDownloader.download(downloadUrl, zipFile.parent, zipFile.name)
            .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android 11; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            .setHeader("Accept", "*/*")
            .setHeader("Accept-Language", "en-US,en;q=0.9,fa;q=0.8")
            .build()
            .setOnProgressListener { progress ->
                val now = System.currentTimeMillis()
                val currentBytes = progress.currentBytes
                val totalBytes = progress.totalBytes

                val currentMb = currentBytes / (1024f * 1024f)
                val totalMb = totalBytes / (1024f * 1024f)
                val percent = if (totalBytes > 0) ((currentBytes * 100) / totalBytes).toInt() else 0

                var speedStr = _uiState.value.speedText
                if (now - lastSpeedCalcTime >= 500) {
                    val bytesDiff = currentBytes - lastBytesCount
                    val timeDiffSec = (now - lastSpeedCalcTime) / 1000f
                    if (timeDiffSec > 0) {
                        val speedKb = (bytesDiff / 1024f) / timeDiffSec
                        speedStr = if (speedKb > 1024) {
                            String.format(Locale.US, "%.1f MB/s", speedKb / 1024f)
                        } else {
                            String.format(Locale.US, "%.0f KB/s", speedKb)
                        }
                    }
                    lastSpeedCalcTime = now
                    lastBytesCount = currentBytes
                }

                updateState { st ->
                    st.copy(
                        progressPercent = percent,
                        downloadedMb = currentMb,
                        totalMb = totalMb,
                        speedText = speedStr,
                        statusMessage = context.getString(R.string.download_status_progress, percent)
                    )
                }

                notifyServiceProgressThrottled(context)
            }
            .start(object : OnDownloadListener {
                override fun onDownloadComplete() {
                    updateState {
                        it.copy(
                            isDownloading = false,
                            isPaused = false,
                            isExtracting = true,
                            progressPercent = 0,
                            statusMessage = context.getString(R.string.download_status_unpacking)
                        )
                    }
                    notifyServiceProgressThrottled(context, force = true)
                    extractZipData(context, zipFile, targetDir)
                }

                override fun onError(error: Error?) {
                    val code = error?.responseCode ?: -1
                    val errorMsg = when (code) {
                        403 -> context.getString(R.string.download_status_err_403)
                        404 -> context.getString(R.string.download_status_err_404)
                        500, 502, 503 -> context.getString(R.string.download_status_err_server, code)
                        else -> context.getString(R.string.download_status_err_generic)
                    }
                    updateState {
                        it.copy(
                            isDownloading = false,
                            isPaused = false,
                            statusMessage = errorMsg
                        )
                    }
                    notifyServiceProgressThrottled(context, force = true)
                }
            })
    }

    fun pauseDownload(context: Context) {
        if (activeDownloadId != -1 && _uiState.value.isDownloading && !_uiState.value.isPaused) {
            PRDownloader.pause(activeDownloadId)
            updateState {
                it.copy(
                    isDownloading = false,
                    isPaused = true,
                    speedText = "",
                    statusMessage = context.getString(R.string.download_paused)
                )
            }
            notifyServiceProgressThrottled(context, force = true)
        }
    }

    fun resumeDownload(context: Context) {
        if (activeDownloadId != -1 && _uiState.value.isPaused) {
            PRDownloader.resume(activeDownloadId)
            updateState {
                it.copy(
                    isDownloading = true,
                    isPaused = false,
                    statusMessage = context.getString(R.string.download_status_resuming)
                )
            }
            notifyServiceProgressThrottled(context, force = true)
        } else {
            startDownloadGameData(context)
        }
    }

    fun resumeExtraction(context: Context) {
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
        val targetDir = context.getExternalFilesDir(null) ?: context.filesDir
        if (zipFile.exists() && zipFile.length() > 0) {
            updateState {
                it.copy(
                    isDownloading = false,
                    isPaused = false,
                    isExtracting = true,
                    progressPercent = 0,
                    statusMessage = context.getString(R.string.download_status_reextracting)
                )
            }
            notifyServiceProgressThrottled(context, force = true)
            extractZipData(context, zipFile, targetDir)
        } else {
            startDownloadGameData(context)
        }
    }

    private fun extractZipData(context: Context, zipFile: File, destDir: File, overwriteExisting: Boolean = false) {
        repositoryScope.launch(Dispatchers.IO) {
            try {
                if (!destDir.exists()) destDir.mkdirs()
                val totalZipSize = zipFile.length().coerceAtLeast(1L)
                var processedBytes = 0L

                ZipInputStream(zipFile.inputStream().buffered(128 * 1024)).use { zis ->
                    var entry: ZipEntry? = zis.nextEntry
                    val buffer = ByteArray(128 * 1024)
                    while (entry != null) {
                        val rawEntryName = entry.name
                        val cleanEntryName = sanitizeZipEntryName(rawEntryName)

                        if (cleanEntryName.isNotBlank()) {
                            val newFile = File(destDir, cleanEntryName)

                            // Zip slip protection
                            if (newFile.canonicalPath.startsWith(destDir.canonicalPath)) {
                                if (entry.isDirectory) {
                                    newFile.mkdirs()
                                } else {
                                    val isFileAlreadyValid = !overwriteExisting && newFile.exists() && newFile.length() > 0
                                    if (!isFileAlreadyValid) {
                                        newFile.parentFile?.mkdirs()
                                        FileOutputStream(newFile).use { fos ->
                                            var len: Int
                                            while (zis.read(buffer).also { len = it } > 0) {
                                                fos.write(buffer, 0, len)
                                                processedBytes += len
                                            }
                                        }
                                    } else {
                                        var len: Int
                                        while (zis.read(buffer).also { len = it } > 0) {
                                            processedBytes += len
                                        }
                                    }
                                }
                            }

                            val percent = ((processedBytes * 100) / totalZipSize).toInt().coerceIn(0, 100)
                            val currentFileName = newFile.name

                            updateState {
                                it.copy(
                                    progressPercent = percent,
                                    statusMessage = context.getString(R.string.download_status_unpacking_file, currentFileName, percent)
                                )
                            }
                            notifyServiceProgressThrottled(context)
                        }

                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }

                // After extraction complete, run fixNestedFilesDirectory to flatten any nested directories
                fixNestedFilesDirectory(destDir)
                fixNestedFilesDirectory(context.getExternalFilesDir(null))
                fixNestedFilesDirectory(context.filesDir)

                updateState {
                    it.copy(
                        isExtracting = false,
                        isDataInstalled = true,
                        isTempZipPresent = false,
                        progressPercent = 100,
                        statusMessage = context.getString(R.string.download_status_success)
                    )
                }

                pendingDataVersion?.let { v ->
                    UpdateManager.setLocalDataVersion(context, v)
                }
                notifyServiceProgressThrottled(context, force = true)
                checkGameDataPresence(context)

            } catch (e: Exception) {
                e.printStackTrace()
                updateState {
                    it.copy(
                        isExtracting = false,
                        statusMessage = context.getString(R.string.download_status_extract_error)
                    )
                }
                notifyServiceProgressThrottled(context, force = true)
            } finally {
                try {
                    if (zipFile.exists()) {
                        zipFile.delete()
                    }
                    val candidateTempDirs = listOfNotNull(
                        context.getExternalFilesDir(null),
                        context.filesDir
                    )
                    for (d in candidateTempDirs) {
                        val temp = File(d, "data_temp.zip")
                        if (temp.exists()) {
                            temp.delete()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun deleteGameData(context: Context) {
        val state = _uiState.value
        if (state.isDownloading || state.isExtracting) return

        repositoryScope.launch(Dispatchers.IO) {
            updateState { it.copy(statusMessage = context.getString(R.string.download_status_cleaning)) }

            val candidatePaths = listOfNotNull(
                context.getExternalFilesDir(null),
                File(context.filesDir, "")
            )
            for (dir in candidatePaths) {
                if (dir.exists()) {
                    dir.listFiles()?.forEach { file ->
                        file.deleteRecursively()
                    }
                }
            }
            val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
            if (zipFile.exists()) {
                zipFile.delete()
            }

            updateState {
                it.copy(
                    isDataInstalled = false,
                    isTempZipPresent = false,
                    progressPercent = 0,
                    downloadedMb = 0f,
                    totalMb = 0f,
                    statusMessage = context.getString(R.string.download_status_deleted_success)
                )
            }
            notifyServiceProgressThrottled(context, force = true)
            checkGameDataPresence(context)
        }
    }

    fun cancelDownload(context: Context) {
        if (activeDownloadId != -1) {
            PRDownloader.cancel(activeDownloadId)
        }
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
        if (zipFile.exists()) {
            zipFile.delete()
        }
        updateState {
            it.copy(
                isDownloading = false,
                isPaused = false,
                isExtracting = false,
                isTempZipPresent = false,
                progressPercent = 0,
                downloadedMb = 0f,
                totalMb = 0f,
                statusMessage = context.getString(R.string.download_status_cancelled)
            )
        }
        notifyServiceProgressThrottled(context, force = true)
    }
}
