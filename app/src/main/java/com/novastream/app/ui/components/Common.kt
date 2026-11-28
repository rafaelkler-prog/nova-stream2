package com.novastream.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.novastream.app.data.tmdb.TmdbMovie
import com.novastream.app.ui.theme.Cyan
import com.novastream.app.ui.theme.Muted
import com.novastream.app.ui.theme.Panel
import com.novastream.app.ui.theme.Purple

fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer-x"
    )
    background(
        Brush.linearGradient(
            colors = listOf(Color(0x14FFFFFF), Color(0x33FFFFFF), Color(0x14FFFFFF)),
            start = Offset(x - 400f, 0f),
            end = Offset(x, 0f)
        )
    )
}

@Composable
fun PosterCard(movie: TmdbMovie, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.width(124.dp).clickable(onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp)).background(Panel)
        ) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val rating = movie.vote_average ?: 0.0
            if (rating > 0.0) {
                Text(
                    "★ " + String.format("%.1f", rating),
                    Modifier.align(Alignment.TopStart).padding(6.dp)
                        .clip(RoundedCornerShape(8.dp)).background(Color(0xAA000000))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold
                )
            }
            Text(
                if (movie.media_type == "tv") "SERIES" else "MOVIE",
                Modifier.align(Alignment.BottomStart).padding(6.dp)
                    .clip(RoundedCornerShape(6.dp)).background(Purple.copy(alpha = 0.85f))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(movie.displayTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        if (movie.year.isNotBlank()) Text(movie.year, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun PosterRow(title: String, items: List<TmdbMovie>, onOpen: (TmdbMovie) -> Unit) {
    Column {
        Text(title, Modifier.padding(horizontal = 20.dp, vertical = 6.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { movie -> PosterCard(movie, onClick = { onOpen(movie) }) }
        }
    }
}

@Composable
fun SkeletonRow() {
    Column {
        Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp).width(140.dp).height(18.dp).clip(RoundedCornerShape(6.dp)).shimmer())
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                Box(Modifier.width(124.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(16.dp)).shimmer())
            }
        }
    }
}

@Composable
fun MessageState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(48.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        Text(message, color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Icon(Icons.Default.Refresh, null)
                Text("  $actionLabel")
            }
        }
    }
}
