package polito.wa2.reservationservice.repositories

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import polito.wa2.reservationservice.entities.Vehicle

@Repository
interface VehicleRepository : JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    fun existsVehiclesByLicensePlate(licensePlate: String): Boolean
    fun existsVehiclesByVin(vin: String): Boolean
    fun deleteVehiclesByCarModel_Id(carModelId: Long)

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.vehicleId = :vehicleId")
    fun lockVehicleById(vehicleId: Long): Vehicle?
}
