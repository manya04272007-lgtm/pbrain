package com.example

import android.util.Base64
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.model.CompilerLanguage
import com.example.network.BackupAttemptOutcome
import com.example.network.BackupCompilerRouter
import com.example.network.BackupCompilerSecretsConfig
import com.example.network.CodapiBackupProvider
import com.example.network.CodeExecutionResult
import com.example.network.CompilerConnectionStatus
import com.example.network.CompilerHealthMonitor
import com.example.network.CompilerHealthSnapshot
import com.example.network.JDoodleBackupProvider
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.Judge0Config
import com.example.network.Judge0ErrorHelper
import com.example.network.WandboxBackupProvider
import com.example.ui.screens.Judge0CodeRunnerScreen
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CompilerFailoverSystemTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun b64(text: String): String =
    Base64.encodeToString(text.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)

  private fun jsonResponse(request: Request, code: Int, jsonBody: String): Response =
    Response.Builder()
      .request(request)
      .protocol(Protocol.HTTP_1_1)
      .code(code)
      .message(if (code in 200..299) "OK" else "Error")
      .body(jsonBody.toResponseBody("application/json".toMediaType()))
      .build()

  private fun mockWandboxOkHttp(
    catalogJson: String = """[{"name":"cpython-3.12.0","language":"Python","version":"3.12.0","display-name":"CPython 3.12"},{"name":"gcc-13.2.0-c","language":"C","version":"13.2.0","display-name":"gcc 13.2.0 (C)"}]""",
    compileHandler: (Request) -> Response
  ): OkHttpClient {
    return OkHttpClient.Builder()
      .addInterceptor(Interceptor { chain ->
        val req = chain.request()
        val path = req.url.encodedPath
        when {
          path.endsWith("/api/list.json") -> jsonResponse(req, 200, catalogJson)
          path.endsWith("/api/compile.json") -> compileHandler(req)
          else -> jsonResponse(req, 404, """{"error":"not found"}""")
        }
      })
      .build()
  }

  @Test
  fun `primary HTTP 530 and 502 trigger safe auto-failover to backup without duplicate retries and update health to BACKUP_AVAILABLE`() = runBlocking {
    listOf(530, 502, 503, 504).forEach { httpCode ->
      val postCount = AtomicInteger(0)
      val backupCount = AtomicInteger(0)

      val failingJudge0Http = OkHttpClient.Builder()
        .addInterceptor(Interceptor { chain ->
          val req = chain.request()
          val path = req.url.encodedPath
          when {
            path.endsWith("/languages") -> jsonResponse(req, 200, """[{"id":71,"name":"Python (3.8.1)"}]""")
            path.endsWith("/submissions") && req.method == "POST" -> {
              postCount.incrementAndGet()
              jsonResponse(req, httpCode, """{"message":"Upstream outage $httpCode"}""")
            }
            else -> jsonResponse(req, 500, "{}")
          }
        })
        .build()

      val wandboxClient = WandboxBackupProvider(
        customOkHttpClient = mockWandboxOkHttp { req ->
          backupCount.incrementAndGet()
          jsonResponse(
            req,
            200,
            """{"status":"0","program_output":"FAILOVER_OK_$httpCode\n"}"""
          )
        },
        retryBaseDelayMs = 10L
      )
      val router = BackupCompilerRouter(providers = listOf(wandboxClient))
      val monitor = CompilerHealthMonitor(
        configProvider = { Judge0Config("https://ce.judge0.com/", "", "") },
        probeHttpClient = failingJudge0Http
      )

      val client = Judge0CompilerClient(
        config = Judge0Config("https://ce.judge0.com/", "", ""),
        customOkHttpClient = failingJudge0Http,
        errorHelper = Judge0ErrorHelper(),
        retryBaseDelayMs = 10L,
        enablePublicCeFallback = false,
        backupExecutor = router,
        healthMonitor = monitor
      )

      val res = client.executeProgram(CompilerLanguage.PYTHON, "print('hello')")
      assertTrue("Expected backup failover success for HTTP $httpCode, got: $res", res.success)
      assertTrue(res.usedBackupProvider)
      assertEquals("Wandbox Backup", res.executedProvider)
      assertEquals("FAILOVER_OK_$httpCode\n", res.output)
      assertEquals("POST /submissions must not duplicate-submit", 1, postCount.get())
      assertEquals(1, backupCount.get())
      assertEquals(CompilerConnectionStatus.BACKUP_AVAILABLE, monitor.healthState.value.status)
      assertEquals(false, monitor.healthState.value.primaryAvailable)
      assertEquals(true, monitor.healthState.value.backupAvailable)
    }
  }

  @Test
  fun `DNS ConnectException and SocketTimeoutException on primary failover safely without duplicating timed out POST submissions`() = runBlocking {
    listOf(
      UnknownHostException("ce.judge0.com"),
      ConnectException("Connection refused"),
      SocketTimeoutException("Read timed out after POST")
    ).forEach { netEx ->
      val postCount = AtomicInteger(0)
      val networkFailingHttp = OkHttpClient.Builder()
        .addInterceptor(Interceptor { chain ->
          val req = chain.request()
          if (req.url.encodedPath.endsWith("/submissions") && req.method == "POST") {
            postCount.incrementAndGet()
            throw netEx
          }
          jsonResponse(req, 200, """[{"id":71,"name":"Python (3.8.1)"}]""")
        })
        .build()

      val wandboxClient = WandboxBackupProvider(
        customOkHttpClient = mockWandboxOkHttp { req ->
          jsonResponse(req, 200, """{"status":"0","program_output":"NET_BACKUP_OK\n"}""")
        },
        retryBaseDelayMs = 10L
      )
      val router = BackupCompilerRouter(providers = listOf(wandboxClient))
      val monitor = CompilerHealthMonitor(
        configProvider = { Judge0Config("https://ce.judge0.com/", "", "") },
        probeHttpClient = networkFailingHttp
      )

      val client = Judge0CompilerClient(
        config = Judge0Config("https://ce.judge0.com/", "", ""),
        customOkHttpClient = networkFailingHttp,
        errorHelper = Judge0ErrorHelper(),
        retryBaseDelayMs = 10L,
        enablePublicCeFallback = false,
        backupExecutor = router,
        healthMonitor = monitor
      )

      val res = client.executeProgram(CompilerLanguage.PYTHON, "print(1)")
      assertTrue("Expected failover on ${netEx::class.java.simpleName}, got $res", res.success)
      assertTrue(res.usedBackupProvider)
      // ConnectException and UnknownHostException happen pre-connect (1 retry max -> 2 attempts),
      // while SocketTimeoutException on POST MUST NEVER retry (1 attempt max) to avoid duplicates.
      if (netEx is SocketTimeoutException) {
        assertEquals("POST SocketTimeoutException must not retry!", 1, postCount.get())
      } else {
        assertTrue("Expected bounded <=2 attempts on pre-connect failure", postCount.get() <= 2)
      }
      assertEquals(CompilerConnectionStatus.BACKUP_AVAILABLE, monitor.healthState.value.status)
    }
  }

  @Test
  fun `both primary and backup unavailable reports TEMPORARILY_UNAVAILABLE and student friendly error headline`() = runBlocking {
    val deadHttp = OkHttpClient.Builder()
      .addInterceptor(Interceptor { chain ->
        val req = chain.request()
        if (req.url.encodedPath.endsWith("/languages")) {
          jsonResponse(req, 530, """{"message":"Origin DNS error"}""")
        } else {
          jsonResponse(req, 530, """{"message":"Origin DNS error"}""")
        }
      })
      .build()

    val deadBackupHttp = OkHttpClient.Builder()
      .addInterceptor(Interceptor { chain ->
        val req = chain.request()
        if (req.url.encodedPath.endsWith("/api/list.json")) {
          jsonResponse(req, 200, """[{"name":"cpython-3.12.0","language":"Python","version":"3.12.0"}]""")
        } else {
          jsonResponse(req, 503, """{"error":"overloaded"}""")
        }
      })
      .build()

    val monitor = CompilerHealthMonitor(
      configProvider = { Judge0Config("https://ce.judge0.com/", "", "") },
      probeHttpClient = deadHttp
    )
    val router = BackupCompilerRouter(
      providers = listOf(WandboxBackupProvider(customOkHttpClient = deadBackupHttp, retryBaseDelayMs = 5L)),
      secretsProvider = { BackupCompilerSecretsConfig() }
    )

    val client = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      customOkHttpClient = deadHttp,
      errorHelper = Judge0ErrorHelper(),
      retryBaseDelayMs = 5L,
      enablePublicCeFallback = false,
      backupExecutor = router,
      healthMonitor = monitor
    )

    val res = client.executeProgram(CompilerLanguage.PYTHON, "print(1)")
    assertFalse(res.success)
    assertEquals(CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE, monitor.healthState.value.status)
    assertEquals(Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE, res.friendlyErrorHeadline)
    assertTrue(res.runtimeError.contains(Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE))
    assertTrue(
      "Missing credentials notice should guide user: ${res.runtimeError}",
      res.runtimeError.contains("JDOODLE_CLIENT_ID")
    )
  }

  @Test
  fun `user compilation error and runtime error do NOT trigger backup failover and show friendly headlines`() = runBlocking {
    val backupCalls = AtomicInteger(0)
    val compileErrorJudge0 = OkHttpClient.Builder()
      .addInterceptor(Interceptor { chain ->
        val req = chain.request()
        val path = req.url.encodedPath
        when {
          path.endsWith("/languages") -> jsonResponse(req, 200, """[{"id":50,"name":"C (GCC 9.2.0)"}]""")
          path.endsWith("/submissions") && req.method == "POST" ->
            jsonResponse(req, 201, """{"token":"tok-compile-1"}""")
          path.contains("/submissions/tok-compile-1") ->
            jsonResponse(
              req,
              200,
              """{"token":"tok-compile-1","status":{"id":6,"description":"Compilation Error"},"compile_output":"${b64("main.c:1:1: error: expected ';'")}"}"""
            )
          else -> jsonResponse(req, 404, "{}")
        }
      })
      .build()

    val router = BackupCompilerRouter(
      providers = listOf(
        WandboxBackupProvider(
          customOkHttpClient = mockWandboxOkHttp { req ->
            backupCalls.incrementAndGet()
            jsonResponse(req, 200, """{"status":"0","program_output":"SHOULD NOT RUN"}""")
          },
          retryBaseDelayMs = 5L
        )
      )
    )
    val monitor = CompilerHealthMonitor(configProvider = { Judge0Config("https://ce.judge0.com/", "", "") })

    val client = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      pollIntervalMillis = 5L,
      customOkHttpClient = compileErrorJudge0,
      errorHelper = Judge0ErrorHelper(),
      retryBaseDelayMs = 5L,
      enablePublicCeFallback = false,
      backupExecutor = router,
      healthMonitor = monitor
    )

    val compRes = client.executeProgram(CompilerLanguage.C, "int main() { return 0 ")
    assertFalse(compRes.success)
    assertFalse("Compilation error must never failover to backup", compRes.usedBackupProvider)
    assertEquals(0, backupCalls.get())
    assertEquals(Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR, compRes.friendlyErrorHeadline)
    assertEquals(CompilerConnectionStatus.PRIMARY_AVAILABLE, monitor.healthState.value.status)

    // Now test user Runtime Error (e.g. ZeroDivisionError) does NOT failover either
    val runtimeJudge0 = OkHttpClient.Builder()
      .addInterceptor(Interceptor { chain ->
        val req = chain.request()
        val path = req.url.encodedPath
        when {
          path.endsWith("/languages") -> jsonResponse(req, 200, """[{"id":71,"name":"Python (3.8.1)"}]""")
          path.endsWith("/submissions") && req.method == "POST" ->
            jsonResponse(req, 201, """{"token":"tok-rt-1"}""")
          path.contains("/submissions/tok-rt-1") ->
            jsonResponse(
              req,
              200,
              """{"token":"tok-rt-1","status":{"id":11,"description":"Runtime Error (NZEC)"},"stderr":"${b64("ZeroDivisionError: division by zero")}"}"""
            )
          else -> jsonResponse(req, 404, "{}")
        }
      })
      .build()

    val rtClient = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      pollIntervalMillis = 5L,
      customOkHttpClient = runtimeJudge0,
      errorHelper = Judge0ErrorHelper(),
      retryBaseDelayMs = 5L,
      enablePublicCeFallback = false,
      backupExecutor = router,
      healthMonitor = monitor
    )
    val rtRes = rtClient.executeProgram(CompilerLanguage.PYTHON, "1/0")
    assertFalse(rtRes.success)
    assertFalse(rtRes.usedBackupProvider)
    assertEquals(0, backupCalls.get())
    assertEquals(Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR, rtRes.friendlyErrorHeadline)
  }

  @Test
  fun `redactAllSecrets and API error friendly messages scrub credentials across all error categories`() {
    val secrets = listOf("jd_secret_98765", "jd_id_12345", "codapi_tok_abc")
    val raw = "POST failed with clientSecret=jd_secret_98765, clientId=jd_id_12345, Authorization: Bearer codapi_tok_abc"
    val clean = Judge0ErrorHelper.redactAllSecrets(raw, secrets)
    assertFalse(clean.contains("jd_secret_98765"))
    assertFalse(clean.contains("jd_id_12345"))
    assertFalse(clean.contains("codapi_tok_abc"))
    assertTrue(clean.contains("***"))

    val helper = Judge0ErrorHelper()
    val api401 = helper.parseHttpError(401, """{"message":"bad key"}""", isRapidApi = true, hasApiKey = true)
    assertTrue(api401.userMessage.startsWith(Judge0ErrorHelper.FRIENDLY_API_ERROR))

    val netErr = helper.fromException(UnknownHostException("offline"))
    assertTrue(netErr.userMessage.startsWith(Judge0ErrorHelper.FRIENDLY_NETWORK_ERROR))
  }

  @Test
  fun `Codapi caches unknown sandbox on 404 and JDoodle reports MissingCredentials when unconfigured`() = runBlocking {
    val codapiClient = CodapiBackupProvider(
      customOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(Interceptor { chain ->
          jsonResponse(chain.request(), 404, """{"error":"unknown sandbox"}""")
        })
        .build(),
      retryBaseDelayMs = 5L
    )
    assertTrue(codapiClient.supportsLanguage(CompilerLanguage.KOTLIN))
    val outcome = codapiClient.execute(CompilerLanguage.KOTLIN, "fun main() { println(1) }", "")
    assertTrue(outcome is BackupAttemptOutcome.UnsupportedLanguage)
    assertFalse("404 unknown sandbox should mark Kotlin unsupported", codapiClient.supportsLanguage(CompilerLanguage.KOTLIN))

    val jdoodleUnconfigured = JDoodleBackupProvider(
      secretsProvider = { BackupCompilerSecretsConfig() }
    )
    assertFalse(jdoodleUnconfigured.supportsLanguage(CompilerLanguage.PYTHON))
    val missingOutcome = jdoodleUnconfigured.execute(CompilerLanguage.PYTHON, "print(1)", "")
    assertTrue(missingOutcome is BackupAttemptOutcome.MissingCredentials)
    assertTrue((missingOutcome as BackupAttemptOutcome.MissingCredentials).message.contains("JDOODLE_CLIENT_ID"))
  }

  @Test
  fun `ViewModel and Judge0CodeRunnerScreen preserve code and stdin on error and support Retry + Health badge`() {
    var shouldFail = true
    var executionAttempts = 0

    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, code, stdin ->
        executionAttempts++
        if (shouldFail) {
          CodeExecutionResult(
            success = false,
            language = lang,
            compilerVersion = lang.defaultCompilerVersion,
            statusDescription = "Temporary Server Error (530)",
            friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE,
            runtimeError = "${Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE}\nSimulated 530 failure.",
            executedProvider = "Judge0 (Primary) (Backup Unavailable)"
          )
        } else {
          CodeExecutionResult(
            success = true,
            language = lang,
            compilerVersion = "Python 3.12 (Wandbox)",
            statusId = 3,
            statusDescription = "Accepted (Backup)",
            exitStatus = "0",
            output = "HELLO:$stdin\n",
            executedProvider = "Wandbox Backup",
            usedBackupProvider = true
          )
        }
      },
      languagesFetcher = { Result.failure(RuntimeException("530")) },
      observeApiErrors = false,
      healthChecker = {
        CompilerHealthSnapshot(
          status = CompilerConnectionStatus.BACKUP_AVAILABLE,
          primaryName = "Judge0 CE (Primary)",
          primaryAvailable = false,
          backupName = "Wandbox Backup",
          backupAvailable = true,
          activeProviderLabel = "Wandbox Backup"
        )
      }
    )

    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.PYTHON,
        onNavigateBack = {},
        playgroundViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Check health button updates badge to Backup Available
    composeTestRule.onNodeWithTag("judge0_health_check_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isCheckingHealth &&
        vm.uiState.value.healthSnapshot.status == CompilerConnectionStatus.BACKUP_AVAILABLE
    }
    composeTestRule.onNodeWithTag("judge0_health_status_badge").assertTextContains("Backup Available", substring = true)

    // Enter custom code and custom stdin, then execute while failing
    val customCode = "name = input()\nprint('HELLO:' + name)"
    val customStdin = "Student42"
    vm.updateCode(customCode)
    composeTestRule.onNodeWithTag("judge0_stdin_input").performScrollTo().performTextReplacement(customStdin)
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()

    // Code and stdin must remain intact after server failure
    assertEquals(customCode, vm.uiState.value.code)
    assertEquals(customStdin, vm.uiState.value.stdin)
    assertEquals(false, vm.uiState.value.lastResult?.success)

    composeTestRule.onNodeWithTag("judge0_friendly_error_headline").performScrollTo()
      .assertTextContains(Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE, substring = true)
    composeTestRule.onNodeWithTag("judge0_error_retry_button").performScrollTo().assertIsDisplayed()

    // Now simulate backup recovery and tap Retry without touching editor or stdin
    shouldFail = false
    composeTestRule.onNodeWithTag("judge0_error_retry_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult?.success == true
    }
    composeTestRule.waitForIdle()

    assertEquals(2, executionAttempts)
    assertEquals(customCode, vm.uiState.value.code)
    assertEquals(customStdin, vm.uiState.value.stdin)
    composeTestRule.onNodeWithTag("judge0_output_text").performScrollTo().assertTextContains("HELLO:Student42", substring = true)
    composeTestRule.onNodeWithTag("judge0_result_provider_chip").performScrollTo().assertTextContains("Wandbox Backup", substring = true)
    composeTestRule.onNodeWithTag("judge0_history_retry_0").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `LIVE probe Wandbox catalog and health monitor connectivity`() = runBlocking {
    val wandbox = WandboxBackupProvider()
    val supported = wandbox.verifySupportedLanguages(forceRefresh = true)
    println("=== LIVE Wandbox Supported Languages (${supported.size}) ===")
    supported.forEach { println("Wandbox supports: ${it.displayName}") }
    assertTrue("Expected Wandbox to list multiple compilers live, got: $supported", supported.size >= 8)

    val snapshot = Judge0CompilerService.checkServerHealth(forceRefresh = true)
    println("=== LIVE Compiler Health Snapshot: status=${snapshot.status.displayLabel}, active=${snapshot.activeProviderLabel}, primary=${snapshot.primaryAvailable} (${snapshot.primaryStatusDetail}), backup=${snapshot.backupAvailable} (${snapshot.backupStatusDetail}) ===")
    assertNotNull(snapshot.status)
    assertTrue(
      "Expected either primary or backup available live, got $snapshot",
      snapshot.status != CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE
    )
  }
}
