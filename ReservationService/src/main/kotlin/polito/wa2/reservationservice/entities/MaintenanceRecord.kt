package polito.wa2.reservationservice.entities

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "maintenance_records")
class MaintenanceRecord(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val maintenanceId: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    var vehicle: Vehicle,

    @Column(name = "defect_description")
    var defectDescription: String?,

    @Column(name = "maintenance_description")
    var maintenanceDescription: String?,

    @Column(name = "service_date")
    var serviceDate: LocalDate,

    @Column(name = "next_service_date")
    var nextServiceDate: LocalDate?
)