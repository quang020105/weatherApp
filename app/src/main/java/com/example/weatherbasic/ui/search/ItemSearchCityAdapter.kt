package com.example.weatherbasic.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.databinding.ItemCitySearchBinding
import com.example.weatherbasic.databinding.ItemHourlyWeatherBinding

class ItemSearchCityAdapter(
    private val onClick: ((City) -> Unit)? = null
) : ListAdapter<City, ItemSearchCityAdapter.CityVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<City>() {
            override fun areItemsTheSame(oldItem: City, newItem: City): Boolean {
                return oldItem.locationKey == newItem.locationKey
            }

            override fun areContentsTheSame(oldItem: City, newItem: City): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityVH {
        val binding = ItemCitySearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CityVH(binding)
    }

    override fun onBindViewHolder(holder: CityVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CityVH(private val binding: ItemCitySearchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: City) {
            binding.cityData = item
            binding.btnAddCity.setOnClickListener {
                onClick?.invoke(item)
            }
        }
    }
}