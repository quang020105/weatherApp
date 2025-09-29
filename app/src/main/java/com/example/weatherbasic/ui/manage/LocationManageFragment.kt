package com.example.weatherbasic.ui.manage

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.example.weatherbasic.R
import com.example.weatherbasic.data.DataStoreManager
import com.example.weatherbasic.data.model.CityWeather
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.databinding.FragmentLocationManageBinding
import com.example.weatherbasic.ui.WeatherSharedViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LocationManageFragment : Fragment() {
    private var _binding: FragmentLocationManageBinding? = null
    private val binding get() = _binding!!
    private val navController: NavController by lazy { findNavController() }
    private val locationManageVM: LocationManageViewModel by viewModels()
    private val sharedVM: WeatherSharedViewModel by activityViewModels()
    private lateinit var cityAdapter: LocationManageAdapter
    //@Inject lateinit var localRepo: LocalRepository
    @Inject lateinit var dataStoreManager: DataStoreManager
    private var isSelectAllChecked: Boolean = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentLocationManageBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = locationManageVM
        binding.fragment = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.edtSearch.setOnClickListener {
            navController.navigate(R.id.action_locationManageFragment_to_searchFragment)
        }
        setUpDeleteCity()
    }

    private fun setUpDeleteCity() {
        cityAdapter = LocationManageAdapter(
            onItemClick = {
                cityWeather -> onItemLocationClick(cityWeather.locationKey)
            },
            onLongClick = {
                cityWeather ->  handleLongClick(cityWeather)
            }
        )

        binding.rcvCities.adapter = cityAdapter
        locationManageVM.weatherCityLiveData.observe(viewLifecycleOwner) {
            cityAdapter.submitList(it)
        }

        locationManageVM.selectedIds.observe(viewLifecycleOwner) {
            cityAdapter.selectedIds = it
        }

        locationManageVM.isSelectionMode.observe(viewLifecycleOwner) {
            cityAdapter.isSelectionMode = it
        }

        sharedVM.selectedKey.observe(viewLifecycleOwner) {
            cityAdapter.currentKey = it
        }

        locationManageVM.weatherCityLiveData.observe(viewLifecycleOwner){ list ->
            Log.d("uiState", "list: ${list?: "null"}")
            if(list?.size == 0){
                sharedVM.setNoCurrentCity(true)
            } else {
                sharedVM.setNoCurrentCity(false)
            }
        }

//        binding.cbSelectAll.setOnClickListener{
//            isSelectAllChecked = !isSelectAllChecked
//            locationManageVM.selectAll(isSelectAllChecked)
//        }
    }

    //xử lý chọn tất cả
    fun clickSelectAll(){
        isSelectAllChecked = !isSelectAllChecked
        locationManageVM.selectAll(isSelectAllChecked)
    }

    //xử lý xóa thành phố
    fun clickDelete(){
        viewLifecycleOwner.lifecycleScope.launch {
            val count = locationManageVM.selectedIds.value?.size ?: 0
            if(count == 0) return@launch
            val deletedKeys = locationManageVM.deleteSelectedCities()
            val currentKey = dataStoreManager.getLastSelectedKeyFlow().firstOrNull()
            Log.d("lastKey", "keyStoreInManager:  ${currentKey.toString()}")
            //nếu thành phố bị xóa là thành phố hiện tại thì thành phố mặc định sẽ trở thành thành phố hiện tại
            if(deletedKeys.contains(currentKey) && !currentKey.isNullOrEmpty()){
                sharedVM.clearSelectedKeyAndPersist()
            }
            Snackbar.make(binding.root, "Xóa thành công $count thành phố", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun handleLongClick(cityWeather: CityWeather) {
        if(locationManageVM.isSelectionMode.value == true)
            locationManageVM.toggleSelection(cityWeather.locationKey)
        else
            locationManageVM.enterSelection(cityWeather.locationKey)
    }

    private fun onItemLocationClick(locationKey: String){
        // đặt result vào savedStateHandle của previousBackStackEntry (Home)
        navController.previousBackStackEntry?.savedStateHandle?.set("selectedLocationKey", locationKey)
        //lưu vào dataStore
        viewLifecycleOwner.lifecycleScope.launch (Dispatchers.IO){
            dataStoreManager.saveLastSelectedKey(locationKey)
        }
//        lifecycleScope.launch {
//            //cập nhật lại lần update dữ liệu mới nhất cho thành phố
//        }
        navController.popBackStack()
    }
}