package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.MlLibraryAvailability
import com.example.network.PythonMlExecutionSupport
import kotlinx.coroutines.delay

@Composable
fun PythonMlRuntimeStrip(
  code: String,
  onLoadDatasetSample: ((title: String, code: String, stdin: String) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val analysis = remember(code) { PythonMlExecutionSupport.analyzePythonCode(code) }
  var showGuideDialog by rememberSaveable { mutableStateOf(false) }

  val isMlActive = analysis.requiresMlRuntime
  val containerColor = if (isMlActive) Color(0xFFEEF2FF) else Color(0xFFF8FAFC)
  val borderColor = if (isMlActive) Color(0xFFC7D2FE) else Color(0xFFE2E8F0)
  val accentColor = if (isMlActive) Color(0xFF4338CA) else Color(0xFF047857)

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier
      .fillMaxWidth()
      .testTag("python_ml_runtime_strip")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Memory,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(16.dp)
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isMlActive) {
            "Data & ML Runtime: ${analysis.targetRuntime.shortTag}"
          } else {
            "Data Analysis Ready: NumPy, Pandas, SciPy, Plotly, Sklearn, Excel"
          },
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("python_ml_runtime_label")
        )
        if (isMlActive) {
          Text(
            text = "Detected: ${analysis.detectedLibraries.joinToString(", ") { it.displayName }}",
            fontSize = 10.5.sp,
            color = Color(0xFF475569),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
      TextButton(
        onClick = { showGuideDialog = true },
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("python_ml_libraries_button")
      ) {
        Text(
          text = "Libraries & pip",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1D4ED8)
        )
      }
    }
  }

  if (showGuideDialog) {
    PythonMlLibrariesDialog(
      onDismiss = { showGuideDialog = false },
      onLoadDatasetSample = onLoadDatasetSample
    )
  }
}

@Composable
private fun PythonMlLibrariesDialog(
  onDismiss: () -> Unit,
  onLoadDatasetSample: ((title: String, code: String, stdin: String) -> Unit)?
) {
  val clipboardManager = LocalClipboardManager.current
  var copiedHint by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(copiedHint) {
    if (copiedHint != null) {
      delay(1600)
      copiedHint = null
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Python ML Libraries & Setup",
        fontWeight = FontWeight.ExtraBold,
        fontSize = 17.sp,
        color = Color(0xFF0F172A)
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .testTag("python_ml_libraries_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "Pbrain's Python Editor automatically routes Data Analysis, Visualization & ML imports to Python for ML 3.12.5 (3.11.2 for PyTorch & TensorFlow).",
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = Color(0xFF334155)
        )

        copiedHint?.let { msg ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = msg,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF065F46),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
        }

        // Local Installation (pip) Section
        Text(
          text = "Required Library Installation (Local Python)",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )

        PipCommandCard(
          label = "Core ML Stack",
          command = PythonMlExecutionSupport.CORE_ML_PIP_COMMAND,
          onCopy = {
            clipboardManager.setText(AnnotatedString(PythonMlExecutionSupport.CORE_ML_PIP_COMMAND))
            copiedHint = "Copied Core ML pip command."
          }
        )

        PipCommandCard(
          label = "Full ML + Deep Learning Stack",
          command = PythonMlExecutionSupport.FULL_ML_DL_PIP_COMMAND,
          onCopy = {
            clipboardManager.setText(AnnotatedString(PythonMlExecutionSupport.FULL_ML_DL_PIP_COMMAND))
            copiedHint = "Copied Full ML & DL pip command."
          }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0))

        // Verified Libraries List
        Text(
          text = "Supported Libraries in Pbrain Sandbox",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )

        PythonMlExecutionSupport.supportedLibraries.forEach { lib ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${lib.displayName} (${lib.verifiedVersion})",
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF0F172A)
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = when (lib.availability) {
                    MlLibraryAvailability.VERIFIED_CLOUD -> Color(0xFFD1FAE5)
                    MlLibraryAvailability.VERIFIED_LIGHTWEIGHT -> Color(0xFFFEF3C7)
                    MlLibraryAvailability.LOCAL_OR_CUSTOM_ENV -> Color(0xFFE0E7FF)
                  }
                ) {
                  Text(
                    text = lib.availability.badgeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (lib.availability) {
                      MlLibraryAvailability.VERIFIED_CLOUD -> Color(0xFF065F46)
                      MlLibraryAvailability.VERIFIED_LIGHTWEIGHT -> Color(0xFF92400E)
                      MlLibraryAvailability.LOCAL_OR_CUSTOM_ENV -> Color(0xFF3730A3)
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text(
                text = lib.environmentNote,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = Color(0xFF475569)
              )
              Text(
                text = lib.pipCommand,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color(0xFF1E40AF)
              )
            }
          }
        }

        HorizontalDivider(color = Color(0xFFE2E8F0))

        // Dataset Loading Guide
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Dataset,
            contentDescription = null,
            tint = Color(0xFF059669),
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Dataset Loading Guide",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
        }

        PythonMlExecutionSupport.datasetLoadingGuides.forEach { (title, desc) ->
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "• $title",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF1E293B)
            )
            Text(
              text = desc,
              fontSize = 11.sp,
              lineHeight = 15.sp,
              color = Color(0xFF475569),
              modifier = Modifier.padding(start = 10.dp)
            )
          }
        }

        if (onLoadDatasetSample != null) {
          val datasetSample = PythonMlExecutionSupport.verifiedMlSamples.lastOrNull {
            it.title.contains("Dataset", ignoreCase = true)
          }
          if (datasetSample != null) {
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedButton(
              onClick = {
                onLoadDatasetSample("Python ML: ${datasetSample.title}", datasetSample.code, datasetSample.stdin)
                onDismiss()
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("python_ml_load_dataset_sample_btn")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Load CSV (stdin) Dataset Example", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
      ) {
        Text("Close")
      }
    }
  )
}

@Composable
private fun PipCommandCard(
  label: String,
  command: String,
  onCopy: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xFF0F172A),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF94A3B8)
        )
        Text(
          text = command,
          fontFamily = FontFamily.Monospace,
          fontSize = 11.5.sp,
          color = Color(0xFF34D399)
        )
      }
      IconButton(
        onClick = onCopy,
        modifier = Modifier.minimumInteractiveComponentSize()
      ) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy $label pip command",
          tint = Color(0xFF38BDF8),
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}
