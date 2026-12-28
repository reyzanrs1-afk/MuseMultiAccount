package id.muse.multiaccount

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.webkit.*
import android.widget.*

open class WebAccountActivity(private val slot: Int) : Activity() {
    private var accountWebView: WebView? = null
    private var loadingText: TextView? = null
    private var loadingBar: ProgressBar? = null
    private var accountRoot: LinearLayout? = null
    private var lastUrl: String = "https://muse.ai/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebView.setDataDirectorySuffix("muse_account_$slot")
        buildAccountScreen()
        createAndLoadWebView(lastUrl)
    }

    private fun buildAccountScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }
        accountRoot = root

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
        root.addView(loadingBar, LinearLayout.LayoutParams(-1, dp(4)))
        setContentView(root)
    }

    private fun createAndLoadWebView(url: String) {
        val root = accountRoot ?: return
        val web = WebView(this)
        accountWebView = web
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.settings.databaseEnabled = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val target = request?.url ?: return true
                return target.scheme != "https"
            }

            override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: android.graphics.Bitmap?) {
                if (!pageUrl.isNullOrBlank()) lastUrl = pageUrl
                loadingText?.visibility = View.VISIBLE
                loadingText?.text = "Sedang memuat halaman…"
                loadingBar?.visibility = View.VISIBLE
                loadingBar?.progress = 5
            }

            override fun onPageFinished(view: WebView?, pageUrl: String?) {
                loadingBar?.progress = 100
                loadingText?.text = "Halaman selesai dimuat"
                loadingBar?.visibility = View.GONE
                loadingText?.postDelayed({ loadingText?.visibility = View.GONE }, 1800)
            }

            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    loadingBar?.visibility = View.GONE
                    loadingText?.visibility = View.VISIBLE
                    loadingText?.text = "Halaman gagal dimuat. Periksa internet lalu muat ulang."
                }
            }

            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                // Handle a crashed/killed WebView renderer instead of letting the account screen exit.
                view?.let {
                    (it.parent as? android.view.ViewGroup)?.removeView(it)
                    it.destroy()
                }
                accountWebView = null
                showRendererRecovery()
                return true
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
        web.loadUrl(url)
    }

    private fun showRendererRecovery() {
        val root = accountRoot ?: return
        loadingBar?.visibility = View.GONE
        loadingText?.visibility = View.GONE
        val recovery = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        recovery.addView(TextView(this).apply {
            text = "Halaman Muse berhenti sementara. Sesi akun tidak dihapus. Coba muat ulang halaman."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        })
        recovery.addView(Button(this).apply {
            text = "MUAT ULANG"
            setOnClickListener {
                root.removeView(recovery)
                loadingText?.visibility = View.VISIBLE
                loadingText?.text = "Memulihkan halaman…"
                createAndLoadWebView(lastUrl)
            }
        })
        root.addView(recovery, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        val web = accountWebView
        if (web?.canGoBack() == true) web.goBack() else super.onBackPressed()
    }

    override fun onPause() {
        accountWebView?.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        accountWebView?.onResume()
    }

    override fun onDestroy() {
        accountWebView?.apply {
            stopLoading()
            (parent as? android.view.ViewGroup)?.removeView(this)
            destroy()
        }
        accountWebView = null
        super.onDestroy()
    }
}
