package io.github.rulecade.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.rulecade.Destination
import io.github.rulecade.R
import io.github.rulecade.progress.Progress
import io.github.rulecade.quiz.License
import io.github.rulecade.quiz.QuestionBank
import io.github.rulecade.ui.component.COMPACT_WIDTH
import io.github.rulecade.ui.component.PixelWordmark
import io.github.rulecade.ui.component.RcButton
import io.github.rulecade.ui.component.RcButtonStyle
import io.github.rulecade.ui.component.RcProgressBar
import io.github.rulecade.ui.theme.Radius
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.ui.theme.Sizes
import io.github.rulecade.ui.theme.Spacing

data class CourseSummary(
    val license: License,
    val total: Int,
    val solved: Int = 0,
    val licensed: Boolean = false
) {
    val share: Float get() = if (total == 0) 0f else solved.toFloat() / total
}

fun courseSummaries(bank: QuestionBank, progress: Progress) = License.entries.map { license ->
    val questions = bank.byLicense(license)
    CourseSummary(
        license,
        questions.size,
        progress.solvedCount(questions),
        license in progress.licenses
    )
}

private val CHIP_HEIGHT = 56.dp
private const val START_CARD_WEIGHT = 1.25f

val License.label: Int
    get() = when (this) {
        License.Highway -> R.string.license_highway
        License.Intersection -> R.string.license_intersection
        License.SchoolZone -> R.string.license_school_zone
        License.City -> R.string.license_city
    }

@Composable
fun HomeScreen(
    courses: List<CourseSummary>,
    onOpen: (Destination) -> Unit,
    onOpenLicense: (License) -> Unit,
    modifier: Modifier = Modifier,
    wordmarkModifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val compact = maxWidth < COMPACT_WIDTH
        val padding = if (compact) {
            Modifier.padding(Spacing.extraLarge)
        } else {
            Modifier.padding(
                horizontal = Spacing.screenHorizontal,
                vertical = Spacing.screenVertical
            )
        }
        // In a split window everything fits as is; the scroll only guards against overflow.
        val scroll = if (compact) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(
            padding.fillMaxSize().then(scroll),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) Spacing.small else Spacing.extraLarge
            )
        ) {
            // Same height as a button so the wordmark stays put when top bar actions arrive; a
            // split window is short on height, so there it is a touch target's height.
            Box(
                Modifier.height(if (compact) Sizes.touchMinimum else Sizes.button),
                contentAlignment = Alignment.CenterStart
            ) {
                PixelWordmark(wordmarkModifier)
            }
            if (compact) {
                StartCard(onOpen, Modifier.fillMaxWidth(), expanded = false)
                LicenseCard(courses, onOpenLicense, Modifier.fillMaxWidth(), expanded = false)
            } else {
                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
                ) {
                    StartCard(onOpen, Modifier.weight(START_CARD_WEIGHT).fillMaxHeight())
                    LicenseCard(courses, onOpenLicense, Modifier.weight(1f).fillMaxHeight())
                }
            }
            MenuButtons(onOpen, compact)
        }
    }
}

@Composable
private fun Card(modifier: Modifier, spacing: Dp, content: @Composable ColumnScope.() -> Unit) =
    Column(
        modifier
            .background(RulecadeTheme.colors.surfaceCard, RoundedCornerShape(Radius.card))
            .padding(Spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )

@Composable
private fun StartCard(onOpen: (Destination) -> Unit, modifier: Modifier, expanded: Boolean = true) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    Card(modifier, if (expanded) Spacing.large else Spacing.medium) {
        Box(
            Modifier
                .height(CHIP_HEIGHT)
                .background(colors.accentSoft, CircleShape)
                .padding(horizontal = Spacing.medium),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.home_start_chip),
                style = type.label,
                color = colors.accent
            )
        }
        Text(stringResource(R.string.home_start_title), style = type.headlineSmall)
        Text(
            stringResource(R.string.home_start_body),
            style = type.bodyLarge,
            color = colors.textTertiary
        )
        if (expanded) Spacer(Modifier.weight(1f))
        RcButton(
            text = stringResource(R.string.home_start_button),
            onClick = { onOpen(Destination.Practice) },
            modifier = Modifier.fillMaxWidth(),
            style = RcButtonStyle.Accent,
            large = true
        )
    }
}

@Composable
private fun LicenseCard(
    courses: List<CourseSummary>,
    onOpenLicense: (License) -> Unit,
    modifier: Modifier,
    expanded: Boolean = true
) {
    val type = RulecadeTheme.typography
    Card(modifier, Spacing.medium) {
        Text(stringResource(R.string.home_licenses), style = type.titleSmall)
        Column(
            if (expanded) Modifier.weight(1f) else Modifier,
            verticalArrangement = if (expanded) {
                Arrangement.SpaceAround
            } else {
                Arrangement.spacedBy(Spacing.small)
            }
        ) {
            courses.forEach { CourseRow(it, onOpenLicense) }
        }
    }
}

@Composable
private fun CourseRow(course: CourseSummary, onOpenLicense: (License) -> Unit) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    // An earned course opens its license card again.
    val open = if (course.licensed) {
        Modifier
            .defaultMinSize(minHeight = Sizes.touchMinimum)
            .clickable(role = Role.Button) { onOpenLicense(course.license) }
    } else {
        Modifier
    }
    Column(open, verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(course.license.label), style = type.bodyLarge)
            if (course.licensed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.home_licensed),
                        style = type.label,
                        color = colors.accent
                    )
                    Icon(
                        painterResource(R.drawable.ic_chevron),
                        contentDescription = null,
                        modifier = Modifier.size(Spacing.large),
                        tint = colors.accent
                    )
                }
            } else {
                Text(
                    stringResource(R.string.home_progress, course.solved, course.total),
                    style = type.bodyLarge,
                    color = colors.textTertiary
                )
            }
        }
        RcProgressBar(course.share, Modifier.fillMaxWidth())
    }
}

@Composable
private fun MenuButtons(onOpen: (Destination) -> Unit, compact: Boolean) {
    val items = listOf(
        Triple(Destination.Quiz, R.drawable.ic_quiz, R.string.quiz_game),
        Triple(
            Destination.Library,
            R.drawable.ic_book,
            if (compact) R.string.law_library_short else R.string.law_library
        ),
        Triple(
            Destination.Catalog,
            R.drawable.ic_sign,
            if (compact) R.string.sign_catalog_short else R.string.sign_catalog
        )
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (compact) Spacing.small else Spacing.medium)
    ) {
        items.forEach { (destination, icon, label) ->
            RcButton(
                text = stringResource(label),
                onClick = { onOpen(destination) },
                modifier = Modifier.weight(1f),
                large = !compact,
                icon = icon,
                stacked = compact
            )
        }
    }
}
