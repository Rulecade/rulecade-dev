package io.github.rulecade.progress

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.Executor

// Screens read progress from here; every change is written to disk in order on `writer`.
class ProgressHolder(private val store: ProgressStore, private val writer: Executor) {

    var data by mutableStateOf(store.load())
        private set

    val progress: Progress get() = data.progress

    fun update(change: (Progress) -> Progress) {
        val next = data.withProgress(change(data.progress))
        data = next
        writer.execute { store.save(next) }
    }
}
