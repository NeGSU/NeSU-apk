package com.nexsu.user.core

/**
 * Allowlist management untuk per-access control per-aplikasi.
 * Diadaptkan dari fork-KernelSU policy/allowlist.c.
 * 
 * Fungsi:
 - Menentukan aplikasi yang diizinkan mengakses SU
 - Menentukan aplikasi yang dilarang (deny)
 - Validasi apakah package terdaftar di allowlist/denylist
 */
object KernelAllowlist {

    /** Allowlist - daftar aplikasi yang diizinkan SU */
    private val allowlist: MutableSet<String> = mutableSetOf()

    /** Denylist - daftar aplikasi yang dilarang SU */
    private val denylist: MutableSet<String> = mutableSetOf()

    init {
        // Default allowlist - bisa diisi dari kernel /data/system/packages.list
        // atau dari konfigurasi user di aplikasi
        addDefaultAllowlist()
    }

    /** Menambahkan package ke allowlist */
    fun addPackageAllowlist(packageName: String) {
        allowlist.add(packageName.trim().lowercase())
    }

    /** Menambahkan package ke denylist */
    fun addPackageDenylist(packageName: String) {
        denylist.add(packageName.trim().lowercase())
    }

    /** Menghapus package dari allowlist */
    fun removePackageAllowlist(packageName: String) {
        allowlist.remove(packageName.trim().lowercase())
    }

    /** Mengosongkan allowlist */
    fun clearAllowlist() {
        allowlist.clear()
    }

    /** Mengosongkan denylist */
    fun clearDenylist() {
        denylist.clear()
    }

    /** Cek apakah package diizinkan mengakses SU */
    fun isPackageAllowed(packageName: String): Boolean {
        val pkgLower = packageName.trim().lowercase()

        // Jika di denylist, langsung deny
        if (denylist.contains(pkgLower)) {
            return false
        }

        // Jika di allowlist, izinkan
        // Jika allowlist kosong, izinkan semua (default)
        if (allowlist.isEmpty()) {
            return true
        }

        return allowlist.contains(pkgLower)
    }

    /** Cek apakah package memiliki akses SU */
    fun checkAccess(packageName: String): Boolean {
        return isPackageAllowed(packageName)
    }

    /** Menambahkan default allowlist dari kernel reference */
    private fun addDefaultAllowlist() {
        // Default: system apps dan NexusSU sendiri diizinkan
        // Ini bisa di-override oleh konfigurasi user
        // allowlist.add("com.nexsu.user")
        // Contoh system apps yang biasanya diizinkan:
        // allowlist.add("com.android.settings")
        // allowlist.add("com.android.managedprovisioning")
    }
}