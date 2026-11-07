package io.github.rulecade.quiz

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Guards the shipped question set: the structure must be sound and every text must stay short
// enough to read at a glance (Pleos guide: one line within 80 characters, at most 3 lines).
class QuestionContentTest {

    private val bank = QuestionBank.parse(
        File("src/main/assets/${QuestionBank.ASSET_PATH}").readText()
    )

    @Test
    fun idsAreUniqueKebabCase() {
        val ids = bank.questions.map { it.id }
        assertEquals("duplicate ids", ids.size, ids.toSet().size)
        ids.forEach { assertTrue(it, it.matches(Regex("[a-z0-9]+(-[a-z0-9]+)*"))) }
    }

    @Test
    fun choicesAndAnswersAreValid() {
        bank.questions.forEach { q ->
            assertTrue("${q.id} choice count", q.choices.size in 2..4)
            assertEquals("${q.id} duplicate choices", q.choices.size, q.choices.toSet().size)
            assertTrue("${q.id} answer index", q.answer in q.choices.indices)
        }
    }

    @Test
    fun textsFitTheScreen() {
        bank.questions.forEach { q ->
            assertTrue("${q.id} prompt", q.prompt.length <= MAX_PROMPT)
            q.choices.forEach { assertTrue("${q.id} choice: $it", it.length <= MAX_CHOICE) }
            assertTrue("${q.id} explanation", q.explanation.length <= MAX_EXPLANATION)
            assertTrue("${q.id} basis", q.basis.isNotBlank())
        }
    }

    @Test
    fun everyLicenseHasQuestions() {
        License.entries.forEach { license ->
            assertTrue("$license", bank.byLicense(license).size >= MIN_PER_LICENSE)
        }
    }

    private companion object {
        const val MAX_PROMPT = 40
        const val MAX_CHOICE = 24
        const val MAX_EXPLANATION = 80
        const val MIN_PER_LICENSE = 3
    }
}
