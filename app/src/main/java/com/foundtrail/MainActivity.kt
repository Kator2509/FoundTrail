package com.foundtrail

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.foundtrail.data.FlightRepository
import com.foundtrail.data.SearchPreferences
import com.foundtrail.data.local.AppDatabase
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: FlightViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repo = FlightRepository(
            db.airportDao(),
            db.favoriteDao(),
            SearchPreferences(applicationContext)
        )
        FlightViewModel.Factory(repo)
    }

    private lateinit var suggestionsRecycler: RecyclerView
    private lateinit var flightsRecycler: RecyclerView
    private lateinit var airportAdapter: AirportAdapter
    private lateinit var flightAdapter: FlightAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        suggestionsRecycler = findViewById(R.id.suggestionsRecycler)
        flightsRecycler = findViewById(R.id.flightsRecycler)
        val searchInput = findViewById<TextInputEditText>(R.id.searchInput)

        airportAdapter = AirportAdapter(emptyList()) { airport ->
            viewModel.selectAirport(airport)
            suggestionsRecycler.visibility = View.GONE
        }
        suggestionsRecycler.layoutManager = LinearLayoutManager(this)
        suggestionsRecycler.adapter = airportAdapter

        flightAdapter = FlightAdapter(
            items = emptyList(),
            isFavorite = { viewModel.isFavorite(it.departureAirport.iataCode, it.arrivalAirport.iataCode) },
            onToggleFavorite = { viewModel.toggleFavorite(it) }
        )
        flightsRecycler.layoutManager = LinearLayoutManager(this)
        flightsRecycler.adapter = flightAdapter

        searchInput.doAfterTextChanged { text ->
            viewModel.onQueryChanged(text?.toString() ?: "")
        }

        findViewById<View>(R.id.buttonClear).setOnClickListener {
            searchInput.setText("")
            viewModel.clearQuery()
        }

        lifecycleScope.launch {
            viewModel.lastAirportCode.collectLatest { code ->
                if (!code.isNullOrBlank() && searchInput.text.isNullOrBlank()) {
                    viewModel.searchByCode(code)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.suggestions.collectLatest { airports ->
                suggestionsRecycler.adapter = AirportAdapter(airports) { airport ->
                    viewModel.selectAirport(airport)
                    suggestionsRecycler.visibility = View.GONE
                }
                suggestionsRecycler.visibility = if (airports.isNotEmpty()) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.flights.collectLatest { flights ->
                flightsRecycler.adapter = FlightAdapter(
                    flights,
                    { viewModel.isFavorite(it.departureAirport.iataCode, it.arrivalAirport.iataCode) },
                    { viewModel.toggleFavorite(it) }
                )
            }
        }

        lifecycleScope.launch {
            viewModel.favorites.collectLatest {
                (flightsRecycler.adapter as? FlightAdapter)?.notifyDataSetChanged()
            }
        }
    }
}