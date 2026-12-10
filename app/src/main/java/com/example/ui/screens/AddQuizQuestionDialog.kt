package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.quizdb.QuizFormat
import com.example.model.QuizMode

@Composable
fun AddQuizQuestionDialog(
  defaultMode: QuizMode,
  onDismiss: () -> Unit,
  onSave: (
    topic: String,
    mode: QuizMode,
    format: QuizFormat,
    prompt: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    fillBlankAnswer: String,
    explanation: String,
    difficulty: String
  ) -> Unit
) {
  var selectedFormat by remember { mutableStateOf(QuizFormat.MULTIPLE_CHOICE) }
  var selectedMode by remember { mutableStateOf(defaultMode) }
  var topic by remember { mutableStateOf("C Programming") }
  var difficulty by remember { mutableStateOf("Medium") }
  var prompt by remember { mutableStateOf("") }
  var codeSnippet by remember { mutableStateOf("") }
  var option0 by remember { mutableStateOf("") }
  var option1 by remember { mutableStateOf("") }
  var option2 by remember { mutableStateOf("") }
  var option3 by remember { mutableStateOf("") }
  var correctIndex by remember { mutableIntStateOf(0) }
  var fillBlankAnswer by remember { mutableStateOf("") }
  var explanation by remember { mutableStateOf("") }

  val options = listOf(option0, option1, option2, option3)
  val isValid = prompt.isNotBlank() && when (selectedFormat) {
    QuizFormat.FILL_IN_THE_BLANK -> fillBlankAnswer.isNotBlank()
    QuizFormat.MULTIPLE_CHOICE -> options.all { it.isNotBlank() }
    QuizFormat.CODE_DEBUGGING -> codeSnippet.isNotBlank() && options.all { it.isNotBlank() }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(20.dp),
    title = {
      Text(
        text = "Add Quiz Question",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "Question Format",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569)
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          QuizFormat.entries.forEach { format ->
            FilterChip(
              selected = selectedFormat == format,
              onClick = { selectedFormat = format },
              label = {
                Text(
                  text = when (format) {
                    QuizFormat.MULTIPLE_CHOICE -> "MCQ"
                    QuizFormat.FILL_IN_THE_BLANK -> "Fill Blank"
                    QuizFormat.CODE_DEBUGGING -> "Debug"
                  },
                  style = MaterialTheme.typography.labelSmall
                )
              }
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            label = { Text("Topic") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = difficulty,
            onValueChange = { difficulty = it },
            label = { Text("Difficulty") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
        }

        OutlinedTextField(
          value = prompt,
          onValueChange = { prompt = it },
          label = { Text("Question Prompt *") },
          minLines = 2,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_question_prompt_input")
        )

        if (selectedFormat == QuizFormat.CODE_DEBUGGING || selectedFormat == QuizFormat.FILL_IN_THE_BLANK) {
          OutlinedTextField(
            value = codeSnippet,
            onValueChange = { codeSnippet = it },
            label = {
              Text(
                if (selectedFormat == QuizFormat.CODE_DEBUGGING) "Buggy Code Snippet *"
                else "Code Context (Optional)"
              )
            },
            minLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("add_question_code_input")
          )
        }

        if (selectedFormat == QuizFormat.FILL_IN_THE_BLANK) {
          OutlinedTextField(
            value = fillBlankAnswer,
            onValueChange = { fillBlankAnswer = it },
            label = { Text("Expected Answer *") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("add_question_blank_answer_input")
          )
        } else {
          Text(
            text = "Options (select the correct one)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569)
          )
          val setters = listOf<(String) -> Unit>(
            { option0 = it },
            { option1 = it },
            { option2 = it },
            { option3 = it }
          )
          options.forEachIndexed { idx, value ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = correctIndex == idx,
                onClick = { correctIndex = idx }
              )
              Spacer(modifier = Modifier.width(4.dp))
              OutlinedTextField(
                value = value,
                onValueChange = setters[idx],
                label = { Text("Option ${idx + 1} *") },
                singleLine = true,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }

        OutlinedTextField(
          value = explanation,
          onValueChange = { explanation = it },
          label = { Text("Explanation (Optional)") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            topic,
            selectedMode,
            selectedFormat,
            prompt,
            codeSnippet.takeIf { it.isNotBlank() },
            options,
            correctIndex,
            fillBlankAnswer,
            explanation
              .ifBlank { "Saved to Pbrain Room quiz database." },
            difficulty.ifBlank { "Medium" }
          )
        },
        enabled = isValid,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
        modifier = Modifier.testTag("save_custom_question_button")
      ) {
        Text("Save to Room")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
