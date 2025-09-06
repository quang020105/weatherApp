package com.example.weatherbasic.ui.detail

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.example.weatherbasic.databinding.FragmentWeatherDetailBinding
import com.example.weatherbasic.ui.WeatherSharedViewModel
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
}