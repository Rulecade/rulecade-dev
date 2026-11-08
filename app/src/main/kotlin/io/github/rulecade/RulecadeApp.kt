package io.github.rulecade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import io.github.rulecade.ui.ComingSoonScreen
import io.github.rulecade.ui.home.CourseSummary
import io.github.rulecade.ui.home.HomeScreen
import io.github.rulecade.ui.opening.OpeningOverlay
import io.github.rulecade.ui.opening.OpeningState
import io.github.rulecade.ui.theme.RulecadeTheme

enum class Destination { Home, Quiz, Library, Catalog }

@Composable
fun RulecadeApp(courses: List<CourseSummary>, playOpening: Boolean) {
    val opening = remember { OpeningState(playOpening) }
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }
    val goHome = { destination = Destination.Home }
    BackHandler(enabled = destination != Destination.Home, onBack = goHome)
    LaunchedEffect(opening) { opening.play() }

    Box(Modifier.fillMaxSize().background(RulecadeTheme.colors.backgroundPrimary)) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = opening.homeAlpha }) {
            when (destination) {
                Destination.Home -> HomeScreen(
                    courses = courses,
                    onOpen = { destination = it },
                    wordmarkModifier = Modifier.onGloballyPositioned {
                        opening.target = it.positionInRoot()
                    }
                )
                Destination.Quiz -> ComingSoonScreen(R.string.quiz_game, goHome)
                Destination.Library -> ComingSoonScreen(R.string.law_library, goHome)
                Destination.Catalog -> ComingSoonScreen(R.string.sign_catalog, goHome)
            }
        }
        if (opening.isRunning) OpeningOverlay(opening)
    }
}
