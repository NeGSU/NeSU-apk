package com.nexsu.user.core

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * Utilitas bantu untuk NexusSU.
 * Fungsi-fungsi helper yang digunakan oleh berbagai module.
 */
object NexusUtil {

    /** Mendapatkan package name dari path directory APK */
    fun getPackageNameFromPath(path: String): String? {
        return try {
            val lastSlash = path.lastIndexOf('/')
            if (lastSlash < 0) null
            else {
                val afterSlash = path.substring(lastSlash + 1)
                val lastHyphen = afterSlash.indexOf('-')
                if (lastHyphen < 0) null
                else afterSlash.substring(0, lastHyphen)
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Memformat uid menjadi human readable */
    fun formatUid(uid: Int): String {
        return when {
            uid == 0 -> "ROOT"
            uid >= 10000 -> "User $uid"
            else -> "UID: $uid"
        }
    }

    /** Check apakah sebuah string adalah nilai valid untuk status kernel */
    fun isValidStatus(state: String): Boolean {
        return when (state.trim().lowercase()) {
            "active", "installed", "error" -> true
            else -> false
        }
    }
}