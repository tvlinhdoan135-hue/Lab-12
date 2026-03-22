package com.example.lab12

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        
        // Gọi API trong một thread riêng để tránh NetworkOnMainThreadException
        thread {
            try {
                val url = URL("https://jsonplaceholder.typicode.com/posts")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    // Đọc InputStream và chuyển thành String
                    val inputStream = connection.inputStream
                    val responseText = inputStream.bufferedReader().use { it.readText() }
                    
                    // Phân tích JSON
                    val jsonArray = JSONArray(responseText)
                    if (jsonArray.length() > 0) {
                        val firstPost = jsonArray.getJSONObject(0)
                        val title = firstPost.getString("title")
                        
                        // Cập nhật UI trên Main Thread
                        runOnUiThread {
                            tvTitle.text = title
                        }
                    }
                } else {
                    runOnUiThread {
                        tvTitle.text = "Error: ${connection.responseCode}"
                    }
                }
                connection.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tvTitle.text = "Exception: ${e.message}"
                }
            }
        }
    }
}
