package io.github.rulecade

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import io.github.rulecade.catalog.Catalog
import io.github.rulecade.library.Library
import io.github.rulecade.navi.NaviWatcher
import io.github.rulecade.progress.ProgressHolder
import io.github.rulecade.progress.ProgressStore
import io.github.rulecade.quiz.QuestionBank
import io.github.rulecade.ui.quiz.PracticeQuiz
import io.github.rulecade.ui.quiz.RankedQuiz
import java.io.File
import java.util.concurrent.Executors

// Survives configuration changes such as the day/night switch, so a round in play is kept.
class RulecadeModel(app: Application) : AndroidViewModel(app) {

    val bank: QuestionBank = app.assets.open(QuestionBank.ASSET_PATH).bufferedReader().use {
        QuestionBank.parse(it.readText())
    }

    val library: Library = app.assets.open(Library.ASSET_PATH).bufferedReader().use {
        Library.parse(it.readText())
    }

    val catalog: Catalog = app.assets.open(Catalog.ASSET_PATH).bufferedReader().use {
        Catalog.parse(it.readText())
    }

    private val writer = Executors.newSingleThreadExecutor()

    val progress =
        ProgressHolder(ProgressStore(File(app.filesDir, ProgressStore.FILE_NAME)), writer)

    val rankedQuiz = RankedQuiz(bank, progress)

    val practiceQuiz = PracticeQuiz(bank, progress)

    private val main = Handler(Looper.getMainLooper())

    // Signs passed on the road while the app runs; progress only changes on the main thread.
    private val navi = NaviWatcher(app) { sign ->
        main.post { progress.update { it.discover(sign) } }
    }.also { it.start() }

    // Queued saves still run after shutdown.
    override fun onCleared() {
        navi.stop()
        writer.shutdown()
    }
}
