package xyz.mr_mati.samp.launcher.util

object StreamerMasking {

    fun maskIp(ip: String, isStreamerMode: Boolean): String {
        if (!isStreamerMode || ip.isBlank()) return ip
        if (ip.contains(".")) {
            val parts = ip.split(".")
            if (parts.size == 4) {
                return "${parts[0]}.***.***.${parts[3]}"
            }
            return ip.substring(0, (ip.length / 2).coerceAtLeast(1)) + ".***.ir"
        }
        return ip.substring(0, (ip.length / 3).coerceAtLeast(1)) + "****"
    }

    fun maskPassword(password: String, isStreamerMode: Boolean): String {
        if (!isStreamerMode || password.isBlank()) return password
        return "••••••••"
    }
}
