package xyz.mr_mati.MegaCity.launcher.util

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object DataMigrationManager {

    private const val TAG = "DataMigrationManager"
    private const val LEGACY_GTA_PATH = "/storage/emulated/0/GTA"

    suspend fun migrateLegacyDataIfNeeded(context: Context, onProgress: ((String) -> Unit)? = null): Boolean = withContext(Dispatchers.IO) {
        try {
            val legacyDir = File(LEGACY_GTA_PATH)
            if (!legacyDir.exists() || !legacyDir.isDirectory) {
                return@withContext false
            }

            val targetDir = context.getExternalFilesDir(null) ?: context.filesDir
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }

            Log.i(TAG, "Legacy GTA directory detected at $LEGACY_GTA_PATH. Checking for migration...")

            val hasLegacyData = File(legacyDir, "TEXT/AMERICAN.GXT").exists() ||
                    File(legacyDir, "text/american.gxt").exists() ||
                    File(legacyDir, "data/gta.dat").exists() ||
                    File(legacyDir, "texdb/gta3.img").exists() ||
                    File(legacyDir, "SAMP").exists()

            if (!hasLegacyData) {
                Log.i(TAG, "Legacy directory is empty or does not contain valid game data.")
                return@withContext false
            }

            onProgress?.invoke("در حال انتقال دیتای قدیمی از /storage/emulated/0/GTA به مسیر جدید...")
            Log.i(TAG, "Starting data migration from $LEGACY_GTA_PATH to ${targetDir.absolutePath}...")

            val success = legacyDir.copyRecursively(targetDir, overwrite = true) { file, exception ->
                Log.e(TAG, "Error copying file ${file.absolutePath}: ${exception.message}")
                OnErrorAction.SKIP
            }

            if (success) {
                Log.i(TAG, "Data migration completed successfully! Cleaning up legacy folder...")
                try {
                    legacyDir.deleteRecursively()
                } catch (e: Exception) {
                    Log.e(TAG, "Could not delete legacy directory: ${e.message}")
                }
                return@withContext true
            } else {
                Log.e(TAG, "Data migration completed with errors.")
                return@withContext false
            }

        } catch (e: Exception) {
            Log.e(TAG, "Data migration failed: ${e.message}", e)
            return@withContext false
        }
    }
}
