package com.novastream.app.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.novastream.app.BuildConfig
import com.novastream.app.data.tmdb.TmdbRepository
import com.novastream.app.playback.NovaPlayerScreen
import com.novastream.app.ui.theme.Cyan
import com.novastream.app.ui.theme.Ink
import com.novastream.app.ui.theme.Muted
import com.novastream.app.ui.theme.Panel
import com.novastream.app.ui.theme.Purple
import kotlinx.coroutines.delay

private data class MediaItem(val title: String, val subtitle: String, val color: Color, val tag: String)

private val featured = listOf(
    MediaItem("Beyond the Horizon", "SCI-FI  •  2025  •  2H 08M", Color(0xFF6045A8), "FEATURED"),
    MediaItem("The Last Signal", "THRILLER  •  2024  •  1H 52M", Color(0xFF145B78), "TRENDING"),
    MediaItem("Neon City", "ACTION  •  2025  •  1H 47M", Color(0xFF8A3D70), "NOVA PICK")
)

@Composable
internal fun SectionHeader(title: String, subtitle: String = "") {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            if (subtitle.isNotBlank()) Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Text("VIEW ALL", color = Cyan, fontSize = 9.sp, letterSpacing = 1.2.sp)
    }
}

@Composable
internal fun MediaRow(title: String, names: List<String>, onOpen: (String) -> Unit) {
    Column {
        SectionHeader(title, "Handpicked for your next movie night")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            names.forEachIndexed { index, name ->
                Column(Modifier.width(126.dp).clickable { onOpen(name) }) {
                    Box(
                        Modifier.fillMaxWidth().height(164.dp).clip(RoundedCornerShape(17.dp))
                            .background(Brush.linearGradient(
                                listOf(
                                    listOf(Color(0xFF754EC2), Color(0xFF176B83), Color(0xFF9C477B), Color(0xFF344A83))[index % 4],
                                    Color(0xFF15182D)
                                )
                            ))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(17.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Movie, null, tint = Color.White.copy(.65f), modifier = Modifier.size(38.dp))
                        Text("NOVA", Modifier.align(Alignment.BottomEnd).padding(8.dp), color = Color.White.copy(.7f), fontSize = 8.sp, letterSpacing = 2.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("2025  •  ★ 8.${index + 1}", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
internal fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xCC252B4B), Color(0xAA14182E))))
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
internal fun DiscoverScreen(onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text("Discover", Modifier.padding(start = 20.dp, top = 10.dp), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Explore something extraordinary", Modifier.padding(start = 20.dp, bottom = 16.dp), color = Muted, fontSize = 12.sp)
        }
        item {
            Text("Browse genres", Modifier.padding(horizontal = 20.dp), fontWeight = FontWeight.Bold)
            val genres = listOf("Action", "Sci-Fi", "Drama", "Comedy", "Documentary", "Animation", "Mystery", "Adventure")
            FlowRowChips(genres)
        }
        item { MediaRow("Editor's picks", listOf("Beyond the Horizon", "Neon City", "Hidden Worlds"), onOpen) }
        item { MediaRow("New releases", listOf("The Last Signal", "Afterlight", "Parallel"), onOpen) }
    }
}

@Composable
internal fun FlowRowChips(items: List<String>) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { label ->
                    Surface(
                        color = Color(0x662F365A),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, Color(0x447F8BC4), RoundedCornerShape(50))
                    ) { Text(label, Modifier.padding(horizontal = 15.dp, vertical = 9.dp), fontSize = 12.sp) }
                }
            }
        }
    }
}


@Composable
internal fun SearchScreen(
    repository: TmdbRepository,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    var results by remember { mutableStateOf<List<com.novastream.app.data.tmdb.TmdbMovie>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = emptyList()
            message = if (BuildConfig.TMDB_READ_ACCESS_TOKEN.isBlank()) {
                "Add your TMDB Read Access Token in local.properties to enable live search."
            } else null
        } else if (BuildConfig.TMDB_READ_ACCESS_TOKEN.isNotBlank()) {
            delay(450)
            loading = true
            repository.search(query).onSuccess {
                results = it
                message = if (it.isEmpty()) "No matching titles found." else null
            }.onFailure {
                message = "TMDB request failed: ${it.message ?: "check your connection and token"}"
            }
            loading = false
        } else {
            results = emptyList()
            message = "Configure TMDB_READ_ACCESS_TOKEN in local.properties to search the live catalog."
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Search", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Movies, series, people and more", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("What are you in the mood for?") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Purple, unfocusedBorderColor = Color(0x557F8BC4),
                focusedContainerColor = Panel, unfocusedContainerColor = Panel
            )
        )
        Spacer(Modifier.height(14.dp))
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        message?.let { Text(it, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp)) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(results, key = { it.id }) { item ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Panel).clickable { onOpen(item.displayTitle) }.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = item.posterUrl,
                        contentDescription = item.displayTitle,
                        modifier = Modifier.width(64.dp).height(92.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(Modifier.weight(1f)) {
                        Text(item.displayTitle, fontWeight = FontWeight.Bold)
                        Text("${item.media_type?.uppercase() ?: "TITLE"}  •  ${item.year.ifBlank { "Release date unknown" }}", color = Cyan, fontSize = 10.sp)
                        Text(item.overview.orEmpty(), color = Muted, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("★ ${"%.1f".format(item.vote_average ?: 0.0)}", color = Color(0xFFFFD479), fontSize = 11.sp)
                    }
                }
            }
        }
        if (query.isBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("Popular searches", fontWeight = FontWeight.Bold)
            listOf("Interstellar", "Dune", "The Matrix", "Planet Earth").forEach { title ->
                ListItem(
                    headlineContent = { Text(title) },
                    supportingContent = { Text("Search this title in the live catalog", color = Muted) },
                    leadingContent = { Icon(Icons.Default.Movie, null, tint = Cyan) },
                    modifier = Modifier.clickable { onQuery(title) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
        }
    }
}

@Composable
internal fun LibraryScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Your Library", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Your saved titles and viewing progress", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(22.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Bookmarks, null, tint = Cyan, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(10.dp))
            Text("Your library starts here", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Save movies and series to find them here later. Your library is ready for local persistence integration.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun AddonsScreen() {
    var manifestUrl by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    val addons = listOf(
        "NOVA Catalog" to "Discover metadata catalogs from configured providers",
        "Open Media Sources" to "Connect to authorized HTTP streaming providers",
        "Subtitle Hub" to "Subtitle discovery and language preferences"
    )
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Add-on Studio", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Extend your NOVA experience", color = Muted, fontSize = 12.sp)
        }
        items(addons) { addon ->
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color(0x553F4D83)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Extension, null, tint = Cyan)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(addon.first, fontWeight = FontWeight.Bold)
                        Text(addon.second, color = Muted, fontSize = 11.sp)
                    }
                    Text("DEMO", color = Cyan, fontSize = 9.sp)
                }
            }
        }
        item {
            GlassPanel(Modifier.fillMaxWidth()) {
                Text("Install from manifest URL", fontWeight = FontWeight.Bold)
                Text("Only install add-ons from sources you trust. Manifest validation and permissions must be implemented before enabling external code.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = manifestUrl, onValueChange = { manifestUrl = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("https://provider.example/manifest.json") },
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { showInfo = true }, enabled = manifestUrl.startsWith("https://"), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, null); Text("  Validate manifest")
                }
                if (showInfo) Text("Manifest validation is a scaffold in this starter build; no remote add-on code is executed.", color = Cyan, fontSize = 11.sp)
            }
        }
    }
}

@Composable
internal fun SettingsScreen() {
    var dark by remember { mutableStateOf(true) }
    var autoplay by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Make NOVA feel like yours", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            SettingSwitch("Dark glass appearance", dark) { dark = it }
            Divider(color = Color(0x33FFFFFF))
            SettingSwitch("Autoplay next episode", autoplay) { autoplay = it }
            Divider(color = Color(0x33FFFFFF))
            ListItem(
                headlineContent = { Text("Playback & subtitles") },
                supportingContent = { Text("Default quality, audio and subtitle preferences", color = Muted) },
                leadingContent = { Icon(Icons.Default.Subtitles, null, tint = Cyan) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            ListItem(
                headlineContent = { Text("Privacy & permissions") },
                supportingContent = { Text("Manage provider permissions and data", color = Muted) },
                leadingContent = { Icon(Icons.Default.Security, null, tint = Cyan) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            ListItem(
                headlineContent = { Text("About NOVA STREAM") },
                supportingContent = { Text("Version 1.0.0 • Starter build", color = Muted) },
                leadingContent = { Icon(Icons.Default.Info, null, tint = Cyan) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
        }
    }
}

@Composable
internal fun SettingSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}


@Composable
internal fun ContentDetails(title: String, onClose: () -> Unit, onPlay: (String) -> Unit) {
    var streamUrl by remember { mutableStateOf("") }
    var showValidation by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color(0xF5090B18))) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Back") }
                Text("TITLE DETAILS", color = Muted, letterSpacing = 2.sp, fontSize = 10.sp)
            }
            Box(
                Modifier.fillMaxWidth().height(250.dp).padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6743A6), Color(0xFF153D5D), Ink))),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Movie, null, modifier = Modifier.size(70.dp), tint = Color.White.copy(.7f)) }
            Column(Modifier.padding(22.dp)) {
                Text(title, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("TITLE DETAILS", color = Cyan, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Connect a metadata provider to load full descriptions, artwork and cast details. You can play a stream URL supplied by a provider you trust and are authorized to use.",
                    color = Muted, fontSize = 13.sp
                )
                Spacer(Modifier.height(20.dp))
                GlassPanel(Modifier.fillMaxWidth()) {
                    Text("Play from an authorized source", fontWeight = FontWeight.Bold)
                    Text("Paste a direct HTTPS video URL from a provider you trust.", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = streamUrl,
                        onValueChange = { streamUrl = it; showValidation = false },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://your-provider.example/video.m3u8") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (showValidation) {
                        Text("Please enter a valid HTTPS URL.", color = Color(0xFFFF8A8A), fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (streamUrl.trim().startsWith("https://", true)) onPlay(streamUrl.trim())
                            else showValidation = true
                        },
                        enabled = streamUrl.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Text("  Play stream")
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.BookmarkAdd, null)
                    Text("  Back to catalog")
                }
            }
        }
    }
}
