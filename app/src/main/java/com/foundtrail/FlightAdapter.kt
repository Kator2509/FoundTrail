package com.foundtrail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.foundtrail.model.FlightResult

class FlightAdapter(
    private val items: List<FlightResult>,
    private val isFavorite: (FlightResult) -> Boolean,
    private val onToggleFavorite: (FlightResult) -> Unit
) : RecyclerView.Adapter<FlightAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.flightNumber)
        val route: TextView = view.findViewById(R.id.flightRoute)
        val favorite: ImageButton = view.findViewById(R.id.favoriteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_flight, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val flight = items[position]
        holder.number.text = flight.flightNumber
        holder.route.text = "${flight.departureAirport.iataCode} → ${flight.arrivalAirport.iataCode} (${flight.arrivalAirport.name})"
        val fav = isFavorite(flight)
        holder.favorite.setImageResource(if (fav) R.drawable.ic_heart_filled else R.drawable.ic_heart)
        holder.favorite.setOnClickListener { onToggleFavorite(flight) }
    }

    override fun getItemCount() = items.size
}