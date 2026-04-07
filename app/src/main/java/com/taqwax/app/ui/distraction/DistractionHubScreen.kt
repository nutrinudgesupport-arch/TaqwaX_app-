package com.taqwax.app.ui.distraction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.taqwax.app.ui.theme.*

data class ActivityItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

private val activities = listOf(
    ActivityItem("Read Quran", Icons.Rounded.MenuBook, Emerald500),
    ActivityItem("Journaling", Icons.Rounded.Edit, Gold500),
    ActivityItem("Exercise", Icons.Rounded.FitnessCenter, SemanticInfo),
    ActivityItem("Call Family", Icons.Rounded.Phone, Teal500),
    ActivityItem("Learn a Skill", Icons.Rounded.Lightbulb, Coral500),
    ActivityItem("Go for a Walk", Icons.Rounded.DirectionsWalk, Emerald400),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistractionHubScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text("Distraction Hub", style = TaqwaXTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent, titleContentColor = Neutral50, navigationIconContentColor = Neutral300
                )
            )

            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Healthy Alternatives",
                    style = TaqwaXTheme.typography.headlineMedium,
                    color = Neutral50
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Instead of doomscrolling, pick an activity to redirect your energy.",
                    style = TaqwaXTheme.typography.bodyMedium,
                    color = Neutral400
                )
                
                Spacer(Modifier.height(32.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(activities) { activity ->
                        ActivityCard(activity)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(activity: ActivityItem) {
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurfaceElevated)
            .clickable { /* Future: Track healthy activity */ }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(activity.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(activity.icon, contentDescription = null, tint = activity.color, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = activity.title,
            style = TaqwaXTheme.typography.titleSmall,
            color = Neutral100,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
