package com.example.weatherbasic.ui.detail

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.example.weatherbasic.BuildConfig
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.databinding.FragmentHomeBinding
import com.example.weatherbasic.databinding.FragmentWeatherDetailBinding
import com.example.weatherbasic.ui.WeatherSharedViewModel
import com.example.weatherbasic.ui.chart.PercentChart
import com.github.mikephil.charting.charts.LineChart
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WeatherDetailFragment : Fragment() {
    private var _binding: FragmentWeatherDetailBinding? = null
    private val binding get() = _binding!!
    private val sharedViewModel: WeatherSharedViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeatherDetailBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = sharedViewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //setChart(view)
        sharedViewModel.hourlyWeatherFlow.observe(viewLifecycleOwner){
            Log.i("viewModel", "$it")
        }

    }

//    private fun setChart(view: View) {
//        val hourlyData = listOf(
//            HourlyItem("06:00", 27f, 20,R.drawable.ic_sunny, ""),
//            HourlyItem("07:00", 29f,40, R.drawable.ic_rain),
//            HourlyItem("08:00", 31f, 80,R.drawable.ic_sunny),
//            HourlyItem("09:00", 28f, 70,R.drawable.ic_rain),
//            HourlyItem("08:00", 30f,76, R.drawable.ic_sunny),
//            HourlyItem("09:00", 28f, 90,R.drawable.ic_rain),
//            HourlyItem("08:00", 30f, 100,R.drawable.ic_sunny),
//            HourlyItem("09:00", 28f, 60,R.drawable.ic_rain),
//            HourlyItem("08:00", 30f, 50,R.drawable.ic_sunny),
//            HourlyItem("09:00", 28f,0, R.drawable.ic_rain)
//            // ...
//        )
//        val lineChart = view.findViewById<LineChart>(R.id.lc_prob_rain)
//        PercentChart.setupPercentChart(lineChart, hourlyData)
//        binding.hfcForecastTemp.setHourlyData(hourlyData)
//    }
}