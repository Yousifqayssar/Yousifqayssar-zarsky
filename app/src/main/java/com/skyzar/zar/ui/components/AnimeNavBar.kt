package com.skyzar.zar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skyzar.zar.navigation.Screen

data class AnimeNavItem(
    val name: String,
    val icon: ImageVector,
    val screen: Screen
)

@Composable
fun AnimeNavBar(
    currentScreen: Screen,
    onItemSelected: (Screen) -> Unit
) {
    val items = listOf(
        AnimeNavItem("Search", Icons.Default.Home, Screen.Home),
        AnimeNavItem("Trending", Icons.AutoMirrored.Filled.TrendingUp, Screen.Trending),
        AnimeNavItem("History", Icons.Default.History, Screen.History),
        AnimeNavItem("Settings", Icons.Default.Settings, Screen.Profile)
    )

    val activeIndex = when (currentScreen) {
        is Screen.Home -> 0
        is Screen.Trending -> 1
        is Screen.History -> 2
        is Screen.Profile -> 3
        else -> 0
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Floating Background Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            color = Color(0xFF0D1527),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFC9A84C).copy(alpha = 0.35f)),
            shadowElevation = 24.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == activeIndex

                    Column(
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onItemSelected(item.screen) }
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFC9A84C).copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.name,
                                    tint = Color(0xFFC9A84C),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.name,
                                tint = Color(0xFF8A9BB8),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        AnimatedVisibility(visible = selected) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC9A84C),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
