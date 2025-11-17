package polito.wa2.reservationservice.analytic

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name= "analytics_outbox_events")
class AnalyticEntity (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,
    @Column(name= "reservation_id", nullable = false)
    var reservationId: Long,

    @Column(name= "status", nullable = false)
    var status: String,

    @Column(name= "user_id")
    var userId: String?,

    // CAR MODEL
    var brand: String?,
    var model: String?,

    @Column(name = "model_year")
    var modelYear: Int?,

    var segment: String?,
    @Column(name = "num_doors")
    var numberOfDoors: Int?,

    @Column(name = "seating_capacity")
    var seatingCapacity: Int?,

    @Column(name = "luggage_capacity")
    var luggageCapacity: Int?,

    var category: String?,

    @Column(name = "engine_type")
    var engineType: String?,

    @Column(name = "transmission_type")
    var transmissionType: String?,

    @Column(name = "cost_per_day")
    var costPerDay: Double?,

    // VEHICLE
    var vin: String?,

    var startDate: String?,
    var endDate: String?,

    var returnDate: String?,

    @Column(name = "total_price")
    var totalPrice: Double?

)