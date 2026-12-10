package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CLessonTopic
import com.example.model.CModule
import com.example.model.CPracticalProgram
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.CCourseUiState

@Composable
fun ClassicKannadaModulesContent(
  modules: List<CModule>,
  uiState: CCourseUiState,
  onSearchQueryChanged: (String) -> Unit,
  onSelectModule: (String) -> Unit,
  onToggleLessonCompleted: (String) -> Unit,
  onTryInCompiler: (title: String, code: String, stdin: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val query = uiState.lessonSearchQuery.trim().lowercase()
  val filteredModules = if (query.isEmpty()) {
    modules
  } else {
    modules.mapNotNull { mod ->
      val moduleMatches = mod.title.lowercase().contains(query) ||
        mod.summary.lowercase().contains(query) ||
        mod.kannadaTitle.lowercase().contains(query)
      val matchingTopics = mod.topics.filter { t ->
        t.title.lowercase().contains(query) ||
          t.englishExplanation.lowercase().contains(query) ||
          t.kannadaMeaning.lowercase().contains(query)
      }
      when {
        moduleMatches -> mod
        matchingTopics.isNotEmpty() -> mod.copy(topics = matchingTopics)
        else -> null
      }
    }
  }

  val selectedModule = filteredModules.find { it.id == uiState.selectedModuleId }
    ?: filteredModules.firstOrNull()

  LazyColumn(
    state = rememberLazyListState(),
    modifier = modifier.fillMaxSize().testTag("c_module_topics_list"),
    contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      PbrainSearchBar(
        query = uiState.lessonSearchQuery,
        onQueryChange = onSearchQueryChanged,
        placeholderText = "Search 13 Kannada C modules...",
        modifier = Modifier.padding(horizontal = 16.dp).testTag("c_lessons_search")
      )
    }

    if (filteredModules.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
          Text("No C lessons matched \"${uiState.lessonSearchQuery}\".", color = Color(0xFF64748B))
        }
      }
    } else {
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .testTag("c_modules_strip")
        ) {
          filteredModules.forEach { mod ->
            val isSelected = mod.id == selectedModule?.id
            val doneInMod = mod.topics.count { uiState.progress.completedLessonIds.contains(it.id) }
            val allDone = doneInMod == mod.topics.size && mod.topics.isNotEmpty()
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = when {
                isSelected -> Color(0xFF2563EB)
                allDone -> Color(0xFFD9F7E8)
                else -> Color.White
              },
              border = BorderStroke(1.dp, if (isSelected) Color(0xFF1D4ED8) else Color(0xFFE2E8F0)),
              modifier = Modifier.clickable { onSelectModule(mod.id) }.testTag("c_module_chip_${mod.number}")
            ) {
              Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "${mod.number}. ${mod.title}",
                  fontSize = 12.5.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                  color = when {
                    isSelected -> Color.White
                    allDone -> Color(0xFF065F46)
                    else -> Color(0xFF1E293B)
                  },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "$doneInMod/${mod.topics.size}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
                )
              }
            }
          }
        }
      }

      if (selectedModule != null) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
            border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFF3730A3), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Module ${selectedModule.number}: ${selectedModule.title}", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp, color = Color(0xFF1E1B4B))
              }
              if (uiState.showKannadaMeanings) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(selectedModule.kannadaTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF4338CA))
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(selectedModule.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
          }
        }

        items(selectedModule.topics, key = { it.id }) { topic ->
          val isCompleted = uiState.progress.completedLessonIds.contains(topic.id)
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            ClassicLessonTopicCard(
              topic = topic,
              isCompleted = isCompleted,
              showKannada = uiState.showKannadaMeanings,
              onToggleCompleted = { onToggleLessonCompleted(topic.id) },
              onTryInCompiler = onTryInCompiler
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ClassicLessonTopicCard(
  topic: CLessonTopic,
  isCompleted: Boolean,
  showKannada: Boolean,
  onToggleCompleted: () -> Unit,
  onTryInCompiler: (title: String, code: String, stdin: String) -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, if (isCompleted) Color(0xFF86EFAC) else Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("lesson_card_${topic.id}")
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = if (isCompleted) Color(0xFFD9F7E8) else Color(0xFFF1F5F9),
          modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable { onToggleCompleted() }.testTag("toggle_lesson_${topic.id}")
        ) {
          Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
              contentDescription = if (isCompleted) "Completed" else "Mark completed",
              tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isCompleted) "Completed" else "Mark Done", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (isCompleted) Color(0xFF065F46) else Color(0xFF475569))
          }
        }
      }
      Text(topic.englishExplanation, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      if (showKannada) {
        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFFBEB), border = BorderStroke(1.dp, Color(0xFFFDE68A)), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Translate, contentDescription = "Kannada meaning", tint = Color(0xFFB45309), modifier = Modifier.size(17.dp).padding(top = 2.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text("ಕನ್ನಡ ಅರ್ಥ (Simple Kannada)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
              Spacer(modifier = Modifier.height(2.dp))
              Text(topic.kannadaMeaning, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF78350F))
            }
          }
        }
      }
      if (!topic.codeExample.isNullOrBlank()) {
        CodeSnippetView(code = topic.codeExample)
        if (!topic.expectedOutput.isNullOrBlank()) {
          Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFF8FAFC), border = BorderStroke(1.dp, Color(0xFFE2E8F0)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text("Expected Output", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
              Spacer(modifier = Modifier.height(4.dp))
              Text(topic.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF0F172A))
            }
          }
        }
        Button(
          onClick = { onTryInCompiler(topic.title, topic.codeExample, topic.sampleStdin) },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("try_compiler_${topic.id}")
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Try in C Compiler", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
fun ClassicKannadaProgramsContent(
  programs: List<CPracticalProgram>,
  uiState: CCourseUiState,
  onSearchQueryChanged: (String) -> Unit,
  onSelectProgram: (String) -> Unit,
  onToggleProgramCompleted: (String) -> Unit,
  onRunInCompiler: (title: String, code: String, stdin: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val query = uiState.programSearchQuery.trim().lowercase()
  val filtered = if (query.isEmpty()) programs else programs.filter {
    it.title.lowercase().contains(query) ||
      it.kannadaTitle.lowercase().contains(query) ||
      it.explanation.lowercase().contains(query) ||
      it.number.toString() == query
  }

  LazyColumn(
    state = rememberLazyListState(),
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("c_programs_list"),
    contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      PbrainSearchBar(
        query = uiState.programSearchQuery,
        onQueryChange = onSearchQueryChanged,
        placeholderText = "Search 20 Kannada C programs...",
        modifier = Modifier.testTag("c_programs_search")
      )
    }
    items(filtered, key = { it.id }) { prog ->
      val isExpanded = prog.id == uiState.selectedProgramId
      val isDone = uiState.progress.completedProgramIds.contains(prog.id)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(if (isExpanded) 1.5.dp else 1.dp, if (isExpanded) Color(0xFF2563EB) else Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("program_card_${prog.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(modifier = Modifier.fillMaxWidth().clickable { onSelectProgram(if (isExpanded) "" else prog.id) }, verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isDone) Color(0xFFD9F7E8) else Color(0xFFEFF6FF)),
              contentAlignment = Alignment.Center
            ) {
              Text("${prog.number}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isDone) Color(0xFF065F46) else Color(0xFF1D4ED8))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(prog.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
              if (uiState.showKannadaMeanings) {
                Text(prog.kannadaTitle, fontSize = 11.5.sp, color = Color(0xFF64748B), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
            Icon(if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = Color(0xFF64748B))
          }
          if (isExpanded) {
            Spacer(modifier = Modifier.height(10.dp))
            CodeSnippetView(code = prog.sourceCode)
            Spacer(modifier = Modifier.height(8.dp))
            Text(prog.explanation, fontSize = 13.sp, color = Color(0xFF1E293B))
            if (uiState.showKannadaMeanings) {
              Spacer(modifier = Modifier.height(6.dp))
              Text("ಕನ್ನಡ: ${prog.kannadaMeaning}", fontSize = 12.5.sp, color = Color(0xFF78350F))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { onRunInCompiler("${prog.number}. ${prog.title}", prog.sourceCode, prog.sampleStdin) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                modifier = Modifier.weight(1f).testTag("run_program_${prog.number}")
              ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run in Compiler")
              }
              OutlinedButton(
                onClick = { onToggleProgramCompleted(prog.id) },
                modifier = Modifier.testTag("complete_program_${prog.number}")
              ) {
                Text(if (isDone) "Completed" else "Mark Done")
              }
            }
          }
        }
      }
    }
  }
}
