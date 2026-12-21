package app.glowmessenger

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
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
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView
    private val inbox = "https://www.facebook.com/messages/"
    private val desktopUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF10131B.toInt())
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 3, 8, 3)
            setBackgroundColor(0xFF191D2B.toInt())
        }
        val brand = TextView(this).apply {
            text = "Glow Messenger"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(3, 0, 6, 0)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(navButton("Bandeja") { web.loadUrl(inbox) })
        header.addView(navButton("Recargar") { web.reload() })
        root.addView(header)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2))
        status = TextView(this).apply {
            text = "Messenger web · acceso sujeto a Meta"
            textSize = 10f
            setTextColor(0xFFB8B9C8.toInt())
            setPadding(8, 2, 8, 2)
        }
        root.addView(status)

        web = WebView(this)
        web.settings.apply {
            userAgentString = desktopUserAgent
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
                    host == "messenger.com" || host.endsWith(".messenger.com") ||
                    host == "meta.com" || host.endsWith(".meta.com") ||
                    host == "fbcdn.net" || host.endsWith(".fbcdn.net") ||
                    host == "fbsbx.com" || host.endsWith(".fbsbx.com") ||
                    host == "facebook.net" || host.endsWith(".facebook.net")
                if (allowed && (uri.scheme == "https" || uri.scheme == "http")) return false
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } catch (_: Exception) { true }
            }

            override fun onPageFinished(view: WebView, url: String) {
                status.text = "Glow Messenger · conectado a Meta"
                applyMessengerAppearance(view)
            }
        }
        root.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        web.loadUrl(inbox)
    }

    private fun navButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 10f
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(0xFF6941C6.toInt())
        setPadding(5, 0, 5, 0)
        minHeight = 0
        minimumHeight = 27
        minWidth = 0
        minimumWidth = 0
        setOnClickListener { action() }
    }

    private fun applyMessengerAppearance(view: WebView) {
        val script = """
            (function() {
              var id = 'glow-messenger-style';
              var css = [
                ':root{color-scheme:dark!important;--web-wash:#18191a!important;--surface-background:#18191a!important;--card-background:#242526!important;--card-background-flat:#242526!important;--comment-background:#3a3b3c!important;--popover-background:#242526!important;--primary-text:#e4e6eb!important;--secondary-text:#b0b3b8!important;--messenger-card-background:#242526!important;--chat-bubble-background:#3a3b3c!important;--chat-bubble-text:#e4e6eb!important}',
                'html,body,#app,#root,#mount_0_0,[role=main],[role=application],[role=grid],[role=dialog],[role=complementary]{background:#18191a!important;color:#e4e6eb!important;color-scheme:dark!important}',
                '[role=main] [role=main],[role=main] [role=grid],[role=main] [role=dialog],[role=gridcell],[data-pagelet]{background-color:#242526!important;color:#e4e6eb!important}',
                'input,textarea,[contenteditable=true],[role=textbox]{background-color:#3a3b3c!important;color:#f1f1f5!important;border-color:#55565a!important;color-scheme:dark!important}',
                'a{color:#c5aaff!important}',
                '[style*="background-color: rgb(255, 255, 255)"],[style*="background: rgb(255, 255, 255)"],[style*="background-color: white"],[style*="background: white"]{background-color:#242526!important;color:#e4e6eb!important}'
              ].join('');
              var style = document.getElementById(id);
              if (!style) {
                style = document.createElement('style');
                style.id = id;
                (document.head || document.documentElement).appendChild(style);
              }
              if (style.textContent !== css) style.textContent = css;
              var terms = ['open in app','open app','get the app','abrir en la app','abrir aplicación','abrir aplicacion','download messenger','descargar messenger'];
              function hidePrompts() {
                document.querySelectorAll('a,button,[role=button],[role=link]').forEach(function(el) {
                  var t = ((el.innerText || '') + ' ' + (el.getAttribute('aria-label') || '') + ' ' + (el.getAttribute('title') || '')).trim().toLowerCase();
                  if (t && terms.some(function(x){ return t.indexOf(x) !== -1; }) && el.style.display !== 'none') el.style.setProperty('display','none','important');
                });
              }
              hidePrompts();
              if (!window.__glowMessengerObserver) {
                window.__glowMessengerObserver = new MutationObserver(hidePrompts);
                window.__glowMessengerObserver.observe(document.documentElement, {childList:true,subtree:true});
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
