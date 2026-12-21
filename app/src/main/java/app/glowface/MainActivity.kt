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
    // Keep the desktop identity: it is currently the route that exposes the web inbox.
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
            setPadding(6, 2, 6, 2)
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
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            web.setLayerType(View.LAYER_TYPE_HARDWARE, null)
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
                val isMessenger = url.contains("/messages") || url.contains("messenger.com")
                status.text = if (isMessenger) {
                    "Messenger · tema oscuro"
                } else {
                    "Facebook web · acceso sujeto a Meta"
                }
                if (isMessenger) applyMessengerTweaks(view) else removeMessengerTweaks(view)
            }
        }
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        load(facebook)
    }

    private fun navButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 10f
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(0xFF6D45B5.toInt())
        setPadding(5, 0, 5, 0)
        minHeight = 0
        minimumHeight = 27
        minWidth = 0
        minimumWidth = 0
        setOnClickListener { action() }
    }

    private fun applyMessengerTweaks(view: WebView) {
        // CSS persistente: también alcanza los paneles y mensajes que Messenger
        // incorpora después de cargar la página, sin recorrer el DOM repetidamente.
        val script = """
            (function() {
              var id = 'glowface-messenger-dark';
              var css = [
                ':root{color-scheme:dark!important;--web-wash:#18191a!important;--surface-background:#18191a!important;--card-background:#242526!important;--card-background-flat:#242526!important;--comment-background:#3a3b3c!important;--popover-background:#242526!important;--primary-text:#e4e6eb!important;--secondary-text:#b0b3b8!important;--primary-button-background:#0866ff!important;--messenger-card-background:#242526!important;--chat-bubble-background:#3a3b3c!important;--chat-bubble-text:#e4e6eb!important}',
                'html,body,#app,#root,#mount_0_0,[role=main],[role=application],[role=grid],[role=dialog],[role=complementary]{background:#18191a!important;color:#e4e6eb!important;color-scheme:dark!important}',
                '[role=main] [role=main],[role=main] [role=grid],[role=main] [role=dialog],[role=gridcell],[data-pagelet]{background-color:#242526!important;color:#e4e6eb!important}',
                '[role=main] [role=main] [role=main]{background-color:#18191a!important}',
                'input,textarea,[contenteditable=true],[role=textbox]{background-color:#3a3b3c!important;color:#f1f1f5!important;border-color:#55565a!important;color-scheme:dark!important}',
                'a{color:#c5aaff!important}',
                '[style*="background-color: rgb(255, 255, 255)"],[style*="background: rgb(255, 255, 255)"],[style*="background-color: rgb(255,255,255)"],[style*="background: rgb(255,255,255)"]{background-color:#242526!important;color:#e4e6eb!important}',
                '[style*="background-color: white"],[style*="background: white"]{background-color:#242526!important;color:#e4e6eb!important}',
                '[style*="color: rgb(5, 5, 5)"],[style*="color: rgb(0, 0, 0)"]{color:#e4e6eb!important}'
              ].join('');
              var style = document.getElementById(id);
              if (!style) {
                style = document.createElement('style');
                style.id = id;
                (document.head || document.documentElement).appendChild(style);
              }
              if (style.textContent !== css) style.textContent = css;
              var terms = ['open in app','open app','get the app','abrir en la app','abrir aplicación','abrir aplicacion','descargar facebook'];
              document.querySelectorAll('a,button,[role=button]').forEach(function(el) {
                var t = ((el.innerText || '') + ' ' + (el.getAttribute('aria-label') || '')).trim().toLowerCase();
                if (t && terms.some(function(x){ return t.indexOf(x) !== -1; })) el.style.setProperty('display','none','important');
              });
            })();
        """.trimIndent()
        view.evaluateJavascript(script, null)
    }

    private fun removeMessengerTweaks(view: WebView) {
        view.evaluateJavascript(
            "var s=document.getElementById('glowface-messenger-dark');if(s)s.remove();",
            null
        )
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
