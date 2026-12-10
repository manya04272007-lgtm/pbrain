package com.example

import com.example.model.CompilerLanguage
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.Judge0Config
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Judge0CompilerTest {

  @Test
  fun `1 fetch live Judge0 languages and verify all 10 required languages`() = runBlocking {
    val result = Judge0CompilerService.fetchSupportedLanguages(forceRefresh = true)
    assertTrue("Failed to fetch Judge0 languages: ${result.exceptionOrNull()?.message}", result.isSuccess)
    val map = result.getOrThrow()
    println("=== Verified Judge0 CE Language Catalog ===")
    CompilerLanguage.entries.forEach { lang ->
      val resolved = map[lang]
      println("${lang.displayName} -> judge0_id=${resolved?.judge0Id}, version=${resolved?.compilerVersionName}")
      assertNotNull("Missing mapping for ${lang.displayName}", resolved)
      assertTrue("Invalid Judge0 ID for ${lang.displayName}", (resolved?.judge0Id ?: 0) > 0)
    }
  }

  @Test
  fun `2 execute prompt reference programs in C CPP Python and Java on live Judge0`() = runBlocking {
    val cRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.C,
      code = """#include <stdio.h>
int main() {
    int a = 5;
    printf("%d", ++a);
    return 0;
}"""
    )
    println("C -> success=${cRes.success}, status=${cRes.statusDescription}, out='${cRes.output}', time=${cRes.executionTimeSeconds}s, mem=${cRes.memoryKb}KB")
    assertTrue("C failed: ${cRes.compilerError} ${cRes.runtimeError}", cRes.success)
    assertEquals("6", cRes.output.trim())
    assertNotNull(cRes.executionTimeSeconds)
    assertNotNull(cRes.memoryKb)

    val cppRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = """#include <iostream>
using namespace std;
int main() {
    int a = 10;
    cout << ++a;
    return 0;
}"""
    )
    println("C++ -> success=${cppRes.success}, status=${cppRes.statusDescription}, out='${cppRes.output}', time=${cppRes.executionTimeSeconds}s, mem=${cppRes.memoryKb}KB")
    assertTrue("C++ failed: ${cppRes.compilerError} ${cppRes.runtimeError}", cppRes.success)
    assertEquals("11", cppRes.output.trim())

    val pyRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = """a = 5
print(a + 1)"""
    )
    println("Python -> success=${pyRes.success}, status=${pyRes.statusDescription}, out='${pyRes.output.trim()}', time=${pyRes.executionTimeSeconds}s, mem=${pyRes.memoryKb}KB")
    assertTrue("Python failed: ${pyRes.compilerError} ${pyRes.runtimeError}", pyRes.success)
    assertEquals("6", pyRes.output.trim())

    val javaRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.JAVA,
      code = """public class Main {
    public static void main(String[] args) {
        int a = 5;
        System.out.println(++a);
    }
}"""
    )
    println("Java -> success=${javaRes.success}, status=${javaRes.statusDescription}, out='${javaRes.output.trim()}', time=${javaRes.executionTimeSeconds}s, mem=${javaRes.memoryKb}KB")
    assertTrue("Java failed: ${javaRes.compilerError} ${javaRes.runtimeError}", javaRes.success)
    assertEquals("6", javaRes.output.trim())
  }

  @Test
  fun `3 execute JS CSharp Go Ruby PHP R and custom stdin across C CPP Java Python`() = runBlocking {
    val cases = listOf(
      Triple(CompilerLanguage.JAVASCRIPT, "console.log(21 * 2);", "42"),
      Triple(
        CompilerLanguage.CSHARP,
        """using System;
public class Program {
    public static void Main() { Console.WriteLine(7 + 8); }
}""",
        "15"
      ),
      Triple(
        CompilerLanguage.GO,
        """package main
import "fmt"
func main() { fmt.Println(9 * 3) }""",
        "27"
      ),
      Triple(CompilerLanguage.RUBY, "puts 4 + 5", "9"),
      Triple(CompilerLanguage.PHP, "<?php echo 10 + 12; ?>", "22"),
      Triple(CompilerLanguage.R, "cat(3 + 4)", "7")
    )

    cases.forEach { (lang, code, expected) ->
      val res = Judge0CompilerService.executeProgram(lang, code)
      println("${lang.displayName} -> success=${res.success}, version=${res.compilerVersion}, status=${res.statusDescription}, out='${res.output.trim()}', time=${res.executionTimeSeconds}s, mem=${res.memoryKb}KB")
      assertTrue("${lang.displayName} failed: ${res.compilerError} ${res.runtimeError}", res.success)
      assertEquals("${lang.displayName} mismatch", expected, res.output.trim())
    }

    // Custom Stdin: scanf() in C
    val cStdin = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.C,
      code = """#include <stdio.h>
int main() {
    int x, y;
    scanf("%d %d", &x, &y);
    printf("%d", x + y);
    return 0;
}""",
      stdin = "14 28"
    )
    assertTrue("C stdin failed: ${cStdin.compilerError} ${cStdin.runtimeError}", cStdin.success)
    assertEquals("42", cStdin.output.trim())

    // Custom Stdin: cin in C++
    val cppStdin = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = """#include <iostream>
using namespace std;
int main() {
    int x, y;
    cin >> x >> y;
    cout << (x * y);
    return 0;
}""",
      stdin = "6 7"
    )
    assertTrue("C++ stdin failed: ${cppStdin.compilerError} ${cppStdin.runtimeError}", cppStdin.success)
    assertEquals("42", cppStdin.output.trim())

    // Custom Stdin: Scanner in Java
    val javaStdin = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.JAVA,
      code = """import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int x = sc.nextInt();
        System.out.println(x + 10);
    }
}""",
      stdin = "32"
    )
    assertTrue("Java stdin failed: ${javaStdin.compilerError} ${javaStdin.runtimeError}", javaStdin.success)
    assertEquals("42", javaStdin.output.trim())

    // Custom Stdin: input() in Python
    val pyStdin = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = """name = input()
print("Hi " + name)""",
      stdin = "Pbrain"
    )
    assertTrue("Python stdin failed: ${pyStdin.compilerError} ${pyStdin.runtimeError}", pyStdin.success)
    assertEquals("Hi Pbrain", pyStdin.output.trim())
  }

  @Test
  fun `4 verify validation compilation error runtime error unsupported language and network error handling`() = runBlocking {
    val emptyRes = Judge0CompilerService.executeProgram(CompilerLanguage.C, "   ")
    assertFalse(emptyRes.success)
    assertTrue(emptyRes.compilerError.contains("empty", ignoreCase = true))

    val unsupportedRes = Judge0CompilerService.executeProgramByLanguageId("rust_unknown", "fn main() {}")
    assertFalse(unsupportedRes.success)
    assertTrue(unsupportedRes.runtimeError.contains("Unsupported", ignoreCase = true))

    val compileErrRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.C,
      code = "#include <stdio.h>\nint main() { int a = 5 printf(\"%d\", a); return 0; }"
    )
    assertFalse(compileErrRes.success)
    assertEquals("Compilation Error", compileErrRes.statusDescription)
    assertTrue("Expected compiler error details, got: $compileErrRes", compileErrRes.compilerError.isNotBlank())

    val runtimeErrRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = "x = 1 / 0\nprint(x)"
    )
    assertFalse(runtimeErrRes.success)
    assertTrue(
      "Expected ZeroDivisionError in runtimeError, got: ${runtimeErrRes.runtimeError}",
      runtimeErrRes.runtimeError.contains("ZeroDivisionError") || runtimeErrRes.statusDescription.contains("Runtime", ignoreCase = true)
    )

    val unreachableClient = Judge0CompilerClient(
      config = Judge0Config(
        baseUrl = "http://127.0.0.1:1/",
        apiKey = "",
        rapidApiHost = ""
      )
    )
    val networkRes = unreachableClient.executeProgram(CompilerLanguage.PYTHON, "print(1)")
    assertFalse(networkRes.success)
    assertEquals("Network Error", networkRes.statusDescription)
    assertTrue(networkRes.runtimeError.isNotBlank())
  }
}
