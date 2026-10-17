package xyz.mr_mati.MegaCity.launcher.util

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

import xyz.mr_mati.MegaCity.launcher.config.Config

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
                        latestVersion = clientJson.optString("latest_version", "").takeIf { it.isNotEmpty() },
                        versionCode = clientJson.optInt("version_code", -1),
                        downloadUrl = clientJson.optString("download_url", "").takeIf { it.isNotEmpty() },
                        isForced = clientJson.optBoolean("is_forced", false),
                        releaseNotes = clientJson.optString("release_notes", "").takeIf { it.isNotEmpty() }
                    )
                }

                var dataInfo: DataUpdateInfo? = null
                if (json.has("data")) {
                    val dataJson = json.getJSONObject("data")
                    dataInfo = DataUpdateInfo(
                        latestVersion = dataJson.optString("latest_version", "").takeIf { it.isNotEmpty() },
                        downloadUrl = dataJson.optString("download_url", "").takeIf { it.isNotEmpty() },
                        isForced = dataJson.optBoolean("is_forced", false),
                        releaseNotes = dataJson.optString("release_notes", "").takeIf { it.isNotEmpty() }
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
        if (clientInfo == null) return false
        val pInfo = try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (e: Exception) {
            null
        }
        val installedCode = pInfo?.versionCode ?: Config.CLIENT_VERSION_CODE
        return clientInfo.versionCode > installedCode && clientInfo.versionCode > Config.CLIENT_VERSION_CODE
    }

    fun isDataUpdateRequired(context: Context, dataInfo: DataUpdateInfo?): Boolean {
        if (dataInfo == null || dataInfo.latestVersion.isNullOrBlank()) return false
        val serverVer = dataInfo.latestVersion.trim()
        val localVer = getLocalDataVersion(context).trim()

        if (serverVer == localVer) return false
        if (serverVer == Config.DEFAULT_DATA_VERSION.trim() && localVer == Config.DEFAULT_DATA_VERSION.trim()) return false

        return true
    }

    fun getLocalDataVersion(context: Context): String {
        try {
            val prefCore = SharedPreferenceCore()
            val prefVersion = prefCore.getString(context, "DATA_VERSION")
            if (!prefVersion.isNullOrBlank()) {
                return prefVersion.trim()
            }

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
