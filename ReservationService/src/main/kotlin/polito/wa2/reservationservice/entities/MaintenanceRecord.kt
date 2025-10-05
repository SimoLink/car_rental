package polito.wa2.reservationservice.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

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
    var serviceDate: LocalDateTime,

    @Column(name = "end_service_date")
    var endServiceDate: LocalDateTime?
)