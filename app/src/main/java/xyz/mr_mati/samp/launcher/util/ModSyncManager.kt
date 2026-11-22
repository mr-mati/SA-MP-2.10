package xyz.mr_mati.samp.launcher.util

import android.content.Context
import android.util.Log
import xyz.mr_mati.samp.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class ModAsset(
    val filename: String,
    val hash: String,
    val size: Long,
    val url: String
)

data class ManifestResponse(
    val version: String,
    val count: Int,
    val assets: List<ModAsset>
)

data class SyncResult(
    val success: Boolean,
    val syncedCount: Int,
    val deletedCount: Int,
    val message: String
)

data class ModSyncProgress(
    val statusText: String = "",
    val currentFileName: String = "",
    val currentFileIndex: Int = 0,
    val totalFiles: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val downloadSpeedText: String = "",
    val progressPercent: Int = 0
)

object ModSyncManager {

    private const val TAG = "ModSyncManager"
    private const val MANIFEST_URL = "http://185.204.170.199:8080/api/manifest"
    private val syncMutex = Mutex()

    suspend fun syncMods(
        context: Context,
        onProgress: ((ModSyncProgress) -> Unit)? = null
    ): SyncResult = withContext(Dispatchers.IO) {
        if (!syncMutex.tryLock()) {
            Log.w(TAG, "syncMods is already running in another coroutine. Skipping duplicate call.")
            return@withContext SyncResult(true, 0, 0, context.getString(R.string.modsync_running))
        }

        try {
            val storageDir = context.getExternalFilesDir(null) ?: context.filesDir
            val customModsDir = File(storageDir, "custom_mods")
            if (!customModsDir.exists()) {
                customModsDir.mkdirs()
            }

            Log.i(TAG, "Fetching manifest from $MANIFEST_URL...")
            onProgress?.invoke(ModSyncProgress(statusText = context.getString(R.string.modsync_manifest_fetching)))

            val url = URL(MANIFEST_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            connection.setRequestProperty("Accept", "application/json, text/plain, */*")
            connection.connect()

            if (connection.responseCode != 200) {
                Log.e(TAG, "Manifest API error HTTP ${connection.responseCode}")
                return@withContext SyncResult(false, 0, 0, context.getString(R.string.modsync_manifest_err, connection.responseCode))
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val sb = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                sb.append(line)
            }
            reader.close()

            val json = JSONObject(sb.toString())
            val assetsArray = json.optJSONArray("assets") ?: return@withContext SyncResult(true, 0, 0, context.getString(R.string.modsync_no_new_mods))

            val serverAssets = mutableListOf<ModAsset>()
            for (i in 0 until assetsArray.length()) {
                val item = assetsArray.getJSONObject(i)
                serverAssets.add(
                    ModAsset(
                        filename = item.getString("filename"),
                        hash = item.optString("hash", ""),
                        size = item.optLong("size", 0L),
                        url = item.getString("url")
                    )
                )
            }

            val activeServerFilenames = serverAssets.map { it.filename }.toSet()

            // ----------------------------------------------------------------
            // Step 1: Garbage Collection & Deletion of Obsolete Local Files
            // ----------------------------------------------------------------
            onProgress?.invoke(ModSyncProgress(statusText = context.getString(R.string.modsync_cleaning_inactive)))
            var deletedCount = 0
            val localFiles = customModsDir.listFiles() ?: arrayOf()

            for (file in localFiles) {
                if (file.isFile && !file.name.startsWith(".")) {
                    if (file.name.endsWith(".tmp")) {
                        file.delete() // Clean up any stale temp files
                        continue
                    }
                    if (file.name !in activeServerFilenames) {
                        val deleted = file.delete()
                        if (deleted) {
                            deletedCount++
                            Log.i(TAG, "Cleaned up removed mod file: ${file.name} (Success: true)")
                        }
                    }
                }
            }

            // ----------------------------------------------------------------
            // Step 2 & Step 3: Identify Modified/Missing Assets & Download
            // ----------------------------------------------------------------
            val assetsToDownload = serverAssets.filter { asset ->
                val localFile = File(customModsDir, asset.filename)
                if (!localFile.exists()) {
                    true // Step 3: Missing new asset
                } else {
                    // Step 2: Check if modified (Size or MD5 mismatch)
                    val sizeMismatch = asset.size > 0 && localFile.length() != asset.size
                    val md5Mismatch = asset.hash.isNotEmpty() && !calculateMD5(localFile).equals(asset.hash, ignoreCase = true)

                    if (sizeMismatch || md5Mismatch) {
                        Log.i(TAG, "Mod ${asset.filename} is outdated/modified. Deleting local copy...")
                        localFile.delete() // Remove outdated file before replacement
                        true
                    } else {
                        false
                    }
                }
            }

            if (assetsToDownload.isEmpty()) {
                onProgress?.invoke(ModSyncProgress(statusText = context.getString(R.string.modsync_all_up_to_date), progressPercent = 100))
                return@withContext SyncResult(true, 0, deletedCount, context.getString(R.string.modsync_all_up_to_date))
            }

            var downloadedCount = 0
            val totalToDownload = assetsToDownload.size

            assetsToDownload.forEachIndexed { index, asset ->
                val localFile = File(customModsDir, asset.filename)
                Log.i(TAG, "Downloading mod ${asset.filename} (${index + 1}/$totalToDownload)...")

                val downloadSuccess = downloadFileWithProgress(
                    context = context,
                    fileUrl = asset.url,
                    destFile = localFile,
                    fileIndex = index,
                    totalFiles = totalToDownload,
                    fileName = asset.filename,
                    expectedSize = asset.size,
                    onProgress = onProgress
                )

                if (downloadSuccess) {
                    downloadedCount++
                    Log.i(TAG, "Successfully downloaded ${asset.filename}")
                } else {
                    Log.e(TAG, "Failed to download ${asset.filename}")
                }
            }

            onProgress?.invoke(ModSyncProgress(statusText = context.getString(R.string.modsync_complete_success), progressPercent = 100))
            SyncResult(true, downloadedCount, deletedCount, context.getString(R.string.modsync_success_count, downloadedCount))

        } catch (e: Exception) {
            Log.e(TAG, "Error syncing mods: ${e.message}", e)
            SyncResult(false, 0, 0, context.getString(R.string.modsync_err_generic, e.message ?: ""))
        } finally {
            try {
                syncMutex.unlock()
            } catch (e: Exception) {
                // Ignore if not locked
            }
        }
    }

    private fun downloadFileWithProgress(
        context: Context,
        fileUrl: String,
        destFile: File,
        fileIndex: Int,
        totalFiles: Int,
        fileName: String,
        expectedSize: Long,
        onProgress: ((ModSyncProgress) -> Unit)?
    ): Boolean {
        var tempFile: File? = null
        try {
            val url = URL(fileUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            connection.setRequestProperty("Accept", "*/*")
            connection.connect()

            if (connection.responseCode != 200) {
                return false
            }

            val serverLength = connection.contentLengthLong
            val totalBytes = if (serverLength > 0) serverLength else expectedSize

            tempFile = File(destFile.parent, "${destFile.name}.${System.currentTimeMillis()}.${(1000..9999).random()}.tmp")

            var downloadedBytes = 0L
            var lastTime = System.currentTimeMillis()
            var lastBytes = 0L

            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(65536)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead

                        val now = System.currentTimeMillis()
                        if (now - lastTime >= 200) {
                            val bytesDiff = downloadedBytes - lastBytes
                            val timeDiffSec = (now - lastTime) / 1000f
                            val speedKb = if (timeDiffSec > 0) (bytesDiff / 1024f) / timeDiffSec else 0f
                            val speedText = if (speedKb > 1024) String.format(Locale.US, "%.1f MB/s", speedKb / 1024f) else String.format(Locale.US, "%.0f KB/s", speedKb)

                            val filePercent = if (totalBytes > 0) ((downloadedBytes * 100) / totalBytes).toInt() else 0
                            val overallPercent = (((fileIndex * 100) + filePercent) / totalFiles).coerceIn(0, 100)

                            onProgress?.invoke(
                                ModSyncProgress(
                                    statusText = context.getString(R.string.modsync_downloading_file, fileName),
                                    currentFileName = fileName,
                                    currentFileIndex = fileIndex + 1,
                                    totalFiles = totalFiles,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes,
                                    downloadSpeedText = speedText,
                                    progressPercent = overallPercent
                                )
                            )

                            lastTime = now
                            lastBytes = downloadedBytes
                        }
                    }
                }
            }

            if (tempFile.exists()) {
                if (expectedSize > 0 && tempFile.length() != expectedSize && serverLength > 0 && tempFile.length() != serverLength) {
                    Log.e(TAG, "Downloaded file length mismatch: ${tempFile.length()} vs expected $expectedSize / $serverLength")
                    tempFile.delete()
                    return false
                }
                if (destFile.exists()) destFile.delete()
                return tempFile.renameTo(destFile)
            }
            return false
        } catch (e: Exception) {
            Log.e(TAG, "downloadFile error: ${e.message}")
            tempFile?.delete()
            return false
        }
    }

    private fun calculateMD5(file: File): String {
        return try {
            val md = MessageDigest.getInstance("MD5")
            file.inputStream().use { stream ->
                val buffer = ByteArray(65536)
                var bytesRead: Int
                while (stream.read(buffer).also { bytesRead = it } != -1) {
                    md.update(buffer, 0, bytesRead)
                }
            }
            md.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            ""
        }
    }
}
