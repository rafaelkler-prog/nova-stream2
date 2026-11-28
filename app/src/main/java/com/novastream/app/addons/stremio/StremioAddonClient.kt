package com.novastream.app.addons.stremio

import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Read-only Stremio add-on protocol client.
 * It fetches declarative manifests and stream JSON; it never executes add-on code.
 */
class StremioAddonClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    fun validateBaseUrl(raw: String): Result<String> = runCatching {
        val uri = URI(raw.trim())
        require(uri.scheme.equals("https", true)) { "Only HTTPS add-ons are accepted" }
        val host = uri.host?.lowercase() ?: error("Invalid host")
        require(!isPrivateHost(host)) { "Private/local network hosts are not allowed" }
        uri.toString().trimEnd('/')
    }

    fun fetchManifest(rawBaseUrl: String): Result<StremioAddonManifest> = runCatching {
        val base = validateBaseUrl(rawBaseUrl).getOrThrow()
        val text = get("$base/manifest.json", 256_000)
        StremioManifestParser.parse(text).getOrThrow()
    }

    fun fetchStreams(
        rawBaseUrl: String,
        type: String,
        mediaId: String
    ): Result<List<StremioStream>> = runCatching {
        require(type == "movie" || type == "series") { "Unsupported media type" }
        require(mediaId.isNotBlank() && mediaId.length <= 180) { "Invalid media id" }
        val base = validateBaseUrl(rawBaseUrl).getOrThrow()
        val safeId = URLEncoder.encode(mediaId, Charsets.UTF_8.name()).replace("+", "%20")
        val text = get("$base/stream/$type/$safeId.json", 1_000_000)
        StremioStreamParser.parse(text)
    }

    private fun get(url: String, maxBytes: Int): String {
        val request = Request.Builder().url(url).header("Accept", "application/json").build()
        http.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Add-on returned HTTP ${response.code}" }
            val body = response.body ?: error("Empty response")
            val contentLength = body.contentLength()
            require(contentLength < 0 || contentLength <= maxBytes) { "Response too large" }
            val text = body.string()
            require(text.toByteArray(Charsets.UTF_8).size <= maxBytes) { "Response too large" }
            return text
        }
    }

    private fun isPrivateHost(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".local") || host == "::1" ||
            host == "127.0.0.1" || host == "0.0.0.0") return true
        if (host.startsWith("10.") || host.startsWith("192.168.") ||
            host.startsWith("169.254.")) return true
        val parts = host.split(".")
        if (parts.size == 4 && parts.all { part -> part.toIntOrNull()?.let { it in 0..255 } == true }) {
            val a = parts[0].toInt()
            val b = parts[1].toInt()
            if (a == 172 && b in 16..31) return true
        }
        return false
    }
}
