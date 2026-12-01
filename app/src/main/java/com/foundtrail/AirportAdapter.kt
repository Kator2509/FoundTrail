package com.foundtrail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.foundtrail.data.local.Airport

class AirportAdapter(
    private val items: List<Airport>,
    private val onClick: (Airport) -> Unit
) : RecyclerView.Adapter<AirportAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val code: TextView = view.findViewById(R.id.airportCode)
        val name: TextView = view.findViewById(R.id.airportName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_airport, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val airport = items[position]
        holder.code.text = airport.iataCode
        holder.name.text = airport.name
        holder.itemView.setOnClickListener { onClick(airport) }
    }

    override fun getItemCount() = items.size
}