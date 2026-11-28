package com.novastream.app.addons

/**
 * Minimal manifest contract for NOVA add-ons.
 * This starter intentionally does not execute downloaded code.
 */
data class AddonManifest(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val baseUrl: String,
    val catalogs: List<String> = emptyList(),
    val streamCapabilities: List<String> = emptyList()
)

object AddonManifestValidator {
    fun validate(manifest: AddonManifest): List<String> = buildList {
        if (manifest.id.isBlank()) add("Missing add-on id")
        if (manifest.name.isBlank()) add("Missing add-on name")
        if (manifest.version.isBlank()) add("Missing version")
        if (!manifest.baseUrl.startsWith("https://", ignoreCase = true)) {
            add("Add-on base URL must use HTTPS")
        }
        if (manifest.id.length > 120) add("Add-on id is too long")
    }
}
