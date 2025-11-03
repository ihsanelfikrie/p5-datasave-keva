package id.antasari.p5datasave_230104040214.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.antasari.p5datasave_230104040214.ui.components.GradientCard
import id.antasari.p5datasave_230104040214.ui.components.InfoBanner
import id.antasari.p5datasave_230104040214.ui.theme.KevaBlue
import id.antasari.p5datasave_230104040214.ui.theme.KevaGreen

@Composable
fun HomeScreen(
    onNavigateToSP: () -> Unit = {},
    onNavigateToFiles: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Keva Data Storage",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Badge
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Educational Practicum Project",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cards
        GradientCard(
            title = "SharedPreferences",
            subtitle = "Key-Value Storage",
            icon = Icons.Default.Settings,
            gradientColors = listOf(KevaGreen, KevaGreen.copy(alpha = 0.7f)),
            chips = listOf("Key-Value", "Persistent", "Lightweight"),
            onClick = onNavigateToSP
        )

        GradientCard(
            title = "File Handling",
            subtitle = "Internal Storage",
            icon = Icons.Default.Description,
            gradientColors = listOf(KevaBlue, KevaBlue.copy(alpha = 0.7f)),
            chips = listOf("Create", "Read", "Update", "Delete"),
            onClick = onNavigateToFiles
        )

        // Info Banner
        InfoBanner(
            text = "Tap on a card to explore data storage techniques in Android"
        )
    }
}