package sch.id.smkdukep.siakad  // 🔥 GANTI PACKAGE NAME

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
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout  // 🔥 Tambahkan dependency

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout  // 🔥 Untuk pull to refresh

    private val siakadUrl = "https://smkdukep.sch.id"  // 🔥 GANTI URL SIAKAD
    private val allowedDomain = "smkdukep.sch.id"

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)  // 🔥 Tambahkan di layout

        setupWebView()
        setupSwipeRefresh()  // 🔥 Setup pull to refresh

        // 🔥 CEK INTERNET
        if (isNetworkAvailable()) {
            webView.loadUrl(siakadUrl)
        } else {
            showNoInternetPage()
        }
    }

    /**
     * 🔥 Setup Pull to Refresh
     */
    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            webView.reload()  // Refresh halaman
            swipeRefreshLayout.isRefreshing = false  // Sembunyikan loading
        }
        
        // Warna loading (opsional)
        swipeRefreshLayout.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }

    /**
     * Cek koneksi internet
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
                )
            } else {
                @Suppress("DEPRECATION")
                val networkInfo = connectivityManager.activeNetworkInfo
                return networkInfo != null && networkInfo.isConnected
            }
        } catch (e: Exception) {
            return false
        }
    }

    /**
     * Tampilkan halaman no internet
     */
    private fun showNoInternetPage() {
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
                    <button onclick="location.reload()">Coba Lagi</button>
                </div>
            </body>
            </html>
        """.trimIndent()
        
        webView.loadDataWithBaseURL(null, noInternetHtml, "text/html", "UTF-8", null)
        Toast.makeText(this, "⚠️ Tidak ada koneksi internet", Toast.LENGTH_LONG).show()
    }

    /**
     * 🔥 Setup WebView - Mode BEBAS (tanpa lock task, tanpa blokir screenshot)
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
            setSupportZoom(true)  // 🔥 Boleh zoom
            builtInZoomControls = true  // 🔥 Boleh zoom
            displayZoomControls = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {

                if (url == null) return false

                // 🔒 hanya domain sekolah
                if (!url.contains(allowedDomain)) {
                    return true
                }

                view?.loadUrl(url)
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // 🔥 Sembunyikan loading
                swipeRefreshLayout.isRefreshing = false
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                if (!isNetworkAvailable()) {
                    showNoInternetPage()
                }
            }
        }
    }

    /**
     * 🔥 Tombol Back untuk navigasi WebView (bisa balik halaman)
     */
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()  // 🔥 Kembali ke halaman sebelumnya
        } else {
            // Jika sudah di halaman pertama, baru konfirmasi keluar
            showExitConfirmation()
        }
    }

    /**
     * 🔥 Konfirmasi keluar (tanpa logout otomatis)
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

    override fun onResume() {
        super.onResume()
        
        // 🔥 Cek koneksi saat resume
        if (!isNetworkAvailable()) {
            showNoInternetPage()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
    }
}