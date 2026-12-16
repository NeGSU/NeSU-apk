package com.nexsu.user.core

/**
 * Data class representing a KernelSU module.
 * Dapat dibaca dari output daemon nexusd "module list"
 * atau dari kernel interface /dev/nexussu.
 */
data class NexusModule(
    val id: String,
    val name: String,
    val version: String,
    val status: String = "unknown",
    val author: String = "",
    val description: String = "",
    val isEnabled: Boolean = true,
    val requiresRoot: Boolean = true
) {
    /** Status tampilan untuk UI */
    val displayStatus: String
        get() = when (status) {
            "active" -> "Aktif"
            "installed" -> "Terinstal"
            "error" -> "Error"
            else -> status
        }

    /** Warna status untuk ditampilkan */
    val statusColor: Int
        get() = when (status) {
            "active", "installed" -> 0xFF4CAF50.toInt()
            "error" -> 0xFFF44336.toInt()
            else -> 0xFF9E9E9E.toInt()
        }
}