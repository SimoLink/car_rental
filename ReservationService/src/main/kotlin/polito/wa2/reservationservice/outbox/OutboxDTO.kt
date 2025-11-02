package polito.wa2.reservationservice.outbox

import kotlinx.serialization.Serializable

@Serializable
data class OutBoxCreationDTO(
    val reservationId: Long,
    val userId: String,
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,
    val airConditioning: Boolean,
    val usb: Boolean,
    val radio: Boolean,
    val bluetooth: Boolean,
    val category: String,
    val engineType: String,
    val transmissionType: String,
    val costPerDay: Double,
    val vin: String,
    val startDate: String,
    val endDate: String,
    val price: Double
)

@Serializable
data class OutBoxCancellationDTO(
    val reservationId: Long
)
@Serializable
data class OutBoxReturnDTO(
    val reservationId: Long,
    val returnDate: String,
    val kmDriven: Int
)

@Serializable
data class OutBoxUpdateDTO(
    val reservationId: Long,
    val userId: String,
    val brand: String,
    val carModel: String,
    val modelYear: Int,
    val segment: String,
    val airConditioning: Boolean,
    val usb: Boolean,
    val radio: Boolean,
    val bluetooth: Boolean,
    val category: String,
    val engineType: String,
    val transmissionType: String,
    val costPerDay: Double,
    val vin: String,
)