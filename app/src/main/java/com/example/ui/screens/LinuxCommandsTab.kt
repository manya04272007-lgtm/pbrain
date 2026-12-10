package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.ui.components.LinuxTerminalView
import com.example.ui.components.rememberLinuxTerminalStateMachine
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxCommandsTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(
    viewModel.allCommands,
    uiState.selectedCommandCategory,
    uiState.commandSearchQuery
  ) {
    val q = uiState.commandSearchQuery.trim().lowercase()
    viewModel.allCommands.filter { c ->
      val catOk = uiState.selectedCommandCategory == "All" || c.category == uiState.selectedCommandCategory
      val qOk = q.isEmpty() ||
        c.command.lowercase().contains(q) ||
        c.summary.lowercase().contains(q) ||
        c.syntax.lowercase().contains(q)
      catOk && qOk
    }
  }

  var showInlineTerminal by rememberSaveable { mutableStateOf(false) }
  val inlineTerminalStateMachine = rememberLinuxTerminalStateMachine()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("linux_commands_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.commandSearchQuery,
        onValueChange = { viewModel.onCommandSearchChanged(it) },
        placeholder = { Text("Search ${viewModel.allCommands.size} Linux commands (e.g. find, awk, ss, chmod)...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search commands") },
        trailingIcon = {
          if (uiState.commandSearchQuery.isNotEmpty()) {
            IconButton(
              onClick = { viewModel.onCommandSearchChanged("") },
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(Icons.Default.Clear, contentDescription = "Clear command search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("linux_command_search")
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = showInlineTerminal,
            onClick = { showInlineTerminal = !showInlineTerminal },
            leadingIcon = { Icon(Icons.Default.Terminal, contentDescription = null) },
            label = { Text(if (showInlineTerminal) "Hide Terminal" else "Try Terminal") },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_commands_toggle_terminal_chip")
          )
        }
        items(viewModel.commandCategories) { cat ->
          FilterChip(
            selected = uiState.selectedCommandCategory == cat,
            onClick = { viewModel.selectCommandCategory(cat) },
            label = { Text(cat) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_cmd_cat_${cat.lowercase().replace(" ", "_").replace("&", "")}")
          )
        }
      }
    }

    item {
      AnimatedVisibility(visible = showInlineTerminal) {
        LinuxTerminalView(
          stateMachine = inlineTerminalStateMachine,
          headerTitle = "Quick Shell"
        )
      }
    }

    items(filtered, key = { it.id }) { cmd ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("linux_cmd_card_${cmd.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = cmd.command,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.primary
            )
            LinuxPillBadge(
              text = cmd.category,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
          }
          Text(cmd.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          Text(
            text = "Syntax: ${cmd.syntax}",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary
          )
          cmd.options.forEach { opt ->
            Text("• ${opt.flag} — ${opt.description}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Spacer(modifier = Modifier.height(2.dp))
          LinuxCodeBlockCard(
            code = cmd.runnableExample,
            language = CompilerLanguage.BASH,
            headerLabel = "Runnable Bash Snippet",
            onRunInTerminal = {
              viewModel.openCodeInCompiler(
                title = "Command: ${cmd.command}",
                code = cmd.runnableExample,
                stdin = cmd.sampleStdin,
                language = CompilerLanguage.BASH
              )
            },
            runButtonTag = "linux_cmd_run_${cmd.id}"
          )
          Text(
            text = "Expected Output: ${cmd.expectedOutput}",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}
