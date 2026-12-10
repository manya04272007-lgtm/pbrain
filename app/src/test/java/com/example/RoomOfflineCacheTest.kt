package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.GeminiErrorKind
import com.example.ai.InterviewAiGateway
import com.example.data.InterviewPrepRepository
import com.example.data.interviewdb.InterviewPrepCacheRepository
import com.example.data.interviewdb.PbrainInterviewDatabase
import com.example.data.mindfresh.MindFreshRepository
import com.example.data.mindfresh.db.MindFreshCacheRepository
import com.example.data.mindfresh.db.PbrainMindFreshDatabase
import com.example.model.CompilerLanguage
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshProgressData
import com.example.network.CodeExecutionResult
import com.example.ui.viewmodel.InterviewPrepViewModel
import com.example.ui.viewmodel.MindFreshViewModel
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomOfflineCacheTest {

  private lateinit var roomExecutor: ExecutorService
  private lateinit var mindFreshDb: PbrainMindFreshDatabase
  private lateinit var interviewDb: PbrainInterviewDatabase
  private lateinit var mindFreshCacheRepo: MindFreshCacheRepository
  private lateinit var interviewCacheRepo: InterviewPrepCacheRepository
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    MindFreshRepository.clearCacheForTest()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    mindFreshDb = Room.inMemoryDatabaseBuilder(context, PbrainMindFreshDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    interviewDb = Room.inMemoryDatabaseBuilder(context, PbrainInterviewDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    mindFreshCacheRepo = MindFreshCacheRepository(mindFreshDb.mindFreshDao())
    interviewCacheRepo = InterviewPrepCacheRepository(interviewDb.interviewPrepDao())
  }

  @After
  fun tearDown() {
    MindFreshRepository.clearCacheForTest()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    mindFreshDb.close()
    interviewDb.close()
    Dispatchers.resetMain()
  }

  @Test
  fun `mind fresh Room cache seeds categories lazily, paginates SQLite queries, and snapshots progress`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()

      // Opening page 0 only seeds the requested category (not all 15)
      val page0 = mindFreshCacheRepo.loadPreviewBatch(
        category = MindFreshCategory.LOGIC_PUZZLES,
        difficulty = MindFreshDifficulty.MEDIUM,
        pageIndex = 0,
        pageSize = 5
      )
      assertEquals(5, page0.questions.size)
      assertTrue(page0.totalCategoryQuestions >= 100)
      assertTrue(page0.hasNextPage)

      val countsAfterOne = withTimeout(3000) {
        mindFreshCacheRepo.categoryCacheCountsFlow.first { it.containsKey(MindFreshCategory.LOGIC_PUZZLES.name) }
      }
      assertEquals(1, countsAfterOne.size)

      val page1 = mindFreshCacheRepo.loadPreviewBatch(
        category = MindFreshCategory.LOGIC_PUZZLES,
        difficulty = MindFreshDifficulty.MEDIUM,
        pageIndex = 1,
        pageSize = 5
      )
      assertEquals(5, page1.questions.size)
      assertTrue(page1.questions.none { q1 -> page0.questions.any { it.id == q1.id } })

      // Challenge loader avoids seen questions
      val batch1 = mindFreshCacheRepo.loadChallengeBatch(
        category = MindFreshCategory.LOGIC_PUZZLES,
        difficulty = MindFreshDifficulty.MEDIUM,
        seenQuestionIds = emptySet(),
        count = 10
      )
      assertEquals(10, batch1.size)
      val batch2 = mindFreshCacheRepo.loadChallengeBatch(
        category = MindFreshCategory.LOGIC_PUZZLES,
        difficulty = MindFreshDifficulty.MEDIUM,
        seenQuestionIds = batch1.map { it.id }.toSet(),
        count = 10
      )
      assertEquals(10, batch2.size)
      assertTrue(batch2.none { b -> batch1.any { it.id == b.id } })

      // Progress snapshot persists in Room via MindFreshViewModel
      val vm = MindFreshViewModel(
        application = app,
        dataStore = null,
        enableAutoTimer = false,
        cacheRepository = mindFreshCacheRepo
      )
      vm.openCategory(MindFreshCategory.NUMBER_PUZZLES)
      delay(120L)
      assertTrue(vm.uiState.value.isOfflineCacheReady)
      assertTrue(vm.uiState.value.cachedCategoryCounts.containsKey(MindFreshCategory.NUMBER_PUZZLES.name))

      vm.startChallenge(
        category = MindFreshCategory.NUMBER_PUZZLES,
        difficulty = MindFreshDifficulty.EASY,
        questionCount = 2
      )
      delay(120L)
      val q = vm.uiState.value.challengeQuestions.first()
      vm.selectOption(q.correctIndex)
      vm.submitAnswer()
      delay(100L)

      val cachedSnapshot = mindFreshCacheRepo.getCachedProgressSnapshot()
      assertNotNull(cachedSnapshot)
      assertEquals(MindFreshProgressData().totalPoints + MindFreshDifficulty.EASY.pointsMultiplier, cachedSnapshot?.totalPoints)
    }

  @Test
  fun `interview prep Room cache seeds all banks, caches AI outputs, and recovers cleanly on network timeouts`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()

      interviewCacheRepo.ensureSeeded()
      val techList = withTimeout(3000) { interviewCacheRepo.technicalQuestionsFlow.first { it.isNotEmpty() } }
      val hrList = withTimeout(3000) { interviewCacheRepo.hrQuestionsFlow.first { it.isNotEmpty() } }
      val aptList = withTimeout(3000) { interviewCacheRepo.aptitudeQuestionsFlow.first { it.isNotEmpty() } }
      val codingList = withTimeout(3000) { interviewCacheRepo.codingChallengesFlow.first { it.isNotEmpty() } }
      val mockCount = withTimeout(3000) { interviewCacheRepo.cachedMockQuestionsCountFlow.first { it > 0 } }

      assertEquals(InterviewPrepRepository.technicalQuestions.size, techList.size)
      assertEquals(InterviewPrepRepository.hrQuestions.size, hrList.size)
      assertEquals(InterviewPrepRepository.aptitudeQuestions.size, aptList.size)
      assertEquals(InterviewPrepRepository.codingChallenges.size, codingList.size)
      assertTrue("Expected offline seeded mock questions >= 12", mockCount >= 12)

      // Simulated gateway: succeeds initially to populate cache, then throws delays/timeouts
      var simulateTimeoutOrOffline = false
      var executeShouldTimeout = false

      val gateway = object : InterviewAiGateway {
        override suspend fun generateMockQuestion(
          roundType: String,
          targetRole: String,
          difficulty: InterviewDifficulty,
          previousQuestions: List<String>
        ): String {
          if (simulateTimeoutOrOffline) {
            withTimeout(1L) { delay(50L) }
          }
          return "Online Cached Question: How do B+ Trees optimize database disk page reads?"
        }

        override suspend fun evaluateAnswer(
          roundType: String,
          targetRole: String,
          difficulty: InterviewDifficulty,
          question: String,
          candidateAnswer: String
        ): InterviewEvaluationResult {
          if (simulateTimeoutOrOffline) {
            throw IOException("Simulated poor network connection")
          }
          return InterviewEvaluationResult(
            scorePercent = 91,
            verdict = "Excellent Online Answer",
            strengths = listOf("Mentioned disk block alignment"),
            improvements = listOf("Discuss leaf-node linked pointers"),
            idealAnswer = "B+ Trees keep data pointers in linked leaf nodes with high branching factor.",
            followUpQuestion = "How does write amplification affect B+ Trees vs LSM Trees?"
          )
        }

        override suspend fun transcribeAudioAnswer(audioBytes: ByteArray, mimeType: String): String {
          return "B plus trees maximize fanout."
        }
      }

      val vm = InterviewPrepViewModel(
        application = app,
        aiGateway = gateway,
        codeExecutor = { lang, _, _ ->
          if (executeShouldTimeout) {
            withTimeout(1L) { delay(50L) }
          }
          CodeExecutionResult(
            success = true,
            language = lang,
            compilerVersion = "Python 3.11",
            statusId = 3,
            statusDescription = "Accepted",
            output = InterviewPrepRepository.codingChallenges.first().sampleOutput
          )
        },
        dataStore = null,
        cacheRepository = interviewCacheRepo
      )

      // 1. Online run populates Room caches
      val firstChallenge = vm.codingChallenges.first()
      vm.runCodingChallenge(firstChallenge)
      delay(100L)
      assertFalse(vm.uiState.value.isCodingRunning)
      assertTrue(vm.uiState.value.codingPassedIds.contains(firstChallenge.id))

      vm.startAiMockInterview()
      delay(100L)
      assertFalse(vm.uiState.value.isMockLoading)
      assertTrue(vm.uiState.value.currentMockQuestion?.contains("B+ Trees") == true)

      vm.onMockDraftChanged("B+ Trees store keys in internal nodes and values in leaf nodes.")
      vm.submitMockAnswer(viaVoice = false)
      delay(100L)
      assertEquals(91, vm.uiState.value.mockTurns.last().evaluation?.scorePercent)

      // 2. Switch to network timeout / offline mode -> Room fallback must prevent crash/hang
      simulateTimeoutOrOffline = true
      executeShouldTimeout = true

      // Timeout on coding challenge loads cached Room output cleanly & resets isCodingRunning
      vm.runCodingChallenge(firstChallenge)
      delay(120L)
      assertFalse(vm.uiState.value.isCodingRunning)
      assertNotNull(vm.uiState.value.codingOutputs[firstChallenge.id])
      assertTrue(vm.uiState.value.codingCacheNotice?.contains("Room-cached") == true)

      // Timeout on starting AI mock surfaces friendly error and preserves existing turns/question
      val turnsBeforeTimeout = vm.uiState.value.mockTurns.size
      val questionBeforeTimeout = vm.uiState.value.currentMockQuestion
      vm.startAiMockInterview()
      delay(120L)
      assertFalse(vm.uiState.value.isMockLoading)
      assertEquals(GeminiErrorKind.TIMEOUT, vm.uiState.value.mockErrorKind)
      assertNotNull(vm.uiState.value.mockErrorMessage)
      assertEquals(turnsBeforeTimeout, vm.uiState.value.mockTurns.size)
      assertEquals(questionBeforeTimeout, vm.uiState.value.currentMockQuestion)

      // Explicit Practice Offline fallback loads Room cached question cleanly
      vm.useOfflineMockFallback()
      delay(120L)
      assertFalse(vm.uiState.value.isMockLoading)
      assertNull(vm.uiState.value.mockErrorMessage)
      assertFalse(vm.uiState.value.currentMockQuestion.isNullOrBlank())
      assertNotNull(vm.uiState.value.mockCacheNotice)

      // Network error evaluating answer surfaces friendly error and preserves candidate draft answer
      val draftText = "B+ Trees keep sorted leaf nodes connected for fast range queries with O(log n) seeks."
      vm.onMockDraftChanged(draftText)
      vm.submitMockAnswer(viaVoice = false)
      delay(120L)
      assertFalse(vm.uiState.value.isMockLoading)
      assertEquals(GeminiErrorKind.NETWORK_OFFLINE, vm.uiState.value.mockErrorKind)
      assertEquals(draftText, vm.uiState.value.mockDraftAnswer)
      assertEquals(1, vm.uiState.value.progress.mockSessionsCompleted)

      // Explicit Practice Offline fallback evaluates preserved draft with Room rubric and saves progress
      vm.useOfflineMockFallback()
      delay(120L)
      assertFalse(vm.uiState.value.isMockLoading)
      assertNull(vm.uiState.value.mockErrorMessage)
      assertEquals(2, vm.uiState.value.progress.mockSessionsCompleted)
      assertNotNull(vm.uiState.value.mockCacheNotice)

      // AI feedback button on structured question falls back gracefully on network error
      val techQ = vm.technicalQuestions.first()
      vm.onDraftAnswerChanged(techQ.id, techQ.expectedPoints.joinToString(" "))
      vm.evaluatePracticeAnswer(techQ, useAiFeedback = true)
      delay(120L)
      assertFalse(vm.uiState.value.evaluatingQuestionIds.contains(techQ.id))
      assertTrue((vm.uiState.value.evaluationsByQuestionId[techQ.id]?.scorePercent ?: 0) >= 60)

      val savedProgress = interviewCacheRepo.getCachedProgressSnapshot()
      assertNotNull(savedProgress)
      assertEquals(2, savedProgress?.mockSessionsCompleted)
    }
}
