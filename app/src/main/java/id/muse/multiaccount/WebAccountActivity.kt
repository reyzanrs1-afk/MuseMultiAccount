package id.muse.multiaccount

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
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
            setOnClickListener { returnToAccountList() }
        }
        root.addView(bar)

        loadingText = TextView(this).apply {
            text = "Memeriksa koneksi akun…"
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

        val web = WebView(this)
        accountWebView = web
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url ?: return true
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
                loadingText?.postDelayed({ loadingText?.visibility = View.GONE }, 1800)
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

            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                accountWebView = null
                showWebViewRecovery()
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
        setContentView(root)
        checkConnectionProfileThenLoad(web)
    }

    private fun checkConnectionProfileThenLoad(web: WebView) {
        val prefs = getSharedPreferences("connection_profiles", MODE_PRIVATE)
        val key = "vpn_at_first_open_$slot"
        val currentVpn = isVpnActive()
        if (!prefs.contains(key)) {
            prefs.edit().putBoolean(key, currentVpn).apply()
            loadMuse(web)
            return
        }

        val firstVpn = prefs.getBoolean(key, false)
        if (firstVpn != currentVpn) {
            val firstLabel = if (firstVpn) "VPN aktif" else "VPN tidak aktif"
            val nowLabel = if (currentVpn) "VPN aktif" else "VPN tidak aktif"
            AlertDialog.Builder(this)
                .setTitle("Koneksi akun berubah")
                .setMessage("Saat profil koneksi Akun $slot pertama kali dicatat: $firstLabel.\nSekarang: $nowLabel.\n\nAplikasi hanya dapat mendeteksi status VPN, bukan menyimpan negara atau jalur VPN. Lanjutkan jika perubahan ini memang kamu inginkan.")
                .setPositiveButton("Lanjutkan") { _, _ -> loadMuse(web) }
                .setNegativeButton("Kembali") { _, _ -> finish() }
                .setCancelable(false)
                .show()
        } else {
            loadMuse(web)
        }
    }

    private fun isVpnActive(): Boolean {
        val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }

    private fun loadMuse(web: WebView) {
        val prefs = getSharedPreferences("proxy", MODE_PRIVATE)
        val host = prefs.getString("host", "") ?: ""
        val port = prefs.getString("port", "") ?: ""
        if (host.isNotBlank() && port.toIntOrNull() != null &&
            WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)
        ) {
            val config = ProxyConfig.Builder().addProxyRule("$host:$port")
                .addBypassRule("localhost").build()
            ProxyController.getInstance().setProxyOverride(config, Executor { it.run() }) {
                web.loadUrl("https://muse.ai/")
            }
        } else {
            web.loadUrl("https://muse.ai/")
        }
    }

    private fun showWebViewRecovery() {
        if (isFinishing) return
        AlertDialog.Builder(this)
            .setTitle("Halaman Muse terhenti")
            .setMessage("Komponen halaman mengalami gangguan. Muat ulang halaman untuk mencoba kembali.")
            .setPositiveButton("Muat ulang") { _, _ -> recreate() }
            .setNegativeButton("Kembali") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun returnToAccountList() {
        // Re-open the account list if Android reclaimed its process while this
        // account WebView was active. CLEAR_TOP avoids stacking duplicate lists.
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        val web = accountWebView
        if (web?.canGoBack() == true) web.goBack() else returnToAccountList()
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
