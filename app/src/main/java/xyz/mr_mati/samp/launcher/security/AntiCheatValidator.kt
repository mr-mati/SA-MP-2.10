package xyz.mr_mati.samp.launcher.security

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.zip.CRC32

sealed class AntiCheatResult {
    object Passed : AntiCheatResult()
    data class Blocked(val reason: String, val corruptedFiles: List<String>) : AntiCheatResult()
}

object AntiCheatValidator {
    private const val TAG = "SAMP_AntiCheat"

    private val FORBIDDEN_EXTENSIONS = listOf(
        ".cs", ".csi", ".csa", ".fxt", ".cleo", ".asi", ".lua", ".sf"
    )
    private val FORBIDDEN_DIRS = listOf(
        "cleo", "modloader", "moonloader"
    )
    private val CRITICAL_DATA_FILES = listOf(
        "data/handling.cfg",
        "data/weapon.dat",
        "anim/ped.ifp",
        "data/vehicles.ide",
        "data/peds.ide"
    )

    suspend fun verifyGameData(context: Context): AntiCheatResult = withContext(Dispatchers.IO) {
        val candidatePaths = listOfNotNull(
            context.getExternalFilesDir(null),
            File(context.filesDir, "")
        )

        var passedCheck = false
        val foundCheatFiles = mutableListOf<String>()

        for (baseDir in candidatePaths) {
            if (!baseDir.exists()) continue
            passedCheck = true

            // 1A. Forbidden CLEO & Mod File Scan
            scanDirectory(baseDir, foundCheatFiles)

            // 1B. Critical Game Data Tamper Check
            for (relativePath in CRITICAL_DATA_FILES) {
                val file = File(baseDir, relativePath)
                val sampFile = File(baseDir, "SAMP/${File(relativePath).name}")

                checkCriticalFile(file)
                checkCriticalFile(sampFile)
            }
        }

        if (!passedCheck) {
            return@withContext AntiCheatResult.Passed // Game data not found at all, let GameDataChecker handle it
        }

        if (foundCheatFiles.isNotEmpty()) {
            Log.w(TAG, "Blocked due to unauthorized CLEO/Mods: $foundCheatFiles")
            return@withContext AntiCheatResult.Blocked(
                reason = context.getString(xyz.mr_mati.samp.R.string.anticheat_unauthorized_files),
                corruptedFiles = foundCheatFiles
            )
        }

        Log.i(TAG, "AntiCheat Passed.")
        return@withContext AntiCheatResult.Passed
    }

    private fun scanDirectory(dir: File, foundCheats: MutableList<String>) {
        if (!dir.isDirectory) return

        val files = dir.listFiles() ?: return
        for (f in files) {
            val nameLower = f.name.lowercase()
            if (f.isDirectory) {
                if (FORBIDDEN_DIRS.any { nameLower == it }) {
                    foundCheats.add(f.absolutePath)
                } else {
                    scanDirectory(f, foundCheats)
                }
            } else {
                if (FORBIDDEN_EXTENSIONS.any { nameLower.endsWith(it) }) {
                    foundCheats.add(f.absolutePath)
                }
                if (nameLower.endsWith(".so") && nameLower != "libsamp.so" && nameLower != "libbass.so") {
                    foundCheats.add(f.absolutePath)
                }
            }
        }
    }

    private fun checkCriticalFile(file: File) {
        if (file.exists()) {
            val crc = calculateCrc32(file)
            Log.d(TAG, "Critical File CRC32: ${file.name} -> $crc | Size: ${file.length()}")
            
            // Allow standard game data files to exist without marking them as corrupted.
            // We only log their CRC32/Size for debugging.
            // If you want to strictly block modified files in the future, 
            // you can compare `crc` against a list of allowed CRC32 hashes here.
        }
    }

    private fun calculateCrc32(file: File): Long {
        return try {
            val crc32 = CRC32()
            FileInputStream(file).use { fis ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (fis.read(buffer).also { bytesRead = it } != -1) {
                    crc32.update(buffer, 0, bytesRead)
                }
            }
            crc32.value
        } catch (e: Exception) {
            0L
        }
    }

    suspend fun autoFixAndClean(corruptedFiles: List<String>) = withContext(Dispatchers.IO) {
        for (path in corruptedFiles) {
            try {
                val f = File(path)
                if (f.exists()) {
                    if (f.isDirectory) {
                        f.deleteRecursively()
                    } else {
                        f.delete()
                    }
                    Log.i(TAG, "Deleted unauthorized file: $path")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
