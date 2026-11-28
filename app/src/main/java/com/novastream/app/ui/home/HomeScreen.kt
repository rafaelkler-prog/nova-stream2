package com.novastream.app.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.novastream.app.data.tmdb.TmdbAttribution
import com.novastream.app.data.tmdb.TmdbMovie
import com.novastream.app.ui.components.MessageState
import com.novastream.app.ui.components.PosterRow
import com.novastream.app.ui.components.SkeletonRow
import com.novastream.app.ui.components.shimmer
import com.novastream.app.ui.theme.Cyan
import com.novastream.app.ui.theme.Muted
import com.novastream.app.ui.theme.Purple
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(onOpen: (String) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val s = state) {
        HomeState.Loading -> HomeSkeleton()
        HomeState.MissingToken -> MessageState(
            icon = Icons.Default.Key,
            title = "TMDB token needed",
            message = "Add TMDB_READ_ACCESS_TOKEN to local.properties (or the GitHub secret) and rebuild to load real content.",
            modifier = Modifier.fillMaxSize(),
            actionLabel = "Check again",
            onAction = viewModel::load
        )
        is HomeState.Error -> MessageState(
            icon = Icons.Default.CloudOff,
            title = "Couldn't load content",
            message = s.message,
            modifier = Modifier.fillMaxSize(),
            actionLabel = "Retry",
            onAction = viewModel::load
        )
        is HomeState.Ready -> HomeContent(s, onOpen)
    }
}

@Composable
private fun HomeSkeleton() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(22.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(220.dp).clip(RoundedCornerShape(26.dp)).shimmer())
        }
        items(3) { SkeletonRow() }
    }
}

@Composable
private fun HomeContent(state: HomeState.Ready, onOpen: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        if (state.hero.isNotEmpty()) {
            item { HeroCarousel(state.hero, onOpen) }
        }
        items(state.rows, key = { it.title }) { row ->
            PosterRow(row.title, row.items) { onOpen(it.displayTitle) }
        }
        item {
            Text(
                TmdbAttribution.NOTICE,
                Modifier.padding(horizontal = 20.dp),
                color = Muted, fontSize = 10.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroCarousel(items: List<TmdbMovie>, onOpen: (String) -> Unit) {
    val pager = rememberPagerState(pageCount = { items.size })
    LaunchedEffect(items.size) {
        while (items.size > 1) {
            delay(5000)
            pager.animateScrollToPage((pager.currentPage + 1) % items.size)
        }
    }
    Column {
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val movie = items[page]
            Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(26.dp))) {
                AsyncImage(
                    model = movie.backdropUrl,
                    contentDescription = movie.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE090B18)))
                    )
                )
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Text(
                        if (movie.media_type == "tv") "TRENDING SERIES" else "TRENDING MOVIE",
                        color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp
                    )
                    Text(
                        movie.displayTitle, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                        color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onOpen(movie.displayTitle) },
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Text("  Explore")
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(items.size) { i ->
                val active = pager.currentPage == i
                Box(
                    Modifier.padding(horizontal = 3.dp)
                        .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                        .clip(CircleShape)
                        .background(if (active) Cyan else Color(0x55FFFFFF))
                )
            }
        }
    }
}
