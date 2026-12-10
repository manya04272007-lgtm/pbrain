package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color as AndroidColor
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ai.ThreeDSceneId
import java.io.ByteArrayInputStream

private const val ASSET_HOST = "appassets.pbrain.local"
private const val BASE_SCENE_URL = "https://$ASSET_HOST/threejs/index.html"

@Stable
class ThreeDWebController {
  internal var webView: WebView? = null
  private var lastLoadedKey: String? = null

  fun loadScene(sceneId: ThreeDSceneId) {
    if (lastLoadedKey == sceneId.jsKey) return
    lastLoadedKey = sceneId.jsKey
    evaluateJs("window.Pbrain3D && window.Pbrain3D.loadScene('${sceneId.jsKey}')")
  }

  fun setAutoRotate(enabled: Boolean) {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.setAutoRotate($enabled)")
  }

  fun resetCamera() {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.resetCamera()")
  }

  fun zoomIn() {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.zoomIn()")
  }

  fun zoomOut() {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.zoomOut()")
  }

  fun selectCameraPreset(presetIndex: Int) {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.setCameraPreset($presetIndex)")
  }

  fun triggerAction(actionId: String) {
    val safe = actionId.replace("'", "")
    evaluateJs("window.Pbrain3D && window.Pbrain3D.triggerAction('$safe')")
  }

  fun setPaused(paused: Boolean) {
    evaluateJs("window.Pbrain3D && window.Pbrain3D.setPaused($paused)")
  }

  internal fun markInitialLoaded(sceneKey: String) {
    lastLoadedKey = sceneKey
  }

  private fun evaluateJs(script: String) {
    val wv = webView ?: return
    wv.post {
      runCatching { wv.evaluateJavascript(script, null) }
    }
  }
}

@Composable
fun rememberThreeDWebController(): ThreeDWebController {
  return remember { ThreeDWebController() }
}

private class ThreeDAndroidBridge(
  private val onSceneReady: (String) -> Unit,
  private val onToggleFullscreenFallback: () -> Unit
) {
  @JavascriptInterface
  fun onSceneReady(sceneKey: String) {
    onSceneReady.invoke(sceneKey)
  }

  @JavascriptInterface
  fun onToggleFullscreenFallback() {
    onToggleFullscreenFallback.invoke()
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeDWebViewCanvas(
  sceneId: ThreeDSceneId,
  controller: ThreeDWebController,
  onSceneReady: (String) -> Unit,
  modifier: Modifier = Modifier,
  onToggleExpandedFallback: (() -> Unit)? = null
) {
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner, controller) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          controller.setPaused(true)
          runCatching { controller.webView?.onPause() }
        }
        Lifecycle.Event.ON_RESUME -> {
          runCatching { controller.webView?.onResume() }
          controller.setPaused(false)
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val fullscreenHolder = remember {
    object {
      var dialog: Dialog? = null
      var callback: WebChromeClient.CustomViewCallback? = null
    }
  }

  val dismissFullscreenOverlay: () -> Unit = {
    runCatching { fullscreenHolder.dialog?.dismiss() }
    fullscreenHolder.dialog = null
    runCatching { fullscreenHolder.callback?.onCustomViewHidden() }
    fullscreenHolder.callback = null
  }

  DisposableEffect(Unit) {
    onDispose { dismissFullscreenOverlay() }
  }

  AndroidView(
    modifier = modifier,
    factory = { ctx ->
      createConfiguredThreeDWebView(
        context = ctx,
        initialScene = sceneId,
        controller = controller,
        onSceneReady = onSceneReady,
        onToggleExpandedFallback = { onToggleExpandedFallback?.invoke() },
        onShowFullscreenView = { customView, callback ->
          dismissFullscreenOverlay()
          fullscreenHolder.callback = callback
          val container = FrameLayout(ctx).apply {
            setBackgroundColor(AndroidColor.parseColor("#0B1220"))
            addView(
              customView,
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
              )
            )
          }
          fullscreenHolder.dialog = Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
            setContentView(container)
            setOnDismissListener {
              fullscreenHolder.dialog = null
              runCatching { fullscreenHolder.callback?.onCustomViewHidden() }
              fullscreenHolder.callback = null
            }
            show()
          }
        },
        onHideFullscreenView = {
          dismissFullscreenOverlay()
        }
      )
    },
    update = { webView ->
      controller.webView = webView
      controller.loadScene(sceneId)
    },
    onRelease = { webView ->
      dismissFullscreenOverlay()
      controller.webView = null
      runCatching {
        webView.stopLoading()
        webView.removeJavascriptInterface("AndroidBridge")
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
      }
    }
  )
}

@SuppressLint("SetJavaScriptEnabled")
private fun createConfiguredThreeDWebView(
  context: Context,
  initialScene: ThreeDSceneId,
  controller: ThreeDWebController,
  onSceneReady: (String) -> Unit,
  onToggleExpandedFallback: () -> Unit,
  onShowFullscreenView: (View, WebChromeClient.CustomViewCallback?) -> Unit,
  onHideFullscreenView: () -> Unit
): WebView {
  val appCtx = context.applicationContext
  return WebView(context).apply {
    setBackgroundColor(AndroidColor.parseColor("#0B1220"))
    isVerticalScrollBarEnabled = false
    isHorizontalScrollBarEnabled = false

    runCatching {
      settings.javaScriptEnabled = true
      settings.domStorageEnabled = true
      settings.allowFileAccess = false
      settings.allowContentAccess = false
      settings.cacheMode = WebSettings.LOAD_DEFAULT
      settings.useWideViewPort = true
      settings.loadWithOverviewMode = true
      settings.setSupportZoom(false)
      settings.builtInZoomControls = false
      settings.displayZoomControls = false
      settings.mediaPlaybackRequiresUserGesture = true
    }

    webChromeClient = object : WebChromeClient() {
      override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (view != null) {
          onShowFullscreenView(view, callback)
        } else {
          onToggleExpandedFallback()
        }
      }

      override fun onHideCustomView() {
        onHideFullscreenView()
      }
    }
    webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val url = request?.url?.toString().orEmpty()
        return !url.startsWith("https://$ASSET_HOST/")
      }

      override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest?
      ): WebResourceResponse? {
        val uri = request?.url ?: return null
        if (uri.scheme != "https" || uri.host != ASSET_HOST) {
          return WebResourceResponse(
            "text/plain",
            "utf-8",
            403,
            "Blocked external request",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
          )
        }
        val rawPath = uri.path?.trimStart('/').orEmpty()
        if (rawPath.isBlank() || rawPath.contains("..") || !rawPath.startsWith("threejs/")) {
          return WebResourceResponse(
            "text/plain",
            "utf-8",
            404,
            "Not found",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
          )
        }
        return runCatching {
          val stream = appCtx.assets.open(rawPath)
          WebResourceResponse(mimeTypeForPath(rawPath), "utf-8", stream)
        }.getOrElse {
          WebResourceResponse(
            "text/plain",
            "utf-8",
            404,
            "Asset not found",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
          )
        }
      }
    }

    addJavascriptInterface(
      ThreeDAndroidBridge(
        onSceneReady = { sceneKey ->
          post { onSceneReady(sceneKey) }
        },
        onToggleFullscreenFallback = {
          post { onToggleExpandedFallback() }
        }
      ),
      "AndroidBridge"
    )

    controller.webView = this
    controller.markInitialLoaded(initialScene.jsKey)
    runCatching {
      loadUrl("$BASE_SCENE_URL?scene=${initialScene.jsKey}")
    }
  }
}

private fun mimeTypeForPath(path: String): String = when {
  path.endsWith(".html") -> "text/html"
  path.endsWith(".js") -> "application/javascript"
  path.endsWith(".css") -> "text/css"
  path.endsWith(".json") -> "application/json"
  else -> "application/octet-stream"
}
