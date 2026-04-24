package com.huy.mhike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HikeAdapter(
    private val hikes: MutableList<Hike>,
    private val onClick: (Hike) -> Unit
) : RecyclerView.Adapter<HikeAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvHikeName)
        val location: TextView = view.findViewById(R.id.tvHikeLocation)
        val date: TextView = view.findViewById(R.id.tvHikeDate)
        val difficulty: TextView = view.findViewById(R.id.tvHikeDifficulty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hike, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val hike = hikes[position]
        holder.name.text = "🥾 ${hike.name}"
        holder.location.text = "📍 ${hike.location}"
        holder.date.text = "📅 ${hike.date}"
        holder.difficulty.text = hike.difficulty
        holder.itemView.setOnClickListener { onClick(hike) }
    }

    override fun getItemCount() = hikes.size

    fun updateData(newHikes: List<Hike>) {
        hikes.clear()
        hikes.addAll(newHikes)
        notifyDataSetChanged()
    }
}