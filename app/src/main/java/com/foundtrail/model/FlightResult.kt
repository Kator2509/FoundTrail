package com.foundtrail.model

import com.foundtrail.data.local.Airport

data class FlightResult(
    val flightNumber: String,
    val departureAirport: Airport,
    val arrivalAirport: Airport
)