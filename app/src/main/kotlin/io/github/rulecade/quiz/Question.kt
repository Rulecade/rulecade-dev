package io.github.rulecade.quiz

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Road situations a license is earned for. Every question belongs to exactly one.
@Serializable
enum class License {
    @SerialName("highway")
    Highway,

    @SerialName("intersection")
    Intersection,

    @SerialName("school_zone")
    SchoolZone,

    @SerialName("city")
    City
}

// Ranked rounds draw every difficulty (unsolved first); the tag drives practice and display.
@Serializable
enum class Difficulty {
    @SerialName("easy")
    Easy,

    @SerialName("normal")
    Normal,

    @SerialName("hard")
    Hard
}

// `basis` cites the article, and `checked` is the date the facts were compared with the
// current law text.
@Serializable
data class Question(
    val id: String,
    val license: License,
    val prompt: String,
    val choices: List<String>,
    val answer: Int,
    val explanation: String,
    val difficulty: Difficulty,
    val checked: String,
    val basis: String,
    val penalty: String? = null,
    val sign: String? = null
)

@Serializable
data class QuestionBank(val version: Int, val updated: String, val questions: List<Question>) {
    fun byLicense(license: License) = questions.filter { it.license == license }

    fun byId(id: String) = questions.firstOrNull { it.id == id }

    companion object {
        const val ASSET_PATH = "content/questions.json"

        private val json = Json { ignoreUnknownKeys = false }

        fun parse(text: String): QuestionBank = json.decodeFromString(text)
    }
}
