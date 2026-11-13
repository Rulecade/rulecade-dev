package io.github.rulecade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import io.github.rulecade.catalog.SignCategory
import io.github.rulecade.catalog.grade
import io.github.rulecade.catalog.solvedCount
import io.github.rulecade.library.LibraryTab
import io.github.rulecade.quiz.License
import io.github.rulecade.ui.catalog.CatalogScreen
import io.github.rulecade.ui.catalog.SignScreen
import io.github.rulecade.ui.home.HomeScreen
import io.github.rulecade.ui.home.courseSummaries
import io.github.rulecade.ui.library.LibraryScreen
import io.github.rulecade.ui.library.LocalLibraryLink
import io.github.rulecade.ui.library.TopicScreen
import io.github.rulecade.ui.license.LicenseCardScreen
import io.github.rulecade.ui.license.earnedText
import io.github.rulecade.ui.lock.DrivingLockScreen
import io.github.rulecade.ui.lock.LocalDrivingLock
import io.github.rulecade.ui.lock.LocationGateScreen
import io.github.rulecade.ui.opening.OpeningOverlay
import io.github.rulecade.ui.opening.OpeningState
import io.github.rulecade.ui.quiz.PracticeScreen
import io.github.rulecade.ui.quiz.RankedQuizScreen
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.vehicle.LocationAccess

enum class Destination { Home, Practice, Quiz, Library, Catalog }

@Composable
fun RulecadeApp(
    model: RulecadeModel,
    playOpening: Boolean,
    settingsOnly: Boolean,
    onAskLocation: () -> Unit
) {
    val opening = remember { OpeningState(playOpening) }
    var destination by rememberSaveable { mutableStateOf(Destination.Home) }
    val goHome = { destination = Destination.Home }
    BackHandler(enabled = destination != Destination.Home, onBack = goHome)
    LaunchedEffect(opening) { opening.play() }
    val courses = courseSummaries(model.bank, model.progress.progress)
    val practice = model.practiceQuiz
    var openLicense by rememberSaveable { mutableStateOf<License?>(null) }
    val shown = openLicense
    val earned = shown?.let { model.progress.progress.licenses[it] }
    // A library topic opens over whatever is showing; back returns there.
    var openTopic by rememberSaveable { mutableStateOf<String?>(null) }
    val topic = openTopic?.let { model.library.topic(it) }
    var libraryTab by rememberSaveable { mutableStateOf<LibraryTab?>(null) }
    // A sign opens over the catalog; a library topic opened from it comes back to it.
    var openSign by rememberSaveable { mutableStateOf<String?>(null) }
    val sign = openSign?.let { model.catalog.sign(it) }
    var catalogTab by rememberSaveable { mutableStateOf<SignCategory?>(null) }
    val libraryLink: (String) -> (() -> Unit)? = { id ->
        model.library.topicFor(id)?.let { t -> { openTopic = t.id } }
    }

    val access = model.driving.access
    val locked = access == LocationAccess.Granted && model.driving.driving
    // Without location the app cannot tell whether the car moves; the gate waits for the opening.
    val gated = access != LocationAccess.Granted && !opening.isRunning
    LaunchedEffect(locked) { if (locked) opening.skip() }
    // The system dialog comes up by itself once per launch; after that the gate's button asks.
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(gated) {
        if (gated && !asked && access == LocationAccess.Denied) {
            asked = true
            onAskLocation()
        }
    }

    CompositionLocalProvider(
        LocalDrivingLock provides locked,
        LocalLibraryLink provides libraryLink
    ) {
        Box(Modifier.fillMaxSize().background(RulecadeTheme.colors.backgroundPrimary)) {
            // What is underneath keeps its state, but nothing in it can be read or tapped.
            val hidden = if (locked || gated) Modifier.clearAndSetSemantics {} else Modifier
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = opening.homeAlpha }
                    .then(hidden)
            ) {
                // The card view replaces the screen, so nothing behind it can be tapped or read.
                if (shown != null && earned != null) {
                    LicenseCardScreen(
                        license = shown,
                        earned = earnedText(earned),
                        solvedTotal = model.bank.byLicense(shown).size,
                        onClose = { openLicense = null }
                    )
                } else if (topic != null) {
                    TopicScreen(
                        topic = topic,
                        checked = model.library.checked,
                        questionCount = topic.questions.count { model.bank.byId(it) != null },
                        onPractice = {
                            practice.startTopic(topic.title, topic.questions)
                            openTopic = null
                            destination = Destination.Practice
                        },
                        onBack = { openTopic = null }
                    )
                } else if (sign != null) {
                    val progress = model.progress.progress
                    SignScreen(
                        sign = sign,
                        grade = progress.grade(sign),
                        solved = progress.solvedCount(sign),
                        checked = model.catalog.checked,
                        onPractice = {
                            practice.startTopic(sign.name, sign.questions)
                            openSign = null
                            destination = Destination.Practice
                        },
                        onBack = { openSign = null }
                    )
                } else {
                    when (destination) {
                        Destination.Home -> HomeScreen(
                            courses = courses,
                            notebookCount = practice.notebook.size,
                            onPractice = {
                                practice.startMixed()
                                destination = Destination.Practice
                            },
                            onRanked = { destination = Destination.Quiz },
                            onNotebook = {
                                practice.tab = null
                                destination = Destination.Practice
                            },
                            onCourses = {
                                practice.tab = License.entries.first()
                                destination = Destination.Practice
                            },
                            onOpen = { destination = it },
                            onOpenLicense = { openLicense = it },
                            wordmarkModifier = Modifier.onGloballyPositioned {
                                opening.target = it.positionInRoot()
                            }
                        )
                        Destination.Practice -> PracticeScreen(
                            practice,
                            model.bank,
                            model.progress.progress,
                            goHome
                        )
                        Destination.Quiz -> RankedQuizScreen(
                            model.rankedQuiz,
                            courses,
                            goHome
                        ) { answers ->
                            practice.startMissed(answers)
                            destination = Destination.Practice
                        }
                        Destination.Library -> LibraryScreen(
                            library = model.library,
                            tab = libraryTab,
                            onTab = { libraryTab = it },
                            solved = { t ->
                                val questions = t.questions.mapNotNull(model.bank::byId)
                                model.progress.progress.solvedCount(questions) to questions.size
                            },
                            onOpen = { openTopic = it.id },
                            onBack = goHome
                        )
                        Destination.Catalog -> CatalogScreen(
                            catalog = model.catalog,
                            progress = model.progress.progress,
                            category = catalogTab,
                            onCategory = { catalogTab = it },
                            onOpen = { openSign = it.id },
                            onBack = goHome
                        )
                    }
                }
            }
            when {
                gated -> LocationGateScreen(access, settingsOnly, onAskLocation)
                locked -> DrivingLockScreen()
            }
            if (opening.isRunning) OpeningOverlay(opening)
        }
    }
}
