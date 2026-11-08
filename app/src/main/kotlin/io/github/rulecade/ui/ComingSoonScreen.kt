package io.github.rulecade.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.rulecade.R
import io.github.rulecade.ui.component.RcButton
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.ui.theme.Spacing

// Stand-in for screens that land in later issues.
@Composable
fun ComingSoonScreen(@StringRes title: Int, onBack: () -> Unit) {
    val type = RulecadeTheme.typography
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.screenVertical),
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            RcButton(
                text = stringResource(R.string.back),
                onClick = onBack,
                icon = R.drawable.ic_back,
                iconOnly = true
            )
            Text(stringResource(title), style = type.titleLarge)
        }
        Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.coming_soon),
                style = type.titleSmall,
                color = RulecadeTheme.colors.textTertiary
            )
        }
    }
}
