package com.novastream.app.addons

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

data class ValidatedAddon(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val manifestUrl: String,
    val catalogs: List<String>,
    val streamTypes: List<String>
)

sealed interface AddonInstallResult {
    data class Success(val addon: ValidatedAddon) : AddonInstallResult
    data class Failure(val reason: String) : AddonInstallResult
}

/**
 * Fetches declarative JSON manifests only. NOVA never downloads or executes add-on code.
 * Providers describe catalog/source endpoints; each endpoint still requires user consent
 * and its own response/schema validation before use.
 */
class AddonInstaller {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    fun validateManifestUrl(rawUrl: String): String? {
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return "Invalid URL"
        if (!uri.scheme.equals("https", true)) return "Only HTTPS manifest URLs are accepted"
        val host = uri.host?.lowercase() ?: return "Missing host"
        if (host == "localhost" || host.endsWith(".local") || host == "127.0.0.1" ||
            host == "0.0.0.0" || host == "::1" || host.startsWith("10.") ||
            host.startsWith("192.168.") || host.startsWith("169.254.") ||
            host.startsWith("172.16.") || host.startsWith("172.17.") ||
            host.startsWith("172.18.") || host.startsWith("172.19.") ||
            host.startsWith("172.2") || host.startsWith("172.30.") || host.startsWith("172.31.")
        ) return "Local/private network hosts are not allowed"
        return uri.toString()
    }

    fun fetchAndValidate(rawUrl: String): AddonInstallResult {
        val safeUrl = validateManifestUrl(rawUrl)
            ?: return AddonInstallResult.Failure("Manifest URL must be a public HTTPS URL")
        return try {
            val request = Request.Builder().url(safeUrl).header("Accept", "application/json").build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return AddonInstallResult.Failure("Provider returned HTTP ${response.code}")
                val body = response.body ?: return AddonInstallResult.Failure("Empty manifest")
                if ((body.contentLength().takeIf { it >= 0 } ?: 0L) > 256_000L) {
                    return AddonInstallResult.Failure("Manifest is larger than 256 KB")
                }
                val jsonText = body.string()
                if (jsonText.length > 256_000) return AddonInstallResult.Failure("Manifest is too large")
                val json = JSONObject(jsonText)
                val id = json.optString("id")
                val name = json.optString("name")
                val version = json.optString("version")
                if (id.isBlank() || name.isBlank() || version.isBlank()) {
                    return AddonInstallResult.Failure("Manifest requires id, name and version")
                }
                val catalogs = json.optJSONArray("catalogs")
                val streams = json.optJSONArray("streamTypes")
                AddonInstallResult.Success(
                    ValidatedAddon(
                        id = id.take(120),
                        name = name.take(120),
                        version = version.take(40),
                        description = json.optString("description").take(1000),
                        manifestUrl = safeUrl,
                        catalogs = (0 until (catalogs?.length() ?: 0)).mapNotNull { catalogs?.optString(it) },
                        streamTypes = (0 until (streams?.length() ?: 0)).mapNotNull { streams?.optString(it) }
                    )
                )
            }
        } catch (e: Exception) {
            AddonInstallResult.Failure(e.message ?: "Could not load manifest")
        }
    }
}
