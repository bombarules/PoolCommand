package com.poolcommand.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var filePick: ValueCallback<Array<Uri>>? = null
    private val pickRequest = 1

    /** Lets the page hand text (CSV exports, backups) to the Android share sheet. */
    inner class Bridge {
        @JavascriptInterface
        fun share(title: String, text: String) {
            runOnUiThread {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(send, title))
            }
        }

        @JavascriptInterface
        fun keepScreenOn(on: Boolean) {
            runOnUiThread {
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        @JavascriptInterface
        fun version(): String = packageManager.getPackageInfo(packageName, 0).versionName ?: ""

        /** GitHub build number: versionCode is 100 + that number. */
        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun build(): Int = packageManager.getPackageInfo(packageName, 0).versionCode - 100

        /** Opens the new APK's download in the browser. Only this app's own release files are allowed. */
        @JavascriptInterface
        fun openUpdate(url: String) {
            if (!url.startsWith("https://github.com/bombarules/PoolCommand/releases/download/")) return
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (e: ActivityNotFoundException) {
                    // No browser on this phone; nothing to open.
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        val navy = Color.parseColor("#020D2B")
        web.setBackgroundColor(navy)
        window.statusBarColor = navy
        window.navigationBarColor = Color.parseColor("#04123A")
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            // Opens the phone's picker for "Use my own photo".
            override fun onShowFileChooser(
                view: WebView, callback: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams
            ): Boolean {
                filePick?.onReceiveValue(null)
                filePick = callback
                return try {
                    startActivityForResult(params.createIntent(), pickRequest)
                    true
                } catch (e: ActivityNotFoundException) {
                    filePick = null
                    false
                }
            }
        }
        web.addJavascriptInterface(Bridge(), "PoolBridge")
        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickRequest) {
            filePick?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            filePick = null
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Let the page close an open panel first; otherwise leave the app.
        web.evaluateJavascript("window.pcBack ? window.pcBack() : false") { handled ->
            if (handled != "true") {
                if (web.canGoBack()) web.goBack() else finish()
            }
        }
    }
}
