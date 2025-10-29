package com.example.diagboxclone.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.diagboxclone.data.model.Pid

class PidListAdapter(private val pids: List<Pid>) : RecyclerView.Adapter<PidListAdapter.PidViewHolder>() {
    
    class PidViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val pidId: TextView = view.findViewById(android.R.id.text1)
        val pidName: TextView = view.findViewById(android.R.id.text2)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PidViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return PidViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: PidViewHolder, position: Int) {
        val pid = pids[position]
        holder.pidId.text = "PID: ${pid.id}"
        holder.pidName.text = pid.name
    }
    
    override fun getItemCount() = pids.size
}