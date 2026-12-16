
package com.gilatoai.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

// Android persistent storage bridge
class SettingsBridge(context: Context) {

    private val preferences = context.getSharedPreferences(
        "GilatoAISettings",
        Context.MODE_PRIVATE
    )

    @JavascriptInterface
    fun get(key: String): String? {
        if (key != "gilato_backend" &&
            key != "gilato_access" &&
            key != "gilato_profile_v1" &&
            key != "gilato_learning_v1") return null

        return preferences.getString(key, null)
    }

    @JavascriptInterface
    fun set(key: String, value: String): Boolean {
        if (key != "gilato_backend" &&
            key != "gilato_access" &&
            key != "gilato_profile_v1" &&
            key != "gilato_learning_v1") return false

        return preferences.edit()
            .putString(key, value)
            .commit()
    }
}

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private var pendingRequest: PermissionRequest? = null

    private val microphoneLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            val request = pendingRequest
            pendingRequest = null

            if (granted && request != null) {
                request.grant(
                    arrayOf<String>(
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE
                    )
                )
            } else {
                request?.deny()
            }
        }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Immersive full-screen mode: hide status and navigation bars while the
        // app is active. Android can reveal them temporarily with a system swipe.
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        webView = WebView(this)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = true
            allowContentAccess = true
        }

        // Connect JavaScript to Android storage
        webView.addJavascriptInterface(
            SettingsBridge(this),
            "GilatoSettings"
        )

        webView.webViewClient = WebViewClient()

        webView.webChromeClient = object : WebChromeClient() {

            override fun onPermissionRequest(
                request: PermissionRequest
            ) {
                runOnUiThread {

                    val audioRequested =
                        request.resources.contains(
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE
                        )

                    if (!audioRequested) {
                        request.deny()
                        return@runOnUiThread
                    }

                    val granted =
                        checkSelfPermission(
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                    if (granted) {
                        request.grant(
                            arrayOf<String>(
                                PermissionRequest.RESOURCE_AUDIO_CAPTURE
                            )
                        )
                    } else {
                        pendingRequest = request
                        microphoneLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                }
            }
        }

        setContentView(webView)

        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        pendingRequest?.deny()
        pendingRequest = null

        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }

        super.onDestroy()
    }
}
