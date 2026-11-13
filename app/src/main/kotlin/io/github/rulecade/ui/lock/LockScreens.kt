package io.github.rulecade.ui.lock

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.rulecade.R
import io.github.rulecade.ui.component.RcButton
import io.github.rulecade.ui.component.RcButtonStyle
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.ui.theme.Spacing
import io.github.rulecade.vehicle.LocationAccess

private val ICON_SIZE = 160.dp
private val TEXT_MAX_WIDTH = 760.dp
private val BUTTON_MIN_WIDTH = 320.dp

// True while the driving lock covers the app, so running animations can end at once.
val LocalDrivingLock = compositionLocalOf { false }

// Covers the app while the car moves: no animation, buttons, or sound, and nothing reacts.
@Composable
fun DrivingLockScreen() = Blocking(
    R.drawable.ic_car,
    stringResource(R.string.lock_title),
    stringResource(R.string.lock_body)
)

// Without location the app cannot tell whether the car moves, so it stays closed until it can.
@Composable
fun LocationGateScreen(access: LocationAccess, settingsOnly: Boolean, onAsk: () -> Unit) {
    val off = access == LocationAccess.Off
    Blocking(
        R.drawable.ic_pin,
        stringResource(if (off) R.string.gate_off_title else R.string.gate_permission_title),
        stringResource(if (off) R.string.gate_off_body else R.string.gate_permission_body)
    ) {
        RcButton(
            text = stringResource(
                when {
                    off -> R.string.gate_off_button
                    settingsOnly -> R.string.gate_settings_button
                    else -> R.string.gate_permission_button
                }
            ),
            onClick = onAsk,
            modifier = Modifier.widthIn(min = BUTTON_MIN_WIDTH),
            style = RcButtonStyle.Accent,
            large = true
        )
    }
}

@Composable
private fun Blocking(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    action: @Composable ColumnScope.() -> Unit = {}
) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    BackHandler {}
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.backgroundPrimary)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = {})
            .padding(Spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.large, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ICON_SIZE),
            tint = colors.textTertiary
        )
        Text(
            title,
            modifier = Modifier.widthIn(max = TEXT_MAX_WIDTH),
            style = type.headlineLarge,
            textAlign = TextAlign.Center
        )
        Text(
            body,
            modifier = Modifier.widthIn(max = TEXT_MAX_WIDTH),
            style = type.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        action()
    }
}
