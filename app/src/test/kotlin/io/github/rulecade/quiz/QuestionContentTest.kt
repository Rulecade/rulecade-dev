package io.github.rulecade.quiz

import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException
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
        }
    }

    // Wrong legal information must never ship: every question cites an article and records
    // when its facts were last compared with the current law text.
    @Test
    fun everyQuestionCitesItsSource() {
        bank.questions.forEach { q ->
            assertTrue(
                "${q.id} basis must cite an article: ${q.basis}",
                ARTICLE.containsMatchIn(q.basis)
            )
            val checked = try {
                LocalDate.parse(q.checked)
            } catch (e: DateTimeParseException) {
                throw AssertionError("${q.id} checked is not a date: ${q.checked}", e)
            }
            assertTrue("${q.id} checked is in the future", !checked.isAfter(LocalDate.now()))
        }
    }

    // Choices are shuffled every round, so none may depend on its position.
    @Test
    fun choicesDoNotDependOnPosition() {
        bank.questions.flatMap { q -> q.choices.map { q.id to it } }.forEach { (id, choice) ->
            assertTrue("$id: $choice", POSITIONAL.none { it in choice })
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
        val ARTICLE = Regex(
            "^(도로교통법( 시행령| 시행규칙)?|특정범죄 가중처벌 등에 관한 법률) (제\\d+조|별표 \\d+)"
        )
        val POSITIONAL = listOf("위의", "위 보기", "모두 맞", "모두 정답", "모두 틀", "정답 없음", "보기 중")
    }
}
