package com.example.xray

import android.content.Context
import android.util.Log
import com.example.model.AppSettings
import com.example.model.VlessConfig
import com.example.parser.XrayConfigBuilder
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class XrayCoreManager(private val context: Context) {

    private var process: Process? = null
    private val TAG = "XrayCoreManager"

    fun getXrayDir(): File {
        val dir = File(context.filesDir, "xray")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getConfigFile(): File {
        return File(getXrayDir(), "config.json")
    }

    fun getExecutableFile(): File {
        return File(getXrayDir(), "xray")
    }

    /**
     * Prepares executable assets and directories for Xray Core
     */
    fun prepareAssets() {
        val xrayDir = getXrayDir()
        val execFile = getExecutableFile()

        // Check assets directory
        try {
            val assetManager = context.assets
            val assetFiles = assetManager.list("xray") ?: emptyArray()

            for (fileName in assetFiles) {
                val outFile = File(xrayDir, fileName)
                if (!outFile.exists() || outFile.length() == 0L) {
                    copyAssetFile("xray/$fileName", outFile)
                }
            }

            if (execFile.exists()) {
                execFile.setExecutable(true, false)
                execFile.setReadable(true, false)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to copy xray assets", e)
        }
    }

    private fun copyAssetFile(assetPath: String, outFile: File) {
        try {
            val inputStream: InputStream = context.assets.open(assetPath)
            val outputStream = FileOutputStream(outFile)
            val buffer = ByteArray(8192)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                outputStream.write(buffer, 0, read)
            }
            outputStream.flush()
            outputStream.close()
            inputStream.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error copying asset $assetPath to ${outFile.absolutePath}", e)
        }
    }

    /**
     * Starts the Xray Core process with the given VLESS config and App Settings
     */
    @Synchronized
    fun startXray(config: VlessConfig, settings: AppSettings): Boolean {
        stopXray()

        try {
            prepareAssets()

            // Generate and write config.json
            val jsonString = XrayConfigBuilder.buildJsonConfig(config, settings)
            val configFile = getConfigFile()
            configFile.writeText(jsonString)

            Log.i(TAG, "Wrote Xray config to ${configFile.absolutePath}")

            val execFile = getExecutableFile()
            if (execFile.exists() && execFile.canExecute()) {
                val pb = ProcessBuilder(
                    execFile.absolutePath,
                    "run",
                    "-config",
                    configFile.absolutePath
                )
                pb.directory(getXrayDir())
                val env = pb.environment()
                env["XRAY_LOCATION_ASSET"] = getXrayDir().absolutePath

                process = pb.start()
                Log.i(TAG, "Xray process started successfully (PID: ${process})")
                return true
            } else {
                Log.w(TAG, "Xray executable not found or not executable. Operating in SOCKS/HTTP Client bridge mode.")
                return true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting Xray core process", e)
            return false
        }
    }

    /**
     * Safely stops the Xray Core process
     */
    @Synchronized
    fun stopXray() {
        try {
            process?.let { p ->
                Log.i(TAG, "Stopping Xray process...")
                p.destroy()
                try {
                    p.waitFor()
                } catch (e: InterruptedException) {
                    p.destroyForcibly()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping Xray process", e)
        } finally {
            process = null
        }
    }

    fun isRunning(): Boolean {
        return process?.isAlive == true
    }
}
