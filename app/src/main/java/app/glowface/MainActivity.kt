package app.glowface

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.content.Intent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView
    private val facebook = "https://m.facebook.com/"
    // Meta retired messenger.com in April 2026; use the web inbox with a desktop browser identity.
    private val messenger = "https://www.facebook.com/messages/"
    private var currentUrl = facebook
    private lateinit var mobileUserAgent: String
    private val desktopUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF11101A.toInt())
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 4, 8, 4)
            setBackgroundColor(0xFF211638.toInt())
        }
        val brand = TextView(this).apply {
            text = "GlowFace"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(3, 0, 6, 0)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(navButton("Facebook") { loadFacebook() })
        header.addView(navButton("Messenger") { loadChats() })
        root.addView(header)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2))

        status = TextView(this).apply {
            text = "Conectando de forma segura…"
            textSize = 10f
            setTextColor(0xFFBDB4D0.toInt())
            setPadding(8, 2, 8, 2)
        }
        root.addView(status)

        web = WebView(this)
        mobileUserAgent = web.settings.userAgentString
            .replace("; wv", "")
            .replace("Version/4.0 ", "")
        web.settings.apply {
            userAgentString = mobileUserAgent
            useWideViewPort = true
            loadWithOverviewMode = true
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(web, true)
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                val host = uri.host?.lowercase() ?: return true
                val allowed = host == "facebook.com" || host.endsWith(".facebook.com") ||
                    host == "messenger.com" || host.endsWith(".messenger.com") ||
                    host == "fbcdn.net" || host.endsWith(".fbcdn.net") ||
                    host == "fbsbx.com" || host.endsWith(".fbsbx.com")
                if (allowed) return false
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: Exception) { true }
            }

            override fun onPageFinished(view: WebView, url: String) {
                currentUrl = url
                status.text = if (url.contains("/messages")) {
                    "Mensajes · ajustes visuales activos"
                } else {
                    "Facebook web · acceso sujeto a Meta"
                }
                if (url.contains("facebook.com")) applyMessengerTweaks(view)
            }
        }
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        load(facebook)
    }

    private fun navButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(0xFF6D45B5.toInt())
        setPadding(7, 1, 7, 1)
        minHeight = 0
        minimumHeight = 32
        minWidth = 0
        minimumWidth = 0
        setOnClickListener { action() }
    }

    private fun applyMessengerTweaks(view: WebView) {
        val script = """
            (function() {
              var styleId = 'glowface-dark-style';
              if (!document.getElementById(styleId)) {
                var style = document.createElement('style');
                style.id = styleId;
                style.textContent = 'html,body,[role=main]{background:#101116!important;color:#e8e8ed!important;color-scheme:dark!important} input,textarea,[contenteditable=true]{background:#202127!important;color:#f1f1f5!important;border-color:#454650!important} a{color:#b9a0ff!important}';
                document.head.appendChild(style);
              }
              var terms = ['open in app','open app','get the app','abrir en la app','abrir aplicación','abrir aplicacion','descargar facebook'];
              document.querySelectorAll('a,button,[role=button],[aria-label]').forEach(function(el) {
                var t = ((el.innerText || '') + ' ' + (el.getAttribute('aria-label') || '')).trim().toLowerCase();
                if (t && terms.some(function(x){ return t.indexOf(x) !== -1; })) el.style.setProperty('display','none','important');
              });
            })();
        """.trimIndent()
        view.evaluateJavascript(script, null)
    }

    private fun loadFacebook() {
        web.settings.userAgentString = mobileUserAgent
        load(facebook)
    }

    private fun loadChats() {
        web.settings.userAgentString = desktopUserAgent
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        load(messenger)
    }

    private fun load(url: String) {
        currentUrl = url
        web.loadUrl(url)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
