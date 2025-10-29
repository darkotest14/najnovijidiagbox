package com.example.diagboxclone.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.diagboxclone.data.model.Dtc

class DtcListAdapter(private val dtcs: List<Dtc>) : RecyclerView.Adapter<DtcListAdapter.DtcViewHolder>() {
    
    class DtcViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dtcCode: TextView = view.findViewById(android.R.id.text1)
        val dtcDescription: TextView = view.findViewById(android.R.id.text2)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DtcViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return DtcViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: DtcViewHolder, position: Int) {
        val dtc = dtcs[position]
        holder.dtcCode.text = "DTC: ${dtc.code}"
        holder.dtcDescription.text = dtc.description
    }
    
    override fun getItemCount() = dtcs.size
}