package it.polito.wa2.analyticsreportingservice.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "analytics_management")
class AnalyticsReportingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    @Column(name= "reservation_id", nullable = false, unique = true)
    var reservationId: Long,

    @Column(name= "status", nullable = false)
    var status: String,

    @Column(name= "user_id")
    var userId: String,

    // CAR MODEL
    var brand: String,
    var carModel: String,

    @Column(name = "model_year")
    var modelYear: Int,

    var segment: String,
    @Column(name = "num_doors")
    var numberOfDoors: Int,

    @Column(name = "seating_capacity")
    var seatingCapacity: Int,

    @Column(name = "luggage_capacity")
    var luggageCapacity: Int,

    var category: String,

    @Column(name = "engine_type")
    var engineType: String,

    @Column(name = "transmission_type")
    var transmissionType: String,

    @Column(name = "cost_per_day")
    var costPerDay: Double,

    // VEHICLE
    var vin: String,

    var startDate: LocalDateTime,
    var endDate: LocalDateTime,

    var returnDate: LocalDate?,

    @Column(name = "total_price")
    var price: Double,

    @Column(name="changed_car")
    val changedCar: Boolean = false
)