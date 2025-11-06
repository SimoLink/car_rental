package it.polito.wa2.analyticsreportingservice.externals

data class Vehicle (
    val vin: String,
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,

    val category: String,
    val engineType: String,
    val transmissionType: String,
)