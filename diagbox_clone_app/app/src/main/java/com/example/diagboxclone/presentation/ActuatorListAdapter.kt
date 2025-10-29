package com.example.diagboxclone.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.diagboxclone.data.model.Actuator

class ActuatorListAdapter(
    private val actuators: List<Actuator>,
    private val onActuatorClick: (Actuator) -> Unit
) : RecyclerView.Adapter<ActuatorListAdapter.ActuatorViewHolder>() {
    
    class ActuatorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val actuatorName: TextView = view.findViewById(android.R.id.text1)
        val actuatorDescription: TextView = view.findViewById(android.R.id.text2)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActuatorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ActuatorViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ActuatorViewHolder, position: Int) {
        val actuator = actuators[position]
        holder.actuatorName.text = actuator.name
        holder.actuatorDescription.text = actuator.description ?: ""
        
        holder.itemView.setOnClickListener {
            onActuatorClick(actuator)
        }
    }
    
    override fun getItemCount() = actuators.size
}