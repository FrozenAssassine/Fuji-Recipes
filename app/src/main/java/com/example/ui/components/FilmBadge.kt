package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FilmSimulation

@Composable
fun FilmBadge(
    simulation: FilmSimulation,
    modifier: Modifier = Modifier,
    isSmall: Boolean = false
) {
    val hPadding = if (isSmall) 5.dp else 8.dp
    val vPadding = if (isSmall) 2.dp else 4.dp
    val fontSize = if (isSmall) 10.sp else 12.sp
    val iconSize = if (isSmall) 10.dp else 14.dp
    val cornerRadius = if (isSmall) 4.dp else 6.dp

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(simulation.badgeBgColor)
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(cornerRadius))
            .padding(horizontal = hPadding, vertical = vPadding)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = null,
                tint = simulation.badgeTextColor,
                modifier = Modifier
                    .size(iconSize)
                    .padding(end = 2.dp)
            )
            Text(
                text = simulation.displayName,
                color = simulation.badgeTextColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
        }
    }
}
