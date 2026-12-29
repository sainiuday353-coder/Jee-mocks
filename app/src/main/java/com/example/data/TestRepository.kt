package com.example.data

import android.content.Context
import com.example.model.MockTest
import com.example.model.MockTestDto
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Subject
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TestRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val testAdapter = moshi.adapter(MockTestDto::class.java)
    private val mapAdapter = moshi.adapter<Map<Int, String>>(
        Types.newParameterizedType(Map::class.java, Int::class.javaObjectType, String::class.java)
    )

    private val testAssetFiles = listOf(
        "tests/mock_test_1.json",
        "tests/mock_test_2.json",
        "tests/mock_test_3.json",
        "tests/mock_test_4.json",
        "tests/mock_test_5.json",
        "tests/mock_test_6.json",
        "tests/mock_test_7.json",
        "tests/mock_test_8.json",
        "tests/mock_test_9.json",
        "tests/mock_test_10.json",
        "tests/mock_test_11.json",
        "tests/mock_test_12.json",
        "tests/mock_test_13.json",
        "tests/mock_test_14.json"
    )

    @Volatile
    private var cachedTests: List<MockTest>? = null

    suspend fun loadAllTests(): List<MockTest> = withContext(Dispatchers.IO) {
        cachedTests?.let { return@withContext it }
        val loaded = testAssetFiles.mapNotNull { path ->
            runCatching {
                val json = context.assets.open(path).bufferedReader().use { it.readText() }
                val dto = testAdapter.fromJson(json) ?: return@runCatching null
                dto.toDomain()
            }.getOrNull()
        }
        cachedTests = loaded
        loaded
    }

    fun encodeResponses(map: Map<Int, String>): String = mapAdapter.toJson(map)

    fun decodeResponses(json: String): Map<Int, String> =
        runCatching { mapAdapter.fromJson(json) ?: emptyMap() }.getOrDefault(emptyMap())

    private fun MockTestDto.toDomain(): MockTest = MockTest(
        id = id,
        title = title,
        sourceLabel = sourceLabel,
        durationMinutes = durationMinutes,
        questions = questions.map { q ->
            Question(
                number = q.number,
                subject = Subject.valueOf(q.subject),
                type = QuestionType.valueOf(q.type),
                questionText = q.questionText,
                options = q.options,
                correctAnswer = q.correctAnswer,
                solution = q.solution,
                diagramAsset = q.diagramAsset,
                questionImageAsset = q.questionImageAsset,
                tableHeaders = q.tableHeaders,
                tableRows = q.tableRows
            )
        }
    )
}
