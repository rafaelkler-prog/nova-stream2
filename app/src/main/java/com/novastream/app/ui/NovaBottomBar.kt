package com.novastream.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novastream.app.ui.navigation.NovaDestination
import com.novastream.app.ui.theme.Cyan
import com.novastream.app.ui.theme.Magenta
import com.novastream.app.ui.theme.Muted
import com.novastream.app.ui.theme.NavBar
import com.novastream.app.ui.theme.Purple

@Composable
fun NovaBottomBar(
    selected: NovaDestination?,
    onSelect: (NovaDestination) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(NavBar)
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NovaDestination.entries.forEach { dest ->
            NavItem(dest, dest == selected) { onSelect(dest) }
        }
    }
}

@Composable
private fun NavItem(dest: NovaDestination, active: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (active) 1.18f else 1f, spring(dampingRatio = 0.5f), label = "nav-scale")
    val tint by animateColorAsState(if (active) Cyan else Muted, label = "nav-tint")
    val indicator by animateFloatAsState(if (active) 1f else 0f, label = "nav-indicator")

    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(dest.icon, contentDescription = dest.label, tint = tint, modifier = Modifier.size(24.dp).scale(scale))
        Text(
            dest.label,
            color = tint,
            fontSize = 10.sp,
            maxLines = 1,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
        Box(
            Modifier
                .padding(top = 3.dp)
                .width((22 * indicator).dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.horizontalGradient(listOf(Purple, Cyan, Magenta)))
        )
    }
}
