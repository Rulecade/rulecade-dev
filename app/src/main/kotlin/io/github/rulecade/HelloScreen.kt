package io.github.rulecade

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.rulecade.ui.component.PixelWordmark
import io.github.rulecade.ui.theme.Radius
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.ui.theme.Spacing

sealed interface Connection {
    data object Connecting : Connection
    data object Connected : Connection
    data class Failed(val reason: String) : Connection
}

@Composable
fun HelloScreen(connection: Connection, doorPosition: Int?) {
    Column(
        Modifier
            .fillMaxSize()
            .background(RulecadeTheme.colors.backgroundPrimary),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge, Alignment.CenterVertically)
    ) {
        PixelWordmark(cell = 12.dp)
        DoorCard(doorPosition)
        StatusChip(connection)
    }
}

@Composable
private fun DoorCard(doorPosition: Int?) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    Column(
        Modifier
            .widthIn(min = 520.dp)
            .background(colors.surfaceCard, RoundedCornerShape(Radius.card))
            .padding(Spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
    ) {
        Text("Driver door", style = type.label, color = colors.textTertiary)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Text(doorPosition?.toString() ?: "–", style = type.headlineLarge)
            Text(
                when (doorPosition) {
                    null -> "Waiting"
                    0 -> "Closed"
                    else -> "Open"
                },
                style = type.titleSmall,
                color = if ((doorPosition ?: 0) == 0) colors.accent else colors.gradeGold
            )
        }
        Text(
            "Vehicle SDK · DoorArea ROW_1_LEFT",
            style = type.bodyMedium,
            color = colors.textTertiary
        )
    }
}

@Composable
private fun StatusChip(connection: Connection) {
    val colors = RulecadeTheme.colors
    val (dot, label) = when (connection) {
        Connection.Connecting -> colors.gradeGoldLine to "Connecting to vehicle service…"
        Connection.Connected -> colors.accent to "Connected to vehicle service"
        is Connection.Failed -> colors.wrong to connection.reason
    }
    Row(
        Modifier
            .background(colors.buttonBasicEnabled, CircleShape)
            .padding(horizontal = Spacing.medium, vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Box(Modifier.size(Spacing.small).background(dot, CircleShape))
        Text(label, style = RulecadeTheme.typography.bodyMedium, color = colors.textSecondary)
    }
}
