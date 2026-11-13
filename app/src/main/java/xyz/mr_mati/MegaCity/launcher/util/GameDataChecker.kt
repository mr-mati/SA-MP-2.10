package xyz.mr_mati.MegaCity.launcher.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object GameDataChecker {

    @JvmStatic
    fun isGameDataValid(dir: File?): Boolean {
        if (dir == null || !dir.exists() || !dir.isDirectory) return false

        val candidateDirs = listOf(
            dir,
            File(dir, "files"),
            File(dir, "cache"),
            File(dir, "MegaCity"),
            File(dir, "com.rockstargames.gtasa"),
            File(dir, "com.rockstargames.gtasa/files")
        )

        fun checkFileExistsCaseInsensitive(parent: File, relativePath: String): Boolean {
            val fileDirect = File(parent, relativePath)
            if (fileDirect.exists() && fileDirect.length() > 0L) return true

            val parts = relativePath.split('/', '\\')
            var current = parent
            for (part in parts) {
                if (!current.exists() || !current.isDirectory) return false
                val children = current.listFiles() ?: return false
                val match = children.firstOrNull { it.name.equals(part, ignoreCase = true) }
                    ?: return false
                current = match
            }
            return current.exists() && current.length() > 0L
        }

        fun hasValidFile(vararg relativePaths: String): Boolean {
            for (base in candidateDirs) {
                if (!base.exists()) continue
                for (path in relativePaths) {
                    if (checkFileExistsCaseInsensitive(base, path)) {
                        return true
                    }
                }
            }
            return false
        }

        val hasGtaInt = hasValidFile("texdb/gta_int.img", "texdb/gta_int/gta_int.img", "gta_int.img")
        val hasGta3 = hasValidFile("texdb/gta3.img", "texdb/gta3/gta3.img", "gta3.img")
        val hasPlayer = hasValidFile("texdb/player.img", "texdb/player/player.img", "player.img")
        val hasSampImg = hasValidFile("texdb/samp.img", "texdb/samp/samp.img", "SAMP/samp.img", "samp.img")
        val hasSampCol = hasValidFile("SAMP/SAMPCOL.img", "texdb/SAMPCOL.img", "SAMPCOL.img", "sampcol.img")

        return hasGtaInt && hasGta3 && hasPlayer && hasSampImg && hasSampCol
    }

    @JvmStatic
    fun isAnyGameDataValid(dirs: List<File?>): Boolean {
        for (dir in dirs) {
            if (isGameDataValid(dir)) {
                return true
            }
        }
        return false
    }

    suspend fun isAnyGameDataValidAsync(dirs: List<File?>): Boolean = withContext(Dispatchers.IO) {
        isAnyGameDataValid(dirs)
    }

    @JvmStatic
    fun findValidGameDataDir(dirs: List<File?>): File? {
        for (dir in dirs) {
            if (isGameDataValid(dir)) {
                return dir
            }
        }
        return null
    }

    suspend fun findValidGameDataDirAsync(dirs: List<File?>): File? = withContext(Dispatchers.IO) {
        findValidGameDataDir(dirs)
    }
}
