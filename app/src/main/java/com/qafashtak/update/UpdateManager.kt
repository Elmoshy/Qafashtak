package com.qafashtak.update

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks GitHub Releases for a newer build and installs it.
 *
 * The repository must be publicly readable, otherwise anonymous checks get a 404.
 */
object UpdateManager {
    private const val REPO = "Elmoshy/Qafashtak"
    private const val API = "https://api.github.com/repos/$REPO/releases/latest"
    private const val APK_ASSET = "Qafashtak.apk"

    data class Release(
        val tag: String,
        val versionName: String,
        val versionCode: Int,
        val notes: String,
        val apkUrl: String
    )

    fun installedVersionCode(context: Context): Int {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) {
            info.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
    }

    /** Returns the latest release when it is newer than the installed build, otherwise null. */
    fun latest(context: Context): Release? {
        val json = JSONObject(request(API))
        if (json.optBoolean("draft") || json.optBoolean("prerelease")) return null

        val tag = json.optString("tag_name")
        val versionCode = Regex("(\\d+)$").find(tag)?.groupValues?.get(1)?.toIntOrNull() ?: return null
        if (versionCode <= installedVersionCode(context)) return null

        val assets = json.optJSONArray("assets") ?: return null
        var url: String? = null
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            if (asset.optString("name") == APK_ASSET) {
                url = asset.optString("browser_download_url")
                break
            }
        }
        if (url.isNullOrBlank()) return null

        return Release(
            tag = tag,
            versionName = tag.removePrefix("v"),
            versionCode = versionCode,
            notes = json.optString("body"),
            apkUrl = url
        )
    }

    /** Downloads the APK into the app cache and reports progress from 0 to 100. */
    fun download(context: Context, release: Release, onProgress: (Int) -> Unit): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val file = File(dir, "qafashtak-${release.versionCode}.apk")
        if (file.exists()) file.delete()

        val connection = open(release.apkUrl)
        val total = connection.contentLengthLong
        var copied = 0L
        connection.inputStream.use { input ->
            FileOutputStream(file).use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    copied += read
                    if (total > 0) onProgress((copied * 100 / total).toInt().coerceIn(0, 100))
                }
            }
        }
        if (file.length() == 0L) throw IllegalStateException("الملف اللي نزل فاضي")
        onProgress(100)
        return file
    }

    /** Opens the system installer for the downloaded APK. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun request(url: String): String {
        val connection = open(url)
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Qafashtak-Android")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
}
