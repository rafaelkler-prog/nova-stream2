package com.novastream.app.sources

import com.novastream.app.addons.stremio.StremioStream

enum class SourceTransport { HTTPS, TORRENT }

data class RankedSource(
    val stream: StremioStream,
    val transport: SourceTransport,
    val qualityScore: Int,
    val label: String
)

object SourceRanker {
    /**
     * A transparent heuristic, not a real-time speed test.
     * Actual throughput can only be measured after the user chooses a source.
     */
    fun rank(streams: List<StremioStream>): List<RankedSource> =
        streams.map { stream ->
            val text = listOfNotNull(stream.name, stream.title).joinToString(" ").lowercase()
            val score = when {
                "2160" in text || "4k" in text || "uhd" in text -> 4
                "1080" in text || "fhd" in text -> 3
                "720" in text || "hd" in text -> 2
                "480" in text || "sd" in text -> 1
                else -> 0
            }
            RankedSource(
                stream = stream,
                transport = if (stream.isTorrent) SourceTransport.TORRENT else SourceTransport.HTTPS,
                qualityScore = score,
                label = when (score) {
                    4 -> "4K / UHD"
                    3 -> "1080p"
                    2 -> "720p"
                    1 -> "480p"
                    else -> "Quality unknown"
                }
            )
        }.sortedWith(
            compareByDescending<RankedSource> { it.qualityScore }
                .thenBy { if (it.transport == SourceTransport.HTTPS) 0 else 1 }
        )
}
