package com.example.weatherbasic.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.databinding.ItemHourlyWeatherBinding

class HourlyAdapter(
    private val onClick: ((HourlyItem) -> Unit)? = null
) : ListAdapter<HourlyItem, HourlyAdapter.HourlyVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<HourlyItem>() {
            override fun areItemsTheSame(oldItem: HourlyItem, newItem: HourlyItem): Boolean {
                return oldItem.timeLabel == newItem.timeLabel
            }

            override fun areContentsTheSame(oldItem: HourlyItem, newItem: HourlyItem): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyVH {
        val binding = ItemHourlyWeatherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HourlyVH(binding)
    }

    override fun onBindViewHolder(holder: HourlyVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HourlyVH(private val binding: ItemHourlyWeatherBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HourlyItem) {
            binding.hourlyData = item
            binding.root.setOnClickListener {
                onClick?.invoke(item)
            }
        }
    }
}