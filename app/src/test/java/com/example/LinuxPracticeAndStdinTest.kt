package com.example

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.LinuxProgressDataStore
import com.example.data.linuxdb.LinuxCourseRepository
import com.example.data.linuxdb.PbrainLinuxDatabase
import com.example.model.CompilerLanguage
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerClient
import com.example.ui.viewmodel.LinuxCourseViewModel
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LinuxPracticeAndStdinTest {

  @Test
  fun `normalizeStdinForExecution appends trailing newline for single-line Bash stdin only`() {
    assertEquals("hello\n", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.BASH, "hello"))
    assertEquals("a\nb\n", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.BASH, "a\r\nb"))
    assertEquals("already\n", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.BASH, "already\n"))
    assertEquals("", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.BASH, ""))
    assertEquals("hello", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.PYTHON, "hello"))
    assertEquals("42", Judge0CompilerClient.normalizeStdinForExecution(CompilerLanguage.C, "42"))
  }

  @Test
  fun `harmless stderr with exit 0 still passes practice grading and batch grading`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = Room.inMemoryDatabaseBuilder(app, PbrainLinuxDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LinuxCourseRepository(db.linuxCourseDao())
      val ds = LinuxProgressDataStore(app)
      val seenStdins = mutableListOf<String>()
      val vm = LinuxCourseViewModel(app, repo, ds) { lang, _, stdin ->
        seenStdins.add(stdin)
        val out = if (stdin.contains("ERROR db timeout")) "2" else "0"
        CodeExecutionResult(
          language = lang,
          compilerVersion = lang.defaultCompilerVersion,
          success = true,
          output = out,
          compilerError = "",
          runtimeError = "bash: warning: harmless diagnostic note on stderr",
          statusDescription = "Accepted",
          exitStatus = "0"
        )
      }

      vm.selectPracticeProblem("linux_prac_01")
      vm.runPracticeProblem()
      delay(450L)

      val evals = vm.uiState.value.practiceEvaluations
      assertEquals(2, evals.size)
      assertTrue("Expected harmless stderr to still pass: $evals", evals.all { it.passed })
      assertTrue(vm.uiState.value.practiceRunStatus.startsWith("Accepted!"))
      assertEquals("", vm.uiState.value.practiceRunError)
      assertTrue("All non-empty Bash stdins must end with newline: $seenStdins", seenStdins.all { it.isEmpty() || it.endsWith("\n") })

      // Batch grading should also treat exit 0 + harmless stderr as passing
      vm.toggleTerminalBatchMode(true)
      vm.runBatchTerminalCases()
      delay(350L)
      val batch = vm.uiState.value.terminalState.batchResults
      assertEquals(2, batch.size)
      assertTrue("Expected batch exit-0 harmless stderr to pass: $batch", batch.all { it.passed })
      assertEquals("", vm.uiState.value.terminalState.compilerError)
    } finally {
      db.close()
    }
  }

  @Test
  fun `bash syntax error sets firstErr and stops remaining practice and batch runs`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = Room.inMemoryDatabaseBuilder(app, PbrainLinuxDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LinuxCourseRepository(db.linuxCourseDao())
      val ds = LinuxProgressDataStore(app)
      val calls = AtomicInteger(0)
      val vm = LinuxCourseViewModel(app, repo, ds) { lang, _, _ ->
        calls.incrementAndGet()
        CodeExecutionResult(
          language = lang,
          compilerVersion = lang.defaultCompilerVersion,
          success = false,
          output = "",
          compilerError = "",
          runtimeError = "main.sh: line 3: syntax error near unexpected token `fi'",
          statusDescription = "Runtime Error (NZEC)",
          exitStatus = "2"
        )
      }

      vm.selectPracticeProblem("linux_prac_01")
      vm.runPracticeProblem()
      delay(400L)

      assertEquals("Should stop after first syntax error without running test 2", 1, calls.get())
      assertTrue(vm.uiState.value.practiceRunError.contains("syntax error"))
      val evals = vm.uiState.value.practiceEvaluations
      assertEquals(2, evals.size)
      assertTrue(evals.none { it.passed })
      assertTrue(evals.all { it.errorMessage.contains("syntax error") })

      calls.set(0)
      vm.toggleTerminalBatchMode(true)
      vm.runBatchTerminalCases()
      delay(400L)

      assertEquals("Batch mode should stop after first fatal runtime/syntax error", 1, calls.get())
      assertTrue(vm.uiState.value.terminalState.compilerError.contains("syntax error"))
      val batch = vm.uiState.value.terminalState.batchResults
      assertEquals(2, batch.size)
      assertFalse(batch[0].passed)
      assertFalse(batch[1].passed)
      assertTrue(batch[1].errorMessage.contains("syntax error"))
    } finally {
      db.close()
    }
  }

  @Test
  fun `interactive stdin runner preserves trailing newline and strict set-euo pipefail read-r wrapper`() = runBlocking {
    val capturedCode = StringBuilder()
    val capturedStdin = StringBuilder()
    val code = """
      |#!/usr/bin/env bash
      |set -euo pipefail
      |read -r name
      |echo "Hello, ${'$'}name"
    """.trimMargin()

    val state = InteractiveStdinSessionRunner.startSession(
      language = CompilerLanguage.BASH,
      rawCode = code,
      preFilledBatchStdin = "PBrain"
    ) { lang, preparedCode, stdin ->
      capturedCode.append(preparedCode)
      capturedStdin.append(stdin)
      CodeExecutionResult(
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        success = true,
        output = "Hello, ${stdin.trim()}\n",
        exitStatus = "0",
        statusDescription = "Accepted"
      )
    }

    assertEquals("PBrain\n", capturedStdin.toString())
    assertTrue(capturedCode.toString().contains("_pb_rc"))
    assertTrue(capturedCode.toString().contains("_pb_args[@]+\""))
    assertTrue(state.entries.joinToString("\n") { it.text }.contains("Hello, PBrain"))
  }

  @Test
  fun `curriculum exposes all 4 levels 16 core modules and Git workflow with zero duplicates`() {
    val lessons = com.example.data.linuxdb.LinuxCurriculumCatalog.allLessons
    assertEquals(376, lessons.size)
    assertEquals(376, lessons.map { it.id }.toSet().size)
    assertEquals(376, lessons.map { it.number }.toSet().size)
    assertEquals(4, LinuxLevel.entries.size)
    assertTrue(lessons.any { it.module == LinuxModule.MODULE_17 && it.topicName.contains("Git") })
    assertTrue(lessons.any { it.level == LinuxLevel.EXPERT && it.number == 376 })
  }
}
