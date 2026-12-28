package id.muse.multiaccount

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import java.util.concurrent.Executor

open class WebAccountActivity(private val slot: Int) : Activity() {
    private var accountWebView: WebView? = null
    private var loadingText: TextView? = null
    private var loadingBar: ProgressBar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebView.setDataDirectorySuffix("muse_account_$slot")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val bar = TextView(this).apply {
            text = "‹  KEMBALI       MUSE AI • AKUN $slot"
            textSize = 16f
            setPadding(16, 16, 16, 16)
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_VERTICAL
            setOnClickListener { finish() }
        }
        root.addView(bar)

        loadingText = TextView(this).apply {
            text = "Menghubungkan ke Muse AI…"
            textSize = 12f
            setTextColor(Color.rgb(45, 65, 100))
            setPadding(16, 8, 16, 4)
        }
        root.addView(loadingText)

        loadingBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
        }
        root.addView(loadingBar, LinearLayout.LayoutParams(-1,  dp(4)))

        val web = WebView(this)
        accountWebView = web
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url ?: return true
                // Login providers may use a separate HTTPS domain. Allow secure redirects.
                return url.scheme != "https"
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                loadingText?.visibility = View.VISIBLE
                loadingText?.text = "Sedang memuat halaman…"
                loadingBar?.visibility = View.VISIBLE
                loadingBar?.progress = 5
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loadingBar?.progress = 100
                loadingText?.text = "Halaman selesai dimuat"
                loadingBar?.visibility = View.GONE
                loadingText?.postDelayed({
                    loadingText?.visibility = View.GONE
                }, 1800)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    loadingBar?.visibility = View.GONE
                    loadingText?.visibility = View.VISIBLE
                    loadingText?.text = "Halaman gagal dimuat. Periksa internet lalu muat ulang."
                }
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadingBar?.progress = newProgress
                if (newProgress < 100) {
                    loadingBar?.visibility = View.VISIBLE
                    loadingText?.visibility = View.VISIBLE
                    loadingText?.text = "Memuat Muse AI… $newProgress%"
                }
            }
        }

        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        applyProxyThenLoad(web)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun applyProxyThenLoad(web: WebView) {
        val p = getSharedPreferences("proxy", MODE_PRIVATE)
        val host = p.getString("host", "") ?: ""
        val port = p.getString("port", "") ?: ""
        if (host.isNotBlank() && port.toIntOrNull() != null &&
            WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)
        ) {
            val config = ProxyConfig.Builder()
                .addProxyRule("$host:$port")
                .addBypassRule("localhost")
                .build()
            ProxyController.getInstance().setProxyOverride(config, Executor { it.run() }) {
                web.loadUrl("https://muse.ai/")
            }
        } else {
            web.loadUrl("https://muse.ai/")
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        val web = accountWebView
        if (web?.canGoBack() == true) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        accountWebView?.apply {
            stopLoading()
            destroy()
        }
        accountWebView = null
        super.onDestroy()
    }
}
