package io.github.rulecade.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.rulecade.R
import io.github.rulecade.quiz.Answer
import io.github.rulecade.quiz.License
import io.github.rulecade.quiz.QuizItem
import io.github.rulecade.quiz.QuizSession
import io.github.rulecade.ui.component.COMPACT_WIDTH
import io.github.rulecade.ui.component.RcButton
import io.github.rulecade.ui.component.RcButtonStyle
import io.github.rulecade.ui.component.RcProgressBar
import io.github.rulecade.ui.home.CourseSummary
import io.github.rulecade.ui.home.label
import io.github.rulecade.ui.license.AwardStats
import io.github.rulecade.ui.license.LicenseAwardScreen
import io.github.rulecade.ui.license.earnedText
import io.github.rulecade.ui.theme.Radius
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.ui.theme.Sizes
import io.github.rulecade.ui.theme.Spacing

private val CHIP_HEIGHT = 56.dp
private val CARD_LINE = 4.dp
private val ROW_LINE = 3.dp
private val ACTION_MIN_WIDTH = 220.dp
private val TOP_BAR_PROGRESS_WIDTH = 360.dp
private val TOP_BAR_PROGRESS_COMPACT_WIDTH = 120.dp
private val CHOICE_MIN_HEIGHT = 104.dp
private val ANSWER_ROW_MIN_HEIGHT = 80.dp
private val BADGE_SIZE = 56.dp
private val MARK_SIZE = 44.dp
private val POPUP_MAX_WIDTH = 1040.dp
private val POPUP_PADDING = 56.dp
private const val DIM_ALPHA = 0.45f
private const val PROMPT_WEIGHT = 1f
private const val CHOICES_WEIGHT = 1.15f
private const val SUMMARY_WEIGHT = 1f
private const val DETAILS_WEIGHT = 1.25f

@Composable
fun RankedQuizScreen(quiz: RankedQuiz, courses: List<CourseSummary>, onHome: () -> Unit) =
    BoxWithConstraints(Modifier.fillMaxSize()) {
        RankedQuizContent(quiz, courses, onHome, compact = maxWidth < COMPACT_WIDTH)
    }

@Composable
private fun RankedQuizContent(
    quiz: RankedQuiz,
    courses: List<CourseSummary>,
    onHome: () -> Unit,
    compact: Boolean
) {
    val round = quiz.round
    val result = quiz.result
    val award = quiz.award
    val earned = award?.let { quiz.earnedDate(it) }
    when {
        round != null -> RoundScreen(round, quiz::choose, quiz::next, quiz::leave, compact)
        award != null && result != null && earned != null -> LicenseAwardScreen(
            license = award,
            earned = earnedText(earned),
            stats = AwardStats(
                solved = result.solvedAfter,
                total = result.total,
                accuracy = quiz.accuracy(award),
                next = courses.filter {
                    !it.licensed && it.license != award
                }.maxByOrNull { it.share }
            ),
            onResult = quiz::dismissAward,
            onHome = {
                quiz.close()
                onHome()
            }
        )
        result != null -> ResultScreen(
            result = result,
            onHome = {
                quiz.close()
                onHome()
            },
            onOneMore = { quiz.start(result.license) },
            onBack = quiz::close,
            compact = compact
        )
        else -> CourseSelectScreen(courses, quiz::start, onHome, compact)
    }
}

@Composable
private fun Screen(compact: Boolean, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier
        .fillMaxSize()
        .padding(
            if (compact) {
                PaddingValues(Spacing.extraLarge)
            } else {
                PaddingValues(
                    horizontal = Spacing.screenHorizontal,
                    vertical = Spacing.screenVertical
                )
            }
        ),
    verticalArrangement = Arrangement.spacedBy(if (compact) Spacing.large else Spacing.extraLarge),
    content = content
)

@Composable
private fun TopBar(
    title: String,
    onBack: (() -> Unit)?,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().height(Sizes.button),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        if (onBack != null) {
            RcButton(
                text = stringResource(R.string.back),
                onClick = onBack,
                icon = R.drawable.ic_back,
                iconOnly = true
            )
        }
        Crown()
        Text(title, style = RulecadeTheme.typography.titleSmall)
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

// The crown marks everything that counts toward licenses.
@Composable
private fun Crown() = Icon(
    painterResource(R.drawable.ic_crown),
    contentDescription = null,
    modifier = Modifier.size(Sizes.icon),
    tint = RulecadeTheme.colors.gradeGold
)

@Composable
private fun Chip(text: String, background: Color, content: Color, icon: Boolean = false) = Row(
    Modifier
        .height(CHIP_HEIGHT)
        .background(background, CircleShape)
        .padding(horizontal = Spacing.medium),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Spacing.small)
) {
    if (icon) {
        Icon(
            painterResource(R.drawable.ic_crown),
            contentDescription = null,
            modifier = Modifier.size(Spacing.large),
            tint = content
        )
    }
    Text(text, style = RulecadeTheme.typography.label, color = content)
}

@Composable
private fun Card(
    modifier: Modifier = Modifier,
    background: Color = RulecadeTheme.colors.surfaceCard,
    line: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier
            .background(background, shape)
            .then(if (line != null) Modifier.border(CARD_LINE, line, shape) else Modifier)
            .padding(Spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
        content = content
    )
}

@Composable
private fun Count(value: String, total: Int) = Text(
    buildAnnotatedString {
        append("$value ")
        withStyle(SpanStyle(color = RulecadeTheme.colors.textTertiary)) { append("/ $total") }
    },
    style = RulecadeTheme.typography.headlineSmall
)

@Composable
private fun CourseSelectScreen(
    courses: List<CourseSummary>,
    onStart: (License) -> Unit,
    onBack: () -> Unit,
    compact: Boolean
) = Screen(compact) {
    val colors = RulecadeTheme.colors
    TopBar(stringResource(R.string.quiz_game), onBack) {
        Chip(
            stringResource(R.string.quiz_ranked_chip),
            colors.gradeGoldSoft,
            colors.gradeGold,
            icon = true
        )
    }
    Text(
        stringResource(R.string.quiz_ranked_intro, QuizSession.DEFAULT_COUNT),
        style = RulecadeTheme.typography.bodyLarge,
        color = colors.textTertiary
    )
    if (compact) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            courses.forEach { course -> CourseRow(course) { onStart(course.license) } }
        }
    } else {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
            courses.chunked(2).forEach { row ->
                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
                ) {
                    row.forEach { course ->
                        CourseCard(course, {
                            onStart(course.license)
                        }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
private fun remainingText(course: CourseSummary): String {
    val remaining = course.total - course.solved
    return if (remaining == 0) {
        stringResource(R.string.quiz_all_solved)
    } else {
        stringResource(R.string.quiz_remaining, remaining)
    }
}

@Composable
private fun StartButton(course: CourseSummary, onStart: () -> Unit, large: Boolean) {
    val replay = course.solved == course.total
    RcButton(
        text = stringResource(if (replay) R.string.quiz_replay_course else R.string.quiz_start),
        onClick = onStart,
        modifier = Modifier.widthIn(min = ACTION_MIN_WIDTH),
        style = if (replay) RcButtonStyle.Basic else RcButtonStyle.Accent,
        large = large
    )
}

// One course per row, for a split window.
@Composable
private fun CourseRow(course: CourseSummary, onStart: () -> Unit) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    Card(Modifier.fillMaxWidth(), line = if (course.licensed) colors.accent else null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
            ) {
                Row(
                    Modifier.height(CHIP_HEIGHT),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    Text(stringResource(course.license.label), style = type.titleSmall)
                    if (course.licensed) {
                        Chip(
                            stringResource(R.string.quiz_licensed),
                            colors.accentSoft,
                            colors.accent
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    Text(
                        stringResource(R.string.home_progress, course.solved, course.total),
                        style = type.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(remainingText(course), style = type.bodyLarge, color = colors.textTertiary)
                }
                RcProgressBar(course.share, Modifier.fillMaxWidth())
            }
            StartButton(course, onStart, large = false)
        }
    }
}

@Composable
private fun CourseCard(course: CourseSummary, onStart: () -> Unit, modifier: Modifier) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    Card(modifier, line = if (course.licensed) colors.accent else null) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(course.license.label), style = type.titleLarge)
            Spacer(Modifier.weight(1f))
            if (course.licensed) {
                Chip(stringResource(R.string.quiz_licensed), colors.accentSoft, colors.accent)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                Count("${course.solved}", course.total)
                RcProgressBar(course.share, Modifier.fillMaxWidth())
                Text(remainingText(course), style = type.bodyLarge, color = colors.textTertiary)
            }
            StartButton(course, onStart, large = true)
        }
    }
}

@Composable
private fun RoundScreen(
    round: RankedRound,
    onChoose: (Int) -> Unit,
    onNext: () -> Unit,
    onLeave: () -> Unit,
    compact: Boolean
) {
    val type = RulecadeTheme.typography
    var confirmLeave by remember(round) { mutableStateOf(false) }
    // Nothing is lost before the first answer, and a finished round is already saved.
    val tryLeave = {
        if (round.answered > 0 && !round.isFinished) confirmLeave = true else onLeave()
    }
    BackHandler(onBack = tryLeave)
    val item = round.item
    val answer = round.answer
    Box(Modifier.fillMaxSize()) {
        Screen(compact) {
            val title = stringResource(
                R.string.quiz_round_title,
                stringResource(round.license.label),
                round.index + 1,
                round.total
            )
            TopBar(title, tryLeave) {
                RcProgressBar(
                    round.answered.toFloat() / round.total,
                    Modifier.width(
                        if (compact) TOP_BAR_PROGRESS_COMPACT_WIDTH else TOP_BAR_PROGRESS_WIDTH
                    )
                )
            }
            if (compact) {
                // The prompt sits above the choices; after an answer the feedback scrolls in.
                val scroll = rememberScrollState()
                LaunchedEffect(answer) {
                    if (answer == null) {
                        scroll.scrollTo(0)
                    } else {
                        withFrameNanos { }
                        scroll.animateScrollTo(scroll.maxValue)
                    }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(scroll),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    Card(Modifier.fillMaxWidth()) {
                        Text(item.question.prompt, style = type.headlineSmall)
                    }
                    Choices(item, answer, onChoose)
                    if (answer != null) Feedback(round, answer)
                }
                if (answer != null) NextButton(round, onNext, onLeave)
            } else {
                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
                ) {
                    Card(Modifier.weight(PROMPT_WEIGHT).fillMaxHeight()) {
                        Spacer(Modifier.weight(1f))
                        Text(item.question.prompt, style = type.headlineSmall)
                        Spacer(Modifier.weight(1f))
                    }
                    Column(
                        Modifier.weight(CHOICES_WEIGHT).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.small)
                    ) {
                        Choices(item, answer, onChoose)
                        if (answer != null) {
                            Feedback(round, answer)
                            Spacer(Modifier.weight(1f))
                            NextButton(round, onNext, onLeave)
                        }
                    }
                }
            }
        }
        if (confirmLeave) {
            LeaveDialog(round.answered, onLeave = onLeave, onStay = { confirmLeave = false })
        }
    }
}

@Composable
private fun Choices(item: QuizItem, answer: Answer?, onChoose: (Int) -> Unit) {
    item.choices.forEachIndexed { index, text ->
        val state = when {
            answer == null -> ChoiceState.Open
            index == item.answer -> ChoiceState.Right
            index == answer.choice -> ChoiceState.Wrong
            else -> ChoiceState.Dim
        }
        Choice(index + 1, text, state) { onChoose(index) }
    }
}

@Composable
private fun Feedback(round: RankedRound, answer: Answer) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    val right = answer.correct
    Card(
        Modifier.fillMaxWidth(),
        background = if (right) colors.accentSoft else colors.wrongSoft
    ) {
        Text(
            when {
                !right -> stringResource(R.string.quiz_wrong)
                round.streak > 1 -> stringResource(R.string.quiz_correct_streak, round.streak)
                else -> stringResource(R.string.quiz_correct)
            },
            style = type.titleSmall,
            color = if (right) colors.accent else colors.wrong
        )
        Text(round.item.question.explanation, style = type.bodyLarge)
    }
}

@Composable
private fun NextButton(round: RankedRound, onNext: () -> Unit, onLeave: () -> Unit) = RcButton(
    text = stringResource(if (round.isFinished) R.string.quiz_see_result else R.string.quiz_next),
    onClick = if (round.isFinished) onLeave else onNext,
    modifier = Modifier.fillMaxWidth(),
    style = RcButtonStyle.Filled,
    large = true
)

private enum class ChoiceState { Open, Right, Wrong, Dim }

@Composable
private fun Choice(number: Int, text: String, state: ChoiceState, onClick: () -> Unit) {
    val colors = RulecadeTheme.colors
    val shape = RoundedCornerShape(Radius.button)
    val (background, line, badge, onBadge) = when (state) {
        ChoiceState.Right -> listOf(
            colors.accentSoft,
            colors.accent,
            colors.accent,
            colors.onAccent
        )
        ChoiceState.Wrong -> listOf(colors.wrongSoft, colors.wrong, colors.wrong, Color.White)
        else -> listOf(colors.buttonBasicEnabled, null, colors.surfaceAccent, colors.textPrimary)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CHOICE_MIN_HEIGHT)
            .alpha(if (state == ChoiceState.Dim) DIM_ALPHA else 1f)
            .background(background!!, shape)
            .then(if (line != null) Modifier.border(CARD_LINE, line, shape) else Modifier)
            .clickable(enabled = state == ChoiceState.Open, role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.large, vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Box(
            Modifier.size(BADGE_SIZE).background(badge!!, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                when (state) {
                    ChoiceState.Right -> "✓"
                    ChoiceState.Wrong -> "✗"
                    else -> "$number"
                },
                style = RulecadeTheme.typography.label,
                color = onBadge!!
            )
        }
        Text(text, style = RulecadeTheme.typography.titleSmall)
    }
}

@Composable
private fun LeaveDialog(answered: Int, onLeave: () -> Unit, onStay: () -> Unit) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    BackHandler(onBack = onStay)
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.dim)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .widthIn(max = POPUP_MAX_WIDTH)
                .background(colors.backgroundPopup, RoundedCornerShape(Radius.popup))
                .padding(POPUP_PADDING),
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
        ) {
            Text(stringResource(R.string.quiz_leave_title), style = type.headlineSmall)
            Text(
                stringResource(R.string.quiz_leave_body, answered),
                style = type.bodyLarge,
                color = colors.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                RcButton(
                    text = stringResource(R.string.quiz_leave),
                    onClick = onLeave,
                    modifier = Modifier.weight(1f),
                    large = true
                )
                RcButton(
                    text = stringResource(R.string.quiz_keep_going),
                    onClick = onStay,
                    modifier = Modifier.weight(1f),
                    style = RcButtonStyle.Accent,
                    large = true
                )
            }
        }
    }
}

@Composable
private fun ResultScreen(
    result: RoundResult,
    onHome: () -> Unit,
    onOneMore: () -> Unit,
    onBack: () -> Unit,
    compact: Boolean
) = Screen(compact) {
    BackHandler(onBack = onBack)
    val course = stringResource(result.license.label)
    TopBar(stringResource(R.string.quiz_result_title, course), onBack = null)
    if (compact) {
        // The buttons stay in view below the scrolling summary and answers.
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            Card(Modifier.fillMaxWidth()) { ResultSummary(result, course) }
            result.answers.forEach { AnswerDetail(it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
            ResultButtons(onHome, onOneMore, Modifier.weight(1f))
        }
    } else {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.extraLarge)) {
            Card(Modifier.weight(SUMMARY_WEIGHT).fillMaxHeight()) {
                ResultSummary(result, course)
                Spacer(Modifier.weight(1f))
                ResultButtons(onHome, onOneMore, Modifier.fillMaxWidth())
            }
            Column(
                Modifier
                    .weight(DETAILS_WEIGHT)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                result.answers.forEach { AnswerDetail(it) }
            }
        }
    }
}

@Composable
private fun ResultSummary(result: RoundResult, course: String) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    Text(
        stringResource(R.string.quiz_result_score, result.correct, result.answers.size),
        style = type.headlineLarge
    )
    Card(Modifier.fillMaxWidth(), background = colors.gradeGoldSoft) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            Crown()
            Text(stringResource(R.string.quiz_result_license, course), style = type.titleSmall)
        }
        Count("${result.solvedBefore} → ${result.solvedAfter}", result.total)
        RcProgressBar(result.solvedAfter.toFloat() / result.total, Modifier.fillMaxWidth())
        val gained = result.solvedAfter - result.solvedBefore
        Text(
            if (gained > 0) {
                stringResource(R.string.quiz_result_new, gained)
            } else {
                stringResource(R.string.quiz_result_none)
            },
            style = type.bodyMedium,
            color = colors.textTertiary
        )
    }
}

@Composable
private fun ResultButtons(onHome: () -> Unit, onOneMore: () -> Unit, modifier: Modifier) {
    RcButton(
        text = stringResource(R.string.quiz_home),
        onClick = onHome,
        modifier = modifier,
        large = true
    )
    RcButton(
        text = stringResource(R.string.quiz_one_more),
        onClick = onOneMore,
        modifier = modifier,
        style = RcButtonStyle.Accent,
        large = true
    )
}

// Wrong answers open by default; any row opens to show the explanation and its source.
@Composable
private fun AnswerDetail(answer: Answer) {
    val colors = RulecadeTheme.colors
    val type = RulecadeTheme.typography
    val question = answer.item.question
    var open by remember(answer) { mutableStateOf(!answer.correct) }
    val shape = RoundedCornerShape(Radius.button)
    Column(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ANSWER_ROW_MIN_HEIGHT)
            .background(colors.surfaceCard, shape)
            .then(if (!answer.correct) Modifier.border(ROW_LINE, colors.wrong, shape) else Modifier)
            .clickable(role = Role.Button) { open = !open }
            .padding(horizontal = Spacing.large, vertical = Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Box(
                Modifier
                    .size(MARK_SIZE)
                    .background(
                        if (answer.correct) colors.accentSoft else colors.wrongSoft,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (answer.correct) "✓" else "✗",
                    style = type.label,
                    color = if (answer.correct) colors.accent else colors.wrong
                )
            }
            Text(question.prompt, style = type.bodyLarge.copy(fontWeight = FontWeight.Bold))
        }
        if (open) {
            val rightText = question.choices[question.answer]
            Text(
                buildAnnotatedString {
                    if (!answer.correct) {
                        append(
                            stringResource(
                                R.string.quiz_my_answer,
                                answer.item.choices[answer.choice]
                            )
                        )
                        append(" · ")
                    }
                    withStyle(SpanStyle(color = colors.accent, fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.quiz_right_answer, rightText))
                    }
                },
                style = type.bodyLarge
            )
            Text(question.explanation, style = type.bodyMedium, color = colors.textSecondary)
            Text(
                listOfNotNull(question.basis, question.penalty).joinToString(" · "),
                style = type.bodyMedium,
                color = colors.textTertiary
            )
        }
    }
}
