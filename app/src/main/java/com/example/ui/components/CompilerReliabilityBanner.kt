package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.network.CompilerConnectionStatus
import com.example.network.Judge0CompilerService
import kotlinx.coroutines.launch

@Composable
fun CompilerHealthStatusStrip(
  testTagPrefix: String,
  modifier: Modifier = Modifier
) {
  val healthSnapshot by Judge0CompilerService.healthStateFlow.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()
  var isChecking by remember { mutableStateOf(false) }

  val (badgeBg, badgeFg, dotColor) = when (healthSnapshot.status) {
    CompilerConnectionStatus.PRIMARY_AVAILABLE ->
      Triple(Color(0xFFECFDF5), Color(0xFF065F46), Color(0xFF10B981))
    CompilerConnectionStatus.BACKUP_AVAILABLE ->
      Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFF59E0B))
    CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE ->
      Triple(Color(0xFFFEF2F2), Color(0xFF991B1B), Color(0xFFEF4444))
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = badgeBg,
          border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
          modifier = Modifier.testTag("${testTagPrefix}_health_status_badge")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
            )
            Text(
              text = healthSnapshot.status.displayLabel,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = badgeFg
            )
          }
        }
        Text(
          text = healthSnapshot.activeProviderLabel,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        IconButton(
          onClick = {
            if (!isChecking) {
              isChecking = true
              scope.launch {
                try {
                  Judge0CompilerService.checkServerHealth(forceRefresh = true)
                } finally {
                  isChecking = false
                }
              }
            }
          },
          enabled = !isChecking,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("${testTagPrefix}_health_check_button")
        ) {
          if (isChecking) {
            CircularProgressIndicator(
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp)
            )
          } else {
            Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = "Check compiler server health",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
      if (!healthSnapshot.credentialConfigNotice.isNullOrBlank()) {
        Text(
          text = healthSnapshot.credentialConfigNotice!!,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
fun CompilerErrorActionRow(
  isRunning: Boolean,
  onRetryClick: () -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically
  ) {
    OutlinedButton(
      onClick = onRetryClick,
      enabled = !isRunning,
      shape = RoundedCornerShape(8.dp),
      border = BorderStroke(1.dp, Color(0xFFDC2626)),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
      modifier = Modifier
        .defaultMinSize(minHeight = 48.dp)
        .testTag("${testTagPrefix}_error_retry_button")
    ) {
      Icon(
        imageVector = Icons.Default.RestartAlt,
        contentDescription = null,
        tint = Color(0xFFB91C1C),
        modifier = Modifier.size(16.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (isRunning) "Retrying..." else "Retry Execution",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFB91C1C)
      )
    }
  }
}
