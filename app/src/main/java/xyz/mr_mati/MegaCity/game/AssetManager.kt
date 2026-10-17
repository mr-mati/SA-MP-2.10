package xyz.mr_mati.MegaCity.game

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AssetManager {

    init {
        try {
            System.loadLibrary("samp")
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
        }
    }

    external fun nativeRegisterAsset(
        modelId: Int,
        assetType: Int, // 0: Vehicle, 1: Skin, 2: Object
        dffPath: String,
        txdPath: String,
        colPath: String? = null
    ): Boolean

    external fun nativeLoadAsset(modelId: Int): Boolean

    external fun nativeSpawnMiladTower(x: Float, y: Float, z: Float)

    external fun nativeLoadCustomMap(
        idePath: String,
        iplPath: String
    ): Boolean

    external fun nativeRefreshVFS()

    suspend fun prepareMiladTower(
        context: Context,
        x: Float = 1440.0f,
        y: Float = -800.0f,
        z: Float = 120.0f
    ) {
        // Disabled Milad Tower to prevent crashes
        Log.d("AssetManager", "Milad Tower mod is disabled")
    }

    suspend fun loadAndSpawnMiladTower(
        context: Context,
        x: Float = 1440.0f,
        y: Float = -800.0f,
        z: Float = 120.0f
    ) {
        // Disabled Milad Tower to prevent crashes
        Log.d("AssetManager", "Milad Tower mod is disabled")
    }

    private fun copyAssetToFile(context: Context, assetPath: String, destFile: File) {
        if (destFile.exists()) {
            destFile.delete()
        }
        context.assets.open(assetPath).use { inputStream ->
            FileOutputStream(destFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
    }

    suspend fun downloadAndRegisterAsset(
        modelId: Int,
        assetType: Int,
        dffUrl: String,
        txdUrl: String,
        colUrl: String? = null,
        saveDir: File,
        onProgress: (Int) -> Unit = {}
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetDir = if (saveDir.name == "custom_mods") saveDir else File(saveDir.parentFile, "custom_mods")
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }

            val dffFile = File(targetDir, "custom_$modelId.dff")
            val txdFile = File(targetDir, "custom_$modelId.txd")
            var colFile: File? = null

            downloadFile(dffUrl, dffFile)
            onProgress(33)

            downloadFile(txdUrl, txdFile)
            onProgress(66)

            if (!colUrl.isNullOrEmpty()) {
                colFile = File(targetDir, "custom_$modelId.col")
                downloadFile(colUrl, colFile)
            }
            onProgress(100)

            try {
                nativeRefreshVFS()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val isRegistered = nativeRegisterAsset(
                modelId = modelId,
                assetType = assetType,
                dffPath = dffFile.absolutePath,
                txdPath = txdFile.absolutePath,
                colPath = colFile?.absolutePath
            )

            return@withContext isRegistered
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }

    private fun downloadFile(fileUrl: String, destFile: File) {
        val url = URL(fileUrl)
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.requestMethod = "GET"
        connection.connect()

        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            throw Exception("Failed to download $fileUrl: HTTP ${connection.responseCode}")
        }

        connection.inputStream.use { inputStream ->
            FileOutputStream(destFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        connection.disconnect()
    }
}
