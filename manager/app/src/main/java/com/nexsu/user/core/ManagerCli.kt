package com.nexsu.user.core

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

object ManagerCli {

    private fun daemonPath(context: Context): String =
        File(context.applicationInfo.nativeLibraryDir, "libnexusd.so").absolutePath

    private fun run(context: Context, vararg args: String): Result<String> = try {
        val process = ProcessBuilder(daemonPath(context), *args)
            .redirectErrorStream(true)
            .start()
        val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        val finished = process.waitFor(5, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            Result.failure(IllegalStateException("nexusd tidak merespons"))
        } else {
            Result.success(output.trim())
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun status(context: Context): Result<ManagerStatus> =
        run(context, "status").map { ManagerStatus.parse(it) }

    fun moduleList(context: Context): Result<List<String>> =
        run(context, "module", "list").map { out ->
            if (out.startsWith("(")) emptyList() else out.lines().filter { it.isNotBlank() }
        }

    fun removeModule(context: Context, id: String): Result<String> =
        run(context, "module", "remove", id)
}

data class ManagerStatus(
    val active: Boolean,
    val isError: Boolean,
    val version: String,
    val detail: String
) {
    companion object {
        fun parse(raw: String): ManagerStatus {
            val text = raw.trim()
            val isError = text.isEmpty() || text == "ERROR" || text == "TIMEOUT"
            val active = !isError && text.contains("active", ignoreCase = true)
            return ManagerStatus(active, isError, "unknown", text)
        }
    }
}
