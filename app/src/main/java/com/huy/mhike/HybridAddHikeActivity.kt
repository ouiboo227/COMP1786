package com.huy.mhike

import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class HybridAddHikeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hybrid_add_hike)

        val webView: WebView = findViewById(R.id.webView)
        webView.settings.javaScriptEnabled = true
        webView.addJavascriptInterface(AndroidInterface(), "AndroidInterface")
        webView.loadUrl("file:///android_asset/ww/add_hike.html")
    }

    inner class AndroidInterface {
        @JavascriptInterface
        fun sendData(jsonData: String) {
            runOnUiThread {
                try {
                    val obj = JSONObject(jsonData)
                    val hike = Hike(
                        name = obj.getString("name"),
                        location = obj.getString("location"),
                        date = obj.getString("date"),
                        parking = obj.getString("parking"),
                        length = obj.optDouble("length", 0.0),
                        difficulty = "Medium", // Default for hybrid
                        description = "Added via Hybrid Mode"
                    )
                    
                    if (hike.name.isBlank()) {
                        Toast.makeText(this@HybridAddHikeActivity, "Name is required", Toast.LENGTH_SHORT).show()
                        return@runOnUiThread
                    }

                    DatabaseHelper(this@HybridAddHikeActivity).insertHike(hike)
                    Toast.makeText(this@HybridAddHikeActivity, "Hike Saved (Hybrid Persistence)", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@HybridAddHikeActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
