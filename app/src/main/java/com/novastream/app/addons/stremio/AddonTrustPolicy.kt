package com.novastream.app.addons.stremio

/**
 * Policy shown to the user before an add-on is installed.
 * Add-ons are remote data providers, not trusted executable plugins.
 */
data class AddonTrustReview(
    val providerName: String,
    val manifestUrl: String,
    val providesCatalogs: Boolean,
    val providesStreams: Boolean,
    val providesSubtitles: Boolean,
    val userConfirmedLegalAccess: Boolean
) {
    fun canInstall(): Boolean =
        manifestUrl.startsWith("https://", true) &&
            providerName.isNotBlank() &&
            userConfirmedLegalAccess &&
            (providesCatalogs || providesStreams || providesSubtitles)
}
