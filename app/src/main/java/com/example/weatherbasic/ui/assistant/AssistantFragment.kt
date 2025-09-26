package com.example.weatherbasic.ui.assistant

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.databinding.FragmentAssistantBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AssistantFragment : Fragment() {
    private var _binding: FragmentAssistantBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AssistantViewModel by viewModels()
    private val args: AssistantFragmentArgs by navArgs()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAssistantBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.setSelectedKey(args.locationKey)

        viewModel.recommendationsWeatherFlow.observe(viewLifecycleOwner){
            when(it){
                Resource.Loading -> Log.d("testCallAi", "Loading")
                is Resource.Error -> Log.d("testCallAi", "Error: ${it.message}")
                is Resource.Success -> Log.d("testCallAi", "Success: ${it.data.recommendations}")
            }
        }
    }
}