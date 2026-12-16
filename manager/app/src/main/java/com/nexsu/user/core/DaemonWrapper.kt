package com.nexsu.user.core

import android.content.Context
import android.util.Log
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * Daemon wrapper untuk berkomunikasi dengan kernel melalui nexusd.
 */
object NexusDaemon {

    private fun daemonPath(context: Context): String =
        File(context.applicationInfo.nativeLibraryDir, "libnexusd.so").absolutePath

    private fun runCommand(context: Context, vararg args: String): String {
        return try {
            val process = ProcessBuilder(daemonPath(context), *args)
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream))
                .use { it.readText() }
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                "TIMEOUT"
            } else {
                output.trim()
            }
        } catch (e: Exception) {
            Log.e("NexusDaemon", "Error running command: ${e.message}")
            "ERROR"
        }
    }

    /** Cek apakah libnexusd.so tersedia */
    fun isDaemonAvailable(context: Context): Boolean =
        File(daemonPath(context)).exists()

    fun getStatus(context: Context): String =
        runCommand(context, "status")

    fun listModules(context: Context): String =
        runCommand(context, "module", "list")

    fun removeModule(context: Context, id: String): String =
        runCommand(context, "module", "remove", id)

    fun installModule(context: Context, zipPath: String): String =
        runCommand(context, "module", "install", zipPath)

    /** Parse response dari kernel ke NexusModule list */
    fun parseModuleList(raw: String): List<NexusModule> {
        val modules = mutableListOf<NexusModule>()
        if (raw.isEmpty() || raw == "(") return modules

        raw.lines().forEach { line ->
            val parts = line.split("|", limit = 5)
            if (parts.size >= 4) {
                val status = parts[3]
                modules.add(
                    NexusModule(
                        id = parts[0],
                        name = parts[1],
                        version = parts[2],
                        status = status,
                        author = if (parts.size >= 5) parts[4] else "",
                        description = "",
                        isEnabled = status == "active",
                        requiresRoot = true
                    )
                )
            }
        }
        return modules
    }

    /** Cek apakah APK memiliki signature valid */
    fun checkApkSignature(context: Context, apkPath: String): Boolean {
        val raw = runCommand(context, "check_sig", apkPath)
        return raw == "VALID" || raw == "valid"
    }
}
