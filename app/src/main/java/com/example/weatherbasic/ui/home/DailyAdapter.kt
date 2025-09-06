package com.example.weatherbasic.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.databinding.ItemDayBinding
import com.example.weatherbasic.databinding.ItemForecastDayBinding

class DailyAdapter(
    private val onClick: ((DailyEntity) -> Unit)? = null
) : ListAdapter<DailyEntity, DailyAdapter.DailyVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<DailyEntity>() {
            override fun areItemsTheSame(oldItem: DailyEntity, newItem: DailyEntity): Boolean {
                return oldItem.weekdayLabel == newItem.weekdayLabel
            }

            override fun areContentsTheSame(oldItem: DailyEntity, newItem: DailyEntity): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyVH {
        val binding = ItemForecastDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DailyVH(binding)
    }

    override fun onBindViewHolder(holder: DailyVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DailyVH(private val binding: ItemForecastDayBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DailyEntity) {
            binding.dailyData = item
        }
    }
}