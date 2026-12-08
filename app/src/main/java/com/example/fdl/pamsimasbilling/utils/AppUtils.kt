package com.example.fdl.pamsimasbilling

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.security.MessageDigest

object AppUtils {

    private const val K1 = "64ac0eaf8a4536829ce9b518eb2255cd8615c2ca455df91f0d97a62864f8e6fb"
    
    fun sigHash(ctx: Context): String {
        return try {
            val sigs = getSig(ctx) ?: return ""
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(sigs[0].toByteArray())
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) { "" }
    }

    private fun getSig(ctx: Context): Array<android.content.pm.Signature>? {
        return try {
            if (Build.VERSION.SDK_INT >= 28) {
                ctx.packageManager.getPackageInfo(
                    ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES
                ).signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                ctx.packageManager.getPackageInfo(
                    ctx.packageName, PackageManager.GET_SIGNATURES
                ).signatures
            }
        } catch (e: Exception) { null }
    }

    fun ok(ctx: Context): Boolean {
        // ✅ CEK MODE DEBUG TANPA BuildConfig (pakai FLAG_DEBUGGABLE)
        val isDebug = (ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebug) return true

        // Mode Release: cek signature ketat pakai K1
        val h = sigHash(ctx)
        return h.isNotEmpty() && h == K1
    }

    fun env(ctx: Context): Boolean {
        val p = listOf(
            "/system/bin/su", "/system/xbin/su", "/sbin/su",
            "/su/bin/su", "/data/local/xbin/su", "/data/local/bin/su",
            "/system/app/Superuser.apk", "/system/xbin/daemonsu"
        )
        if (p.any { File(it).exists() }) return false
        if (Build.TAGS?.contains("test-keys") == true) return false
        if (Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("google_sdk")
            || Build.MANUFACTURER.contains("Genymotion")
        ) return false
        return true
    }
}