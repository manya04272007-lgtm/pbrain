package com.example

import com.example.model.CompilerLanguage
import com.example.network.Judge0AuthAndErrorInterceptor
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0Config
import com.example.network.Judge0ErrorCategory
import com.example.network.Judge0ErrorHelper
import com.example.network.Judge0Logger
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Judge0AuthAndErrorInterceptorTest {

  private class RecordingLogger : Judge0Logger {
    val entries = mutableListOf<String>()

    override fun d(tag: String, message: String) {
      entries.add("D/$tag: $message")
    }

    override fun w(tag: String, message: String) {
      entries.add("W/$tag: $message")
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
      entries.add("E/$tag: $message")
    }
  }

  private fun buildMockClient(
    config: Judge0Config,
    logger: RecordingLogger,
    errorHelper: Judge0ErrorHelper,
    onRequestSeen: (Request) -> Unit = {},
    responseFactory: (Request) -> Response
  ): OkHttpClient {
    val interceptor = Judge0AuthAndErrorInterceptor(
      configProvider = { config },
      errorHelper = errorHelper,
      logger = logger
    )
    return OkHttpClient.Builder()
      .addInterceptor(interceptor)
      .addInterceptor { chain ->
        val req = chain.request()
        onRequestSeen(req)
        responseFactory(req)
      }
      .build()
  }

  @Test
  fun `attaches RapidAPI and self-hosted auth headers accurately without leaking secrets`() {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)

    // 1. RapidAPI endpoint
    var capturedRapidReq: Request? = null
    val rapidConfig = Judge0Config(
      baseUrl = "https://judge0-ce.p.rapidapi.com/",
      apiKey = "secret-rapid-key-987",
      rapidApiHost = "judge0-ce.p.rapidapi.com"
    )
    val rapidClient = buildMockClient(
      config = rapidConfig,
      logger = logger,
      errorHelper = errorHelper,
      onRequestSeen = { capturedRapidReq = it },
      responseFactory = { req ->
        Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(200)
          .message("OK")
          .body("""{"token":"abc"}""".toResponseBody("application/json".toMediaType()))
          .build()
      }
    )

    rapidClient.newCall(Request.Builder().url("https://judge0-ce.p.rapidapi.com/languages").build()).execute().close()
    assertEquals("secret-rapid-key-987", capturedRapidReq?.header("X-RapidAPI-Key"))
    assertEquals("judge0-ce.p.rapidapi.com", capturedRapidReq?.header("X-RapidAPI-Host"))
    assertNull(capturedRapidReq?.header("X-Auth-Token"))

    // 2. Self-hosted / direct endpoint
    var capturedDirectReq: Request? = null
    val directConfig = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "direct-token-123",
      rapidApiHost = ""
    )
    val directClient = buildMockClient(
      config = directConfig,
      logger = logger,
      errorHelper = errorHelper,
      onRequestSeen = { capturedDirectReq = it },
      responseFactory = { req ->
        Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(200)
          .message("OK")
          .body("""[]""".toResponseBody("application/json".toMediaType()))
          .build()
      }
    )

    directClient.newCall(Request.Builder().url("https://judge0.internal.example/languages").build()).execute().close()
    assertEquals("direct-token-123", capturedDirectReq?.header("X-Auth-Token"))
    assertEquals("Bearer direct-token-123", capturedDirectReq?.header("Authorization"))
    assertNull(capturedDirectReq?.header("X-RapidAPI-Key"))
  }

  @Test
  fun `logs and surfaces meaningful UI errors for 401 403 and 429 HTTP responses`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0-ce.p.rapidapi.com/",
      apiKey = "top-secret-key-xyz",
      rapidApiHost = "judge0-ce.p.rapidapi.com"
    )

    var nextStatusCode = 401
    var nextBodyJson = """{"message":"Invalid API key top-secret-key-xyz"}"""
    var nextRetryAfter: String? = null

    val httpClient = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        val builder = Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(nextStatusCode)
          .message("Error")
          .body(nextBodyJson.toResponseBody("application/json".toMediaType()))
        if (nextRetryAfter != null) {
          builder.header("Retry-After", nextRetryAfter!!)
        }
        builder.build()
      }
    )

    val compilerClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 50L,
      maxPollAttempts = 3,
      customOkHttpClient = httpClient,
      errorHelper = errorHelper,
      retryBaseDelayMs = 50L,
      maxRetryAfterWaitMs = 0L
    )

    // --- Test 401 Unauthorized ---
    val res401 = compilerClient.executeWithExplicitLanguageId(103, "C (GCC 14.1.0)", "int main(){return 0;}")
    assertFalse(res401.success)
    assertEquals("Authentication Error (401)", res401.statusDescription)
    assertTrue(res401.runtimeError.contains("401"))
    assertTrue(res401.runtimeError.contains("JUDGE0_API_KEY"))
    assertFalse("Raw secret key leaked!", res401.runtimeError.contains("top-secret-key-xyz"))
    assertEquals(Judge0ErrorCategory.UNAUTHORIZED, errorHelper.latestError.value?.category)
    assertTrue(logger.entries.any { it.contains("E/Judge0ApiError") && it.contains("401") })

    // --- Test 403 Forbidden ---
    nextStatusCode = 403
    nextBodyJson = """{"message":"You are not subscribed to this API."}"""
    val res403 = compilerClient.executeWithExplicitLanguageId(103, "C (GCC 14.1.0)", "int main(){return 0;}")
    assertFalse(res403.success)
    assertEquals("Access Forbidden (403)", res403.statusDescription)
    assertTrue(res403.runtimeError.contains("403"))
    assertTrue(res403.runtimeError.contains("not subscribed"))
    assertEquals(Judge0ErrorCategory.FORBIDDEN, errorHelper.latestError.value?.category)
    assertTrue(logger.entries.any { it.contains("E/Judge0ApiError") && it.contains("403") })

    // --- Test 429 Too Many Requests with Retry-After ---
    nextStatusCode = 429
    nextBodyJson = """{"error":"Rate limit exceeded for free tier"}"""
    nextRetryAfter = "15"
    val res429 = compilerClient.executeWithExplicitLanguageId(113, "Python (3.14.0)", "print(1)")
    assertFalse(res429.success)
    assertEquals("Rate Limit Exceeded (429)", res429.statusDescription)
    assertTrue(res429.runtimeError.contains("15 seconds"))
    assertEquals(Judge0ErrorCategory.RATE_LIMITED, errorHelper.latestError.value?.category)
    assertEquals(15L, errorHelper.latestError.value?.retryAfterSeconds)
    assertTrue(logger.entries.any { it.contains("W/Judge0ApiError") && it.contains("429") })

    // Error log history recorded all events and can be cleared cleanly
    assertNotNull(errorHelper.latestError.value)
    assertTrue(errorHelper.errorLogs.value.isNotEmpty())
    errorHelper.clearRateLimitError()
    assertNull(errorHelper.latestError.value)
  }

  @Test
  fun `transient 429 retries with Retry-After and clears error cleanly on recovery`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "",
      rapidApiHost = ""
    )

    var postAttempt = 0
    val httpClient = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.method == "POST") {
          postAttempt++
          if (postAttempt == 1) {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(429)
              .message("Too Many Requests")
              .header("Retry-After", "1")
              .body("""{"error":"Burst limit reached"}""".toResponseBody("application/json".toMediaType()))
              .build()
          } else {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(201)
              .message("Created")
              .body("""{"token":"tok-429-recovered"}""".toResponseBody("application/json".toMediaType()))
              .build()
          }
        } else {
          // GET poll returns Accepted ("6\n" -> base64 "Ngo=")
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(
              """{"token":"tok-429-recovered","stdout":"Ngo=","time":"0.01","memory":1024,"status":{"id":3,"description":"Accepted"}}"""
                .toResponseBody("application/json".toMediaType())
            )
            .build()
        }
      }
    )

    val compilerClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 20L,
      maxPollAttempts = 3,
      customOkHttpClient = httpClient,
      errorHelper = errorHelper,
      retryBaseDelayMs = 40L,
      maxRetryAfterWaitMs = 200L
    )

    val res = compilerClient.executeWithExplicitLanguageId(113, "Python (3.14.0)", "print(6)")
    assertTrue("Expected retry recovery to succeed, got: $res", res.success)
    assertEquals("6", res.output.trim())
    assertNull("429 error should be cleared after 2xx recovery", errorHelper.latestError.value)
  }

  @Test
  fun `clearLatestError and redactSecrets sanitize Bearer and API tokens`() {
    val helper = Judge0ErrorHelper(logger = RecordingLogger())
    val error = helper.parseHttpError(
      code = 401,
      rawBody = """{"detail":"Invalid Bearer abcdef12345 and key my-secret-999"}""",
      apiKeyToRedact = "my-secret-999"
    )
    assertEquals(Judge0ErrorCategory.UNAUTHORIZED, error.category)
    assertFalse(error.userMessage.contains("my-secret-999"))
    assertFalse(error.userMessage.contains("abcdef12345"))
    assertTrue(error.userMessage.contains("***"))

    // Verify Unsupported Language helper still works identically via Judge0CompilerClient
    val client = Judge0CompilerClient(errorHelper = helper)
    val unsupported = runBlocking { client.executeProgramByLanguageId("unknown_lang", "x") }
    assertFalse(unsupported.success)
    assertEquals("Unsupported Language", unsupported.statusDescription)
    assertTrue(CompilerLanguage.entries.all { unsupported.runtimeError.contains(it.displayName) })
  }

  @Test
  fun `ce_judge0_com ignores stale rapidApiHost and apiKey headers`() {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    var capturedCeReq: Request? = null

    val mixedConfig = Judge0Config(
      baseUrl = "https://ce.judge0.com/",
      apiKey = "stale-rapidapi-key",
      rapidApiHost = "judge0-ce.p.rapidapi.com"
    )
    val ceClient = buildMockClient(
      config = mixedConfig,
      logger = logger,
      errorHelper = errorHelper,
      onRequestSeen = { capturedCeReq = it },
      responseFactory = { req ->
        Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(200)
          .message("OK")
          .body("""[]""".toResponseBody("application/json".toMediaType()))
          .build()
      }
    )

    ceClient.newCall(Request.Builder().url("https://ce.judge0.com/languages").build()).execute().close()
    assertNull(capturedCeReq?.header("X-RapidAPI-Key"))
    assertNull(capturedCeReq?.header("X-RapidAPI-Host"))
    assertNull(capturedCeReq?.header("X-Auth-Token"))
    assertNull(capturedCeReq?.header("Authorization"))
  }

  @Test
  fun `rapidapi 403 not subscribed error automatically clears and recovers via public ce fallback`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)

    val rapidConfig = Judge0Config(
      baseUrl = "https://judge0-ce.p.rapidapi.com/",
      apiKey = "unsubscribed-rapid-key",
      rapidApiHost = "judge0-ce.p.rapidapi.com"
    )
    val rapidHttp = buildMockClient(
      config = rapidConfig,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(403)
          .message("Forbidden")
          .body("""{"message":"You are not subscribed to this API."}""".toResponseBody("application/json".toMediaType()))
          .build()
      }
    )

    val ceConfig = Judge0Config(
      baseUrl = "https://ce.judge0.com/",
      apiKey = "",
      rapidApiHost = ""
    )
    val ceHttp = buildMockClient(
      config = ceConfig,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.method == "POST") {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(201)
            .message("Created")
            .body("""{"token":"ce-recovered-token"}""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          // stdout "OK_403_CLEARED\n" -> base64 "T0tfNDAzX0NMRUFSRUQK"
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(
              """{"token":"ce-recovered-token","stdout":"T0tfNDAzX0NMRUFSRUQK","time":"0.01","memory":1024,"status":{"id":3,"description":"Accepted"}}"""
                .toResponseBody("application/json".toMediaType())
            )
            .build()
        }
      }
    )

    val fallbackClient = Judge0CompilerClient(
      config = ceConfig,
      pollIntervalMillis = 10L,
      maxPollAttempts = 3,
      customOkHttpClient = ceHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 10L,
      maxRetryAfterWaitMs = 50L,
      enablePublicCeFallback = false
    )

    val primaryWithFallback = Judge0CompilerClient(
      config = rapidConfig,
      pollIntervalMillis = 10L,
      maxPollAttempts = 3,
      customOkHttpClient = rapidHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 10L,
      maxRetryAfterWaitMs = 50L,
      enablePublicCeFallback = true,
      publicCeFallbackOverride = fallbackClient
    )

    val res = primaryWithFallback.executeProgram(CompilerLanguage.PYTHON, "print('OK_403_CLEARED')")
    assertTrue("Expected automatic fallback to succeed after 403, got: $res", res.success)
    assertEquals("OK_403_CLEARED", res.output.trim())
    assertNull("403 error must be cleared after recovery", errorHelper.latestError.value)
  }

  @Test
  fun `rapidapi 400 invalid host error automatically clears and recovers via public ce fallback`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)

    val rapidConfig = Judge0Config(
      baseUrl = "https://judge0-ce.p.rapidapi.com/",
      apiKey = "AI",
      rapidApiHost = "AI"
    )
    val rapidHttp = buildMockClient(
      config = rapidConfig,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        Response.Builder()
          .request(req)
          .protocol(Protocol.HTTP_1_1)
          .code(400)
          .message("Bad Request")
          .body("""{"messages":"The host you've provided is invalid."}""".toResponseBody("application/json".toMediaType()))
          .build()
      }
    )

    val ceConfig = Judge0Config(
      baseUrl = "https://ce.judge0.com/",
      apiKey = "",
      rapidApiHost = ""
    )
    val ceHttp = buildMockClient(
      config = ceConfig,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.method == "POST") {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(201)
            .message("Created")
            .body("""{"token":"ce-400-recovered"}""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          // stdout "OK_400_CLEARED\n" -> base64 "T0tfNDAwX0NMRUFSRUQK"
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(
              """{"token":"ce-400-recovered","stdout":"T0tfNDAwX0NMRUFSRUQK","time":"0.01","memory":1024,"status":{"id":3,"description":"Accepted"}}"""
                .toResponseBody("application/json".toMediaType())
            )
            .build()
        }
      }
    )

    val fallbackClient = Judge0CompilerClient(
      config = ceConfig,
      pollIntervalMillis = 10L,
      maxPollAttempts = 3,
      customOkHttpClient = ceHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 10L,
      maxRetryAfterWaitMs = 50L,
      enablePublicCeFallback = false
    )

    val primaryWithFallback = Judge0CompilerClient(
      config = rapidConfig,
      pollIntervalMillis = 10L,
      maxPollAttempts = 3,
      customOkHttpClient = rapidHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 10L,
      maxRetryAfterWaitMs = 50L,
      enablePublicCeFallback = true,
      publicCeFallbackOverride = fallbackClient
    )

    val res = primaryWithFallback.executeProgram(CompilerLanguage.PYTHON, "print('OK_400_CLEARED')")
    assertTrue("Expected automatic fallback to succeed after 400 invalid host, got: $res", res.success)
    assertEquals("OK_400_CLEARED", res.output.trim())
    assertNull("400 invalid-host error must be cleared after recovery", errorHelper.latestError.value)
  }

  @Test
  fun `transient 502 Bad Gateway retries cleanly on POST without duplicates once token is received`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "secret-502-key",
      rapidApiHost = ""
    )

    val postCount = AtomicInteger(0)
    val getCount = AtomicInteger(0)

    val httpClient = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":113,"name":"Python (3.14.0)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else if (req.method == "POST") {
          val n = postCount.incrementAndGet()
          if (n <= 2) {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(502)
              .message("Bad Gateway")
              .body("<!DOCTYPE html><html><head><title>502 Bad Gateway</title></head><body>nginx</body></html>".toResponseBody("text/html".toMediaType()))
              .build()
          } else {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(201)
              .message("Created")
              .body("""{"token":"tok-502-ok"}""".toResponseBody("application/json".toMediaType()))
              .build()
          }
        } else {
          val g = getCount.incrementAndGet()
          if (g == 1) {
            // Transient 502 while polling existing token must NOT recreate POST submission!
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(502)
              .message("Bad Gateway")
              .body("502 Bad Gateway".toResponseBody("text/plain".toMediaType()))
              .build()
          } else {
            // "OK_502\n" -> "T0tfNTAyCg=="
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(200)
              .message("OK")
              .body("""{"token":"tok-502-ok","stdout":"T0tfNTAyCg==","time":"0.01","memory":1024,"status":{"id":3,"description":"Accepted"}}""".toResponseBody("application/json".toMediaType()))
              .build()
          }
        }
      }
    )

    val client = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 15L,
      maxPollAttempts = 5,
      customOkHttpClient = httpClient,
      errorHelper = errorHelper,
      retryBaseDelayMs = 15L,
      maxRetryAfterWaitMs = 50L
    )

    val res = client.executeProgram(CompilerLanguage.PYTHON, "print('OK_502')")
    assertTrue("Expected recovery after transient 502s, got: $res", res.success)
    assertEquals("OK_502", res.output.trim())
    assertEquals("Should stop POSTing immediately once token is issued", 3, postCount.get())
    assertTrue("Expected GET poll retry to recover existing token", getCount.get() >= 2)
    assertNull("Latest error must clear after successful recovery", errorHelper.latestError.value)
    assertTrue("Retry diagnostic should be logged", logger.entries.any { it.contains("Judge0Retry") && it.contains("502") })
    assertFalse("Secret key must never appear in logs", logger.entries.any { it.contains("secret-502-key") })
  }

  @Test
  fun `persistent 502 stops at limited attempts strips HTML boilerplate and shows friendly message`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "top-secret-key-502",
      rapidApiHost = ""
    )

    val postCount = AtomicInteger(0)
    val httpClient = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":103,"name":"C (GCC 14.1.0)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          if (req.method == "POST") postCount.incrementAndGet()
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(502)
            .message("Bad Gateway")
            .body("<!DOCTYPE html><html><head><title>502 Bad Gateway</title></head><body>Cloudflare secret-top-secret-key-502</body></html>".toResponseBody("text/html".toMediaType()))
            .build()
        }
      }
    )

    val client = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 15L,
      maxPollAttempts = 3,
      customOkHttpClient = httpClient,
      errorHelper = errorHelper,
      retryBaseDelayMs = 15L,
      maxRetryAfterWaitMs = 50L
    )

    val res = client.executeProgram(CompilerLanguage.C, "int main(){return 0;}")
    assertFalse(res.success)
    assertEquals("Bounded POST retries must stop at 3 attempts", 3, postCount.get())
    assertEquals("Temporary Server Error (502)", res.statusDescription)
    assertTrue("Friendly message must mention HTTP 502", res.runtimeError.contains("HTTP 502"))
    assertFalse("Raw HTML tags must not leak to user UI", res.runtimeError.contains("<!DOCTYPE", ignoreCase = true) || res.runtimeError.contains("<html>", ignoreCase = true))
    assertFalse("API key must never appear in UI error", res.runtimeError.contains("top-secret-key-502"))
    assertFalse("API key must never appear in backend logs", logger.entries.any { it.contains("top-secret-key-502") })
    assertTrue("Backend error log must record exhausted 502 retries", logger.entries.any { it.contains("Exhausted") || it.contains("502") })
  }

  @Test
  fun `HTTP 530 Cloudflare Origin DNS error retries safely and formats friendly Temporary Server Error 530`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "secret-530-key",
      rapidApiHost = ""
    )

    // Case 1: Transient HTTP 530 recovers on retry 2 without duplicate submissions
    val transientPostCount = AtomicInteger(0)
    val transientHttp = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":113,"name":"Python (3.14.0)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else if (req.method == "POST") {
          val n = transientPostCount.incrementAndGet()
          if (n == 1) {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(530)
              .message("Origin DNS Error")
              .body("Cloudflare is unable to resolve the origin DNS for this domain.".toResponseBody("text/plain".toMediaType()))
              .build()
          } else {
            Response.Builder()
              .request(req)
              .protocol(Protocol.HTTP_1_1)
              .code(201)
              .message("Created")
              .body("""{"token":"tok-530-recovered"}""".toResponseBody("application/json".toMediaType()))
              .build()
          }
        } else {
          // "OK_530\n" -> "T0tfNTMwCg=="
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""{"token":"tok-530-recovered","stdout":"T0tfNTMwCg==","time":"0.01","memory":1024,"status":{"id":3,"description":"Accepted"}}""".toResponseBody("application/json".toMediaType()))
            .build()
        }
      }
    )

    val transientClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 15L,
      maxPollAttempts = 3,
      customOkHttpClient = transientHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 15L,
      maxRetryAfterWaitMs = 50L
    )

    val okRes = transientClient.executeProgram(CompilerLanguage.PYTHON, "print('OK_530')")
    assertTrue("Expected transient 530 retry recovery to succeed, got: $okRes", okRes.success)
    assertEquals("OK_530", okRes.output.trim())
    assertEquals(2, transientPostCount.get())
    assertNull(errorHelper.latestError.value)

    // Case 2: Persistent HTTP 530 exhausts bounded retries, logs as warning (no E/ crash spam), surfaces Temporary Server Error (530)
    val persistentLogger = RecordingLogger()
    val persistentHelper = Judge0ErrorHelper(logger = persistentLogger)
    val persistentPostCount = AtomicInteger(0)
    val persistentHttp = buildMockClient(
      config = config,
      logger = persistentLogger,
      errorHelper = persistentHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":103,"name":"C (GCC 14.1.0)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          if (req.method == "POST") persistentPostCount.incrementAndGet()
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(530)
            .message("Origin DNS Error")
            .body("Cloudflare is unable to resolve the origin DNS for this domain.".toResponseBody("text/plain".toMediaType()))
            .build()
        }
      }
    )

    val persistentClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 15L,
      maxPollAttempts = 3,
      customOkHttpClient = persistentHttp,
      errorHelper = persistentHelper,
      retryBaseDelayMs = 15L,
      maxRetryAfterWaitMs = 50L
    )

    val failRes = persistentClient.executeProgram(CompilerLanguage.C, "int main(){return 0;}")
    assertFalse(failRes.success)
    assertEquals(3, persistentPostCount.get())
    assertEquals("Temporary Server Error (530)", failRes.statusDescription)
    assertTrue(failRes.runtimeError.contains("HTTP 530"))
    assertFalse("Secret key must not leak", persistentLogger.entries.any { it.contains("secret-530-key") })
    assertFalse("Upstream 530 should log as W/ rather than spamming E/ crash logs", persistentLogger.entries.any { it.startsWith("E/") })
  }

  @Test
  fun `POST SocketTimeoutException never creates duplicate submission while poll timeout returns clean message`() = runBlocking {
    val logger = RecordingLogger()
    val errorHelper = Judge0ErrorHelper(logger = logger)
    val config = Judge0Config(
      baseUrl = "https://judge0.internal.example/",
      apiKey = "",
      rapidApiHost = ""
    )

    val postAttempts = AtomicInteger(0)
    val timeoutOnPostHttp = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":91,"name":"Java (JDK 17.0.6)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          if (req.method == "POST") postAttempts.incrementAndGet()
          throw SocketTimeoutException("Read timed out after POST body sent")
        }
      }
    )

    val postTimeoutClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 15L,
      maxPollAttempts = 3,
      customOkHttpClient = timeoutOnPostHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 15L
    )

    val postTimeoutRes = postTimeoutClient.executeProgram(CompilerLanguage.JAVA, "public class Main{public static void main(String[] a){}}")
    assertFalse(postTimeoutRes.success)
    assertEquals("POST SocketTimeoutException must NOT retry to avoid duplicate submissions", 1, postAttempts.get())
    assertEquals("Timeout Error", postTimeoutRes.statusDescription)

    // Test Polling Timeout respects maxPollAttempts and keeps token without resubmitting POST
    val pollPostCount = AtomicInteger(0)
    val pollGetCount = AtomicInteger(0)
    val pollingAlwaysProcessingHttp = buildMockClient(
      config = config,
      logger = logger,
      errorHelper = errorHelper,
      responseFactory = { req ->
        if (req.url.encodedPath.endsWith("/languages")) {
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""[{"id":105,"name":"C++ (GCC 14.1.0)"}]""".toResponseBody("application/json".toMediaType()))
            .build()
        } else if (req.method == "POST") {
          pollPostCount.incrementAndGet()
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(201)
            .message("Created")
            .body("""{"token":"tok-slow-123"}""".toResponseBody("application/json".toMediaType()))
            .build()
        } else {
          pollGetCount.incrementAndGet()
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("""{"token":"tok-slow-123","status":{"id":2,"description":"Processing"}}""".toResponseBody("application/json".toMediaType()))
            .build()
        }
      }
    )

    val pollTimeoutClient = Judge0CompilerClient(
      config = config,
      pollIntervalMillis = 10L,
      maxPollAttempts = 3,
      customOkHttpClient = pollingAlwaysProcessingHttp,
      errorHelper = errorHelper,
      retryBaseDelayMs = 10L,
      maxPollDurationMs = 5000L
    )

    val pollRes = pollTimeoutClient.executeProgram(CompilerLanguage.CPP, "int main(){return 0;}")
    assertFalse(pollRes.success)
    assertEquals(1, pollPostCount.get())
    assertEquals(3, pollGetCount.get())
    assertEquals("Polling Timeout", pollRes.statusDescription)
    assertEquals("tok-slow-123", pollRes.submissionToken)
    assertTrue(pollRes.runtimeError.contains("Processing"))
  }
}
