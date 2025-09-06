package com.example.weatherbasic.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.databinding.ItemCitySearchBinding

class ItemSearchCityAdapter(
    private val onClick: ((CityEntity) -> Unit)? = null
) : ListAdapter<CityEntity, ItemSearchCityAdapter.CityVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CityEntity>() {
            override fun areItemsTheSame(oldItem: CityEntity, newItem: CityEntity): Boolean {
                return oldItem.locationKey == newItem.locationKey
            }

            override fun areContentsTheSame(oldItem: CityEntity, newItem: CityEntity): Boolean {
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
        fun bind(item: CityEntity) {
            binding.cityData = item
            binding.btnAddCity.setOnClickListener {
                onClick?.invoke(item)
            }
        }
    }
}