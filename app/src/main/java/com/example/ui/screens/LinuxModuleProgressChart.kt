package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxModule
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.common.insets
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.core.cartesian.marker.CartesianMarkerVisibilityListener
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import kotlin.math.roundToInt

data class LinuxModuleProgressEntry(
  val module: LinuxModule,
  val completed: Int,
  val total: Int
) {
  val percent: Float
    get() = if (total <= 0) 0f else ((completed.toFloat() / total.toFloat()) * 100f).coerceIn(0f, 100f)
}

@Composable
fun LinuxModuleProgressChartCard(
  moduleProgress: List<LinuxModuleProgressEntry>,
  gitModuleProgress: LinuxModuleProgressEntry?,
  onOpenModule: (LinuxModule) -> Unit,
  modifier: Modifier = Modifier
) {
  if (moduleProgress.isEmpty()) return

  val coreCompleted = moduleProgress.sumOf { it.completed }
  val coreTotal = moduleProgress.sumOf { it.total }.coerceAtLeast(1)
  val corePercent = ((coreCompleted.toFloat() / coreTotal.toFloat()) * 100f).roundToInt()

  var selectedIndex by remember { mutableIntStateOf(0) }
  val clampedIndex = selectedIndex.coerceIn(0, moduleProgress.lastIndex)
  val activeEntry = moduleProgress[clampedIndex]

  val modelProducer = remember { CartesianChartModelProducer() }
  val progressKey = moduleProgress.map { it.completed to it.total }
  LaunchedEffect(progressKey) {
    modelProducer.runTransaction {
      columnSeries {
        series(moduleProgress.map { it.percent })
      }
    }
  }

  val barColor = MaterialTheme.colorScheme.secondary
  val selectedBarColor = MaterialTheme.colorScheme.primary
  val axisLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
  val markerBgColor = MaterialTheme.colorScheme.inverseSurface
  val markerTextColor = MaterialTheme.colorScheme.inverseOnSurface
  val guidelineColor = MaterialTheme.colorScheme.outlineVariant

  val bottomFormatter = remember(moduleProgress) {
    CartesianValueFormatter { _, value, _ ->
      val idx = value.roundToInt().coerceIn(0, moduleProgress.lastIndex)
      "M${moduleProgress[idx].module.number}"
    }
  }
  val startFormatter = remember {
    CartesianValueFormatter { _, value, _ -> "${value.roundToInt()}%" }
  }
  val rangeProvider = remember {
    CartesianLayerRangeProvider.fixed(minY = 0.0, maxY = 100.0)
  }

  val markerVisibilityListener = remember(moduleProgress) {
    object : CartesianMarkerVisibilityListener {
      override fun onShown(marker: CartesianMarker, targets: List<CartesianMarker.Target>) {
        val x = targets.firstOrNull()?.x?.roundToInt() ?: return
        if (x in moduleProgress.indices) selectedIndex = x
      }

      override fun onUpdated(marker: CartesianMarker, targets: List<CartesianMarker.Target>) {
        val x = targets.firstOrNull()?.x?.roundToInt() ?: return
        if (x in moduleProgress.indices) selectedIndex = x
      }
    }
  }

  val columnComponent = rememberLineComponent(
    fill = fill(barColor),
    thickness = 14.dp,
    shape = CorneredShape.rounded(topLeftPercent = 30, topRightPercent = 30)
  )
  val guidelineComponent = rememberLineComponent(
    fill = fill(guidelineColor.copy(alpha = 0.45f)),
    thickness = 1.dp
  )
  val markerIndicator = rememberShapeComponent(
    fill = fill(selectedBarColor),
    shape = CorneredShape.Pill
  )
  val markerLabel = rememberTextComponent(
    color = markerTextColor,
    background = rememberShapeComponent(
      fill = fill(markerBgColor),
      shape = CorneredShape.rounded(allPercent = 24)
    ),
    padding = insets(horizontal = 8.dp, vertical = 4.dp)
  )
  val marker = rememberDefaultCartesianMarker(
    label = markerLabel,
    indicator = { markerIndicator },
    guideline = rememberLineComponent(fill = fill(selectedBarColor.copy(alpha = 0.45f)), thickness = 1.dp)
  )

  val scrollState = rememberVicoScrollState()

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
      .fillMaxWidth()
      .testTag("linux_module_progress_chart")
      .semantics {
        contentDescription = "Interactive progress chart for all ${moduleProgress.size} Linux modules. Overall $corePercent percent complete."
      }
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = "Module progress chart",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
          )
          Column {
            Text(
              text = "16-Module Progress Chart",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Tap any bar to inspect live module completion",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        LinuxPillBadge(
          text = "$coreCompleted/$coreTotal ($corePercent%)",
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
      }

      CartesianChartHost(
        chart = rememberCartesianChart(
          rememberColumnCartesianLayer(
            columnProvider = ColumnCartesianLayer.ColumnProvider.series(columnComponent),
            rangeProvider = rangeProvider
          ),
          startAxis = VerticalAxis.rememberStart(
            valueFormatter = startFormatter,
            guideline = guidelineComponent,
            label = rememberTextComponent(color = axisLabelColor, textSize = 10.sp)
          ),
          bottomAxis = HorizontalAxis.rememberBottom(
            valueFormatter = bottomFormatter,
            guideline = null,
            label = rememberTextComponent(color = axisLabelColor, textSize = 10.sp)
          ),
          marker = marker,
          markerVisibilityListener = markerVisibilityListener
        ),
        modelProducer = modelProducer,
        scrollState = scrollState,
        modifier = Modifier
          .fillMaxWidth()
          .height(190.dp)
          .testTag("linux_vico_module_chart_host")
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth().testTag("linux_chart_selected_module_summary")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "M${activeEntry.module.number}: ${activeEntry.module.title}",
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${activeEntry.completed}/${activeEntry.total} topics completed (${activeEntry.percent.roundToInt()}%)",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          TextButton(
            onClick = { onOpenModule(activeEntry.module) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_chart_open_selected_module")
          ) {
            Text("Open", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.size(4.dp))
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open module", modifier = Modifier.size(14.dp))
          }
        }
      }

      if (gitModuleProgress != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onOpenModule(gitModuleProgress.module) }
            .testTag("linux_chart_git_workflow_row")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Bonus • M${gitModuleProgress.module.number}: ${gitModuleProgress.module.title}",
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1f)
            )
            Text(
              text = "${gitModuleProgress.completed}/${gitModuleProgress.total} (${gitModuleProgress.percent.roundToInt()}%)",
              fontWeight = FontWeight.Bold,
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }
      }
    }
  }
}
