package com.novastream.app.addons.stremio

import org.json.JSONArray
import org.json.JSONObject

data class StremioAddonManifest(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val resources: Set<String>,
    val types: Set<String>,
    val idPrefixes: List<String>
)

data class StremioStream(
    val name: String?,
    val title: String?,
    val url: String?,
    val infoHash: String?,
    val fileIdx: Int?,
    val behaviorHints: JSONObject?
) {
    val isTorrent: Boolean get() = !infoHash.isNullOrBlank()
    val displayName: String get() = title ?: name ?: if (isTorrent) "Torrent source" else "Direct stream"
}

object StremioManifestParser {
    fun parse(jsonText: String): Result<StremioAddonManifest> = runCatching {
        require(jsonText.length <= 256_000) { "Manifest is too large" }
        val json = JSONObject(jsonText)
        val id = json.getString("id")
        val name = json.getString("name")
        val version = json.getString("version")
        require(id.isNotBlank() && name.isNotBlank() && version.isNotBlank()) {
            "Manifest must include id, name and version"
        }
        val resourcesJson = json.optJSONArray("resources") ?: JSONArray()
        val resources = (0 until resourcesJson.length()).mapNotNull { index ->
            val item = resourcesJson.opt(index)
            when (item) {
                is String -> item
                is JSONObject -> item.optString("name").takeIf(String::isNotBlank)
                else -> null
            }
        }.toSet()
        val typesJson = json.optJSONArray("types") ?: JSONArray()
        val types = (0 until typesJson.length()).mapNotNull { typesJson.optString(it) }.toSet()
        val prefixesJson = json.optJSONArray("idPrefixes") ?: JSONArray()
        val prefixes = (0 until prefixesJson.length()).mapNotNull { prefixesJson.optString(it) }
        StremioAddonManifest(
            id = id,
            name = name,
            version = version,
            description = json.optString("description"),
            resources = resources,
            types = types,
            idPrefixes = prefixes
        )
    }
}

object StremioStreamParser {
    fun parse(jsonText: String): List<StremioStream> {
        require(jsonText.length <= 1_000_000) { "Stream response is too large" }
        val root = JSONObject(jsonText)
        val array = root.optJSONArray("streams") ?: JSONArray()
        return (0 until array.length()).mapNotNull { i ->
            val item = array.optJSONObject(i) ?: return@mapNotNull null
            val url = item.optString("url").takeIf { it.startsWith("https://", true) }
            val infoHash = item.optString("infoHash").takeIf { it.matches(Regex("(?i)([a-f0-9]{40}|[a-z2-7]{32})")) }
            if (url == null && infoHash == null) return@mapNotNull null
            StremioStream(
                name = item.optString("name").takeIf(String::isNotBlank),
                title = item.optString("title").takeIf(String::isNotBlank),
                url = url,
                infoHash = infoHash,
                fileIdx = if (item.has("fileIdx")) item.optInt("fileIdx") else null,
                behaviorHints = item.optJSONObject("behaviorHints")
            )
        }
    }
}
