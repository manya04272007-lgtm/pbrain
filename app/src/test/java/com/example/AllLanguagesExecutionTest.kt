package com.example

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.model.CompilerLanguage
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.ui.viewmodel.CCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllLanguagesExecutionTest {

  @Test
  fun `verify prepareJavaSourceForJudge0 handles custom class names and package headers`() {
    val customJava = """
      package com.student.demo;
      import java.util.*;

      public class RandomApp {
          public static void main(String[] args) {
              System.out.println("ok");
          }
      }
    """.trimIndent()
    val prepared = Judge0CompilerClient.prepareJavaSourceForJudge0(customJava)
    assertFalse(prepared.contains("package com.student.demo"))
    assertFalse(prepared.contains("public class RandomApp"))
    assertTrue(prepared.contains("class RandomApp"))
    assertTrue(prepared.contains("public class Main"))
    assertTrue(prepared.contains("RandomApp.main(args);"))

    val alreadyMain = """
      // another comment
      public class Main {
          public static void main(String[] args) {
              System.out.println("main-ok");
          }
      }
    """.trimIndent()
    val preparedMain = Judge0CompilerClient.prepareJavaSourceForJudge0(alreadyMain)
    assertEquals(alreadyMain, preparedMain)
  }

  @Test
  fun `verify all 11 programming languages execute arbitrary random user code with exact output on Judge0`() = runBlocking {
    val a = Random.nextInt(10, 49)
    val b = Random.nextInt(50, 99)
    val expectedSum = a + b
    val expectedProd = a * b

    data class RandomProgramCase(
      val language: CompilerLanguage,
      val code: String,
      val stdin: String,
      val expectedOutput: String
    )

    val cases = listOf(
      RandomProgramCase(
        language = CompilerLanguage.C,
        code = """#include <stdio.h>
int calc(int x, int y) { return x + y; }
int main() {
    int x, y;
    scanf("%d %d", &x, &y);
    printf("C:%d:%d", calc(x, y), x * y);
    return 0;
}""",
        stdin = "$a $b",
        expectedOutput = "C:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.CPP,
        code = """#include <iostream>
using namespace std;
int main() {
    int x, y;
    cin >> x >> y;
    cout << "CPP:" << (x + y) << ":" << (x * y);
    return 0;
}""",
        stdin = "$a $b",
        expectedOutput = "CPP:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.JAVA,
        code = """package org.pbrain.random;
import java.util.Scanner;

public class StudentRandomSolver {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int x = sc.nextInt();
        int y = sc.nextInt();
        System.out.println("JAVA:" + (x + y) + ":" + (x * y));
    }
}""",
        stdin = "$a $b",
        expectedOutput = "JAVA:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.PYTHON,
        code = """x, y = map(int, input().split())
print(f"PY:{x + y}:{x * y}")""",
        stdin = "$a $b",
        expectedOutput = "PY:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.KOTLIN,
        code = """fun compute(x: Int, y: Int): String = "KT:${'$'}{x + y}:${'$'}{x * y}"
fun main() {
    val parts = readln().trim().split(Regex("\\s+")).map { it.toInt() }
    println(compute(parts[0], parts[1]))
}""",
        stdin = "$a $b",
        expectedOutput = "KT:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.JAVASCRIPT,
        code = """const fs = require("fs");
const [x, y] = fs.readFileSync(0, "utf8").trim().split(/\s+/).map(Number);
console.log(`JS:${'$'}{x + y}:${'$'}{x * y}`);""",
        stdin = "$a $b",
        expectedOutput = "JS:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.CSHARP,
        code = """using System;
public class CustomEntry {
    public static void Main() {
        var parts = Console.ReadLine().Trim().Split(' ');
        int x = int.Parse(parts[0]);
        int y = int.Parse(parts[1]);
        Console.WriteLine("CS:" + (x + y) + ":" + (x * y));
    }
}""",
        stdin = "$a $b",
        expectedOutput = "CS:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.GO,
        code = """package main
import "fmt"
func main() {
    var x, y int
    fmt.Scan(&x, &y)
    fmt.Printf("GO:%d:%d\n", x+y, x*y)
}""",
        stdin = "$a $b",
        expectedOutput = "GO:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.RUBY,
        code = """x, y = gets.strip.split.map(&:to_i)
puts "RB:#{x + y}:#{x * y}" """,
        stdin = "$a $b",
        expectedOutput = "RB:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.PHP,
        code = """<?php
${'$'}parts = preg_split('/\s+/', trim(fgets(STDIN)));
${'$'}x = intval(${'$'}parts[0]);
${'$'}y = intval(${'$'}parts[1]);
echo "PHP:" . (${'$'}x + ${'$'}y) . ":" . (${'$'}x * ${'$'}y) . "\n";
?>""",
        stdin = "$a $b",
        expectedOutput = "PHP:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.R,
        code = """vals <- as.integer(strsplit(trimws(readLines("stdin", n = 1, warn = FALSE)), "\\s+")[[1]])
cat(sprintf("R:%d:%d\n", vals[1] + vals[2], vals[1] * vals[2]))""",
        stdin = "$a $b",
        expectedOutput = "R:$expectedSum:$expectedProd"
      ),
      RandomProgramCase(
        language = CompilerLanguage.BASH,
        code = """#!/usr/bin/env bash
read -r x y
echo "BASH:${'$'}((x + y)):${'$'}((x * y))" """,
        stdin = "$a $b",
        expectedOutput = "BASH:$expectedSum:$expectedProd"
      )
    )

    // Ensure every single CompilerLanguage entry is covered
    assertEquals(CompilerLanguage.entries.toSet(), cases.map { it.language }.toSet())

    cases.forEachIndexed { idx, testCase ->
      if (idx > 0) delay(250L)
      val res = Judge0CompilerService.executeProgram(
        language = testCase.language,
        code = testCase.code,
        stdin = testCase.stdin
      )
      println(
        "${testCase.language.displayName} (${res.compilerVersion}) -> success=${res.success}, out='${res.output.trim()}', err='${res.compilerError} ${res.runtimeError}'"
      )
      assertTrue(
        "${testCase.language.displayName} execution failed: status=${res.statusDescription}, compile=${res.compilerError}, runtime=${res.runtimeError}",
        res.success
      )
      assertEquals(
        "Output mismatch for ${testCase.language.displayName}",
        testCase.expectedOutput,
        res.output.trim()
      )
    }
  }

  @Test
  fun `verify ViewModels run arbitrary custom code and expose language-specific samples`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val cVm = CCourseViewModel(app)

    // Switching languages updates starter code and quickSamples() exist for all 11 languages
    CompilerLanguage.entries.forEach { lang ->
      assertTrue("Missing quickSamples for ${lang.displayName}", lang.quickSamples().isNotEmpty())
    }

    cVm.selectCompilerLanguage(CompilerLanguage.JAVA)
    assertEquals(CompilerLanguage.JAVA, cVm.uiState.value.compilerState.selectedLanguage)
    cVm.updateCompilerCode(
      """public class CustomGreeting {
    public static void main(String[] args) {
        System.out.println("VM-JAVA-OK");
    }
}"""
    )
    cVm.runCompilerCode()
    var waited = 0
    while (cVm.uiState.value.compilerState.isRunning && waited < 100) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(400L)
      waited++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse("CCourseViewModel execution still running", cVm.uiState.value.compilerState.isRunning)
    assertEquals("VM-JAVA-OK", cVm.uiState.value.compilerState.programOutput.trim())

    // PbrainViewModel running random custom Kotlin code does not emit misleading Expected sample output note
    val pVm = PbrainViewModel()
    pVm.selectPracticeLanguage(CompilerLanguage.KOTLIN)
    pVm.onCodeInputChange(
      """fun main() {
    println("CUSTOM-KT-42")
}"""
    )
    pVm.runPracticeCode()
    var pWaited = 0
    while (pVm.uiState.value.isPracticeCodeRunning && pWaited < 100) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(400L)
      pWaited++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse("PbrainViewModel execution still running", pVm.uiState.value.isPracticeCodeRunning)
    assertFalse(pVm.uiState.value.runOutputIsError)
    val msg = pVm.uiState.value.runOutputMessage.orEmpty()
    assertTrue("Expected CUSTOM-KT-42 in output, got: $msg", msg.contains("CUSTOM-KT-42"))
    assertFalse("Should not show sample mismatch note for arbitrary custom code: $msg", msg.contains("Expected sample output"))
  }
}
