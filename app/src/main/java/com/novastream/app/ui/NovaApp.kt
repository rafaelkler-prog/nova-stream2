package com.novastream.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.novastream.app.playback.NovaPlayerScreen
import com.novastream.app.ui.navigation.NovaDestination
import com.novastream.app.ui.screens.AddonsScreen
import com.novastream.app.ui.screens.ContentDetails
import com.novastream.app.ui.screens.DiscoverScreen
import com.novastream.app.ui.home.HomeScreen
import com.novastream.app.ui.screens.LibraryScreen
import com.novastream.app.ui.screens.SearchScreen
import com.novastream.app.ui.screens.SettingsScreen
import com.novastream.app.ui.theme.Cyan
import com.novastream.app.ui.theme.Ink
import com.novastream.app.ui.theme.Muted
import com.novastream.app.ui.theme.Purple

@Composable
fun NovaApp(viewModel: AppViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = NovaDestination.entries.firstOrNull { it.route == backStack?.destination?.route }

    var query by rememberSaveable { mutableStateOf("") }
    var selectedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var playerRequest by remember { mutableStateOf<Pair<String, String>?>(null) }

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF10142B), Ink, Color(0xFF17102B)))
        )
    ) {
        Column(Modifier.fillMaxSize()) {
            NovaTopBar()
            NavHost(
                navController = navController,
                startDestination = NovaDestination.Home.route,
                modifier = Modifier.weight(1f),
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() }
            ) {
                composable(NovaDestination.Home.route) { HomeScreen(onOpen = { selectedTitle = it }) }
                composable(NovaDestination.Discover.route) { DiscoverScreen(onOpen = { selectedTitle = it }) }
                composable(NovaDestination.Search.route) {
                    SearchScreen(viewModel.tmdb, query, { query = it }, onOpen = { selectedTitle = it })
                }
                composable(NovaDestination.Library.route) { LibraryScreen() }
                composable(NovaDestination.Addons.route) { AddonsScreen() }
                composable(NovaDestination.Settings.route) { SettingsScreen() }
            }
            NovaBottomBar(selected = current) { dest ->
                navController.navigate(dest.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        selectedTitle?.let { title ->
            ContentDetails(
                title = title,
                onClose = { selectedTitle = null },
                onPlay = { url -> playerRequest = title to url }
            )
        }
        playerRequest?.let { request ->
            NovaPlayerScreen(
                httpsStreamUrl = request.second,
                title = request.first,
                onClose = { playerRequest = null }
            )
        }
    }
}

@Composable
private fun NovaTopBar() {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(listOf(Purple, Cyan))),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.PlayArrow, null, tint = Color.White) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("NOVA STREAM", fontWeight = FontWeight.Black, letterSpacing = 1.8.sp, fontSize = 17.sp, color = Color.White)
            Text("YOUR CINEMA UNIVERSE", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
        }
        IconButton(onClick = {}) { Icon(Icons.Default.Cast, "Cast", tint = Color.White) }
        IconButton(onClick = {}) { Icon(Icons.Default.AccountCircle, "Profile", tint = Cyan) }
    }
}
