package xyz.mr_mati.samp.launcher.util

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import xyz.mr_mati.samp.launcher.config.Config
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrashReportData(
    val crashType: String,
    val timestamp: String,
    val stacktrace: String,
    val deviceInfo: String,
    val appVersion: String
)

object CrashLogManager {

    private const val LAST_CRASH_FILENAME = "last_crash.json"

    private const val API_URL_1 = "http://185.204.170.199:8080/api/reports"
    private const val API_URL_2 = "http://185.204.170.199:8000/api/reports"
    private const val API_URL_3 = "https://samp-mobile.shop/api/reports"
    private const val API_URL_4 = "https://play.megacity.ir/api/reports"

    /**
     * Initializes the default uncaught exception handler for Java/Kotlin exceptions.
     */
    fun init(context: Context) {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                saveJavaCrash(context, thread, throwable)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                defaultHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    private fun saveJavaCrash(context: Context, thread: Thread, throwable: Throwable) {
        val stackTraceStr = android.util.Log.getStackTraceString(throwable)
        val crashType = "Java Uncaught Exception [${throwable.javaClass.simpleName} in ${thread.name}]"
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val deviceInfo = getDeviceInfo(context)
        val appVersion = Config.CLIENT_VERSION_NAME

        val fullLogs = gatherFullLogContent(context) + "\n\n--- JAVA EXCEPTION STACKTRACE ---\n" + stackTraceStr

        val json = JSONObject().apply {
            put("crash_type", crashType)
            put("timestamp", timestamp)
            put("stacktrace", fullLogs)
            put("device_info", deviceInfo)
            put("app_version", appVersion)
        }

        getCrashFile(context).writeText(json.toString())
    }

    fun getCrashFile(context: Context): File {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        return File(dir, LAST_CRASH_FILENAME)
    }

    fun hasPendingCrashReport(context: Context): Boolean {
        return try {
            val file = getCrashFile(context)
            file.exists() && file.length() > 0
        } catch (e: Exception) {
            false
        }
    }

    fun readPendingCrashReport(context: Context): CrashReportData? {
        return try {
            val file = getCrashFile(context)
            if (!file.exists()) return null
            val content = file.readText()
            val json = JSONObject(content)
            CrashReportData(
                crashType = json.optString("crash_type", "Unknown Crash"),
                timestamp = json.optString("timestamp", ""),
                stacktrace = json.optString("stacktrace", ""),
                deviceInfo = json.optString("device_info", getDeviceInfo(context)),
                appVersion = json.optString("app_version", Config.CLIENT_VERSION_NAME)
            )
        } catch (e: Exception) {
            null
        }
    }

    fun clearPendingCrashReport(context: Context) {
        try {
            val file = getCrashFile(context)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getDeviceInfo(context: Context): String {
        return "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})"
    }

    fun getPlayerNickname(context: Context): String {
        return try {
            val prefCore = SharedPreferenceCore()
            val nick = prefCore.getString(context, "PLAYER_NICK")
            if (!nick.isNullOrEmpty()) nick else "Player"
        } catch (e: Exception) {
            "Player"
        }
    }

    fun gatherFullLogContent(context: Context): String {
        val sb = StringBuilder()
        sb.append("=== PERSIAN SA-MP DEVICE & LAUNCHER INFO ===\n")
        sb.append("Device: ").append(getDeviceInfo(context)).append("\n")
        sb.append("App Version: ").append(Config.CLIENT_VERSION_NAME).append("\n")
        sb.append("Nickname: ").append(getPlayerNickname(context)).append("\n")
        sb.append("Timestamp: ").append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append("\n\n")

        val extDir = context.getExternalFilesDir(null)
        if (extDir != null) {
            val sampLog = File(extDir, "samp_log.txt")
            if (sampLog.exists()) {
                sb.append("=== SAMP LOG (samp_log.txt) ===\n")
                sb.append(readTail(sampLog, 150)).append("\n\n")
            }

            val chatLog = File(extDir, "SAMP/chatlog.txt")
            if (chatLog.exists()) {
                sb.append("=== CHAT LOG (SAMP/chatlog.txt) ===\n")
                sb.append(readTail(chatLog, 50)).append("\n\n")
            }

            val sampLogSub = File(extDir, "SAMP/samp.log")
            if (sampLogSub.exists()) {
                sb.append("=== SAMP LOG SUB (SAMP/samp.log) ===\n")
                sb.append(readTail(sampLogSub, 100)).append("\n\n")
            }
        }

        val logcatSnippet = readLogcatSnippet(60)
        if (logcatSnippet.isNotBlank()) {
            sb.append("=== SYSTEM LOGCAT SNIPPET ===\n")
            sb.append(logcatSnippet).append("\n")
        }

        return sb.toString()
    }

    private fun readTail(file: File, maxLines: Int): String {
        return try {
            val lines = file.readLines()
            val tailLines = if (lines.size > maxLines) lines.takeLast(maxLines) else lines
            tailLines.joinToString("\n")
        } catch (e: Exception) {
            "Error reading log file: ${e.message}"
        }
    }

    private fun readLogcatSnippet(maxLines: Int): String {
        return try {
            val process = Runtime.getRuntime().exec("logcat -d -t $maxLines *:E")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val text = reader.readText()
            process.destroy()
            text.take(4000)
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun uploadCrashReport(
        context: Context,
        reportType: String,
        userDetails: String,
        stackTraceContent: String,
        onResult: (Boolean, String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val nickname = getPlayerNickname(context)
        val deviceInfo = getDeviceInfo(context)
        val appVersion = Config.CLIENT_VERSION_NAME

        val fullTrace = if (stackTraceContent.isNotBlank()) {
            stackTraceContent
        } else {
            gatherFullLogContent(context)
        }

        val payload = JSONObject().apply {
            put("user_name", nickname)
            put("device_info", deviceInfo)
            put("app_version", appVersion)
            put("report_type", reportType)
            put("details", userDetails)
            put("stacktrace", fullTrace)
        }.toString()

        val urlsToTry = listOf(API_URL_1, API_URL_2, API_URL_3, API_URL_4)
        var success = false
        var message = "خطا در ارتباط با سرور"

        for (urlStr in urlsToTry) {
            try {
                val url = URL(urlStr)
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true

                val writer = OutputStreamWriter(conn.outputStream, "UTF-8")
                writer.write(payload)
                writer.flush()
                writer.close()

                if (conn.responseCode == 200 || conn.responseCode == 201) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8"))
                    val respStr = reader.readText()
                    conn.disconnect()

                    val jsonResp = JSONObject(respStr)
                    message = jsonResp.optString("message", "گزارش با موفقیت ارسال شد")
                    success = true
                    break
                } else {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                // Try next URL
            }
        }

        withContext(Dispatchers.Main) {
            onResult(success, message)
        }
    }
}
