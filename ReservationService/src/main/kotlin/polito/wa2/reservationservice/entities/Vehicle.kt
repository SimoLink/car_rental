package polito.wa2.reservationservice.entities

import jakarta.persistence.*
import polito.wa2.reservationservice.entities.enums.VehicleStatus

@Entity
@Table(name = "vehicles")
class Vehicle(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val vehicleId: Long = 0,

    @Column(name = "license_plate", unique = true, nullable = false)
    var licensePlate: String,

    @Column(name = "vin", unique = true, nullable = false)
    var vin: String,

    //var because you have to update with the put vehicles/{vehiclesId}
    @Enumerated(EnumType.STRING)
    var status: VehicleStatus,

    //var because you have to update with the put vehicles/{vehiclesId}
    @Column(name = "kilometres_travelled")
    var kilometresTravelled: Int,

    @Column(name = "pending_cleaning_or_repairs")
    var pendingCleaningOrRepairs: Boolean,

    // Relazione con il modello di auto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id", nullable = false)
    var carModel: CarModel,

    // Storico delle manutenzioni
    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val maintenanceHistory: MutableList<MaintenanceRecord> = mutableListOf(),

    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], orphanRemoval = true)
    val notes: MutableList<Note> = mutableListOf()

) {
    fun addNote(note: Note) {
        note.vehicle = this
        notes.add(note)
    }

    fun addMaintenanceRecord(record: MaintenanceRecord) {
        record.vehicle = this
        maintenanceHistory.add(record)
    }

}

