package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotlyChart
import okio.ByteString.Companion.encodeUtf8

@Composable
fun GeneratedDataTablesCard(
  tables: List<GeneratedDataTable>,
  modifier: Modifier = Modifier
) {
  if (tables.isEmpty()) return

  var selectedIndex by rememberSaveable(tables.firstOrNull()?.id) { mutableIntStateOf(0) }
  val safeIndex = selectedIndex.coerceIn(0, tables.lastIndex)
  val activeTable = tables[safeIndex]

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("generated_data_tables_card")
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
            imageVector = Icons.Default.TableChart,
            contentDescription = null,
            tint = Color(0xFF4338CA),
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = if (tables.size == 1) activeTable.title else "DataFrame Tables (${tables.size})",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = Color(0xFFEEF2FF)
        ) {
          Text(
            text = "${activeTable.totalRows} rows × ${activeTable.totalCols} cols",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4338CA),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      if (tables.size > 1) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          tables.forEachIndexed { idx, tbl ->
            FilterChip(
              selected = idx == safeIndex,
              onClick = { selectedIndex = idx },
              label = {
                Text(
                  text = "#${idx + 1} ${tbl.title}",
                  fontSize = 11.5.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF4338CA),
                selectedLabelColor = Color.White
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("table_preview_chip_$idx")
            )
          }
        }
      }

      val horizScroll = rememberScrollState()
      val vertScroll = rememberScrollState()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 320.dp)
          .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
          .background(Color.White, RoundedCornerShape(10.dp))
          .horizontalScroll(horizScroll)
          .verticalScroll(vertScroll)
      ) {
        Column {
          // Header Row
          Row(
            modifier = Modifier
              .background(Color(0xFF1E293B))
              .padding(vertical = 8.dp, horizontal = 6.dp)
          ) {
            activeTable.columns.forEach { colName ->
              Text(
                text = colName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFF8FAFC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                  .widthIn(min = 90.dp, max = 200.dp)
                  .padding(horizontal = 8.dp)
              )
            }
          }

          // Data Rows
          activeTable.rows.forEachIndexed { rIdx, rowCells ->
            Row(
              modifier = Modifier
                .background(if (rIdx % 2 == 0) Color.White else Color(0xFFF8FAFC))
                .padding(vertical = 7.dp, horizontal = 6.dp)
            ) {
              activeTable.columns.indices.forEach { cIdx ->
                val cellVal = rowCells.getOrElse(cIdx) { "" }
                Text(
                  text = cellVal,
                  fontSize = 12.sp,
                  fontFamily = FontFamily.Monospace,
                  color = Color(0xFF1E293B),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier
                    .widthIn(min = 90.dp, max = 200.dp)
                    .padding(horizontal = 8.dp)
                )
              }
            }
            if (rIdx < activeTable.rows.lastIndex) {
              HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)
            }
          }
        }
      }

      if (activeTable.truncated) {
        Text(
          text = "Showing first ${activeTable.rows.size} rows × ${activeTable.columns.size} columns.",
          fontSize = 10.5.sp,
          color = Color(0xFF64748B)
        )
      }
    }
  }
}

@Composable
fun GeneratedPlotlyPreviewCard(
  charts: List<GeneratedPlotlyChart>,
  modifier: Modifier = Modifier
) {
  if (charts.isEmpty()) return

  var selectedIndex by rememberSaveable(charts.firstOrNull()?.id) { mutableIntStateOf(0) }
  var viewerOpenIndex by rememberSaveable(charts.firstOrNull()?.id) { mutableStateOf<Int?>(null) }

  val safeIndex = selectedIndex.coerceIn(0, charts.lastIndex)
  val activeChart = charts[safeIndex]

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
    border = BorderStroke(1.dp, Color(0xFF334155)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("generated_plotly_preview_card")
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
            imageVector = Icons.Default.Insights,
            contentDescription = null,
            tint = Color(0xFF38BDF8),
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = if (charts.size == 1) "Interactive Plotly Chart" else "Plotly Charts (${charts.size})",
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
            text = "Interactive • ${activeChart.approximateSizeKb} KB",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF93C5FD),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      if (charts.size > 1) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          charts.forEachIndexed { idx, chart ->
            FilterChip(
              selected = idx == safeIndex,
              onClick = { selectedIndex = idx },
              label = {
                Text(
                  text = "#${idx + 1} ${chart.title}",
                  fontSize = 11.5.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = Color(0xFF1E293B),
                labelColor = Color(0xFFCBD5E1),
                selectedContainerColor = Color(0xFF1D4ED8),
                selectedLabelColor = Color.White
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("plotly_preview_chip_$idx")
            )
          }
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val chartHeight = if (maxWidth >= 680.dp) 380.dp else 300.dp
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.White,
          border = BorderStroke(1.dp, Color(0xFF334155)),
          modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight)
            .testTag("plotly_preview_webview_surface")
        ) {
          PlotlyWebViewCanvas(
            chart = activeChart,
            modifier = Modifier.fillMaxSize()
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
            text = activeChart.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Touch tooltips, pan & zoom enabled",
            fontSize = 10.5.sp,
            color = Color(0xFF94A3B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Button(
          onClick = { viewerOpenIndex = safeIndex },
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF2563EB),
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("open_plotly_viewer_button")
        ) {
          Icon(Icons.Default.OpenInFull, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Fullscreen Chart", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }

  val openIdx = viewerOpenIndex
  if (openIdx != null) {
    PlotlyFullscreenViewerDialog(
      charts = charts,
      initialIndex = openIdx,
      onDismiss = { viewerOpenIndex = null }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlotlyFullscreenViewerDialog(
  charts: List<GeneratedPlotlyChart>,
  initialIndex: Int = 0,
  onDismiss: () -> Unit
) {
  if (charts.isEmpty()) return
  var activeIndex by rememberSaveable(charts.firstOrNull()?.id, initialIndex) {
    mutableIntStateOf(initialIndex.coerceIn(0, charts.lastIndex))
  }
  val activeChart = charts[activeIndex.coerceIn(0, charts.lastIndex)]

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
  ) {
    BackHandler(onBack = onDismiss)
    Scaffold(
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      containerColor = Color(0xFF0F172A),
      topBar = {
        TopAppBar(
          modifier = Modifier.statusBarsPadding(),
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF0F172A),
            titleContentColor = Color.White
          ),
          navigationIcon = {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("plotly_viewer_close_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Close Plotly chart viewer",
                tint = Color.White
              )
            }
          },
          title = {
            Column {
              Text(
                text = activeChart.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("plotly_viewer_title")
              )
              Text(
                text = "Interactive Plotly (${activeIndex + 1}/${charts.size})",
                fontSize = 11.sp,
                color = Color(0xFF93C5FD)
              )
            }
          },
          actions = {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss chart dialog",
                tint = Color(0xFFCBD5E1)
              )
            }
          }
        )
      }
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .navigationBarsPadding()
          .padding(12.dp)
          .testTag("plotly_fullscreen_viewer_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (charts.size > 1) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            charts.forEachIndexed { idx, chart ->
              FilterChip(
                selected = idx == activeIndex,
                onClick = { activeIndex = idx },
                label = { Text("#${idx + 1} ${chart.title}", fontSize = 12.sp, maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                  containerColor = Color(0xFF1E293B),
                  labelColor = Color(0xFFCBD5E1),
                  selectedContainerColor = Color(0xFF2563EB),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
              )
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        ) {
          PlotlyWebViewCanvas(
            chart = activeChart,
            modifier = Modifier.fillMaxSize()
          )
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PlotlyWebViewCanvas(
  chart: GeneratedPlotlyChart,
  modifier: Modifier = Modifier
) {
  val htmlDocument = remember(chart.id, chart.figureJson) {
    buildPlotlyHtmlDocument(chart.figureJson)
  }

  AndroidView(
    factory = { context ->
      WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT
        )
        runCatching {
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.allowFileAccess = false
          settings.allowContentAccess = false
          settings.builtInZoomControls = true
          settings.displayZoomControls = false
          settings.setSupportMultipleWindows(false)
        }
        webViewClient = object : WebViewClient() {
          override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            return true
          }

          override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
            val url = request?.url?.toString()?.lowercase().orEmpty()
            val scheme = request?.url?.scheme?.lowercase().orEmpty()
            if (url.startsWith("https://cdn.plot.ly/")) {
              return null
            }
            if (scheme == "http" || scheme == "https" || scheme == "file" || scheme == "content") {
              return WebResourceResponse("text/plain", "utf-8", 403, "Blocked", emptyMap(), null)
            }
            return null
          }
        }
      }
    },
    update = { webView ->
      val key = chart.id
      if (webView.tag != key) {
        webView.tag = key
        runCatching {
          webView.loadDataWithBaseURL("https://cdn.plot.ly/", htmlDocument, "text/html", "UTF-8", null)
        }
      }
    },
    onRelease = { webView ->
      runCatching {
        webView.stopLoading()
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
      }
    },
    modifier = modifier
  )
}

internal fun buildPlotlyHtmlDocument(figureJson: String): String {
  val jsonB64 = figureJson.encodeUtf8().base64()
  return """<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes" />
  <style>
    html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #ffffff; font-family: sans-serif; overflow: hidden; }
    #chart { width: 100%; height: 100%; position: relative; }
    #tip { position: fixed; display: none; background: rgba(15,23,42,0.92); color: #f8fafc; font-size: 11px; padding: 4px 8px; border-radius: 6px; pointer-events: none; z-index: 20; }
  </style>
</head>
<body>
  <div id="chart"></div>
  <div id="tip"></div>
  <script>
    function decodeUtf8Base64(b64) {
      var bin = atob(b64);
      var bytes = new Uint8Array(bin.length);
      for (var i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      return new TextDecoder("utf-8").decode(bytes);
    }
    var _rendered = false;
    var _fig = null;
    try { _fig = JSON.parse(decodeUtf8Base64("$jsonB64")); } catch (e) { _fig = { data: [], layout: {} }; }

    function renderFallbackSvg(fig) {
      if (_rendered) return;
      _rendered = true;
      var root = document.getElementById("chart");
      root.innerHTML = "";
      var W = root.clientWidth || 360, H = root.clientHeight || 260;
      var padL = 46, padR = 16, padT = 34, padB = 34;
      var pw = Math.max(40, W - padL - padR), ph = Math.max(40, H - padT - padB);
      var ns = "http://www.w3.org/2000/svg";
      var svg = document.createElementNS(ns, "svg");
      svg.setAttribute("viewBox", "0 0 " + W + " " + H);
      svg.setAttribute("width", "100%");
      svg.setAttribute("height", "100%");

      var titleTxt = (fig.layout && fig.layout.title && fig.layout.title.text) ? String(fig.layout.title.text).replace(/<[^>]+>/g, "") : "Interactive Chart";
      var tEl = document.createElementNS(ns, "text");
      tEl.setAttribute("x", W / 2);
      tEl.setAttribute("y", 20);
      tEl.setAttribute("text-anchor", "middle");
      tEl.setAttribute("font-size", "12");
      tEl.setAttribute("font-weight", "bold");
      tEl.setAttribute("fill", "#0f172a");
      tEl.textContent = titleTxt;
      svg.appendChild(tEl);

      var traces = Array.isArray(fig.data) ? fig.data : [];
      var palette = ["#2563eb", "#7c3aed", "#059669", "#d97706", "#db2777", "#0891b2"];
      var tip = document.getElementById("tip");
      function showTip(txt, ev) {
        tip.textContent = txt;
        tip.style.display = "block";
        tip.style.left = Math.min(W - 110, Math.max(8, ev.clientX - 30)) + "px";
        tip.style.top = Math.max(8, ev.clientY - 32) + "px";
      }

      if (traces.length > 0 && traces[0].type === "pie") {
        var vals = (traces[0].values || []).map(Number);
        var lbls = traces[0].labels || vals.map(function(_, i) { return "Item " + (i + 1); });
        var sum = vals.reduce(function(a, b) { return a + (isNaN(b) ? 0 : b); }, 0) || 1;
        var cx = W / 2, cy = padT + ph / 2, r = Math.min(pw, ph) * 0.38, ang = -Math.PI / 2;
        vals.forEach(function(v, i) {
          var da = (v / sum) * Math.PI * 2;
          var x1 = cx + r * Math.cos(ang), y1 = cy + r * Math.sin(ang);
          var x2 = cx + r * Math.cos(ang + da), y2 = cy + r * Math.sin(ang + da);
          var p = document.createElementNS(ns, "path");
          p.setAttribute("d", "M" + cx + "," + cy + " L" + x1 + "," + y1 + " A" + r + "," + r + " 0 " + (da > Math.PI ? 1 : 0) + ",1 " + x2 + "," + y2 + " Z");
          p.setAttribute("fill", palette[i % palette.length]);
          p.setAttribute("stroke", "#ffffff");
          p.onclick = function(ev) { showTip(lbls[i] + ": " + v, ev); };
          svg.appendChild(p);
          ang += da;
        });
        root.appendChild(svg);
        return;
      }

      var allY = [], xLabels = [];
      traces.forEach(function(tr) {
        (tr.y || []).forEach(function(v) { var n = Number(v); if (!isNaN(n)) allY.push(n); });
        if (xLabels.length === 0 && Array.isArray(tr.x)) xLabels = tr.x;
      });
      var minY = allY.length ? Math.min(0, Math.min.apply(null, allY)) : 0;
      var maxY = allY.length ? Math.max.apply(null, allY) : 1;
      if (maxY === minY) maxY = minY + 1;

      for (var g = 0; g <= 4; g++) {
        var gy = padT + ph - (g / 4) * ph;
        var gl = document.createElementNS(ns, "line");
        gl.setAttribute("x1", padL); gl.setAttribute("y1", gy);
        gl.setAttribute("x2", padL + pw); gl.setAttribute("y2", gy);
        gl.setAttribute("stroke", "#e2e8f0");
        svg.appendChild(gl);
        var yLbl = document.createElementNS(ns, "text");
        yLbl.setAttribute("x", padL - 6); yLbl.setAttribute("y", gy + 3);
        yLbl.setAttribute("text-anchor", "end"); yLbl.setAttribute("font-size", "9"); yLbl.setAttribute("fill", "#64748b");
        yLbl.textContent = (minY + (g / 4) * (maxY - minY)).toFixed(1).replace(/\.0$/, "");
        svg.appendChild(yLbl);
      }

      traces.forEach(function(tr, tIdx) {
        var ys = tr.y || [], xs = tr.x || ys.map(function(_, i) { return i; });
        var col = palette[tIdx % palette.length];
        if (tr.type === "bar") {
          var nBars = Math.max(1, ys.length);
          var step = pw / nBars;
          var bw = Math.max(6, (step * 0.7) / traces.length);
          ys.forEach(function(v, i) {
            var num = Number(v);
            if (isNaN(num)) return;
            var bh = ((num - minY) / (maxY - minY)) * ph;
            var bx = padL + i * step + step * 0.15 + tIdx * bw;
            var by = padT + ph - bh;
            var rect = document.createElementNS(ns, "rect");
            rect.setAttribute("x", bx); rect.setAttribute("y", by);
            rect.setAttribute("width", bw); rect.setAttribute("height", Math.max(2, bh));
            rect.setAttribute("rx", "3"); rect.setAttribute("fill", col);
            rect.onclick = function(ev) { showTip(xs[i] + ": " + num, ev); };
            svg.appendChild(rect);
          });
        } else {
          var pts = [];
          ys.forEach(function(v, i) {
            var num = Number(v);
            if (isNaN(num)) return;
            var px = padL + (ys.length <= 1 ? pw / 2 : (i / (ys.length - 1)) * pw);
            var py = padT + ph - ((num - minY) / (maxY - minY)) * ph;
            pts.push(px + "," + py);
            var c = document.createElementNS(ns, "circle");
            c.setAttribute("cx", px); c.setAttribute("cy", py); c.setAttribute("r", "4"); c.setAttribute("fill", col);
            c.onclick = function(ev) { showTip(xs[i] + ": " + num, ev); };
            svg.appendChild(c);
          });
          if (pts.length > 1 && (!tr.mode || tr.mode.indexOf("lines") >= 0 || tr.type === "scatter")) {
            var poly = document.createElementNS(ns, "polyline");
            poly.setAttribute("points", pts.join(" "));
            poly.setAttribute("fill", "none"); poly.setAttribute("stroke", col); poly.setAttribute("stroke-width", "2");
            svg.insertBefore(poly, svg.firstChild.nextSibling);
          }
        }
      });

      var maxXTick = Math.min(xLabels.length, 6);
      for (var k = 0; k < maxXTick; k++) {
        var idx = maxXTick === 1 ? 0 : Math.round(k * (xLabels.length - 1) / (maxXTick - 1));
        var tx = padL + (xLabels.length <= 1 ? pw / 2 : (idx / (xLabels.length - 1)) * pw);
        var xl = document.createElementNS(ns, "text");
        xl.setAttribute("x", tx); xl.setAttribute("y", H - 10);
        xl.setAttribute("text-anchor", "middle"); xl.setAttribute("font-size", "9"); xl.setAttribute("fill", "#475569");
        xl.textContent = String(xLabels[idx]).slice(0, 10);
        svg.appendChild(xl);
      }

      root.appendChild(svg);
    }

    function tryPlotly() {
      if (_rendered || typeof Plotly === "undefined") return;
      _rendered = true;
      var layout = Object.assign({ autosize: true, margin: { l: 42, r: 18, t: 44, b: 40 }, paper_bgcolor: "#ffffff", plot_bgcolor: "#ffffff" }, _fig.layout || {});
      Plotly.newPlot("chart", _fig.data || [], layout, { responsive: true, displaylogo: false, modeBarButtonsToRemove: ["toImage"] })
        .catch(function() { _rendered = false; renderFallbackSvg(_fig); });
    }

    setTimeout(function() { if (!_rendered) renderFallbackSvg(_fig); }, 2500);
  </script>
  <script src="https://cdn.plot.ly/plotly-2.35.2.min.js" onload="tryPlotly()" onerror="renderFallbackSvg(_fig)"></script>
</body>
</html>"""
}
