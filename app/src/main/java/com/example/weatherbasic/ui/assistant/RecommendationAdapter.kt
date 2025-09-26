package com.example.weatherbasic.ui.assistant

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.data.source.remote.api.Recommendation
import com.example.weatherbasic.databinding.ItemRecommendationBinding

class RecommendationsAdapter : ListAdapter<Recommendation, RecommendationsAdapter.RecVH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Recommendation>() {
            override fun areItemsTheSame(oldItem: Recommendation, newItem: Recommendation): Boolean {
                return oldItem.label == newItem.label
            }

            override fun areContentsTheSame(oldItem: Recommendation, newItem: Recommendation): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecVH {
        val binding = ItemRecommendationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecVH(binding)
    }

    override fun onBindViewHolder(holder: RecVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecVH(private val binding: ItemRecommendationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Recommendation) {
            binding.recommendation = item
            //executePendingBindings để ngay lập tức áp dụng
            binding.executePendingBindings()
        }
    }
}
