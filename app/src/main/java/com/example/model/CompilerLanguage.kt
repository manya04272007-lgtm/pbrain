package com.example.model

enum class CompilerLanguage(
  val id: String,
  val displayName: String,
  val fileName: String,
  val defaultJudge0Id: Int,
  val defaultCompilerVersion: String,
  val starterCode: String,
  val sampleStdin: String = ""
) {
  C(
    id = "c",
    displayName = "C",
    fileName = "main.c",
    defaultJudge0Id = 103,
    defaultCompilerVersion = "C (GCC 14.1.0)",
    starterCode = """#include <stdio.h>

int main() {
    printf("Hello, Pbrain C Learner!\n");
    return 0;
}"""
  ),
  CPP(
    id = "cpp",
    displayName = "C++",
    fileName = "main.cpp",
    defaultJudge0Id = 105,
    defaultCompilerVersion = "C++ (GCC 14.1.0)",
    starterCode = """#include <iostream>
using namespace std;

int main() {
    int a = 10;
    cout << ++a << endl;
    return 0;
}"""
  ),
  JAVA(
    id = "java",
    displayName = "Java",
    fileName = "Main.java",
    defaultJudge0Id = 91,
    defaultCompilerVersion = "Java (JDK 17.0.6)",
    starterCode = """public class Main {
    public static void main(String[] args) {
        int a = 5;
        System.out.println(++a);
    }
}"""
  ),
  PYTHON(
    id = "python",
    displayName = "Python",
    fileName = "main.py",
    defaultJudge0Id = 113,
    defaultCompilerVersion = "Python (3.14.0)",
    starterCode = """a = 5
print(a + 1)"""
  ),
  KOTLIN(
    id = "kotlin",
    displayName = "Kotlin",
    fileName = "Main.kt",
    defaultJudge0Id = 111,
    defaultCompilerVersion = "Kotlin (2.1.10)",
    starterCode = """fun main() {
    val nums = listOf(10, 20, 30)
    println("Sum: " + nums.sum())
}"""
  ),
  JAVASCRIPT(
    id = "javascript",
    displayName = "JavaScript",
    fileName = "main.js",
    defaultJudge0Id = 102,
    defaultCompilerVersion = "JavaScript (Node.js 22.08.0)",
    starterCode = """const nums = [1, 2, 3, 4];
const sum = nums.reduce((acc, n) => acc + n, 0);
console.log("Sum:", sum);"""
  ),
  CSHARP(
    id = "csharp",
    displayName = "C#",
    fileName = "Main.cs",
    defaultJudge0Id = 51,
    defaultCompilerVersion = "C# (Mono 6.6.0.161)",
    starterCode = """using System;

public class Program {
    public static void Main() {
        Console.WriteLine("Hello from C# on Pbrain!");
    }
}"""
  ),
  GO(
    id = "go",
    displayName = "Go",
    fileName = "main.go",
    defaultJudge0Id = 107,
    defaultCompilerVersion = "Go (1.23.5)",
    starterCode = """package main

import "fmt"

func main() {
    fmt.Println("Hello from Go on Pbrain!")
}"""
  ),
  RUBY(
    id = "ruby",
    displayName = "Ruby",
    fileName = "main.rb",
    defaultJudge0Id = 72,
    defaultCompilerVersion = "Ruby (2.7.0)",
    starterCode = """nums = [10, 20, 30]
puts "Total: #{nums.sum}" """.trimEnd()
  ),
  PHP(
    id = "php",
    displayName = "PHP",
    fileName = "main.php",
    defaultJudge0Id = 98,
    defaultCompilerVersion = "PHP (8.3.11)",
    starterCode = """<?php
${'$'}a = 5;
echo "Result: " . (${'$'}a + 1) . "\n";
?>"""
  ),
  R(
    id = "r",
    displayName = "R",
    fileName = "main.R",
    defaultJudge0Id = 80,
    defaultCompilerVersion = "R (4.0.0)",
    starterCode = """nums <- c(10, 20, 30, 40)
cat("Mean:", mean(nums), "\n")"""
  ),
  BASH(
    id = "bash",
    displayName = "Bash",
    fileName = "script.sh",
    defaultJudge0Id = 46,
    defaultCompilerVersion = "Bash (5.0.0)",
    starterCode = """#!/usr/bin/env bash
echo "Hello, Pbrain Linux Learner!"
echo "Bash Version: ${'$'}{BASH_VERSION}"
uname -s -m"""
  );

  fun quickSamples(): List<LanguageQuickSample> = when (this) {
    C -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Stdin Sum",
        """#include <stdio.h>
int main() {
    int a, b;
    scanf("%d %d", &a, &b);
    printf("Sum = %d\n", a + b);
    return 0;
}""",
        "12 30"
      )
    )
    CPP -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Vector Sort",
        """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> v = {9, 2, 7, 4};
    sort(v.begin(), v.end());
    for (int x : v) cout << x << " ";
    return 0;
}""",
        ""
      ),
      LanguageQuickSample(
        "Cin Input",
        """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    cout << "Square: " << (n * n) << endl;
    return 0;
}""",
        "9"
      )
    )
    JAVA -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Custom Class",
        """public class GreetingDemo {
    public static void main(String[] args) {
        String name = "Pbrain";
        System.out.println("Hello, " + name + "!");
    }
}""",
        ""
      ),
      LanguageQuickSample(
        "Scanner Input",
        """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int x = sc.nextInt();
        int y = sc.nextInt();
        System.out.println("Product = " + (x * y));
    }
}""",
        "6 7"
      )
    )
    PYTHON -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "List Comp",
        """nums = [1, 2, 3, 4, 5]
squares = [n * n for n in nums if n % 2 == 1]
print("Odd squares:", squares)""",
        ""
      ),
      LanguageQuickSample(
        "Input Demo",
        """name = input().strip()
print(f"Welcome to Python, {name}!")""",
        "Learner"
      )
    ) + com.example.network.PythonMlExecutionSupport.verifiedMlSamples
    KOTLIN -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Collections",
        """fun main() {
    val words = listOf("kotlin", "java", "python")
    println(words.filter { it.length > 4 }.map { it.uppercase() })
}""",
        ""
      ),
      LanguageQuickSample(
        "Stdin Read",
        """fun main() {
    val name = readlnOrNull()?.trim().orEmpty()
    println("Hello, ${'$'}name!")
}""",
        "Kotlin"
      )
    )
    JAVASCRIPT -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Stdin Read",
        """const fs = require("fs");
const input = fs.readFileSync(0, "utf8").trim();
console.log("Received:", input);""",
        "NodeJS 22"
      )
    )
    CSHARP -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "LINQ Demo",
        """using System;
using System.Linq;

public class Demo {
    public static void Main() {
        int[] nums = { 2, 5, 8, 11 };
        Console.WriteLine("Sum = " + nums.Sum());
    }
}""",
        ""
      )
    )
    GO -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Slice Loop",
        """package main

import "fmt"

func main() {
    nums := []int{3, 6, 9}
    total := 0
    for _, v := range nums {
        total += v
    }
    fmt.Println("Total:", total)
}""",
        ""
      )
    )
    RUBY -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Stdin Read",
        """name = gets&.strip
puts "Hello, #{name}!" """,
        "Rubyist"
      )
    )
    PHP -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Array Map",
        """<?php
${'$'}nums = [2, 4, 6];
${'$'}doubled = array_map(fn(${'$'}n) => ${'$'}n * 2, ${'$'}nums);
echo implode(", ", ${'$'}doubled) . "\n";
?>""",
        ""
      )
    )
    R -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Vector Stats",
        """scores <- c(85, 92, 78, 96)
cat("Mean:", mean(scores), "Max:", max(scores), "\n")""",
        ""
      )
    ) + com.example.network.RGraphExecutionSupport.verifiedGraphSamples
    BASH -> listOf(
      LanguageQuickSample("Starter", starterCode, ""),
      LanguageQuickSample(
        "Welcome PBrain",
        """#!/bin/bash
echo "Welcome to PBrain Linux"
echo "Learning Linux Commands"""",
        ""
      ),
      LanguageQuickSample(
        "Stdin & Loop",
        """#!/usr/bin/env bash
read -r name
echo "Welcome, ${'$'}name!"
for i in 1 2 3 4; do
  echo "Step ${'$'}i: square=${'$'}((i * i))"
done""",
        "Tux"
      ),
      LanguageQuickSample(
        "Functions & If",
        """#!/usr/bin/env bash
check_score() {
  local s="${'$'}1"
  if (( s >= 80 )); then echo "PASS (Distinction)"; else echo "PRACTICE MORE"; fi
}
check_score 90""",
        ""
      ),
      LanguageQuickSample(
        "Awk & Grep Pipe",
        """#!/usr/bin/env bash
grep -E "ERROR|WARN" | awk -F':' '{counts[${'$'}1]++} END {for (k in counts) print k, counts[k]}' | sort""",
        "ERROR:disk\nINFO:boot\nWARN:mem\nERROR:net\nWARN:cpu"
      ),
      LanguageQuickSample(
        "System Info",
        """#!/usr/bin/env bash
echo "Kernel: ${'$'}(uname -sr)"
echo "User: ${'$'}(whoami)"
echo "Working Dir: ${'$'}(pwd)"
ls -la | head -n 5""",
        ""
      )
    )
  }

  companion object {
    fun fromId(id: String?): CompilerLanguage? {
      if (id.isNullOrBlank()) return null
      return entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }
    }
  }
}

data class LanguageQuickSample(
  val title: String,
  val code: String,
  val stdin: String = ""
)
