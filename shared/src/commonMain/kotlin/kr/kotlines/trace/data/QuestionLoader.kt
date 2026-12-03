package kr.kotlines.trace.data

import kotlinx.serialization.json.Json
import kr.kotlines.trace.domain.Question

object QuestionLoader {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun decode(text: String): List<Question> = json.decodeFromString(text)

    fun encode(questions: List<Question>): String = json.encodeToString(questions)
}

/**
 * TODO: 플랫폼별 리소스(assets / bundle)에서 문항 JSON 파일을 읽어 [QuestionLoader.decode]로 넘기는 구현.
 */
fun interface QuestionSource {
    suspend fun readJson(): String
}
