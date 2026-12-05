package com.pixel.callreminderprototype.platform.webview

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader

/**
 * Creates the bundled Remindo WebView with the established settings and clients.
 *
 * Activity-specific file selection remains a callback so Activity Result ownership
 * and the existing request code stay in MainActivity during this migration.
 */
internal object RemindoWebViewFactory {
    fun create(
        activity: Activity,
        javascriptBridge: Any,
        fileChooserHandler: (
            ValueCallback<Array<Uri>>?,
            WebChromeClient.FileChooserParams?
        ) -> Boolean
    ): WebView {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(activity))
            .build()

        return WebView(activity).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            addJavascriptInterface(javascriptBridge, "RemindoNative")
            webChromeClient = object : WebChromeClient() {
                override fun fileChooserHandler(
                    view: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean = fileChooserHandler(callback, params)
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): android.webkit.WebResourceResponse? {
                    val requestUrl = request?.url ?: return null
                    return assetLoader.shouldInterceptRequest(requestUrl)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    return if (uri.scheme == "https" || uri.scheme == "http") {
                        try {
                            activity.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            true
                        } catch (_: Exception) {
                            false
                        }
                    } else false
                }
            }
        }
    }
}
