package com.example

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      MyApplicationTheme {
        GameHostScreen()
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GameHostScreen() {
  val density = LocalDensity.current
  val safeInsets = WindowInsets.safeDrawing
  val topInsetDp = with(density) { safeInsets.getTop(density).toDp().value }
  val bottomInsetDp = with(density) { safeInsets.getBottom(density).toDp().value }
  val gameDescription = stringResource(id = R.string.game_webview_description)

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var isPageLoaded by remember { mutableStateOf(false) }
  val lifecycleOwner = LocalLifecycleOwner.current

  LaunchedEffect(webViewRef, isPageLoaded, topInsetDp, bottomInsetDp) {
    if (isPageLoaded) {
      webViewRef?.evaluateJavascript(
        "if (window.__setSafeInsets) window.__setSafeInsets($topInsetDp, $bottomInsetDp);",
        null,
      )
    }
  }

  DisposableEffect(lifecycleOwner, webViewRef) {
    val observer = LifecycleEventObserver { _, event ->
      val wv = webViewRef ?: return@LifecycleEventObserver
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          wv.onResume()
          wv.resumeTimers()
        }
        Lifecycle.Event.ON_PAUSE -> {
          wv.onPause()
          wv.pauseTimers()
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      webViewRef?.let { wv ->
        wv.stopLoading()
        wv.destroy()
      }
      webViewRef = null
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(DeepNavyBg)
        .testTag("game_webview_container")
        .semantics { contentDescription = gameDescription }
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("game_webview"),
      factory = { context ->
        WebView(context).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          setBackgroundColor(AndroidColor.parseColor("#070C18"))
          overScrollMode = View.OVER_SCROLL_NEVER
          isLongClickable = false
          setOnLongClickListener { true }
          isHapticFeedbackEnabled = false

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_NO_CACHE
          }

          webChromeClient = WebChromeClient()
          webViewClient =
            object : WebViewClient() {
              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                isPageLoaded = true
                view?.evaluateJavascript(
                  "if (window.__setSafeInsets) window.__setSafeInsets($topInsetDp, $bottomInsetDp);",
                  null,
                )
              }
            }

          loadUrl("file:///android_asset/index.html")
          webViewRef = this
        }
      },
    )
  }
}
