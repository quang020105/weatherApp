package com.example.weatherbasic.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.weatherbasic.R
import com.example.weatherbasic.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    // thời gian tối đa chờ preload (ms
    private val maxWait = 3000L
    // thời gian tối thiểu hiển thị splash (ms) để tránh flicker
    private val minShow = 600L

    // ViewModel preload (Hilt sẽ inject)
    private val splashViewModel: SplashViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        startPreloadAndProceed()
    }

    private fun startPreloadAndProceed() {
        lifecycleScope.launch {
            //time ban đầu
            val tStart = System.currentTimeMillis()

            // gọi startInitialLoad() chạy bất đồng bộ
            splashViewModel.startInitialLoad()

            //lặp delay(50) cho tới khi nào isLoading = false hoặc thời gian vượt quá max
            val deadline = System.currentTimeMillis() + maxWait
            while (splashViewModel.isLoading.value == true && System.currentTimeMillis() < deadline) {
                delay(50)
            }

            // đảm bảo hiển thị tối thiểu min
            val elapsed = System.currentTimeMillis() - tStart
            if (elapsed < minShow) {
                delay(minShow - elapsed)
            }
            //chuyển sang main
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }
}