package com.example.weatherbasic.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.weatherbasic.R
import com.example.weatherbasic.background.WeatherSyncWorker
import com.example.weatherbasic.background.WorkScheduler
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.databinding.FragmentHomeBinding
import com.example.weatherbasic.notification.NotificationHelper
import com.example.weatherbasic.ui.WeatherSharedViewModel
import com.example.weatherbasic.ui.extensions.setUpMenu
import com.example.weatherbasic.utils.UiAdaptiveUtils
import com.example.weatherbasic.utils.WeatherBgUtils
import com.example.weatherbasic.utils.WeatherBgUtils.crossfadeToDrawable
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val sharedViewModel: WeatherSharedViewModel by activityViewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val navController: NavController by lazy { findNavController() }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    //xin quyền lấy vị trí
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
            val fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseGranted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
            if (fineGranted || coarseGranted) {
                fetchDeviceLocationIfNeeded()
            } else {
                Log.d("HomeFragment", "Location permission denied")
                //chuyển ui về trạng thái không có thành phố hiện tại
                sharedViewModel.setNoCurrentCity(true)
            }
        }

    //xin quyền thông báo
    private val notificationLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()){granted ->
        if(granted){
            //bật trạng thái thông báo
            homeViewModel.setNotificationStatus(!homeViewModel.notificationStatus.value!!)
            //khởi tạo workManager
            WorkScheduler.schedulePeriodicWork(requireContext())
            Snackbar.make(
                binding.root,
                "Thông báo đã được bật",
                Snackbar.LENGTH_LONG
            ).show()
        } else {
            //nếu user chặn vĩnh viễn thì thông báo phải vào cài đặt để bật
            if(!shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)){
                Snackbar.make(
                    binding.root,
                    "Thông báo đang bị tắt. Bạn hãy vào cài đặt để mở thông báo",
                    Snackbar.LENGTH_LONG
                ).show()
            } else {
                // user chỉ từ chối tạm thời
                Snackbar.make(binding.root, "Bạn đã từ chối cấp quyền thông báo, \nHãy bật để nhận thông báo mới nhất về thời tiết", Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        //cấu hình request
        locationRequest = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .setMaxUpdateDelayMillis(2000)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                fusedLocationClient.removeLocationUpdates(this)
                sharedViewModel.setSelectedKeyByLocation(location.latitude, location.longitude)
                Log.d("loadKeyByLatLon", "keyGPSOnCreate: $location")
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.fragment = this
        binding.viewModel = sharedViewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpScrollChange()
        setMenu()
        setUpView()
        setUpBackGround()
        debugWork()
        //testCallAi()
        setHomeUiState()
    }

    private fun setHomeUiState() {
        sharedViewModel.homeUiState.observe(viewLifecycleOwner) { state ->
            Log.d("uiState", "homeUiState: $state")
        }
    }

//    private fun testCallAi() {
//        sharedViewModel.explainWeatherFlow.observe(viewLifecycleOwner){
//            when(it){
//                Resource.Loading -> Log.d("testCallAi", "Loading")
//                is Resource.Error -> Log.d("testCallAi", "Error: ${it.message}")
//                is Resource.Success -> Log.d("testCallAi", "Success: ${it.data.explanation}")
//            }
//        }
//    }

    private fun debugWork() {
        // tạo request one-time
        val req = OneTimeWorkRequestBuilder<WeatherSyncWorker>().build()
// enqueue
        WorkManager.getInstance(requireContext()).enqueue(req)
        Log.d("DEBUG_WORK", "OneTimeWorkRequest enqueued id=${req.id}")

// observe trạng thái bằng LiveData
        WorkManager.getInstance(requireContext()).getWorkInfoByIdLiveData(req.id)
            .observe(viewLifecycleOwner, Observer { info ->
                if (info == null) return@Observer
                Log.d("DEBUG_WORK", "WorkInfo id=${info.id} state=${info.state} runAttempt=${info.runAttemptCount} output=${info.outputData}")
                // nếu FAILED hoặc CANCELLED, log thêm reason (nếu có) trong logcat
            })
    }

    //nếu trượt lên 100dp thì sẽ ẩn text trong weatherHeader
    private fun setUpScrollChange() {
        binding.detailScroll.viewTreeObserver.addOnGlobalLayoutListener {
            binding.detailScroll.setOnScrollChangeListener { _: NestedScrollView?, _, scrollY, _, _ ->
                if (scrollY >= 300) {
                    if (binding.txtTempFluctuation.visibility == View.VISIBLE) {
                        binding.txtTempFluctuation.visibility = View.INVISIBLE
                        binding.txtTemperature.visibility = View.INVISIBLE
                        binding.txtLocation.visibility = View.INVISIBLE
                    }
                } else {
                    if (binding.txtLocation.visibility != View.VISIBLE) {
                        binding.txtLocation.visibility = View.VISIBLE
                        binding.txtTemperature.visibility = View.VISIBLE
                        binding.txtTempFluctuation.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun setUpBackGround() {
        // Observe cityWeatherFlow to update background and layers
        sharedViewModel.cityWeatherFlow.observe(viewLifecycleOwner) { cityWeather ->
            // cityWeather may be null or default - guard it
            val temp = cityWeather?.currentTempC ?: return@observe
            val conditionText = cityWeather.weatherText
            val isDayTime = cityWeather.isDayTime
            //chuyển weatherText thành ảnh
            val bgRes =
                WeatherBgUtils.pickBackGroundForWeather(conditionText, isDayTime = isDayTime)
            //set background image
            //binding.bgImgHome.crossfadeToDrawable(bgRes)

            Glide.with(this).load(bgRes).transition(DrawableTransitionOptions.withCrossFade(400)).into(binding.bgImgHome)

            // compute target colors
            //val (topColor, bottomColor) = tempToGradientColors(temp.toFloat())

            // animate gradient on weatherHeader (ConstraintLayout)
//            val target = intArrayOf(topColor, bottomColor)
//            animateGradientBackground(binding.weatherHeader, currentGradColors, target) { c1, c2 ->
//                // update current colors each frame so next animation starts from here
//                currentGradColors = intArrayOf(c1, c2)
//            }

            // show/hide rain view & lottie depending on conditionText
            val isRain = conditionText.contains("Mưa", ignoreCase = true) || conditionText.contains(
                "mưa",
                ignoreCase = true
            )
            val isSnow = conditionText.contains(
                "Tuyết",
                ignoreCase = true
            ) || conditionText.contains("tuyết", ignoreCase = true)


            //rainView để tùy chỉnh mưa
//            if(isRain){
//                binding.rainView.visibility = View.VISIBLE
//                binding.rainView.setDensityFactor(1f)
//                binding.rainView.setRunning(true)
//            } else {
//                //tắt rainView nếu không mưa
//                binding.rainView.setRunning(false)
//                binding.rainView.visibility = View.GONE
//            }

            // lottie: show if heavy rain or snow and you have asset
            val lottieRes = when {
                isRain -> R.raw.rain_loop
                isSnow -> R.raw.snow_loop
                else -> null
            }
            WeatherBgUtils.playLottie(binding.ltWeather, lottieRes)

            //set màu cho các view
//            UiAdaptiveUtils.adaptUiColorsForBackground(
//                resources,
//                bgRes,
//                bgImageView = binding.bgImgHome,
//                tintView = binding.bgTint,
//                textViews = listOf(
//                    binding.txtLocation,
//                    binding.txtTempFluctuation,
//                    binding.txtTemperature
//                ),
//                icons = listOf(),
//                cards = listOf(
//                    binding.cardForecast5d,
//                    binding.cardForecast12h,
//                    binding.cardUv,
//                    binding.cardWind,
//                    binding.cardHumidity,
//                    binding.cardVisibility,
//                    binding.cardRealFeelTemp
//                )
//            )
        }
    }


    override fun onStart() {
        super.onStart()
        val returnKey = navController.currentBackStackEntry?.savedStateHandle
            ?.get<String>("selectedLocationKey")
        if (returnKey == null) {
            Log.d("lastKey", "selectedKey: ${sharedViewModel.selectedKey.value}")
            if (sharedViewModel.selectedKey.value.isNullOrEmpty()) {
                sharedViewModel.loadLastSelectedKeyIfEmpty()
                sharedViewModel.selectedKey.observe(viewLifecycleOwner) { key ->
                    //nếu vẫn chưa có key thì check quyền để lấy key theo vị trí hiện tại
                    if (key.isNullOrEmpty()) {
                        Log.d("loadKeyByLatLon", "check permission")
                        checkLocationPermissionAndFetch()
                    }
                }
            }
        }
    }


    private fun checkLocationPermissionAndFetch() {
        val fine = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            //nếu đã được cấp quyền trước đó thì chạy hàm
            fetchDeviceLocationIfNeeded()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    //hỏi quyền lấy vị trí và gửi thông báo thời tiết
//    private fun requestLocationAndNotificationIfNeeded() {
//        val perms = mutableListOf(
//            Manifest.permission.ACCESS_FINE_LOCATION,
//            Manifest.permission.ACCESS_COARSE_LOCATION
//        )
//        permissionLauncher.launch(perms.toTypedArray())
//    }

    private fun fetchDeviceLocationIfNeeded() {
        //lấy vị trí hiện tại của thiết bị để xử lý
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    // có vị trí gần nhất -> dùng luôn
                    sharedViewModel.setSelectedKeyByLocation(location.latitude, location.longitude)
                    Log.d("loadKeyByLatLon", "keyGPS: $location")
                } else {
                    // lastLocation null
                    fusedLocationClient.requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        Looper.getMainLooper()
                    )
                }
            }.addOnFailureListener { ex ->
                Log.w("HomeFragment", "Lấy lastLocation thất bại: ${ex.message}")
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )
            }
        } catch (secEx: SecurityException) {
            Log.e("HomeFragment", "Thiếu quyền khi yêu cầu vị trí", secEx)
        }
    }

    private fun setUpView() {
        navController.currentBackStackEntry?.savedStateHandle
            ?.getLiveData<String>("selectedLocationKey")
            ?.observe(viewLifecycleOwner) { locationKey ->
                locationKey?.let {
                    Log.d("lastKey", "locationKey: $locationKey")
                    viewLifecycleOwner.lifecycleScope.launch {
                        //delay chuyển màn mượt mà hơn
                        kotlinx.coroutines.delay(100)
                        sharedViewModel.setSelectedByKey(key = locationKey, fetchIfNeed = true, hasCache = true)
                        //xóa key trong savedStateHandle để đảm bảo không re-deliver
                        navController.currentBackStackEntry?.savedStateHandle?.remove<String>("selectedLocationKey")
                    }
                }
            }

        sharedViewModel.dailyWeatherFlow.observe(viewLifecycleOwner) {
            Log.d("lastKey", "dailyWeatherFlow: $it")
        }
    }

    private fun setMenu() {
        setUpMenu(R.menu.menu_home) { item ->
            when (item.itemId) {
                R.id.btn_add -> {
                    navController.navigate(R.id.action_homeFragment_to_locationManageFragment)
                    true
                }

                R.id.btn_settings -> {
                    requestNotificationPermissionIfNeeded()
                    true
                }

                R.id.btn_assistant -> {
                    val action = HomeFragmentDirections.actionHomeFragmentToAssistantFragment(sharedViewModel.selectedKey.value?: "")
                    navController.navigate(action)
                    true
                }

                else -> false
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if(!isNotificationPermissionGranted()){
                //nếu chưa có quyền thì yêu cầu quyền
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                homeViewModel.setNotificationStatus(!homeViewModel.notificationStatus.value!!)
                homeViewModel.notificationStatus.observe(viewLifecycleOwner){ status ->
                    if(status){
                        //WorkScheduler.schedulePeriodicWork(requireContext())
                        WorkManager.getInstance(requireContext())
                            .enqueue(OneTimeWorkRequestBuilder<WeatherSyncWorker>().build())
                        Snackbar.make(
                            binding.root,
                            "Thông báo đã được bật",
                            Snackbar.LENGTH_LONG
                        ).show()
                    } else {
                        WorkScheduler.cancel(requireContext())
                        Snackbar.make(
                            binding.root,
                            "Đã tắt thông báo",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
            }
        } else{
            if (!isNotificationPermissionGranted()){
                if (!isNotificationPermissionGranted()) {
                    Snackbar.make(
                        binding.root,
                        "Thông báo đang bị tắt. Bạn hãy vào cài đặt để mở thông báo",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun isNotificationPermissionGranted(): Boolean {
        return if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // trên Android <13 permission runtime không tồn tại; kiểm tra xem notifications có bị tắt toàn cục ko
            NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()
        }
    }

    fun onHourlyItemClick(item: HourlyEntity) {
        navController.navigate(R.id.action_homeFragment_to_weatherDetailFragment)
    }

    override fun onStop() {
        super.onStop()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}