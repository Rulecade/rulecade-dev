package io.github.rulecade

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.rulecade.quiz.License
import io.github.rulecade.quiz.QuestionBank
import io.github.rulecade.ui.home.CourseSummary
import io.github.rulecade.ui.theme.RulecadeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bank = assets.open(QuestionBank.ASSET_PATH).bufferedReader().use {
            QuestionBank.parse(it.readText())
        }
        val courses = License.entries.map { CourseSummary(it, bank.byLicense(it).size) }
        // The opening plays once per process: not on resume, rotation, or split-screen changes.
        val playOpening = savedInstanceState == null && !openingShown && animationsEnabled()
        openingShown = true
        setContent { RulecadeTheme { RulecadeApp(courses, playOpening) } }
    }

    private fun animationsEnabled() =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

    private companion object {
        var openingShown = false
    }
}
