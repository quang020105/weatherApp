package com.example.weatherbasic.ui.manage

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.CityWeather
import com.example.weatherbasic.databinding.ItemCityBinding

class LocationManageAdapter(
    private val onItemClick: ((CityWeather) -> Unit)? = null,
    private val onLongClick: ((CityWeather) -> Unit)? = null
) : ListAdapter<CityWeather, LocationManageAdapter.CityVH>(DIFF) {

    companion object {
        private const val PAYLOAD_CURRENT = "payload_current"
        private val DIFF = object : DiffUtil.ItemCallback<CityWeather>() {
            override fun areItemsTheSame(oldItem: CityWeather, newItem: CityWeather): Boolean {
                // dùng locationKey làm id duy nhất
                return oldItem.locationKey == newItem.locationKey
            }

            override fun areContentsTheSame(oldItem: CityWeather, newItem: CityWeather): Boolean {
                return oldItem == newItem
            }
            override fun getChangePayload(oldItem: CityWeather, newItem: CityWeather): Any? {
                return null
            }
        }
    }
    var currentKey: String? = null
        set(value) {
            val old = field
            if(old == value) return
            val oldPos = currentList.indexOfFirst { it.locationKey == old}
            val newPos = currentList.indexOfFirst { it.locationKey == value}
            field = value
            if(oldPos >= 0) notifyItemChanged(oldPos, PAYLOAD_CURRENT)
            if(newPos >= 0) notifyItemChanged(newPos, PAYLOAD_CURRENT)
        }

    var selectedIds: Set<String> = emptySet()
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var isSelectionMode: Boolean = false
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityVH {
        val binding = ItemCityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CityVH(binding)
    }

    override fun onBindViewHolder(holder: CityVH, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(holder: CityVH, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            holder.bindPayload(getItem(position), payloads)
        }
    }

    inner class CityVH(private val binding: ItemCityBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CityWeather) {
            binding.cityWeather = item
            binding.isSelectedMode = isSelectionMode
            binding.isSelected = selectedIds.contains(item.locationKey)
            binding.isCurrent = (item.locationKey == currentKey)
            //chạy tất cả binding đang chờ ngay lập tức
            binding.executePendingBindings()
            //nhấn vào item bất kì
            binding.root.setOnClickListener {
                if(isSelectionMode){
                    onLongClick?.invoke(item)
                } else {
                    onItemClick?.invoke(item)
                }
            }
            //nhấn giữ vào item bất kì
            binding.root.setOnLongClickListener {
                onLongClick?.invoke(item)
                true
            }
            //nhấn vào nút chọn item bất kì
            binding.rdbSelection.setOnClickListener {
                onLongClick?.invoke(item)
            }
        }

        fun bindPayload(item: CityWeather, payloads: List<Any>) {
            // handle payload update (only current flag)
            if (payloads.any { it == PAYLOAD_CURRENT }) {
                binding.isCurrent = (item.locationKey == currentKey)
                binding.executePendingBindings()
            } else {
                bind(item)
            }
        }
    }
}