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

@Serializable
data class Question(
    val id: String,
    val license: License,
    val prompt: String,
    val choices: List<String>,
    val answer: Int,
    val explanation: String,
    val basis: String,
    val penalty: String? = null,
    val sign: String? = null
)

@Serializable
data class QuestionBank(val version: Int, val updated: String, val questions: List<Question>) {
    fun byLicense(license: License) = questions.filter { it.license == license }

    companion object {
        const val ASSET_PATH = "content/questions.json"

        private val json = Json { ignoreUnknownKeys = false }

        fun parse(text: String): QuestionBank = json.decodeFromString(text)
    }
}
