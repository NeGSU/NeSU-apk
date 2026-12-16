/**
 * Kontrak antarmuka kernel untuk NexusSU.
 * File ini diexport ke userspace melalui JNI (libnexusd.so).
 * 
 * Dibangun berdasarkan kontrak dari KernelSU/NeGSU:
 * - Character device: /dev/nexussu
 * - Baca: satu baris teks NEXUSSU_V<n>
 * - Tulis: <perintah> <argumen...>\n
 */

#pragma once

#include <linux/ioctl.h>

#define NEOSSU_MAGIC 'N'

// Baca status dari kernel
#define NEOSSU_IOCTL_STATUS  _IOW(NEOSSU_MAGIC, 0, char[32])

// Tulis perintah ke kernel
#define NEOSSU_IOCTL_CMD     _IOW(NEOSSU_MAGIC, 1, char[128])

// Daftar modul
#define NEOSSU_IOCTL_MODULE_LIST  _IOW(NEOSSU_MAGIC, 2, char[256])

// Remove modul
#define NEOSSU_IOCTL_MODULE_REMOVE _IOW(NEOSSU_MAGIC, 3, char[64])

// Install modul dari zip path
#define NEOSSU_IOCTL_MODULE_INSTALL _IOW(NEOSSU_MAGIC, 4, char[256])

// Struktur response dari kernel
typedef struct {
    char version[32];
    char state[16];     // active|error|inactive
    char detail[128];   // detail error/info
    int  module_count;
} neossu_status_t;

/**
 * Format respons status dari daemon nexusd:
 * "V<N>|active|detail" atau "V<N>|error|error_message"
 * 
 * Parsing dilakukan di NexusCli.kt via run(context, "status")
 */
