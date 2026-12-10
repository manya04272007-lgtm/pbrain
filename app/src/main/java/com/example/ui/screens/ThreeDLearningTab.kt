package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.ThreeDExplanationLang
import com.example.ai.ThreeDLearningCatalog
import com.example.ai.ThreeDSceneId
import com.example.ai.ThreeDSceneSpec
import com.example.ui.components.ThreeDWebViewCanvas
import com.example.ui.components.rememberThreeDWebController

private val LabWhite = Color(0xFFFFFFFF)
private val LabSoftBg = Color(0xFFF8FAFC)
private val LabInk = Color(0xFF0F172A)
private val LabMutedInk = Color(0xFF475569)
private val LabBorder = Color(0xFFE2E8F0)
private val LabBlue = Color(0xFF2563EB)
private val LabPurple = Color(0xFF7C3AED)

@Composable
fun ThreeDLearningTab(
  selectedSceneId: ThreeDSceneId?,
  explanationLang: ThreeDExplanationLang,
  onSelectScene: (ThreeDSceneId?) -> Unit,
  onSelectLang: (ThreeDExplanationLang) -> Unit,
  onAskAiExplainScene: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  if (selectedSceneId == null) {
    // Lazy-loading hub: WebView / Three.js is NOT created until the user launches a scene.
    ThreeDLearningHubList(
      explanationLang = explanationLang,
      onSelectLang = onSelectLang,
      onOpenScene = { onSelectScene(it) },
      modifier = modifier
    )
  } else {
    BackHandler { onSelectScene(null) }
    ThreeDSceneInteractiveViewer(
      sceneSpec = ThreeDLearningCatalog.findById(selectedSceneId),
      explanationLang = explanationLang,
      onSelectLang = onSelectLang,
      onSwitchScene = { onSelectScene(it) },
      onCloseToHub = { onSelectScene(null) },
      onAskAiExplainScene = onAskAiExplainScene,
      modifier = modifier
    )
  }
}

@Composable
private fun ThreeDLearningHubList(
  explanationLang: ThreeDExplanationLang,
  onSelectLang: (ThreeDExplanationLang) -> Unit,
  onOpenScene: (ThreeDSceneId) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(LabWhite)
      .testTag("three_d_hub_root"),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 860.dp)
        .testTag("three_d_hub_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        ThreeDHubHeaderCard(
          explanationLang = explanationLang,
          onSelectLang = onSelectLang
        )
      }

      items(ThreeDLearningCatalog.scenes, key = { it.id.name }) { spec ->
        ThreeDTopicLaunchCard(
          spec = spec,
          lang = explanationLang,
          onLaunchClick = { onOpenScene(spec.id) }
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ThreeDHubHeaderCard(
  explanationLang: ThreeDExplanationLang,
  onSelectLang: (ThreeDExplanationLang) -> Unit
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = LabWhite),
    border = BorderStroke(1.dp, LabBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("three_d_hub_header_card")
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED))))
          .padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(44.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.ViewInAr,
                contentDescription = "Three.js 3D Interactive Learning",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (explanationLang == ThreeDExplanationLang.KANNADA) {
                "3D ಸಂವಾದಾತ್ಮಕ ಕಲಿಕಾ ಕೇಂದ್ರ"
              } else {
                "3D Interactive Learning Lab"
              },
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              text = if (explanationLang == ThreeDExplanationLang.KANNADA) {
                "6 Three.js 3D ದೃಶ್ಯಗಳು • ತಿರುಗಿಸಿ, ಝೂಮ್ ಮಾಡಿ ಮತ್ತು ಕಲಿಯಿರಿ"
              } else {
                "6 Real-Time Three.js Scenes • Orbit, Zoom & Animated Concepts"
              },
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f)
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Translate,
            contentDescription = "Explanation Language",
            tint = LabPurple,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "Explanation:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = LabInk
          )
        }

        ThreeDLanguageToggleRow(
          explanationLang = explanationLang,
          onSelectLang = onSelectLang
        )
      }
    }
  }
}

@Composable
private fun ThreeDLanguageToggleRow(
  explanationLang: ThreeDExplanationLang,
  onSelectLang: (ThreeDExplanationLang) -> Unit
) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    ThreeDExplanationLang.entries.forEach { lang ->
      val selected = explanationLang == lang
      FilterChip(
        selected = selected,
        onClick = { onSelectLang(lang) },
        label = {
          Text(
            text = lang.label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          containerColor = LabSoftBg,
          labelColor = LabMutedInk,
          selectedContainerColor = Color(0xFFEFF6FF),
          selectedLabelColor = LabBlue
        ),
        border = FilterChipDefaults.filterChipBorder(
          enabled = true,
          selected = selected,
          borderColor = LabBorder,
          selectedBorderColor = LabBlue
        ),
        modifier = Modifier
          .defaultMinSize(minHeight = 40.dp)
          .testTag("three_d_lang_${lang.code}")
      )
    }
  }
}

@Composable
private fun ThreeDTopicLaunchCard(
  spec: ThreeDSceneSpec,
  lang: ThreeDExplanationLang,
  onLaunchClick: () -> Unit
) {
  val accent = Color(spec.accentHex)
  val title = if (lang == ThreeDExplanationLang.KANNADA) spec.titleKn else spec.titleEn
  val desc = if (lang == ThreeDExplanationLang.KANNADA) spec.shortDescKn else spec.shortDescEn

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = LabWhite),
    border = BorderStroke(1.dp, LabBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onLaunchClick() }
      .testTag("three_d_card_${spec.id.jsKey}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = Modifier.size(50.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = iconForThreeDScene(spec.id),
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(26.dp)
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = accent.copy(alpha = 0.12f)
          ) {
            Text(
              text = "${spec.number}. ${spec.categoryBadge}",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = accent,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
          }
        }
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = LabInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = desc,
          style = MaterialTheme.typography.bodySmall,
          color = LabMutedInk,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = 17.sp
        )
      }

      Button(
        onClick = onLaunchClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("three_d_launch_${spec.id.jsKey}")
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = "3D",
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThreeDSceneInteractiveViewer(
  sceneSpec: ThreeDSceneSpec,
  explanationLang: ThreeDExplanationLang,
  onSelectLang: (ThreeDExplanationLang) -> Unit,
  onSwitchScene: (ThreeDSceneId) -> Unit,
  onCloseToHub: () -> Unit,
  onAskAiExplainScene: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val controller = rememberThreeDWebController()
  var isSceneReady by remember(sceneSpec.id) { mutableStateOf(false) }
  var autoRotate by rememberSaveable { mutableStateOf(true) }
  var isExpandedCanvas by rememberSaveable { mutableStateOf(false) }

  val title = if (explanationLang == ThreeDExplanationLang.KANNADA) sceneSpec.titleKn else sceneSpec.titleEn
  val explanation = if (explanationLang == ThreeDExplanationLang.KANNADA) {
    sceneSpec.simpleExplanationKn
  } else {
    sceneSpec.simpleExplanationEn
  }
  val takeaways = if (explanationLang == ThreeDExplanationLang.KANNADA) {
    sceneSpec.takeawaysKn
  } else {
    sceneSpec.takeawaysEn
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(LabWhite)
      .testTag("three_d_viewer_root")
  ) {
    // Top Scene Toolbar (Back, Title, Language EN/ಕನ್ನಡ, Fullscreen Toggle)
    Surface(color = LabWhite, shadowElevation = 1.dp) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onCloseToHub,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("three_d_viewer_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to 3D Labs",
              tint = LabInk
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = LabInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("three_d_viewer_title")
            )
            Text(
              text = "Drag to rotate • Pinch to zoom",
              style = MaterialTheme.typography.labelSmall,
              color = LabMutedInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          ThreeDLanguageToggleRow(
            explanationLang = explanationLang,
            onSelectLang = onSelectLang
          )

          IconButton(
            onClick = { isExpandedCanvas = !isExpandedCanvas },
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("three_d_expand_button")
          ) {
            Icon(
              imageVector = if (isExpandedCanvas) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
              contentDescription = if (isExpandedCanvas) "Collapse 3D view" else "Expand 3D view",
              tint = LabBlue
            )
          }
        }

        // Quick 6-Scene Switcher Strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          ThreeDLearningCatalog.scenes.forEach { item ->
            val selected = item.id == sceneSpec.id
            FilterChip(
              selected = selected,
              onClick = { onSwitchScene(item.id) },
              label = {
                Text(
                  text = if (explanationLang == ThreeDExplanationLang.KANNADA) item.titleKn else item.titleEn,
                  fontSize = 11.5.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = LabSoftBg,
                labelColor = LabMutedInk,
                selectedContainerColor = Color(item.accentHex).copy(alpha = 0.14f),
                selectedLabelColor = Color(item.accentHex)
              ),
              modifier = Modifier.testTag("three_d_switch_${item.id.jsKey}")
            )
          }
        }
        HorizontalDivider(color = LabBorder, thickness = 1.dp)
      }
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
    ) {
      val canvasHeight = if (isExpandedCanvas) {
        (maxHeight * 0.78f).coerceAtLeast(240.dp)
      } else {
        (maxHeight * 0.46f).coerceIn(220.dp, 360.dp)
      }

      Column(modifier = Modifier.fillMaxSize()) {
        // Lazy-Loaded Interactive Three.js WebGL Canvas
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .background(Color(0xFF0B1220))
            .testTag("three_d_webgl_canvas_box")
        ) {
          ThreeDWebViewCanvas(
            sceneId = sceneSpec.id,
            controller = controller,
            onSceneReady = { isSceneReady = true },
            onToggleExpandedFallback = { isExpandedCanvas = !isExpandedCanvas },
            modifier = Modifier
              .fillMaxSize()
              .testTag("three_d_webview")
          )

          if (!isSceneReady) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B1220).copy(alpha = 0.85f)),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                CircularProgressIndicator(color = Color(0xFF38BDF8), modifier = Modifier.size(28.dp))
                Text(
                  text = "Loading Three.js 3D Scene...",
                  color = Color.White,
                  style = MaterialTheme.typography.labelMedium
                )
              }
            }
          }
        }

        // Camera & Interactive Animation Control Bar
        Surface(
          color = Color(0xFF0F172A),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            CameraControlPill(
              icon = Icons.Default.ViewInAr,
              label = if (autoRotate) "Rotating" else "Paused",
              active = autoRotate,
              onClick = {
                autoRotate = !autoRotate
                controller.setAutoRotate(autoRotate)
              },
              testTag = "three_d_ctrl_rotate"
            )
            CameraControlPill(
              icon = Icons.Default.ZoomIn,
              label = "Zoom +",
              active = false,
              onClick = { controller.zoomIn() },
              testTag = "three_d_ctrl_zoom_in"
            )
            CameraControlPill(
              icon = Icons.Default.ZoomOut,
              label = "Zoom −",
              active = false,
              onClick = { controller.zoomOut() },
              testTag = "three_d_ctrl_zoom_out"
            )
            CameraControlPill(
              icon = Icons.Default.Refresh,
              label = "Reset",
              active = false,
              onClick = { controller.resetCamera() },
              testTag = "three_d_ctrl_reset"
            )

            sceneSpec.cameraPresets.forEach { preset ->
              CameraControlPill(
                icon = Icons.Default.CenterFocusStrong,
                label = if (explanationLang == ThreeDExplanationLang.KANNADA) preset.labelKn else preset.labelEn,
                active = false,
                onClick = { controller.selectCameraPreset(preset.index) },
                testTag = "three_d_preset_${preset.index}"
              )
            }
          }
        }

        // Simple Explanation + Interactive Scene Actions + Takeaways (EN & ಕನ್ನಡ)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          if (sceneSpec.interactiveActions.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              sceneSpec.interactiveActions.forEach { action ->
                OutlinedButton(
                  onClick = { controller.triggerAction(action.id) },
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, Color(sceneSpec.accentHex)),
                  modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("three_d_action_${action.id}")
                ) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(sceneSpec.accentHex),
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (explanationLang == ThreeDExplanationLang.KANNADA) action.labelKn else action.labelEn,
                    fontWeight = FontWeight.Bold,
                    color = Color(sceneSpec.accentHex),
                    fontSize = 12.5.sp
                  )
                }
              }
            }
          }

          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LabSoftBg),
            border = BorderStroke(1.dp, LabBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("three_d_explanation_card")
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = Color(sceneSpec.accentHex).copy(alpha = 0.14f)
                ) {
                  Text(
                    text = if (explanationLang == ThreeDExplanationLang.KANNADA) "ಸರಳ ವಿವರಣೆ (ಕನ್ನಡ)" else "Simple Explanation",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(sceneSpec.accentHex),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = LabInk,
                lineHeight = 21.sp,
                modifier = Modifier.testTag("three_d_explanation_text")
              )

              HorizontalDivider(color = LabBorder, thickness = 1.dp)

              takeaways.forEach { point ->
                Row(
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier
                      .padding(top = 2.dp)
                      .size(16.dp)
                  )
                  Text(
                    text = point,
                    style = MaterialTheme.typography.bodySmall,
                    color = LabMutedInk,
                    lineHeight = 18.sp
                  )
                }
              }
            }
          }

          OutlinedButton(
            onClick = {
              val prompt = if (explanationLang == ThreeDExplanationLang.KANNADA) {
                "${sceneSpec.titleKn} (${sceneSpec.titleEn}) ಕುರಿತು ಕನ್ನಡದಲ್ಲಿ ಸುಲಭ ಉದಾಹರಣೆಯೊಂದಿಗೆ ವಿವರಿಸಿ."
              } else {
                "Explain ${sceneSpec.titleEn} clearly with a beginner-friendly example."
              }
              onAskAiExplainScene(prompt)
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, LabBlue),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .testTag("three_d_ask_ai_button")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = LabBlue,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (explanationLang == ThreeDExplanationLang.KANNADA) {
                "Pbrain AI ಗೆ ಇನ್ನಷ್ಟು ಕೇಳಿ"
              } else {
                "Ask Pbrain AI Tutor More About This"
              },
              fontWeight = FontWeight.Bold,
              color = LabBlue
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CameraControlPill(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) LabBlue else Color(0xFF1E293B),
    border = BorderStroke(1.dp, if (active) Color(0xFF60A5FA) else Color(0xFF334155)),
    modifier = Modifier
      .defaultMinSize(minHeight = 38.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color.White,
        modifier = Modifier.size(15.dp)
      )
      Text(
        text = label,
        color = Color.White,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1
      )
    }
  }
}

private fun iconForThreeDScene(id: ThreeDSceneId): ImageVector = when (id) {
  ThreeDSceneId.COMPUTER_LAB -> Icons.Default.Computer
  ThreeDSceneId.PROGRAMMING_VIZ -> Icons.Default.Code
  ThreeDSceneId.AI_ML -> Icons.Default.Psychology
  ThreeDSceneId.CYBER_SECURITY -> Icons.Default.Security
  ThreeDSceneId.NETWORKING -> Icons.Default.Hub
  ThreeDSceneId.DSA_VIZ -> Icons.Default.AccountTree
}
