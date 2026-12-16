/**
 * Kernel SU integration headers for NexusSU.
 * Based on fork-KernelSU kernel source code.
 * 
 * This header defines the JNI interface contracts that match
 * the kernel's ioctl definitions from throne_tracker.c and ksu.c.
 */

#pragma once

#include <linux/ioctl.h>

/**
 * Magic number for NexusSU kernel operations
 * Derived from KSU_MAGIC in fork-KernelSU
 */
#define NEXUSSU_KERNEL_MAGIC 0x4e585353  // 'NXSS' in hex

/**
 * Ioctl commands matching fork-KernelSU throne_tracker.c
 * These must match the kernel-side definitions exactly.
 */

// Baca status kernel + modul
#define NEXUSSU_IOCTL_STATUS      _IOW(NEXUSSU_KERNEL_MAGIC, 0, struct nexussu_status)

// Tulis perintah ke kernel  
#define NEXUSSU_IOCTL_CMD         _IOW(NEXUSSU_KERNEL_MAGIC, 1, char[128])

// Daftar modul terinstal
#define NEXUSSU_IOCTL_MODULE_LIST _IOW(NEXUSSU_KERNEL_MAGIC, 2, char[512])

// Remove modul berdasarkan ID
#define NEXUSSU_IOCTL_MODULE_REMOVE      _IOW(NEXUSSU_KERNEL_MAGIC, 3, char[64])

// Install modul dari path zip
#define NEXUSSU_IOCTL_MODULE_INSTALL   _IOW(NEXUSSU_KERNEL_MAGIC, 4, char[256])

// Validasi signature APK (seperti apk_sign.c)
#define NEXUSSU_IOCTL_CHECK_SIGNATURE _IOW(NEXUSSU_KERNEL_MAGIC, 5, char[256])

/**
 * Status structure matching kernel response format.
 * Mirip format dari throne_tracker.c crown_manager() dan parse di NexusCli.kt
 */

#define KSU_MAX_PACKAGE_NAME 64

typedef struct {
    char version[16];       // Contoh: "v3.x-00000000"
    char state[16];         // "active", "error", "inactive"
    char detail[128];       // Detail error/success message
    uid_t manager_uid;      // UID yang sedang di-crown
    int  module_count;      // Jumlah modul terinstal
    char modules[8][KSU_MAX_PACKAGE_NAME]; // Daftar modul (8 max)
} nexussu_kernel_response_t;

/**
 * Response state values (mirip konstanta dari ksu.h)
 */
#define NEXUSSU_STATE_ACTIVE   "active"
#define NEXUSSU_STATE_ERROR    "error" 
#define NEXUSSU_STATE_INACTIVE "inactive"

/**
 * JNI native function prototypes
 * Implementasi di libnexusd.so (userspace daemon)
 */

// Baca status dari kernel via /dev/nexussu
extern "C" jstring Java_com_nexsu_user_jninexussu_readStatus(
    JNIEnv *env, jobject thiz);

// Tulis perintah ke kernel
extern "C" jint Java_com_nexsu_user_jninexussu_writeCmd(
    JNIEnv *env, jobject thiz, jstring command);

// Daftar modul
extern "C" jstring Java_com_nexsu_user_jninexussu_listModules(
    JNIEnv *env, jobject thiz);

// Remove modul
extern "C" jint Java_com_nexsu_user_jninexussu_removeModule(
    JNIEnv *env, jobject thiz, jstring moduleId);

// Install modul
extern "C" jint Java_com_nexsu_user_jninexussu_installModule(
    JNIEnv *env, jobject thiz, jstring zipPath);

/**
 * BUILD INSTRUCTIONS (dari kernel/build-all.sh reference):
 * 
 * Untuk build kernel module:
 * make -C /lib/modules/$(uname -r)/build M=$(PWD) modules
 * 
 * Untuk build userspace daemon (ksud):
 * gcc -o ksud ksud.c -lpthread -lssl -lcrypto
 * 
 * Untuk extract ke APK:
 * ndk-build APP=arm64-v8a
 * 
 * File hasil build dimasukkan ke:
 * app/src/main/jniLibs/arm64-v8a/libnexusd.so
 */

#endif // NEXUSSU_KERNEL_H