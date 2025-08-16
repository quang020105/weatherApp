package com.example.weatherbasic.ui.manage

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.example.weatherbasic.R
import com.example.weatherbasic.databinding.FragmentLocationManageBinding

class LocationManageFragment : Fragment() {
    private var _binding: FragmentLocationManageBinding? = null
    private val binding get() = _binding!!
    private val navController: NavController by lazy { findNavController() }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentLocationManageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.edtSearch.setOnClickListener {
            navController.navigate(R.id.action_locationManageFragment_to_searchFragment)
        }
    }
}