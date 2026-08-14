package com.shadowamitendu.simpleattendance.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
data class GitHubRelease(
    val tagName: String,
    val body: String,
    val htmlUrl: String
)

data class UpdateResult(
    val isUpdateAvailable: Boolean,
    val latestVersion: String,
    val description: String?,
    val downloadUrl: String
)

object UpdateChecker {

    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun check(currentVersionName: String): UpdateResult = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.github.com/repos/ShadowAmitendu/Simple-Attendance/releases/latest")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("HTTP Error: ${response.code}")

            val body = response.body?.string() ?: throw Exception("Empty response body")
            val release = json.decodeFromString<GitHubRelease>(body)

            val latestVer = release.tagName.replace("v", "")
            val isNewer = compareVersions(latestVer, currentVersionName)

            UpdateResult(
                isUpdateAvailable = isNewer,
                latestVersion = latestVer,
                description = release.body,
                downloadUrl = release.htmlUrl
            )
        }
    }

    private fun compareVersions(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }

        val size = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until size) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
