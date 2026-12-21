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
    private lateinit var mobileUserAgent: String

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
            setPadding(8, 3, 8, 3)
            setBackgroundColor(0xFF211638.toInt())
        }
        val brand = TextView(this).apply {
            text = "GlowFace"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(3, 0, 6, 0)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(navButton("Facebook") { web.loadUrl(facebook) })
        header.addView(navButton("Recargar") { web.reload() })
        root.addView(header)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2))
        status = TextView(this).apply {
            text = "Facebook web · acceso sujeto a Meta"
            textSize = 10f
            setTextColor(0xFFBDB4D0.toInt())
            setPadding(8, 2, 8, 2)
        }
        root.addView(status)

        web = WebView(this)
        mobileUserAgent = web.settings.userAgentString.replace("; wv", "").replace("Version/4.0 ", "")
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
        if (android.os.Build.VERSION.SDK_INT >= 23) web.setLayerType(View.LAYER_TYPE_HARDWARE, null)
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
                    host == "fbcdn.net" || host.endsWith(".fbcdn.net") ||
                    host == "fbsbx.com" || host.endsWith(".fbsbx.com")
                if (allowed && (uri.scheme == "https" || uri.scheme == "http")) return false
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: Exception) { true }
            }

            override fun onPageFinished(view: WebView, url: String) {
                status.text = "Facebook web · acceso sujeto a Meta"
                hideOpenAppPrompt(view)
            }
        }
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        web.loadUrl(facebook)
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

    private fun hideOpenAppPrompt(view: WebView) {
        val script = """
            (function() {
              var terms = ['open in app','open app','get the app','abrir en la app','abrir aplicación','abrir aplicacion','descargar facebook'];
              function hidePrompts() {
                document.querySelectorAll('a,button,[role=button],[role=link]').forEach(function(el) {
                  var t = ((el.innerText || '') + ' ' + (el.getAttribute('aria-label') || '') + ' ' + (el.getAttribute('title') || '')).trim().toLowerCase();
                  if (t && terms.some(function(x){ return t.indexOf(x) !== -1; }) && el.style.display !== 'none') {
                    el.style.setProperty('display','none','important');
                    el.setAttribute('aria-hidden','true');
                  }
                });
              }
              hidePrompts();
              if (!window.__glowFacePromptObserver) {
                window.__glowFacePromptObserver = new MutationObserver(hidePrompts);
                window.__glowFacePromptObserver.observe(document.documentElement, {childList:true,subtree:true});
              }
            })();
        """.trimIndent()
        view.evaluateJavascript(script, null)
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
