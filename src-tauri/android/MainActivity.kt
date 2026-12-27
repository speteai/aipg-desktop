package io.github.speteai.aipgmobile

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

// Replaces the generated MainActivity (copied over it in CI).
// Android draws the app under the status bar and the navigation bar. The page
// is kept out of both, and out of the way of the keyboard, by padding the
// content view with those insets; the padding shows the ground colour of the
// chosen theme.
class MainActivity : TauriActivity() {
  private fun bars() = getSharedPreferences("bars", Context.MODE_PRIVATE)
  private fun barColor() = bars().getInt("color", Color.parseColor("#141311"))
  private fun barBright() = bars().getBoolean("bright", false)

  // `bright`: a light ground, so the signs in both bars are drawn dark.
  private fun paintBars(color: Int, bright: Boolean) {
    window.decorView.setBackgroundColor(color)
    val c = WindowCompat.getInsetsController(window, window.decorView)
    c.isAppearanceLightStatusBars = bright
    c.isAppearanceLightNavigationBars = bright
  }

  // The page names the ground colour of its theme (theme.js). It is kept, so the
  // next start has the right colour before the page is there.
  inner class AppBars {
    @JavascriptInterface
    fun set(color: String, bright: Boolean) {
      val c = try { Color.parseColor(color) } catch (e: IllegalArgumentException) { return }
      bars().edit().putInt("color", c).putBoolean("bright", bright).apply()
      runOnUiThread { paintBars(c, bright) }
    }
  }

  // The web view is white until the page has drawn; give it the ground colour of
  // the theme so the start does not flash. Runs before the page is loaded.
  override fun onWebViewCreate(webView: WebView) {
    webView.setBackgroundColor(barColor())
    webView.addJavascriptInterface(AppBars(), "AppBars")
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge(
      SystemBarStyle.dark(Color.TRANSPARENT),
      SystemBarStyle.dark(Color.TRANSPARENT)
    )
    super.onCreate(savedInstanceState)
    paintBars(barColor(), barBright())
    val content = findViewById<View>(android.R.id.content)
    ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
      val i = insets.getInsets(
        WindowInsetsCompat.Type.systemBars() or
          WindowInsetsCompat.Type.displayCutout() or
          WindowInsetsCompat.Type.ime()
      )
      v.setPadding(i.left, i.top, i.right, i.bottom)
      WindowInsetsCompat.CONSUMED
    }
  }
}
