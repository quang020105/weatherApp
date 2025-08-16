package com.example.weatherbasic.ui.home

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.databinding.FragmentHomeBinding
import com.example.weatherbasic.ui.WeatherSharedViewModel
import com.example.weatherbasic.ui.chart.HourlyForecastChart
import com.example.weatherbasic.ui.extensions.setUpMenu


class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val sharedViewModel: WeatherSharedViewModel by activityViewModels()
    private val navController: NavController by lazy { findNavController() }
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
        //setUpForecastChart(view)
        setMenu()
    }
    private fun setMenu() {
        setUpMenu(R.menu.menu_home){item ->
            when(item.itemId){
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

    private fun setUpForecastChart(view: View) {

        binding.btnOpenDetail.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_weatherDetailFragment)
        }

        val btnSearch = requireActivity().findViewById<View>(R.id.btn_add)
        btnSearch.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_locationManageFragment)
        }
    }

    fun onHourlyItemClick(item: HourlyItem) {
        navController.navigate(R.id.action_homeFragment_to_weatherDetailFragment)
    }
}