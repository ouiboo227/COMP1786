package com.huy.mhike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ObservationAdapter(
    private var observations: MutableList<Observation>,
    private val onEdit: (Observation) -> Unit,
    private val onDelete: (Observation) -> Unit
) : RecyclerView.Adapter<ObservationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvText: TextView = view.findViewById(R.id.tvObsText)
        val tvTime: TextView = view.findViewById(R.id.tvObsTime)
        val tvComments: TextView = view.findViewById(R.id.tvObsComments)
        val btnEdit: Button = view.findViewById(R.id.btnEditObs)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteObs)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_observation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val obs = observations[position]
        holder.tvText.text = obs.observation
        holder.tvTime.text = obs.time
        holder.tvComments.text = obs.comments
        
        holder.btnEdit.setOnClickListener { onEdit(obs) }
        holder.btnDelete.setOnClickListener { onDelete(obs) }
    }

    override fun getItemCount() = observations.size

    fun updateData(newObs: List<Observation>) {
        observations.clear()
        observations.addAll(newObs)
        notifyDataSetChanged()
    }
}
