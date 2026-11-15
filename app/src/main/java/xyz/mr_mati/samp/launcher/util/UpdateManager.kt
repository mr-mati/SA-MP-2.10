package xyz.mr_mati.samp.launcher.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import org.ini4j.Wini
import java.io.File
import xyz.mr_mati.samp.launcher.config.Config

data class ClientUpdateInfo(
    val latestVersion: String?,
    val versionCode: Int,
    val downloadUrl: String?,
    val isForced: Boolean,
    val releaseNotes: String?
)

data class DataUpdateInfo(
    val latestVersion: String?,
    val downloadUrl: String?,
    val isForced: Boolean,
    val releaseNotes: String?
)

object UpdateManager {

    suspend fun checkForUpdates(): Pair<ClientUpdateInfo?, DataUpdateInfo?> = withContext(Dispatchers.IO) {
        try {
            val url = URL("http://185.204.170.199:8080/api/check-update")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            connection.setRequestProperty("Accept", "application/json, text/plain, */*")
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val sb = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                connection.disconnect()

                val json = JSONObject(sb.toString())
                
                var clientInfo: ClientUpdateInfo? = null
                if (json.has("client")) {
                    val clientJson = json.getJSONObject("client")
                    clientInfo = ClientUpdateInfo(
                        latestVersion = clientJson.optString("latest_version", "").trim(),
                        versionCode = clientJson.optInt("version_code", -1),
                        downloadUrl = clientJson.optString("download_url", "").trim(),
                        isForced = clientJson.optBoolean("is_forced", false),
                        releaseNotes = clientJson.optString("release_notes", "").trim()
                    )
                }

                var dataInfo: DataUpdateInfo? = null
                if (json.has("data")) {
                    val dataJson = json.getJSONObject("data")
                    dataInfo = DataUpdateInfo(
                        latestVersion = dataJson.optString("latest_version", "").trim(),
                        downloadUrl = dataJson.optString("download_url", "").trim(),
                        isForced = dataJson.optBoolean("is_forced", false),
                        releaseNotes = dataJson.optString("release_notes", "").trim()
                    )
                }

                return@withContext Pair(clientInfo, dataInfo)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext Pair(null, null)
    }

    fun isClientUpdateRequired(context: Context, clientInfo: ClientUpdateInfo?): Boolean {
        if (clientInfo == null || clientInfo.versionCode <= 0) return false
        val installedCode = getAppVersionCode(context)
        return clientInfo.versionCode > installedCode
    }

    fun isDataUpdateRequired(context: Context, dataInfo: DataUpdateInfo?): Boolean {
        if (dataInfo == null || dataInfo.latestVersion.isNullOrBlank()) return false
        val serverVer = dataInfo.latestVersion.trim()
        val localVer = getLocalDataVersion(context).trim()

        return serverVer != localVer
    }

    fun getAppVersionCode(context: Context): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (e: Exception) {
            Config.CLIENT_VERSION_CODE
        }
    }

    fun getLocalDataVersion(context: Context): String {
        try {
            // 1. Check settings.ini file version first as ground truth
            val targetFiles = listOfNotNull(
                context.getExternalFilesDir(null)?.let { File(it, "SAMP/settings.ini") },
                File(context.filesDir, "SAMP/settings.ini")
            )
            for (file in targetFiles) {
                if (file.exists()) {
                    val wini = Wini(file)
                    val vData = wini.get("data", "version")
                    if (!vData.isNullOrBlank()) return vData.trim()

                    val vClient = wini.get("client", "version")
                    if (!vClient.isNullOrBlank()) return vClient.trim()
                }
            }

            // 2. Check SharedPreferences fallback
            val prefCore = SharedPreferenceCore()
            val prefVersion = prefCore.getString(context, "DATA_VERSION")
            if (!prefVersion.isNullOrBlank()) {
                return prefVersion.trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return Config.DEFAULT_DATA_VERSION
    }

    fun setLocalDataVersion(context: Context, version: String) {
        try {
            val cleanVersion = version.trim()
            val prefCore = SharedPreferenceCore()
            prefCore.setString(context, "DATA_VERSION", cleanVersion)

            val targetFiles = listOfNotNull(
                context.getExternalFilesDir(null)?.let { File(it, "SAMP/settings.ini") },
                File(context.filesDir, "SAMP/settings.ini")
            )
            for (file in targetFiles) {
                if (!file.exists()) {
                    file.parentFile?.mkdirs()
                    file.createNewFile()
                }
                val wini = Wini(file)
                wini.put("data", "version", cleanVersion)
                wini.put("client", "version", cleanVersion)
                wini.store()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

