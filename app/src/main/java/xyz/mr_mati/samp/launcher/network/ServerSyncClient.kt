package xyz.mr_mati.samp.launcher.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class OfficialServerDto(
    val id: String,
    val name: String,
    val ip: String,
    val port: Int,
    val password: String,
    val isPinned: Boolean,
    val isFeatured: Boolean,
    val isOfficial: Boolean
)

object ServerSyncClient {
    private const val API_URL_1 = "http://185.204.170.199:8080/api/servers"
    private const val API_URL_2 = "http://185.204.170.199:8000/api/servers"
    private const val API_URL_3 = "https://samp-mobile.shop/api/servers"
    private const val API_URL_4 = "https://play.megacity.ir/api/servers"

    suspend fun fetchOfficialServersFromNetwork(): List<OfficialServerDto> = withContext(Dispatchers.IO) {
        val urlsToTry = listOf(API_URL_1, API_URL_2, API_URL_3, API_URL_4)

        for (urlStr in urlsToTry) {
            try {
                val url = URL(urlStr)
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.requestMethod = "GET"
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 11; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                conn.setRequestProperty("Accept", "application/json, text/plain, */*")
                conn.useCaches = false

                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream))
                    val text = reader.readText()
                    conn.disconnect()

                    val jsonArray = JSONArray(text)
                    val result = mutableListOf<OfficialServerDto>()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val ip = obj.optString("ip", "").trim()
                        if (ip.isBlank()) continue

                        result.add(
                            OfficialServerDto(
                                id = obj.optString("id", ""),
                                name = obj.optString("name", "Official Server"),
                                ip = ip,
                                port = obj.optInt("port", 7777),
                                password = obj.optString("password", ""),
                                isPinned = obj.optBoolean("is_pinned", false),
                                isFeatured = obj.optBoolean("is_featured", false),
                                isOfficial = obj.optBoolean("is_official", true)
                            )
                        )
                    }
                    if (result.isNotEmpty()) return@withContext result
                } else {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                // Try next URL
            }
        }
        return@withContext emptyList()
    }

    fun getDefaultPresetServers(): List<OfficialServerDto> {
        return listOf(
            OfficialServerDto("srv_ir_alpha", "Alpha Roleplay (آلفا رول پلی)", "play.alpharp.ir", 7777, "", true, true, true),
            OfficialServerDto("srv_ir_sunset", "Sunset Roleplay (سانست رول پلی)", "play.sunsetrp.ir", 7777, "", false, false, true),
            OfficialServerDto("srv_ir_life", "Life Roleplay (لایف رول پلی)", "play.liferp.ir", 7777, "", false, false, true),
            OfficialServerDto("srv_ir_persia", "Persia Roleplay (پرشیا رول پلی)", "play.persiarp.ir", 7777, "", false, false, true),
            OfficialServerDto("srv_ir_agsa", "AGSA Roleplay (ای جی اس ای)", "play.agsa.ir", 7777, "", false, false, true),
            OfficialServerDto("srv_eu_sacnr", "SACNR - Cops And Robbers (Europe)", "server.sacnr.com", 7777, "", false, false, true),
            OfficialServerDto("srv_eu_wtls", "WTLS - Welcome To Los Santos (Europe)", "s1.gta-multiplayer.cz", 7777, "", false, false, true),
            OfficialServerDto("srv_eu_lsrp", "LS-RP - Los Santos Roleplay (Europe)", "server.ls-rp.com", 7777, "", false, false, true),
            OfficialServerDto("srv_eu_horizon", "Horizon Roleplay (Europe)", "play.hz-rp.com", 7777, "", false, false, true),
            OfficialServerDto("srv_eu_soly", "Soly Roleplay (Europe)", "server.soly-rp.com", 7777, "", false, false, true)
        )
    }
}
