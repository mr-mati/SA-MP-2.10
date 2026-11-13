package xyz.mr_mati.MegaCity.launcher.ui.downloadScreen

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.downloader.Error
import com.downloader.OnDownloadListener
import com.downloader.PRDownloader
import com.downloader.Status
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.launcher.config.Config
import xyz.mr_mati.MegaCity.launcher.service.DownloadServiceListener
import xyz.mr_mati.MegaCity.launcher.service.GameDataDownloadService
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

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
    val statusMessage: String = "آماده دانلود",
    val isUpdateAvailable: Boolean = false,
    val latestVersionName: String = Config.CLIENT_VERSION_NAME,
    val currentVersionName: String = Config.CLIENT_VERSION_NAME,
    val checkUpdateStatus: String = "بررسی نشده"
)

class DownloadViewModel(private val context: Context) : ViewModel() {

    var uiState by mutableStateOf(DownloadUiState())
        private set

    private var activeDownloadId: Int = -1

    init {
        DownloadServiceListener.onPauseRequested = { pauseDownload() }
        DownloadServiceListener.onResumeRequested = { resumeDownload() }
        DownloadServiceListener.onCancelRequested = { cancelDownload() }

        checkGameDataPresence()
        checkCurrentAppVersion()
    }

    private fun notifyServiceProgress() {
        if (uiState.isDownloading || uiState.isPaused || uiState.isExtracting) {
            GameDataDownloadService.updateProgress(
                context = context,
                statusMsg = uiState.statusMessage,
                percent = uiState.progressPercent,
                downloadedMb = uiState.downloadedMb,
                totalMb = uiState.totalMb,
                speed = uiState.speedText,
                isPaused = uiState.isPaused,
                isExtracting = uiState.isExtracting
            )
        } else {
            GameDataDownloadService.stopService(context)
        }
    }

    private fun sanitizeZipEntryName(rawName: String): String {
        var name = rawName.replace('\\', '/')
        val prefixesToStrip = listOf("files/", "cache/", "MegaCity/", "com.rockstargames.gtasa/")
        for (prefix in prefixesToStrip) {
            if (name.startsWith(prefix, ignoreCase = true)) {
                name = name.substring(prefix.length)
                break
            }
        }
        return name
    }

    private fun fixNestedFilesDirectory(baseDir: File?) {
        if (baseDir == null || !baseDir.exists()) return
        try {
            val nestedFilesDir = File(baseDir, "files")
            if (nestedFilesDir.exists() && nestedFilesDir.isDirectory) {
                val children = nestedFilesDir.listFiles()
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
                nestedFilesDir.deleteRecursively()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun checkGameDataPresence() {
        viewModelScope.launch(Dispatchers.IO) {
            val extDir = context.getExternalFilesDir(null)
            fixNestedFilesDirectory(extDir)
            fixNestedFilesDirectory(context.filesDir)

            val candidatePaths = listOfNotNull(
                extDir,
                File(context.filesDir, "")
            )

            val validDir = xyz.mr_mati.MegaCity.launcher.util.GameDataChecker.findValidGameDataDir(candidatePaths)
            val isInstalled = validDir != null
            val foundPath = validDir?.absolutePath ?: ""

            val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
            val hasTempZip = zipFile.exists() && zipFile.length() > 0

            val defaultPath = (extDir ?: context.filesDir).absolutePath
            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    isDataInstalled = isInstalled,
                    installedPath = if (isInstalled) foundPath else defaultPath,
                    isTempZipPresent = hasTempZip && !isInstalled,
                    statusMessage = when {
                        isInstalled -> context.getString(R.string.download_status_installed)
                        hasTempZip -> context.getString(R.string.download_status_temp_zip)
                        else -> context.getString(R.string.download_status_missing)
                    }
                )
            }
        }
    }

    private fun checkCurrentAppVersion() {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            uiState = uiState.copy(currentVersionName = pInfo.versionName ?: Config.CLIENT_VERSION_NAME)
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(currentVersionName = Config.CLIENT_VERSION_NAME)
        }
    }

    fun checkForLauncherUpdates() {
        uiState = uiState.copy(checkUpdateStatus = "در حال بررسی سرور...")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (client, _) = xyz.mr_mati.MegaCity.launcher.util.UpdateManager.checkForUpdates()
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                val currentVersionCode = pInfo.versionCode

                if (client != null) {
                    val isNewer = client.versionCode > currentVersionCode
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            isUpdateAvailable = isNewer,
                            latestVersionName = if (isNewer) (client.latestVersion ?: "نامشخص") else (pInfo.versionName ?: Config.CLIENT_VERSION_NAME),
                            checkUpdateStatus = if (isNewer) "نسخه جدید موجود است!" else "شما از آخرین نسخه استفاده می‌کنید (${pInfo.versionName ?: Config.CLIENT_VERSION_NAME})"
                        )
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(checkUpdateStatus = "خطا در برقراری ارتباط با سرور")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(checkUpdateStatus = "خطا در بررسی بروزرسانی")
                }
            }
        }
    }

    private var pendingDataVersion: String? = null

    fun startDownloadGameData(customUrl: String? = null, targetVersion: String? = null) {
        if (uiState.isDownloading || uiState.isExtracting) return

        if (customUrl == null && uiState.isDataInstalled) {
            uiState = uiState.copy(statusMessage = "دیتا از قبل نصب شده است. برای دانلود مجدد ابتدا دیتا را حذف کنید.")
            return
        }

        val targetDir = context.getExternalFilesDir(null) ?: context.filesDir
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        // Check free storage space (require minimum 1.5 GB free)
        val minFreeSpaceBytes = (1.5 * 1024 * 1024 * 1024).toLong()
        if (targetDir.freeSpace < minFreeSpaceBytes) {
            val freeMb = targetDir.freeSpace / (1024 * 1024)
            uiState = uiState.copy(
                statusMessage = String.format(Locale.US, "فضای کافی موجود نیست! (%d MB موجود است، حداقل 1500 MB نیاز است)", freeMb)
            )
            return
        }

        pendingDataVersion = targetVersion

        val downloadUrl = customUrl ?: "http://217.18.90.148/cache.zip"
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")

        // If paused previously and resuming active download
        if (activeDownloadId != -1 && PRDownloader.getStatus(activeDownloadId) == Status.PAUSED) {
            PRDownloader.resume(activeDownloadId)
            uiState = uiState.copy(
                isDownloading = true,
                isPaused = false,
                statusMessage = "در حال ادامه دانلود دیتای بازی..."
            )
            notifyServiceProgress()
            return
        }

        uiState = uiState.copy(
            isDownloading = true,
            isPaused = false,
            isExtracting = false,
            progressPercent = 0,
            downloadedMb = 0f,
            totalMb = 0f,
            speedText = "",
            statusMessage = "در حال شروع دانلود دیتای بازی..."
        )
        notifyServiceProgress()

        var lastTime = System.currentTimeMillis()
        var lastBytes = 0L

        activeDownloadId = PRDownloader.download(downloadUrl, zipFile.parent, zipFile.name)
            .build()
            .setOnProgressListener { progress ->
                val now = System.currentTimeMillis()
                val currentMb = progress.currentBytes / (1024f * 1024f)
                val totalMb = progress.totalBytes / (1024f * 1024f)
                val percent = if (progress.totalBytes > 0) ((progress.currentBytes * 100) / progress.totalBytes).toInt() else 0

                var speed = ""
                if (now - lastTime >= 500) {
                    val bytesDiff = progress.currentBytes - lastBytes
                    val speedKb = (bytesDiff / 1024f) / ((now - lastTime) / 1000f)
                    speed = if (speedKb > 1024) String.format(Locale.US, "%.1f MB/s", speedKb / 1024f) else String.format(Locale.US, "%.0f KB/s", speedKb)
                    lastTime = now
                    lastBytes = progress.currentBytes
                }

                uiState = uiState.copy(
                    progressPercent = percent,
                    downloadedMb = currentMb,
                    totalMb = totalMb,
                    speedText = if (speed.isNotEmpty()) speed else uiState.speedText,
                    statusMessage = String.format(Locale.US, "در حال دانلود دیتا... (%d%%)", percent)
                )
                notifyServiceProgress()
            }
            .start(object : OnDownloadListener {
                @Suppress("UNCHECKED_CAST")
                override fun onDownloadComplete() {
                    uiState = uiState.copy(
                        isDownloading = false,
                        isPaused = false,
                        isExtracting = true,
                        progressPercent = 0,
                        statusMessage = "در حال استخراج دیتای بازی (Unpacking)..."
                    )
                    notifyServiceProgress()
                    extractZipData(zipFile, targetDir)
                }

                override fun onError(error: Error?) {
                    uiState = uiState.copy(
                        isDownloading = false,
                        isPaused = false,
                        statusMessage = "خطا در دانلود دیتا! لطفا مجددا تلاش کنید."
                    )
                    notifyServiceProgress()
                }
            })
    }

    fun pauseDownload() {
        if (activeDownloadId != -1 && uiState.isDownloading && !uiState.isPaused) {
            PRDownloader.pause(activeDownloadId)
            uiState = uiState.copy(
                isDownloading = false,
                isPaused = true,
                speedText = "",
                statusMessage = context.getString(R.string.download_paused)
            )
            notifyServiceProgress()
        }
    }

    fun resumeDownload() {
        if (activeDownloadId != -1 && uiState.isPaused) {
            PRDownloader.resume(activeDownloadId)
            uiState = uiState.copy(
                isDownloading = true,
                isPaused = false,
                statusMessage = "در حال ادامه دانلود دیتای بازی..."
            )
            notifyServiceProgress()
        } else {
            startDownloadGameData()
        }
    }

    fun resumeExtraction() {
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
        val targetDir = context.getExternalFilesDir(null) ?: context.filesDir
        if (zipFile.exists() && zipFile.length() > 0) {
            uiState = uiState.copy(
                isDownloading = false,
                isPaused = false,
                isExtracting = true,
                progressPercent = 0,
                statusMessage = "در حال استخراج دیتای موجود..."
            )
            notifyServiceProgress()
            extractZipData(zipFile, targetDir)
        } else {
            startDownloadGameData()
        }
    }

    fun deleteTempZip() {
        viewModelScope.launch(Dispatchers.IO) {
            val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
            if (zipFile.exists()) {
                zipFile.delete()
            }
            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    isTempZipPresent = false,
                    statusMessage = "فایل موقت پاک شد."
                )
                checkGameDataPresence()
            }
        }
    }

    private fun extractZipData(zipFile: File, destDir: File, overwriteExisting: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (!destDir.exists()) destDir.mkdirs()
                val totalZipSize = zipFile.length().coerceAtLeast(1L)
                var processedBytes = 0L
                var lastUiUpdate = System.currentTimeMillis()

                ZipInputStream(zipFile.inputStream().buffered(64 * 1024)).use { zis ->
                    var entry: ZipEntry? = zis.nextEntry
                    val buffer = ByteArray(64 * 1024)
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
                                        // Skip reading file content to disk if already present and valid
                                        var len: Int
                                        while (zis.read(buffer).also { len = it } > 0) {
                                            processedBytes += len
                                        }
                                    }
                                }
                            }

                            val now = System.currentTimeMillis()
                            if (now - lastUiUpdate > 200) {
                                lastUiUpdate = now
                                val percent = ((processedBytes * 100) / totalZipSize).toInt().coerceIn(0, 100)
                                val currentFileName = newFile.name
                                withContext(Dispatchers.Main) {
                                    uiState = uiState.copy(
                                        progressPercent = percent,
                                        statusMessage = "در حال بازسازی/استخراج: $currentFileName ($percent%)"
                                    )
                                    notifyServiceProgress()
                                }
                            }
                        }

                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isExtracting = false,
                        isDataInstalled = true,
                        isTempZipPresent = false,
                        progressPercent = 100,
                        statusMessage = "استخراج با موفقیت انجام شد! دیتا آماده بازی است."
                    )
                    pendingDataVersion?.let { v ->
                        xyz.mr_mati.MegaCity.launcher.util.UpdateManager.setLocalDataVersion(context, v)
                    }
                    notifyServiceProgress()
                    checkGameDataPresence()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isExtracting = false,
                        statusMessage = "خطا در استخراج فایل‌ها!"
                    )
                    notifyServiceProgress()
                }
            } finally {
                // Ensure zip file is completely deleted after extraction from user device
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

    fun deleteGameData() {
        if (uiState.isDownloading || uiState.isExtracting) return
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                uiState = uiState.copy(statusMessage = "در حال پاک‌سازی دیتای بازی...")
            }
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
            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    isDataInstalled = false,
                    isTempZipPresent = false,
                    progressPercent = 0,
                    downloadedMb = 0f,
                    totalMb = 0f,
                    statusMessage = "دیتای بازی با موفقیت حذف شد. اکنون می‌توانید دوباره اقدام به دانلود کنید."
                )
                notifyServiceProgress()
                checkGameDataPresence()
            }
        }
    }

    fun cancelDownload() {
        if (activeDownloadId != -1) {
            PRDownloader.cancel(activeDownloadId)
        }
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")
        if (zipFile.exists()) {
            zipFile.delete()
        }
        uiState = uiState.copy(
            isDownloading = false,
            isPaused = false,
            isExtracting = false,
            isTempZipPresent = false,
            progressPercent = 0,
            downloadedMb = 0f,
            totalMb = 0f,
            statusMessage = "دانلود لغو گردید."
        )
        notifyServiceProgress()
    }
}
