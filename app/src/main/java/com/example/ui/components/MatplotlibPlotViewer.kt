package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.network.GeneratedPlotImage
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okio.ByteString.Companion.decodeBase64

internal data class DecodedPlotBitmap(
  val rawBytes: ByteArray,
  val bitmap: Bitmap?
)

private sealed interface PlotDecodeUiState {
  data object Loading : PlotDecodeUiState
  data class Ready(val decoded: DecodedPlotBitmap?) : PlotDecodeUiState
}

private const val PREVIEW_MAX_DIM_PX = 1440
private const val FULL_VIEWER_MAX_DIM_PX = 2048
private const val PLOT_CACHE_MAX_KB = 16 * 1024

private val plotDecodeCache = object : LruCache<String, DecodedPlotBitmap>(PLOT_CACHE_MAX_KB) {
  override fun sizeOf(key: String, value: DecodedPlotBitmap): Int {
    val bmpKb = (value.bitmap?.allocationByteCount ?: 0) / 1024
    val bytesKb = value.rawBytes.size / 1024
    return (bmpKb + bytesKb).coerceAtLeast(1)
  }
}

private fun plotCacheKey(plot: GeneratedPlotImage, maxDimensionPx: Int): String {
  return "${plot.id}_${plot.pngBase64.length}_${plot.pngBase64.hashCode()}_$maxDimensionPx"
}

private fun computeInSampleSize(rawWidth: Int, rawHeight: Int, maxDimPx: Int): Int {
  if (rawWidth <= 0 || rawHeight <= 0 || maxDimPx <= 0) return 1
  var sample = 1
  while ((rawWidth / sample) > maxDimPx || (rawHeight / sample) > maxDimPx) {
    sample *= 2
  }
  return sample.coerceAtLeast(1)
}

internal fun decodePlotBitmap(
  pngBase64: String,
  maxDimensionPx: Int = FULL_VIEWER_MAX_DIM_PX
): DecodedPlotBitmap? {
  val raw = pngBase64.decodeBase64()?.toByteArray() ?: return null
  if (raw.isEmpty()) return null

  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  runCatching { BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds) }
  var sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)

  var decoded: Bitmap? = null
  for (attempt in 0 until 3) {
    val opts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    try {
      decoded = BitmapFactory.decodeByteArray(raw, 0, raw.size, opts)
      break
    } catch (_: OutOfMemoryError) {
      sampleSize *= 2
    } catch (_: Throwable) {
      decoded = null
      break
    }
  }
  return DecodedPlotBitmap(rawBytes = raw, bitmap = decoded)
}

@Composable
private fun rememberAsyncDecodedPlot(
  plot: GeneratedPlotImage,
  maxDimensionPx: Int
): PlotDecodeUiState {
  val cacheKey = remember(plot.id, plot.pngBase64.length, maxDimensionPx) {
    plotCacheKey(plot, maxDimensionPx)
  }
  val cachedInitial = remember(cacheKey) { plotDecodeCache.get(cacheKey) }
  val state by produceState<PlotDecodeUiState>(
    initialValue = if (cachedInitial != null) PlotDecodeUiState.Ready(cachedInitial) else PlotDecodeUiState.Loading,
    key1 = cacheKey
  ) {
    val existing = plotDecodeCache.get(cacheKey)
    if (existing != null) {
      value = PlotDecodeUiState.Ready(existing)
      return@produceState
    }
    val result = withContext(Dispatchers.Default) {
      decodePlotBitmap(plot.pngBase64, maxDimensionPx = maxDimensionPx)
    }
    if (result != null && result.bitmap != null) {
      plotDecodeCache.put(cacheKey, result)
    }
    value = PlotDecodeUiState.Ready(result)
  }
  return state
}

@Composable
fun GeneratedPlotsPreviewCard(
  plots: List<GeneratedPlotImage>,
  modifier: Modifier = Modifier,
  engineLabel: String = "Matplotlib"
) {
  if (plots.isEmpty()) return

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var selectedIndex by rememberSaveable(plots.firstOrNull()?.id) { mutableIntStateOf(0) }
  var viewerOpenIndex by rememberSaveable(plots.firstOrNull()?.id) { mutableStateOf<Int?>(null) }
  var previewSaveBanner by remember(plots.firstOrNull()?.id) { mutableStateOf<String?>(null) }

  val safeIndex = selectedIndex.coerceIn(0, plots.lastIndex)
  val activePlot = plots[safeIndex]
  val decodeState = rememberAsyncDecodedPlot(plot = activePlot, maxDimensionPx = PREVIEW_MAX_DIM_PX)
  val decoded = (decodeState as? PlotDecodeUiState.Ready)?.decoded
  val isDecoding = decodeState is PlotDecodeUiState.Loading

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
    border = BorderStroke(1.dp, Color(0xFF334155)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("generated_plots_preview_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = null,
            tint = Color(0xFF34D399),
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = if (plots.size == 1) "$engineLabel Visualization" else "$engineLabel Plots (${plots.size} Figures)",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF8FAFC),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = Color(0xFF1E293B)
        ) {
          Text(
            text = "${activePlot.widthPx}×${activePlot.heightPx} • PNG • ${activePlot.approximateSizeKb} KB",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF93C5FD),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      if (plots.size > 1) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("plot_preview_selector_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          plots.forEachIndexed { idx, plot ->
            val selected = idx == safeIndex
            FilterChip(
              selected = selected,
              onClick = { selectedIndex = idx },
              label = {
                Text(
                  text = "#${idx + 1} ${plot.title}",
                  fontSize = 11.5.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color(0xFF1E293B),
                labelColor = Color(0xFFCBD5E1),
                selectedContainerColor = Color(0xFF065F46),
                selectedLabelColor = Color(0xFFECFDF5)
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("plot_preview_chip_$idx")
            )
          }
        }
      }

      val bmp = decoded?.bitmap
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
          isDecoding -> Color(0xFF0F172A)
          bmp != null -> Color.White
          else -> Color(0xFFFEF2F2)
        },
        border = BorderStroke(
          1.dp,
          when {
            isDecoding -> Color(0xFF334155)
            bmp != null -> Color(0xFF334155)
            else -> Color(0xFFFCA5A5)
          }
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("plot_preview_image_surface")
      ) {
        when {
          isDecoding -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 170.dp)
                .padding(18.dp)
                .testTag("plot_preview_loading_indicator"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              CircularProgressIndicator(
                color = Color(0xFF34D399),
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(28.dp)
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Rendering ${activePlot.title}...",
                fontSize = 12.sp,
                color = Color(0xFFCBD5E1)
              )
            }
          }
          bmp != null -> {
            val bmpAspect = (bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)).coerceIn(0.45f, 2.4f)
            Image(
              bitmap = bmp.asImageBitmap(),
              contentDescription = "$engineLabel plot: ${activePlot.title}",
              contentScale = ContentScale.Fit,
              filterQuality = FilterQuality.High,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(bmpAspect, matchHeightConstraintsFirst = false)
                .heightIn(min = 160.dp, max = 420.dp)
                .clickable(onClickLabel = "Open fullscreen graph viewer") {
                  viewerOpenIndex = safeIndex
                }
                .padding(8.dp)
                .testTag("plot_preview_image")
            )
          }
          else -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .testTag("plot_preview_decode_error"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "Graph decode error",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(24.dp)
              )
              Text(
                text = "Unable to display graph (${activePlot.title})",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF991B1B)
              )
              Text(
                text = "The rendered PNG image data was invalid, empty, or corrupted (${activePlot.widthPx}×${activePlot.heightPx}).",
                fontSize = 11.5.sp,
                color = Color(0xFF7F1D1D)
              )
            }
          }
        }
      }

      if (!previewSaveBanner.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF064E3B),
          border = BorderStroke(1.dp, Color(0xFF34D399)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("plot_preview_save_banner")
        ) {
          Text(
            text = previewSaveBanner.orEmpty(),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFECFDF5),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
          Text(
            text = activePlot.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Pinch, zoom, save PNG & pixel inspector",
            fontSize = 10.5.sp,
            color = Color(0xFF94A3B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (isDecoding || (decoded != null && decoded.bitmap != null)) {
            val readyBytes = decoded?.rawBytes
            IconButton(
              onClick = {
                if (readyBytes != null) {
                  scope.launch {
                    val msg = runCatching {
                      exportPlotPng(context, activePlot, readyBytes)
                    }.getOrElse { "Save failed: ${it.localizedMessage ?: "error"}" }
                    previewSaveBanner = msg
                  }
                }
              },
              enabled = decoded?.bitmap != null,
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                .testTag("plot_preview_download_button")
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Download PNG graph",
                tint = if (decoded?.bitmap != null) Color(0xFF93C5FD) else Color(0xFF475569),
                modifier = Modifier.size(18.dp)
              )
            }
          }
          Button(
            onClick = { viewerOpenIndex = safeIndex },
            enabled = decoded?.bitmap != null,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFF059669),
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("open_plot_viewer_button")
          ) {
            Icon(
              imageVector = Icons.Default.OpenInFull,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Interactive View", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }

  val openIdx = viewerOpenIndex
  if (openIdx != null) {
    MatplotlibPlotViewerDialog(
      plots = plots,
      initialIndex = openIdx,
      onDismiss = { viewerOpenIndex = null }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatplotlibPlotViewerDialog(
  plots: List<GeneratedPlotImage>,
  initialIndex: Int = 0,
  onDismiss: () -> Unit
) {
  if (plots.isEmpty()) return

  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var activeIndex by rememberSaveable { mutableIntStateOf(initialIndex.coerceIn(0, plots.lastIndex)) }
  val safeIndex = activeIndex.coerceIn(0, plots.lastIndex)
  val activePlot = plots[safeIndex]
  val decodeState = rememberAsyncDecodedPlot(plot = activePlot, maxDimensionPx = FULL_VIEWER_MAX_DIM_PX)
  val decoded = (decodeState as? PlotDecodeUiState.Ready)?.decoded
  val isDecoding = decodeState is PlotDecodeUiState.Loading

  var zoom by remember { mutableFloatStateOf(1f) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }
  var rotationDegrees by remember { mutableFloatStateOf(0f) }
  var showGridOverlay by rememberSaveable { mutableStateOf(false) }
  var isInspectMode by rememberSaveable { mutableStateOf(false) }
  var inspectNormalized by remember { mutableStateOf<Offset?>(null) }
  var stageSize by remember { mutableStateOf(IntSize.Zero) }
  var imageBoxSize by remember { mutableStateOf(IntSize.Zero) }
  var saveBannerMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(safeIndex) {
    zoom = 1f
    panOffset = Offset.Zero
    rotationDegrees = 0f
    inspectNormalized = null
  }

  LaunchedEffect(saveBannerMessage) {
    if (saveBannerMessage != null) {
      delay(2600)
      saveBannerMessage = null
    }
  }

  val inspectedSample = remember(inspectNormalized, decoded, rotationDegrees, activePlot.id) {
    val norm = inspectNormalized ?: return@remember null
    val bmp = decoded?.bitmap ?: return@remember null
    samplePlotPixel(bitmap = bmp, normalizedPoint = norm, rotationDegrees = rotationDegrees)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false
    )
  ) {
    BackHandler { onDismiss() }

    Scaffold(
      modifier = Modifier
        .fillMaxSize()
        .testTag("matplotlib_plot_viewer_screen"),
      containerColor = Color(0xFF090E1A),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      topBar = {
        TopAppBar(
          modifier = Modifier.statusBarsPadding(),
          title = {
            Column {
              Text(
                text = activePlot.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF8FAFC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("plot_viewer_title")
              )
              Text(
                text = buildString {
                  append("${activePlot.widthPx} × ${activePlot.heightPx} px • ${activePlot.approximateSizeKb} KB")
                  append(" • ${(zoom * 100f).roundToInt()}%")
                  if (rotationDegrees != 0f) append(" • ${rotationDegrees.toInt()}°")
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("plot_viewer_close_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Close interactive plot viewer",
                tint = Color(0xFFF8FAFC)
              )
            }
          },
          actions = {
            IconButton(
              onClick = {
                val bytes = decoded?.rawBytes ?: return@IconButton
                scope.launch {
                  saveBannerMessage = exportPlotPng(context, activePlot, bytes)
                }
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("plot_viewer_save_button")
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Save plot PNG",
                tint = Color(0xFF34D399)
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
        )
      }
    ) { paddingValues ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .navigationBarsPadding()
      ) {
        if (plots.size > 1) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color(0xFF0F172A))
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("plot_viewer_figure_strip"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            plots.forEachIndexed { idx, plot ->
              val selected = idx == safeIndex
              FilterChip(
                selected = selected,
                onClick = { activeIndex = idx },
                label = {
                  Text(
                    text = "#${idx + 1} ${plot.title}",
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  containerColor = Color(0xFF1E293B),
                  labelColor = Color(0xFFCBD5E1),
                  selectedContainerColor = Color(0xFF059669),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("plot_viewer_chip_$idx")
              )
            }
          }
        }

        saveBannerMessage?.let { msg ->
          Surface(
            color = Color(0xFF064E3B),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("plot_viewer_save_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = msg,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFECFDF5),
                modifier = Modifier.weight(1f)
              )
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss save notice",
                tint = Color(0xFFA7F3D0),
                modifier = Modifier
                  .size(18.dp)
                  .clickable { saveBannerMessage = null }
              )
            }
          }
        }

        // Main Interactive Viewport
        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .clipToBounds()
            .onSizeChanged { stageSize = it }
            .pointerInput(isInspectMode, safeIndex) {
              if (!isInspectMode) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                  val newZoom = (zoom * gestureZoom).coerceIn(1f, 5f)
                  zoom = newZoom
                  val maxPanX = (stageSize.width * (newZoom - 1f) * 0.65f).coerceAtLeast(120f)
                  val maxPanY = (stageSize.height * (newZoom - 1f) * 0.65f).coerceAtLeast(120f)
                  panOffset = if (newZoom <= 1.02f) {
                    Offset.Zero
                  } else {
                    Offset(
                      x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                      y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                    )
                  }
                }
              }
            }
            .pointerInput(isInspectMode, safeIndex) {
              if (!isInspectMode) {
                detectTapGestures(
                  onDoubleTap = {
                    if (zoom > 1.05f) {
                      zoom = 1f
                      panOffset = Offset.Zero
                    } else {
                      zoom = 2.2f
                    }
                  }
                )
              }
            }
            .testTag("plot_viewer_canvas"),
          contentAlignment = Alignment.Center
        ) {
          val aspect = (activePlot.widthPx.toFloat() / activePlot.heightPx.toFloat()).coerceIn(0.4f, 2.5f)
          val availW = (maxWidth - 28.dp).coerceAtLeast(80.dp)
          val availH = (maxHeight - 28.dp).coerceAtLeast(80.dp)
          val fitW = if (availW / aspect <= availH) availW else availH * aspect
          val fitH = fitW / aspect
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
              .padding(14.dp)
              .size(width = fitW, height = fitH)
              .graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = panOffset.x
                translationY = panOffset.y
                rotationZ = rotationDegrees
              }
              .onSizeChanged { imageBoxSize = it }
              .pointerInput(isInspectMode, imageBoxSize) {
                if (isInspectMode && imageBoxSize.width > 0 && imageBoxSize.height > 0) {
                  detectTapGestures { pos ->
                    inspectNormalized = Offset(
                      x = (pos.x / imageBoxSize.width.toFloat()).coerceIn(0f, 1f),
                      y = (pos.y / imageBoxSize.height.toFloat()).coerceIn(0f, 1f)
                    )
                  }
                }
              }
              .pointerInput(isInspectMode, imageBoxSize) {
                if (isInspectMode && imageBoxSize.width > 0 && imageBoxSize.height > 0) {
                  detectDragGestures { change, _ ->
                    change.consume()
                    val pos = change.position
                    inspectNormalized = Offset(
                      x = (pos.x / imageBoxSize.width.toFloat()).coerceIn(0f, 1f),
                      y = (pos.y / imageBoxSize.height.toFloat()).coerceIn(0f, 1f)
                    )
                  }
                }
              }
          ) {
            Box(modifier = Modifier.fillMaxSize()) {
              val bmp = decoded?.bitmap
              when {
                isDecoding -> {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(16.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    CircularProgressIndicator(color = Color(0xFF059669))
                  }
                }
                bmp != null -> {
                  Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Interactive Matplotlib figure: ${activePlot.title}",
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                      .fillMaxSize()
                      .testTag("plot_viewer_image")
                  )
                }
                else -> {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(16.dp)
                      .testTag("plot_viewer_fallback_card"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${activePlot.title} (${activePlot.widthPx}×${activePlot.heightPx})",
                      color = Color(0xFF0F172A),
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              if (showGridOverlay || (isInspectMode && inspectNormalized != null)) {
                Canvas(
                  modifier = Modifier
                    .fillMaxSize()
                    .then(if (showGridOverlay) Modifier.testTag("plot_viewer_grid_overlay") else Modifier)
                ) {
                  if (showGridOverlay) {
                    val gridSteps = 10
                    val gridColor = Color(0xFF2563EB).copy(alpha = 0.25f)
                    for (i in 1 until gridSteps) {
                      val x = size.width * (i.toFloat() / gridSteps)
                      val y = size.height * (i.toFloat() / gridSteps)
                      drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.2f)
                      drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
                    }
                  }
                  if (isInspectMode) {
                    val norm = inspectNormalized
                    if (norm != null) {
                      val cx = norm.x * size.width
                      val cy = norm.y * size.height
                      val reticleColor = Color(0xFFDC2626)
                      drawLine(reticleColor.copy(alpha = 0.7f), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 2f)
                      drawLine(reticleColor.copy(alpha = 0.7f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 2f)
                      drawCircle(Color.White, radius = 9f, center = Offset(cx, cy))
                      drawCircle(reticleColor, radius = 6f, center = Offset(cx, cy))
                    }
                  }
                }
              }
            }
          }

          // Top-Floating Inspector HUD or Gesture Hint
          if (isInspectMode) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xE60F172A),
              border = BorderStroke(1.dp, Color(0xFF334155)),
              modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                .testTag("plot_viewer_inspector_hud")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                if (inspectedSample != null && inspectNormalized != null) {
                  val norm = inspectNormalized!!
                  Box(
                    modifier = Modifier
                      .size(16.dp)
                      .clip(CircleShape)
                      .background(Color(inspectedSample.argb))
                      .border(1.dp, Color.White, CircleShape)
                  )
                  Text(
                    text = String.format(
                      Locale.US,
                      "X:%.1f%% Y:%.1f%% • px(%d,%d) • %s",
                      norm.x * 100f,
                      (1f - norm.y) * 100f,
                      inspectedSample.pixelX,
                      inspectedSample.pixelY,
                      inspectedSample.hexColor
                    ),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFFF8FAFC)
                  )
                } else {
                  Text(
                    text = "Inspect Mode: Tap or drag anywhere on the plot to inspect coordinates & RGB",
                    fontSize = 11.5.sp,
                    color = Color(0xFFE2E8F0)
                  )
                }
              }
            }
          }
        }

        // Bottom Interactive Controls Bar
        Surface(
          color = Color(0xFF0F172A),
          border = BorderStroke(1.dp, Color(0xFF1E293B)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              ViewerToolChip(
                icon = Icons.Default.Remove,
                label = "Zoom Out",
                selected = false,
                onClick = {
                  val next = (zoom - 0.35f).coerceIn(1f, 5f)
                  zoom = next
                  if (next <= 1.02f) panOffset = Offset.Zero
                },
                testTag = "plot_viewer_zoom_out_btn"
              )
              Text(
                text = "${(zoom * 100f).roundToInt()}%",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF93C5FD),
                modifier = Modifier
                  .padding(horizontal = 4.dp)
                  .testTag("plot_viewer_zoom_label")
              )
              ViewerToolChip(
                icon = Icons.Default.Add,
                label = "Zoom In",
                selected = false,
                onClick = { zoom = (zoom + 0.35f).coerceIn(1f, 5f) },
                testTag = "plot_viewer_zoom_in_btn"
              )
              ViewerToolChip(
                icon = Icons.Default.FitScreen,
                label = "Fit",
                selected = false,
                onClick = {
                  zoom = 1f
                  panOffset = Offset.Zero
                  rotationDegrees = 0f
                  inspectNormalized = null
                },
                testTag = "plot_viewer_reset_btn"
              )
              ViewerToolChip(
                icon = Icons.Default.CenterFocusStrong,
                label = "Inspect",
                selected = isInspectMode,
                onClick = { isInspectMode = !isInspectMode },
                testTag = "plot_viewer_inspect_toggle"
              )
              ViewerToolChip(
                icon = Icons.Default.GridOn,
                label = "Grid",
                selected = showGridOverlay,
                onClick = { showGridOverlay = !showGridOverlay },
                testTag = "plot_viewer_grid_toggle"
              )
              ViewerToolChip(
                icon = Icons.AutoMirrored.Filled.RotateRight,
                label = "Rotate",
                selected = rotationDegrees != 0f,
                onClick = { rotationDegrees = (rotationDegrees + 90f) % 360f },
                testTag = "plot_viewer_rotate_btn"
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ViewerToolChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) Color(0xFF059669) else Color(0xFF1E293B),
    border = BorderStroke(1.dp, if (selected) Color(0xFF34D399) else Color(0xFF334155)),
    modifier = Modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color.White,
        modifier = Modifier.size(16.dp)
      )
      Text(
        text = label,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White
      )
    }
  }
}

private data class SampledPlotPixel(
  val pixelX: Int,
  val pixelY: Int,
  val argb: Int,
  val hexColor: String
)

private fun samplePlotPixel(
  bitmap: Bitmap,
  normalizedPoint: Offset,
  rotationDegrees: Float
): SampledPlotPixel {
  val nx = normalizedPoint.x.coerceIn(0f, 1f)
  val ny = normalizedPoint.y.coerceIn(0f, 1f)
  val rot = ((rotationDegrees.toInt() % 360) + 360) % 360
  val (bxNorm, byNorm) = when (rot) {
    90 -> ny to (1f - nx)
    180 -> (1f - nx) to (1f - ny)
    270 -> (1f - ny) to nx
    else -> nx to ny
  }
  val px = (bxNorm * (bitmap.width - 1)).roundToInt().coerceIn(0, (bitmap.width - 1).coerceAtLeast(0))
  val py = (byNorm * (bitmap.height - 1)).roundToInt().coerceIn(0, (bitmap.height - 1).coerceAtLeast(0))
  val argb = bitmap.getPixel(px, py)
  val rgbHex = String.format(Locale.US, "#%06X", 0xFFFFFF and argb)
  return SampledPlotPixel(
    pixelX = px,
    pixelY = py,
    argb = argb,
    hexColor = rgbHex
  )
}

private suspend fun exportPlotPng(
  context: Context,
  plot: GeneratedPlotImage,
  pngBytes: ByteArray
): String = withContext(Dispatchers.IO) {
  val safeName = plot.title
    .lowercase(Locale.US)
    .replace(Regex("[^a-z0-9]+"), "_")
    .trim('_')
    .ifBlank { "figure_${plot.index}" }
  val fileName = "pbrain_${safeName}_${System.currentTimeMillis() % 100000}.png"

  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    val values = ContentValues().apply {
      put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
      put(MediaStore.Images.Media.MIME_TYPE, "image/png")
      put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Pbrain Plots")
      put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = runCatching { resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) }.getOrNull()
    if (uri != null) {
      val wrote = runCatching {
        resolver.openOutputStream(uri)?.use { out ->
          out.write(pngBytes)
          out.flush()
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        true
      }.getOrDefault(false)
      if (wrote) {
        return@withContext "Saved PNG to Pictures/Pbrain Plots/$fileName"
      }
    }
  }

  val dir = File(context.filesDir, "plots").apply { mkdirs() }
  val outFile = File(dir, fileName)
  outFile.writeBytes(pngBytes)
  "Saved PNG to app storage (${outFile.name})"
}
