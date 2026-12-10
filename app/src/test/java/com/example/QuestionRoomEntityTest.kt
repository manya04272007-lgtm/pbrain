package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.questiondb.DifficultyLevel
import com.example.data.questiondb.PbrainQuestionDatabase
import com.example.data.questiondb.Question
import com.example.data.questiondb.QuestionRepository
import com.example.data.questiondb.QuestionSeedData
import com.example.data.questiondb.QuestionTypeConverters
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuestionRoomEntityTest {

  private lateinit var database: PbrainQuestionDatabase
  private lateinit var repository: QuestionRepository
  private lateinit var roomExecutor: ExecutorService

  @Before
  fun setUp() {
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainQuestionDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    repository = QuestionRepository(database.questionDao())
  }

  @After
  fun tearDown() {
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
  }

  @Test
  fun `TypeConverters preserve complex options with commas quotes and DifficultyLevel`() {
    val converters = QuestionTypeConverters()
    val originalOptions = listOf(
      "\"rwx, r-x, ---\" (chmod 750)",
      "O(1) hash lookup",
      "Bucket list -> Red-Black Tree",
      "softmax((Q * K^T) / sqrt(d_k)) * V"
    )
    val encoded = converters.fromOptionsList(originalOptions)
    val decoded = converters.toOptionsList(encoded)
    assertEquals(originalOptions, decoded)

    DifficultyLevel.entries.forEach { level ->
      assertEquals(level, converters.toDifficultyLevel(converters.fromDifficultyLevel(level)))
    }
  }

  @Test
  fun `Question seed stores AI Linux and all other languages cleanly in Room`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val allQuestions = withTimeout(3000) {
      repository.allQuestions.first { it.isNotEmpty() }
    }
    val subjects = withTimeout(3000) {
      repository.allSubjects.first { it.isNotEmpty() }
    }

    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_AI))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_LINUX))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_C))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_CPP))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_PYTHON))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_JAVA))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_HTML_CSS))
    assertTrue(subjects.contains(QuestionSeedData.SUBJECT_R))
    assertFalse(subjects.any { it.contains("SQL", ignoreCase = true) || it.contains("DBMS", ignoreCase = true) })

    allQuestions.forEach { q ->
      assertTrue(q.questionText.isNotBlank())
      assertTrue(q.options.size >= 4)
      assertTrue(q.correctAnswerIndex in q.options.indices)
      assertTrue(q.correctAnswerText.isNotBlank())
    }
  }

  @Test
  fun `QuestionRepository filters by AI Linux language and difficulty level and supports CRUD`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val hardAiQuestions = withTimeout(3000) {
      repository.observeFilteredQuestions(
        subject = QuestionSeedData.SUBJECT_AI,
        difficultyLevel = DifficultyLevel.HARD,
        searchQuery = "LoRA"
      ).first { it.isNotEmpty() }
    }
    assertEquals(1, hardAiQuestions.size)
    val loraQuestion = hardAiQuestions.first()
    assertEquals(DifficultyLevel.HARD, loraQuestion.difficultyLevel)
    assertTrue(loraQuestion.isCorrectChoice(loraQuestion.correctAnswerIndex))
    assertFalse(loraQuestion.isCorrectChoice(0))

    val linuxQuestions = withTimeout(3000) {
      repository.observeBySubject(QuestionSeedData.SUBJECT_LINUX).first { it.isNotEmpty() }
    }
    assertTrue(linuxQuestions.size >= 4)

    val newId = repository.addQuestion(
      subject = "Kotlin",
      questionText = "Which modifier suspends coroutine execution without blocking a thread?",
      options = listOf("suspend", "synchronized", "volatile", "tailrec"),
      correctAnswerIndex = 0,
      difficultyLevel = DifficultyLevel.EASY,
      explanation = "`suspend` functions can pause and resume later without blocking the underlying thread."
    )

    val loaded = repository.getQuestionById(newId)
    assertNotNull(loaded)
    assertEquals("Kotlin", loaded!!.subject)
    assertEquals(0, loaded.correctAnswerIndex)
    assertEquals("suspend", loaded.correctAnswerText)
    assertEquals(DifficultyLevel.EASY, loaded.difficultyLevel)

    val evalRight = repository.evaluateAnswer(loaded, 0)
    val evalWrong = repository.evaluateAnswer(loaded, 2)
    assertTrue(evalRight.isCorrect)
    assertFalse(evalWrong.isCorrect)

    val updated = loaded.copy(
      questionText = "Which keyword marks a function capable of pausing coroutine execution?",
      difficultyLevel = DifficultyLevel.MEDIUM
    )
    repository.updateQuestion(updated)

    val reloaded = repository.getQuestionById(newId)
    assertNotNull(reloaded)
    assertEquals(DifficultyLevel.MEDIUM, reloaded!!.difficultyLevel)
    assertTrue(reloaded.questionText.contains("pausing coroutine execution"))

    repository.deleteQuestionById(newId)
    assertNull(repository.getQuestionById(newId))
  }
}
