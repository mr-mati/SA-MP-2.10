package xyz.mr_mati.MegaCity.launcher.ui.downloadScreen

import android.content.Context
import android.content.pm.PackageManager
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.downloader.Error
import com.downloader.OnDownloadListener
import com.downloader.OnProgressListener
import com.downloader.PRDownloader
import com.downloader.Progress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

data class DownloadUiState(
    val isDataInstalled: Boolean = false,
    val installedPath: String = "",
    val isDownloading: Boolean = false,
    val isExtracting: Boolean = false,
    val progressPercent: Int = 0,
    val downloadedMb: Float = 0f,
    val totalMb: Float = 0f,
    val speedText: String = "",
    val statusMessage: String = "آماده دانلود",
    val isUpdateAvailable: Boolean = false,
    val latestVersionName: String = "0.8.2.1",
    val currentVersionName: String = "0.8.2.1",
    val checkUpdateStatus: String = "بررسی نشده"
)

class DownloadViewModel(private val context: Context) : ViewModel() {

    var uiState by mutableStateOf(DownloadUiState())
        private set

    private var activeDownloadId: Int = -1

    init {
        checkGameDataPresence()
        checkCurrentAppVersion()
    }

    fun checkGameDataPresence() {
        viewModelScope.launch(Dispatchers.IO) {
            val candidatePaths = listOf(
                File(context.getExternalFilesDir(null), ""),
                File("/storage/emulated/0/Android/data/${context.packageName}/files"),
                File("/storage/emulated/0/GTA")
            )

            var foundPath = ""
            var isInstalled = false

            for (dir in candidatePaths) {
                if (dir != null && dir.exists()) {
                    val test1 = File(dir, "TEXT/AMERICAN.GXT")
                    val test2 = File(dir, "text/american.gxt")
                    val test3 = File(dir, "data/gta.dat")
                    val test4 = File(dir, "SAMP/settings.ini")
                    if (test1.exists() || test2.exists() || test3.exists() || test4.exists()) {
                        isInstalled = true
                        foundPath = dir.absolutePath
                        break
                    }
                }
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    isDataInstalled = isInstalled,
                    installedPath = if (isInstalled) foundPath else "/storage/emulated/0/Android/data/${context.packageName}/files",
                    statusMessage = if (isInstalled) "دیتا نصب شده و آماده اجرا است" else "دیتا یافت نشد (نیاز به دانلود)"
                )
            }
        }
    }

    private fun checkCurrentAppVersion() {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            uiState = uiState.copy(currentVersionName = pInfo.versionName ?: "0.8.2.1")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun checkForLauncherUpdates() {
        uiState = uiState.copy(checkUpdateStatus = "در حال بررسی سرور...")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL("https://samp-mobile.shop/client_config.json")
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.connect()

                if (connection.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val sb = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        sb.append(line)
                    }
                    reader.close()

                    val configJson = JSONObject(sb.toString()).getJSONObject("client_config")
                    val versionCode = configJson.optInt("version_code", 105)
                    val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)

                    val isNewer = versionCode > pInfo.versionCode
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            isUpdateAvailable = isNewer,
                            latestVersionName = if (isNewer) "0.8.3" else (pInfo.versionName ?: "0.8.2.1"),
                            checkUpdateStatus = if (isNewer) "نسخه جدید موجود است!" else "شما از آخرین نسخه استفاده می‌کنید (0.8.2.1)"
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

    fun startDownloadGameData() {
        if (uiState.isDownloading || uiState.isExtracting) return

        val targetDir = File("/storage/emulated/0/Android/data/${context.packageName}/files")
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        uiState = uiState.copy(
            isDownloading = true,
            isExtracting = false,
            progressPercent = 0,
            downloadedMb = 0f,
            totalMb = 0f,
            statusMessage = "در حال شروع دانلود دیتای بازی..."
        )

        val downloadUrl = "https://samp-mobile.shop/data.zip"
        val zipFile = File(context.getExternalFilesDir(null), "data_temp.zip")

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
                    speed = if (speedKb > 1024) String.format("%.1f MB/s", speedKb / 1024f) else String.format("%.0f KB/s", speedKb)
                    lastTime = now
                    lastBytes = progress.currentBytes
                }

                uiState = uiState.copy(
                    progressPercent = percent,
                    downloadedMb = currentMb,
                    totalMb = totalMb,
                    speedText = if (speed.isNotEmpty()) speed else uiState.speedText,
                    statusMessage = "در حال دانلود دیتا... ($percent%)"
                )
            }
            .start(object : OnDownloadListener {
                @Suppress("UNCHECKED_CAST")
                override fun onDownloadComplete() {
                    uiState = uiState.copy(
                        isDownloading = false,
                        isExtracting = true,
                        statusMessage = "در حال استخراج دیتای بازی (Unpacking)..."
                    )
                    extractZipData(zipFile, targetDir)
                }

                override fun onError(error: Error?) {
                    uiState = uiState.copy(
                        isDownloading = false,
                        statusMessage = "خطا در دانلود دیتا! لطفا مجددا تلاش کنید."
                    )
                }
            })
    }

    private fun extractZipData(zipFile: File, destDir: File) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (!destDir.exists()) destDir.mkdirs()

                ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
                    var entry: ZipEntry? = zis.nextEntry
                    val buffer = ByteArray(8192)
                    while (entry != null) {
                        val newFile = File(destDir, entry.name)
                        if (entry.isDirectory) {
                            newFile.mkdirs()
                        } else {
                            newFile.parentFile?.mkdirs()
                            FileOutputStream(newFile).use { fos ->
                                var len: Int
                                while (zis.read(buffer).also { len = it } > 0) {
                                    fos.write(buffer, 0, len)
                                }
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }

                zipFile.delete()

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isExtracting = false,
                        isDataInstalled = true,
                        progressPercent = 100,
                        statusMessage = "استخراج با موفقیت انجام شد! دیتا آماده بازی است."
                    )
                    checkGameDataPresence()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isExtracting = false,
                        statusMessage = "خطا در استخراج فایل‌ها!"
                    )
                }
            }
        }
    }

    fun cancelDownload() {
        if (activeDownloadId != -1) {
            PRDownloader.cancel(activeDownloadId)
        }
        uiState = uiState.copy(
            isDownloading = false,
            isExtracting = false,
            statusMessage = "دانلود لغو گردید."
        )
    }
}
