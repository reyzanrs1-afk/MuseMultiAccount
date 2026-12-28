package id.muse.multiaccount

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.webkit.*
import android.widget.*
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import java.util.concurrent.Executor

open class WebAccountActivity(private val slot:Int) : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Each account Activity runs in its own Android process. A unique data suffix
        // isolates WebView cookies, local storage and cache for that account.
        WebView.setDataDirectorySuffix("muse_account_$slot")
        val root = LinearLayout(this).apply { orientation=1; setBackgroundColor(Color.WHITE) }
        val bar = TextView(this).apply {
            text = "MUSE AI  •  AKUN $slot     |     Kembali"
            textSize=16f; setPadding(16,16,16,16); setTextColor(Color.BLACK)
            setOnClickListener { finish() }
        }
        root.addView(bar)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view:WebView?, request:WebResourceRequest?):Boolean {
                val url=request?.url ?: return true
                return !(url.scheme=="https" && (url.host=="muse.ai" || url.host?.endsWith(".muse.ai")==true))
            }
        }
        web.webChromeClient = WebChromeClient()
        root.addView(web, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        applyProxyThenLoad(web)
    }
    private fun applyProxyThenLoad(web:WebView) {
        val p=getSharedPreferences("proxy", MODE_PRIVATE)
        val host=p.getString("host","") ?: ""
        val port=p.getString("port","") ?: ""
        if (host.isNotBlank() && port.toIntOrNull()!=null && WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            val config=ProxyConfig.Builder().addProxyRule("$host:${port}").addBypassRule("localhost").build()
            ProxyController.getInstance().setProxyOverride(config, Executor { it.run() }) {
                web.loadUrl("https://muse.ai/")
            }
        } else web.loadUrl("https://muse.ai/")
    }
    override fun onBackPressed() {
        val w=(findViewById<LinearLayout>(android.R.id.content).getChildAt(0) as? LinearLayout)
        val web=w?.getChildAt(1) as? WebView
        if (web?.canGoBack()==true) web.goBack() else super.onBackPressed()
    }
    override fun onDestroy() {
        (findViewById<LinearLayout>(android.R.id.content).getChildAt(0) as? LinearLayout)
            ?.let { it.getChildAt(1) as? WebView }?.apply { stopLoading(); destroy() }
        super.onDestroy()
    }
}
