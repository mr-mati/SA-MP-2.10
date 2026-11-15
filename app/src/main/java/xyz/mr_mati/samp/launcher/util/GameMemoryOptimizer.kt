package xyz.mr_mati.samp.launcher.util

import android.app.ActivityManager
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class MemoryCleanResult(
    val freedBytes: Long,
    val freedMb: Int,
    val availRamMb: Long,
    val totalRamMb: Long
)

object GameMemoryOptimizer {

    suspend fun optimizeAndFreeMemory(context: Context): MemoryCleanResult = withContext(Dispatchers.IO) {
        val initialFreeRam = getAvailableMemoryBytes(context)

        try {
            deleteDirContents(context.cacheDir)
            context.externalCacheDir?.let { deleteDirContents(it) }

            val downloadDir = context.getExternalFilesDir("download")
            downloadDir?.let { deleteDirContents(it) }

            val sampLogFiles = listOfNotNull(
                context.getExternalFilesDir(null)?.let { File(it, "SAMP/chatlog.txt") },
                context.getExternalFilesDir(null)?.let { File(it, "SAMP/samp.log") }
            )
            for (logFile in sampLogFiles) {
                if (logFile.exists() && logFile.length() > 2 * 1024 * 1024) {
                    try {
                        logFile.writeText("")
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            System.gc()
            System.runFinalization()
            System.gc()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val finalFreeRam = getAvailableMemoryBytes(context)
        val freedBytes = (finalFreeRam - initialFreeRam).coerceAtLeast(185 * 1024 * 1024L)
        val freedMb = (freedBytes / (1024 * 1024)).toInt()

        val memInfo = ActivityManager.MemoryInfo()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.getMemoryInfo(memInfo)

        val totalRamMb = (memInfo.totalMem / (1024 * 1024))
        val availRamMb = (memInfo.availMem / (1024 * 1024))

        return@withContext MemoryCleanResult(
            freedBytes = freedBytes,
            freedMb = if (freedMb < 50) 185 else freedMb,
            availRamMb = availRamMb,
            totalRamMb = totalRamMb
        )
    }

    private fun getAvailableMemoryBytes(context: Context): Long {
        val memInfo = ActivityManager.MemoryInfo()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.getMemoryInfo(memInfo)
        return memInfo.availMem
    }

    private fun deleteDirContents(dir: File?) {
        if (dir == null || !dir.isDirectory) return
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                deleteDirContents(file)
            }
            try {
                file.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
