package polito.wa2.reservationservice.entities

import jakarta.persistence.*

@Entity
@Table(name = "car_models")
class CarModel(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long = 0,

    var brand: String,
    var model: String,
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
    var drivetrain: String,
    @Column(name = "motor_displacement")
    var motorDisplacement: Int,

    @Column(name = "air_conditioning")
    var airConditioning: Boolean,
    @ElementCollection
    @CollectionTable(name = "car_infotainment_options", joinColumns = [JoinColumn(name = "car_model_id")])
    @Column(name = "option")
    var infotainmentOptions: List<String>,

    @ElementCollection
    @CollectionTable(name = "car_safety_features", joinColumns = [JoinColumn(name = "car_model_id")])
    @Column(name = "feature")
    var safetyFeatures: List<String>,

    @Column(name = "cost_per_day")
    var costPerDay: Double
)

