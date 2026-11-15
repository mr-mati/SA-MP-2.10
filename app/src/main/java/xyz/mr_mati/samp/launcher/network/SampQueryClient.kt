package xyz.mr_mati.samp.launcher.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class SampServerQueryInfo(
    val serverName: String,
    val players: Int,
    val maxPlayers: Int,
    val gamemode: String,
    val hasPassword: Boolean,
    val pingMs: Int
)

object SampQueryClient {

    suspend fun queryServer(ipStr: String, port: Int, timeoutMs: Int = 1800): SampServerQueryInfo? = withContext(Dispatchers.IO) {
        var socket: DatagramSocket? = null
        try {
            val address = InetAddress.getByName(ipStr)
            val ipBytes = address.address
            if (ipBytes.size != 4) return@withContext null

            // Construct SA-MP query packet ('i' opcode)
            // 'S', 'A', 'M', 'P', IP[0], IP[1], IP[2], IP[3], Port_low, Port_high, 'i'
            val requestData = ByteArray(11)
            requestData[0] = 'S'.code.toByte()
            requestData[1] = 'A'.code.toByte()
            requestData[2] = 'M'.code.toByte()
            requestData[3] = 'P'.code.toByte()
            requestData[4] = ipBytes[0]
            requestData[5] = ipBytes[1]
            requestData[6] = ipBytes[2]
            requestData[7] = ipBytes[3]
            requestData[8] = (port and 0xFF).toByte()
            requestData[9] = ((port shr 8) and 0xFF).toByte()
            requestData[10] = 'i'.code.toByte()

            socket = DatagramSocket()
            socket.soTimeout = timeoutMs

            val sendPacket = DatagramPacket(requestData, requestData.size, address, port)
            val receiveData = ByteArray(1024)
            val receivePacket = DatagramPacket(receiveData, receiveData.size)

            val startTime = System.currentTimeMillis()
            socket.send(sendPacket)
            socket.receive(receivePacket)
            val endTime = System.currentTimeMillis()
            val ping = (endTime - startTime).toInt()

            val len = receivePacket.length
            if (len < 11) return@withContext null

            val buffer = ByteBuffer.wrap(receiveData, 11, len - 11).order(ByteOrder.LITTLE_ENDIAN)

            val hasPassword = buffer.get().toInt() != 0
            val players = buffer.short.toInt() and 0xFFFF
            val maxPlayers = buffer.short.toInt() and 0xFFFF

            val hostNameLen = buffer.int
            if (hostNameLen < 0 || hostNameLen > buffer.remaining()) return@withContext null
            val hostNameBytes = ByteArray(hostNameLen)
            buffer.get(hostNameBytes)
            val hostname = String(hostNameBytes, Charsets.UTF_8)

            val gamemodeLen = buffer.int
            if (gamemodeLen < 0 || gamemodeLen > buffer.remaining()) {
                return@withContext SampServerQueryInfo(
                    serverName = hostname,
                    players = players,
                    maxPlayers = maxPlayers,
                    gamemode = "",
                    hasPassword = hasPassword,
                    pingMs = ping
                )
            }
            val gamemodeBytes = ByteArray(gamemodeLen)
            buffer.get(gamemodeBytes)
            val gamemode = String(gamemodeBytes, Charsets.UTF_8)

            return@withContext SampServerQueryInfo(
                serverName = hostname,
                players = players,
                maxPlayers = maxPlayers,
                gamemode = gamemode,
                hasPassword = hasPassword,
                pingMs = ping
            )
        } catch (e: Exception) {
            return@withContext null
        } finally {
            socket?.close()
        }
    }
}
