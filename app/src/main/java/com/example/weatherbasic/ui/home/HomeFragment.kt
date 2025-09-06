package com.example.weatherbasic.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.databinding.FragmentHomeBinding
import com.example.weatherbasic.ui.WeatherSharedViewModel
import com.example.weatherbasic.ui.extensions.setUpMenu
import com.example.weatherbasic.utils.WeatherBgUtils
import com.example.weatherbasic.utils.WeatherBgUtils.animateGradientBackground
import com.example.weatherbasic.utils.WeatherBgUtils.crossfadeToDrawable
import com.example.weatherbasic.utils.WeatherBgUtils.tempToGradientColors
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar


class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val sharedViewModel: WeatherSharedViewModel by activityViewModels()
    private val navController: NavController by lazy { findNavController() }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    // để lưu màu gradient hiện tại (start colors)
    private var currentGradColors: IntArray = intArrayOf(
        // mặc định: fallback màu (xanh đậm -> xanh nhạt)
        ColorUtils.HSLToColor(floatArrayOf(210f, 0.6f, 0.35f)),
        ColorUtils.HSLToColor(floatArrayOf(200f, 0.6f, 0.20f))
    )

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
            val fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseGranted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
            if(fineGranted || coarseGranted){
                fetchDeviceLocationIfNeeded()
            } else {
                Log.d("HomeFragment", "Location permission denied")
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
        setMenu()
        setUpView()
        setUpBackGround()
    }

    private fun setUpBackGround() {
        // Observe cityWeatherFlow to update background and layers
        sharedViewModel.cityWeatherFlow.observe(viewLifecycleOwner) { cityWeather ->
            // cityWeather may be null or default - guard it
            val temp = cityWeather?.currentTempC ?: return@observe
            val conditionText = cityWeather.weatherText
            val isDayTime = cityWeather.isDayTime
            //chuyển weatherText thành ảnh
            val bgRes = WeatherBgUtils.pickBackGroundForWeather(conditionText, isDayTime = isDayTime)
            //set background image
            binding.bgImgHome.crossfadeToDrawable(bgRes)

            // compute target colors
            //val (topColor, bottomColor) = tempToGradientColors(temp.toFloat())

            // animate gradient on weatherHeader (ConstraintLayout)
//            val target = intArrayOf(topColor, bottomColor)
//            animateGradientBackground(binding.weatherHeader, currentGradColors, target) { c1, c2 ->
//                // update current colors each frame so next animation starts from here
//                currentGradColors = intArrayOf(c1, c2)
//            }

            // show/hide rain view & lottie depending on conditionText
            val isRain = conditionText.contains("Mưa", ignoreCase = true) || conditionText.contains("mưa", ignoreCase = true)
            val isSnow = conditionText.contains("Tuyết", ignoreCase = true ) ||  conditionText.contains("tuyết", ignoreCase = true)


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
                sharedViewModel.selectedKey.observe(viewLifecycleOwner){key ->
                    //nếu vẫn chưa có key thì check quyền để lấy key theo vị trí hiện tại
                    if(key.isNullOrEmpty()){
                        Log.d("loadKeyByLatLon", "check permission")
                        checkLocationPermissionAndFetch()
                    }
                }
            }
        }
    }

    private fun checkLocationPermissionAndFetch(){
        val fine = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
        if(fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED){
            //nếu đã được cấp quyền trước đó thì chạy hàm
            fetchDeviceLocationIfNeeded()
        } else {
            //nếu chưa thì xin cấp quyền
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    private fun fetchDeviceLocationIfNeeded(){
        //lấy vị trí hiện tại của thiết bị để xử lý
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if(location != null){
                    // có vị trí gần nhất -> dùng luôn
                    sharedViewModel.setSelectedKeyByLocation(location.latitude, location.longitude)
                    Log.d("loadKeyByLatLon", "keyGPS: $location")
                } else {
                    // lastLocation null
                    fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
                }
            }.addOnFailureListener { ex ->
                Log.w("HomeFragment", "Lấy lastLocation thất bại: ${ex.message}")
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
            }
        }  catch (secEx: SecurityException) {
            Log.e("HomeFragment", "Thiếu quyền khi yêu cầu vị trí", secEx)
        }
    }

    private fun setUpView() {
        navController.currentBackStackEntry?.savedStateHandle
            ?.getLiveData<String>("selectedLocationKey")
            ?.observe(viewLifecycleOwner) { locationKey ->
                locationKey?.let {
                    Log.d("lastKey", "locationKey: $locationKey")
                    sharedViewModel.setSelectedByKey(locationKey, fetchIfNeed = true)
                    //xóa key trong savedStateHandle để đảm bảo không re-deliver
                    navController.currentBackStackEntry?.savedStateHandle?.remove<String>("selectedLocationKey")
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
                    true
                }

                else -> false
            }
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