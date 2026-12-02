package com.coratcoret.app

import android.app.Activity
import android.content.ContentValues
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.webkit.*
import android.widget.Toast
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var stopped = false

    inner class Bridge {
        @JavascriptInterface
        fun savePng(name: String, b64: String) {
            val msg = try {
                val v = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CoratCoret")
                }
                val u = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v)!!
                contentResolver.openOutputStream(u)!!.use { it.write(Base64.decode(b64, Base64.DEFAULT)) }
                "Gambar tersimpan di Galeri 🎉"
            } catch (e: Exception) { "Gagal menyimpan gambar" }
            runOnUiThread { Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show() }
        }

        @JavascriptInterface
        fun exit() { runOnUiThread { finishAndRemoveTask() } }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.statusBarColor = 0xFF7ED6F7.toInt()
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(Bridge(), "Android")
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)
        }
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    override fun onStop() { super.onStop(); stopped = true }

    override fun onStart() {
        super.onStart()
        if (stopped) { stopped = false; web.evaluateJavascript("window.lockApp&&lockApp()", null) }
    }

    // Tombol kembali tidak pernah langsung keluar: selalu lewat gerbang orang tua di JavaScript
    @Suppress("DEPRECATION")
    override fun onBackPressed() { web.evaluateJavascript("window.back&&back()", null) }
}
