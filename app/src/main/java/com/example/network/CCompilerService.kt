package com.example.network

import com.example.model.CompilerLanguage

data class CExecutionResult(
  val success: Boolean,
  val exitStatus: String?,
  val output: String,
  val compilerError: String,
  val runtimeError: String,
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val compilerVersion: String = ""
)

object CCompilerService {

  suspend fun executeCProgram(code: String, stdin: String): CExecutionResult {
    val result = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.C,
      code = code,
      stdin = stdin
    )
    return CExecutionResult(
      success = result.success,
      exitStatus = result.exitStatus,
      output = result.output,
      compilerError = result.compilerError,
      runtimeError = result.runtimeError,
      statusDescription = result.statusDescription,
      executionTimeSeconds = result.executionTimeSeconds,
      memoryKb = result.memoryKb,
      compilerVersion = result.compilerVersion
    )
  }
}
