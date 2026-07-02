package sch.id.smkdukep.siakad

import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    // 🔥 URL SIAKAD YANG BENAR (tanpa /siakad/login)
    private val siakadUrl = "https://smkdukep.sch.id"
    private val allowedDomain = "smkdukep.sch.id"

    private val mainHandler = Handler(Looper.getMainLooper())
    private var isOfflineMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)

        setupWebView()
        setupSwipeRefresh()

        // 🔥 Cek internet
        if (isNetworkAvailable()) {
            isOfflineMode = false
            webView.loadUrl(siakadUrl)
        } else {
            isOfflineMode = true
            showNoInternetPage()
        }
    }

    /**
     * 🔥 CEK KONEKSI INTERNET - LEBIH AKURAT
     */
    private fun isNetworkAvailable(): Boolean {
        try {
            val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val network = connectivityManager.activeNetwork
                val capabilities = connectivityManager.getNetworkCapabilities(network)
                return capabilities != null && (
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                ) && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            } else {
                @Suppress("DEPRECATION")
                val networkInfo = connectivityManager.activeNetworkInfo
                return networkInfo != null && networkInfo.isConnected && networkInfo.isAvailable
            }
        } catch (e: Exception) {
            // 🔥 Jika error, asumsikan internet tersedia (agar tidak selalu offline)
            return true
        }
    }

    /**
     * 🔥 SETUP PULL TO REFRESH
     */
    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            // Cek internet saat refresh
            if (isNetworkAvailable()) {
                isOfflineMode = false
                webView.reload()
            } else {
                isOfflineMode = true
                showNoInternetPage()
                Toast.makeText(this, "⚠️ Tidak ada koneksi internet", Toast.LENGTH_SHORT).show()
            }
            swipeRefreshLayout.isRefreshing = false
        }
        swipeRefreshLayout.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }

    /**
     * 🔥 TAMPILKAN HALAMAN OFFLINE
     */
    private fun showNoInternetPage() {
        isOfflineMode = true
        val noInternetHtml = """
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        height: 100vh;
                        margin: 0;
                    }
                    .container {
                        text-align: center;
                        padding: 40px;
                        background: white;
                        border-radius: 20px;
                        box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                        max-width: 90%;
                        width: 350px;
                    }
                    .icon { font-size: 80px; margin-bottom: 20px; }
                    h1 { color: #333; margin-bottom: 10px; font-size: 24px; }
                    p { color: #666; margin-bottom: 20px; line-height: 1.6; }
                    button {
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        color: white;
                        border: none;
                        padding: 12px 30px;
                        font-size: 16px;
                        border-radius: 30px;
                        cursor: pointer;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="icon">🌐</div>
                    <h1>Tidak Ada Koneksi Internet</h1>
                    <p>Periksa kembali koneksi internet Anda dan pastikan Anda terhubung ke jaringan.</p>
                    <button onclick="window.location.reload()">Coba Lagi</button>
                </div>
            </body>
            </html>
        """.trimIndent()
        
        webView.loadDataWithBaseURL(null, noInternetHtml, "text/html", "UTF-8", null)
    }

    /**
     * 🔥 SETUP WEBVIEW - MODE BEBAS
     */
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                if (url == null) return false
                
                // 🔥 Jika tidak ada internet, tampilkan offline
                if (!isNetworkAvailable()) {
                    showNoInternetPage()
                    return true
                }
                
                // 🔒 hanya domain sekolah
                if (!url.contains(allowedDomain)) {
                    Toast.makeText(this@MainActivity, "Akses ke domain lain tidak diizinkan", Toast.LENGTH_SHORT).show()
                    return true
                }
                
                view?.loadUrl(url)
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                swipeRefreshLayout.isRefreshing = false
                
                // 🔥 Jika offline mode dan berhasil load, matikan offline mode
                if (isOfflineMode && isNetworkAvailable()) {
                    isOfflineMode = false
                }
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                // 🔥 Hanya tampilkan offline jika benar-benar tidak ada koneksi
                if (!isNetworkAvailable()) {
                    showNoInternetPage()
                } else {
                    // 🔥 Jika ada internet tapi error, tampilkan pesan error
                    Toast.makeText(this@MainActivity, "⚠️ Gagal memuat halaman: $description", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 🔥 TOMBOL BACK - NAVIGASI WEBVIEW
     */
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            showExitConfirmation()
        }
    }

    /**
     * 🔥 KONFIRMASI KELUAR
     */
    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari aplikasi SIAKAD?")
            .setPositiveButton("Ya") { _, _ ->
                finishAffinity()
            }
            .setNegativeButton("Batal", null)
            .setCancelable(false)
            .show()
    }

    /**
     * 🔥 CEK KONEKSI SAAT RESUME
     */
    override fun onResume() {
        super.onResume()
        
        // 🔥 Jika internet tersedia dan sedang offline, reload
        if (isNetworkAvailable() && isOfflineMode) {
            isOfflineMode = false
            webView.loadUrl(siakadUrl)
        } else if (!isNetworkAvailable() && !isOfflineMode) {
            isOfflineMode = true
            showNoInternetPage()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
    }
}
