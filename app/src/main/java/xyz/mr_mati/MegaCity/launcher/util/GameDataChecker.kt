package xyz.mr_mati.MegaCity.launcher.util

import java.io.File

object GameDataChecker {

    @JvmStatic
    fun isGameDataValid(dir: File?): Boolean {
        if (dir == null || !dir.exists() || !dir.isDirectory) return false

        val subPrefixes = listOf("", "files/", "cache/", "MegaCity/")

        fun hasValidFile(vararg relativePaths: String): Boolean {
            for (prefix in subPrefixes) {
                for (path in relativePaths) {
                    val f = File(dir, "$prefix$path")
                    if (f.exists() && f.length() > 0L) {
                        return true
                    }
                }
            }
            return false
        }

        // Must have all 5 required files with size > 0
        val hasGtaInt = hasValidFile("texdb/gta_int.img", "texdb/gta_int/gta_int.img", "gta_int.img")
        val hasGta3 = hasValidFile("texdb/gta3.img", "texdb/gta3/gta3.img", "gta3.img")
        val hasPlayer = hasValidFile("texdb/player.img", "texdb/player/player.img", "player.img")
        val hasSampImg = hasValidFile("texdb/samp.img", "texdb/samp/samp.img", "SAMP/samp.img", "samp.img")
        val hasSampCol = hasValidFile("SAMP/SAMPCOL.img", "texdb/SAMPCOL.img", "SAMPCOL.img")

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

    @JvmStatic
    fun findValidGameDataDir(dirs: List<File?>): File? {
        for (dir in dirs) {
            if (isGameDataValid(dir)) {
                return dir
            }
        }
        return null
    }
}
