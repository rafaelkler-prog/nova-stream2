package com.novastream.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class NovaDestination(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Default.Home),
    Discover("discover", "Discover", Icons.Default.Explore),
    Search("search", "Search", Icons.Default.Search),
    Library("library", "Library", Icons.Default.Bookmarks),
    Addons("addons", "Add-ons", Icons.Default.Extension),
    Settings("settings", "Settings", Icons.Default.Settings)
}
