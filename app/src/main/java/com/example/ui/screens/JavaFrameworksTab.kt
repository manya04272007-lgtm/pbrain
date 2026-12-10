package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.JavaFrameworkCategory
import com.example.model.JavaFrameworkInfo
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.JavaCourseUiState
import com.example.ui.viewmodel.JavaCourseViewModel

@Composable
fun JavaFrameworksTab(
  viewModel: JavaCourseViewModel,
  uiState: JavaCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(uiState.selectedFrameworkCategory, viewModel.frameworks) {
    if (uiState.selectedFrameworkCategory == null) viewModel.frameworks
    else viewModel.frameworks.filter { it.category == uiState.selectedFrameworkCategory }
  }

  val activeFramework: JavaFrameworkInfo = filtered.find { it.id == uiState.selectedFrameworkId }
    ?: filtered.firstOrNull()
    ?: viewModel.frameworks.first()

  val isExplored = uiState.progress.exploredFrameworkIds.contains(activeFramework.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("java_frameworks_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = Color(0xFFFFFBEB),
      border = BorderStroke(1.dp, Color(0xFFFDE68A)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Core Java SE (JDK 25 LTS) vs External Ecosystem: Core Java ships standard libraries (java.lang, Collections, Streams, NIO, JDBC interfaces). Frameworks like Spring Boot, Hibernate, Maven, Gradle, and JUnit 5 are external dependencies built on top of the JDK.",
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = Color(0xFF78350F)
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("java_fw_categories_row"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedFrameworkCategory == null,
        onClick = { viewModel.selectFrameworkCategory(null) },
        label = { Text("All (${viewModel.frameworks.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFEF3C7),
          selectedLabelColor = Color(0xFF9A3412)
        ),
        modifier = Modifier.testTag("java_fw_cat_all")
      )
      JavaFrameworkCategory.entries.forEach { cat ->
        FilterChip(
          selected = uiState.selectedFrameworkCategory == cat,
          onClick = { viewModel.selectFrameworkCategory(cat) },
          label = { Text(cat.label, fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFFEF3C7),
            selectedLabelColor = Color(0xFF9A3412)
          ),
          modifier = Modifier.testTag("java_fw_cat_${cat.name.lowercase()}")
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("java_fw_selector_row"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filtered.forEach { fw ->
        val selected = fw.id == activeFramework.id
        val explored = uiState.progress.exploredFrameworkIds.contains(fw.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectFramework(fw.id) },
          leadingIcon = if (explored) {
            { Icon(Icons.Default.CheckCircle, contentDescription = "Explored", tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
          } else null,
          label = { Text("${fw.number}. ${fw.name}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFD97706),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.testTag("java_fw_chip_${fw.id}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
          Column(modifier = Modifier.weight(1f)) {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
              Text(
                text = "${activeFramework.category.label} • #${activeFramework.number}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9A3412),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = activeFramework.name,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A),
              modifier = Modifier.testTag("java_active_fw_title")
            )
          }
          OutlinedButton(
            onClick = { viewModel.toggleFrameworkExplored(activeFramework.id) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.testTag("java_fw_explored_btn")
          ) {
            Icon(
              imageVector = if (isExplored) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = "Mark Framework Explored",
              tint = if (isExplored) Color(0xFF059669) else Color(0xFF64748B),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isExplored) "Explored" else "Mark Explored", fontSize = 11.5.sp)
          }
        }

        Text(activeFramework.summary, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFEFF6FF),
          border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Core Java vs External Library", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF1E40AF))
            Text(activeFramework.coreVsExternalNote, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF1E3A8A))
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("What It Does", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          Text(activeFramework.whatItDoes, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("When To Use It", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          activeFramework.whenToUse.forEach { pt ->
            Text("• $pt", fontSize = 13.sp, color = Color(0xFF334155))
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Code Example", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          CodeSnippetView(code = activeFramework.codeExample, language = CompilerLanguage.JAVA)
          Text(activeFramework.runnableInCompilerNote, fontSize = 12.sp, color = Color(0xFF64748B))
        }

        OutlinedButton(
          onClick = {
            viewModel.openCodeInCompiler(
              title = "${activeFramework.name} Pattern Demo",
              code = companionDemoForFramework(activeFramework.name)
            )
          },
          modifier = Modifier.testTag("java_fw_companion_demo_btn")
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Test Core Java Pattern in Compiler", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

private fun companionDemoForFramework(name: String): String = """public class Main {
    public static void main(String[] args) {
        String framework = "$name";
        System.out.println("Exploring architecture behind: " + framework);
        System.out.println("Remember: Strong Core Java + OOP + Collections power every Java framework!");
    }
}"""
