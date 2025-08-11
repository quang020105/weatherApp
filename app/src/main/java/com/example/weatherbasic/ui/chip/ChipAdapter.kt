package com.example.weatherbasic.ui.chip

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.R
import com.google.android.material.chip.Chip


//adapter mẫu chưa chỉnh sửa
class ChipAdapter(
    private var items: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<ChipAdapter.VH>() {

    inner class VH(val chip: Chip) : RecyclerView.ViewHolder(chip)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chip, parent, false)
        return VH(view as Chip)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val text = items[position]
        holder.chip.text = text
        holder.chip.setOnClickListener { onClick(text) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<String>) {
        items = newItems
        notifyDataSetChanged()
    }
}
