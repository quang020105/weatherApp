package com.example.weatherbasic.ui

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.airbnb.lottie.LottieCompositionFactory
import com.example.weatherbasic.R
import com.example.weatherbasic.background.WorkScheduler
import com.example.weatherbasic.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private val viewModel: SplashViewModel by viewModels()

//    private val notificationLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()){granted ->
//        if(granted){
//            //khởi tạo workManager
//            WorkScheduler.schedulePeriodicWork(this)
//        } else {
//            //nếu user chặn vĩnh viễn thì thông báo phải vào cài đặt để bật
//            if(!shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS)){
//                Snackbar.make(
//                    binding.root,
//                    "Thông báo đang bị tắt. Bạn hãy vào cài đặt để mở thông báo",
//                    Snackbar.LENGTH_LONG
//                ).show()
//            } else {
//                // user chỉ từ chối tạm thời
//                Snackbar.make(binding.root, "Bạn đã từ chối cấp quyền thông báo, \nHãy bật để nhận thông báo mới nhất về thời tiết", Snackbar.LENGTH_SHORT).show()
//            }
//        }
//
//    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


//    lifecycleScope.launch {
//        // Load composition sync trên background để tránh parse trên UI thread
//        val result = withContext(Dispatchers.IO) {
//            LottieCompositionFactory.fromRawResSync(this@MainActivity, R.raw.splash_animation)
//        }
//        result.value?.let { comp ->
//            // gán composition cho LottieView (nếu bạn muốn đảm bảo nó đã parse)
//            binding.lottieView.setComposition(comp)
//            binding.lottieView.playAnimation()
//        }
//    }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //setUpSplash(splash)
        setUpToolBar()
        //requestNotificationPermissionIfNeeded()
    }

    private fun setUpSplash(splash: SplashScreen) {
        //giữ trạng thái loading, khi false thì sẽ vào setOnExitAnimationListener
        splash.setKeepOnScreenCondition {
            viewModel.isLoading.value == true
        }
        viewModel.isLoading.observe(this) {
            Log.d("SplashViewModel", "isLoading: $it")
        }
        viewModel.startInitialLoad()
    }






//    private fun requestNotificationPermissionIfNeeded() {
//        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
//            if(!isNotificationPermissionGranted()){
//                //nếu chưa có quyền thì yêu cầu quyền
//                notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
//            } else {
//                //
//            }
//        } else{
//            if (!isNotificationPermissionGranted()){
//                if (!isNotificationPermissionGranted()) {
//                    Snackbar.make(
//                        binding.root,
//                        "Thông báo đang bị tắt. Bạn hãy vào cài đặt để mở thông báo",
//                        Snackbar.LENGTH_LONG
//                    ).show()
//                }
//            }
//        }
//    }

//    private fun isNotificationPermissionGranted(): Boolean {
//        return if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
//            ContextCompat.checkSelfPermission(
//                this,
//                android.Manifest.permission.POST_NOTIFICATIONS
//            ) == PackageManager.PERMISSION_GRANTED
//        } else {
//            // trên Android <13 permission runtime không tồn tại; kiểm tra xem notifications có bị tắt toàn cục ko
//            NotificationManagerCompat.from(this).areNotificationsEnabled()
//        }
//    }

    private fun setUpToolBar() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        // Đặt các fragment "top-level" (không hiện back)
        appBarConfiguration = AppBarConfiguration(setOf(R.id.homeFragment))
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        //link toolBar và navController
        setupActionBarWithNavController(navController, appBarConfiguration)
    }
    // để xử lý khi người dùng bấm up
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}