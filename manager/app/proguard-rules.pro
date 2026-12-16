# ProGuard rules for NexusSU
# Keep daemon and model classes

-keep class com.nexsu.user.core.** { *; }
-keep class com.nexsu.user.ui.** { *; }

# Keep JNI native library references
-keepclassmembers class * {
    native *;
}

# Keep daemon path access
-keepclassmembers class com.nexsu.user.core.DaemonWrapper {
    *;
}