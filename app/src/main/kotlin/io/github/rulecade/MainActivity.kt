package io.github.rulecade

import android.os.Bundle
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
        setContent { RulecadeTheme { RulecadeApp(courses) } }
    }
}
