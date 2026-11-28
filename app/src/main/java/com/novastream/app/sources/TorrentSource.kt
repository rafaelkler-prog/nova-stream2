package com.novastream.app.sources

import java.net.URI

data class MagnetDescriptor(
    val infoHash: String,
    val displayName: String?,
    val trackers: List<String>
)

object MagnetLinkParser {
    fun parse(raw: String): Result<MagnetDescriptor> = runCatching {
        require(raw.startsWith("magnet:?", ignoreCase = true)) { "Not a magnet URI" }
        val uri = URI(raw)
        val params = uri.rawQuery.orEmpty().split("&").mapNotNull { part ->
            val bits = part.split("=", limit = 2)
            if (bits.size == 2) bits[0] to java.net.URLDecoder.decode(bits[1], "UTF-8") else null
        }
        val xt = params.firstOrNull { it.first == "xt" }?.second
            ?: error("Magnet link is missing xt")
        val hash = xt.substringAfter("urn:btih:", "")
        require(hash.matches(Regex("(?i)([a-f0-9]{40}|[a-z2-7]{32})"))) { "Unsupported or invalid BitTorrent info-hash" }
        MagnetDescriptor(
            infoHash = hash,
            displayName = params.firstOrNull { it.first == "dn" }?.second,
            trackers = params.filter { it.first == "tr" }.map { it.second }
        )
    }
}

/**
 * Adapter boundary for a separately reviewed, Android-compatible torrent engine.
 * The app must only resolve/play files that the user is authorized to access.
 */
interface AuthorizedTorrentResolver {
    suspend fun resolveAuthorizedMagnet(magnet: MagnetDescriptor): Result<List<ResolvedMediaSource>>
}

data class ResolvedMediaSource(
    val title: String,
    val httpsUrl: String,
    val mimeType: String? = null,
    val sizeBytes: Long? = null
) {
    init { require(httpsUrl.startsWith("https://", ignoreCase = true)) }
}
