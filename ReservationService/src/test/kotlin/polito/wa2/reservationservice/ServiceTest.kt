package polito.wa2.reservationservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.MediaType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback
import polito.wa2.reservationservice.entities.enums.EngineType
import polito.wa2.reservationservice.entities.enums.TransmissionType
import polito.wa2.reservationservice.entities.enums.Drivetrain
import polito.wa2.reservationservice.services.CarModelService
import polito.wa2.reservationservice.services.VehicleService
import polito.wa2.reservationservice.services.MaintenanceService
import java.time.LocalDate
import polito.wa2.reservationservice.services.NoteService
import java.time.LocalDateTime
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.test.web.client.ExpectedCount.once
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import org.springframework.web.client.RestTemplate
import polito.wa2.reservationservice.services.ReservationService
import polito.wa2.reservationservice.entities.enums.VehicleStatus
import com.github.fge.jsonpatch.JsonPatch
import polito.wa2.reservationservice.dto.*
import polito.wa2.reservationservice.entities.enums.ReservationStatus
import polito.wa2.reservationservice.outbox.OutboxRepository
import polito.wa2.reservationservice.repositories.VehicleRepository
import org.springframework.test.web.client.match.MockRestRequestMatchers.*
import java.time.temporal.ChronoUnit

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.jdbc.core.JdbcTemplate
import polito.wa2.reservationservice.controllers.ReservationNotFound
import polito.wa2.reservationservice.controllers.ReservationStatusNotValid
import polito.wa2.reservationservice.controllers.UserNotEligible
import polito.wa2.reservationservice.controllers.VehicleNotAvailable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.NoSuchElementException


@Transactional
@Rollback
class ServiceTestCarModel : IntegrationTest() {
    @Autowired
    private lateinit var carModelService: CarModelService

    @Autowired
    private lateinit var vehicleService: VehicleService

    /* getAllCarsModel */
    @Test
    fun `getAllCarsModel with valid input`() {
        val result = carModelService.getAllCarsModel(
            page = 0, size = 10, sort = "brand,asc", brand = "",
            model = "", segment = "", engineType = "",
            transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `getAllCarsModel with invalid page`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.getAllCarsModel(
                page = -1, size = 10, sort = "brand,asc", brand = "",
                model = "", segment = "", engineType = "",
                transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
            )
        }
        assertEquals("Page must be greater than or equal to 0 and size must be greater than 0", exception.message)
    }

    @Test
    fun `getAllCarsModel with invalid size`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.getAllCarsModel(
                page = 0, size = -1, sort = "brand,asc", brand = "",
                model = "", segment = "", engineType = "",
                transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
            )
        }
        assertEquals("Page must be greater than or equal to 0 and size must be greater than 0", exception.message)
    }

    @Test
    fun `getAllCarsModel with invalid cost`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.getAllCarsModel(
                page = 0, size = 10, sort = "brand,asc", brand = "",
                model = "", segment = "", engineType = "",
                transmissionType = "", minCostPerDay = 100.0, maxCostPerDay = 50.0
            )
        }
        assertEquals("Invalid cost per day range: minCostPerDay must be greater than or equal to 0 and less than or equal to maxCostPerDay", exception.message)
    }

    @Test
    fun `getAllCarsModel with invalid order field`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.getAllCarsModel(
                page = 0, size = 10, sort = "brand,invalidOrder", brand = "",
                model = "", segment = "", engineType = "",
                transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
            )
        }
        assertEquals("Invalid sort order: invalidOrder. Allowed values are 'asc' or 'desc'.", exception.message)
    }

    @Test
    fun `getAllCarsModel with invalid sort field`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.getAllCarsModel(
                page = 0, size = 10, sort = "invalidField,asc", brand = "",
                model = "", segment = "", engineType = "",
                transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
            )
        }
        assertEquals("Invalid sort field: invalidField.", exception.message)
    }

    @Test
    fun `getAllCarsModel with empty result`() {
        val result = carModelService.getAllCarsModel(
            page = 0, size = 10, sort = "brand,asc", brand = "NonExistentBrand",
            model = "", segment = "", engineType = "",
            transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
        )
        assertNotNull(result)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getAllCarsModel with filters`() {
        val result = carModelService.getAllCarsModel(
            page = 0, size = 10, sort = "brand,asc", brand = "Toyota",
            model = "", segment = "", engineType = "",
            transmissionType = "", minCostPerDay = -1.0, maxCostPerDay = -1.0
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.brand == "Toyota" })
    }


    /* getCarModelById */
    @Test
    fun `getCarModelById with valid ID`() {
        val carModel = carModelService.getCarModelById(1L)
        assertNotNull(carModel)
        assertEquals("Toyota", carModel.brand)
    }

    @Test
    fun `getCarModelById with invalid ID`() {
        val exception = assertThrows(Exception::class.java) {
            carModelService.getCarModelById(9999L)
        }
        assertTrue(exception.message!!.contains("not found"))
    }

    /* addCarModel */
    @Test
    fun `addCarModel with valid input`() {
        val carModelDTO = CarModelDTO(
            carModelId = 0,
            brand = "Honda",
            model = "Civic",
            modelYear = 2023,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 60.0
        )
        val id = carModelService.addCarModel(carModelDTO)
        assertTrue(id > 0)
    }

    @Test
    fun `addCarModel with duplicate model and brand`() {
        val carModelDTO = CarModelDTO(
            carModelId = 0,
            brand = "Toyota",
            model = "Corolla",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 50.0
        )
        val exception = assertThrows(Exception::class.java) {
            carModelService.addCarModel(carModelDTO)
        }
        assertTrue(exception.message!!.contains("already exists"))
    }

    /* updateCarModel */
    @Test
    fun `updateCarModel with valid input`() {
        val carModelDTO = CarModelDTO(
            carModelId = 1,
            brand = "Toyota",
            model = "Corolla Updated",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 55.0
        )
        val updatedCarModel = carModelService.updateCarModel(1L, carModelDTO)
        assertEquals("Corolla Updated", updatedCarModel.model)
        assertEquals(55.0, updatedCarModel.costPerDay)
    }

    @Test
    fun `updateCarModel with mismatched ID`() {
        val carModelDTO = CarModelDTO(
            carModelId = 2,
            brand = "Toyota",
            model = "Corolla Updated",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 55.0
        )
        val exception = assertThrows(IllegalArgumentException::class.java) {
            carModelService.updateCarModel(1L, carModelDTO)
        }
        assertEquals("Car model ID mismatch", exception.message)
    }

    @Test
    fun `updateCarModel with non-existent ID`() {
        val carModelDTO = CarModelDTO(
            carModelId = 9999,
            brand = "Toyota",
            model = "Corolla Updated",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1800,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 55.0
        )
        val exception = assertThrows(Exception::class.java) {
            carModelService.updateCarModel(9999L, carModelDTO)
        }
        assertTrue(exception.message!!.contains("not found"))
    }

    @Test
    fun  `updateCarModel with duplicate model and brand`() {
        val carModelDTO = CarModelDTO(
            carModelId = 2,
            brand = "Toyota",
            model = "Corolla",
            modelYear = 2022,
            segment = "Compact",
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = "Sedan",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1850,
            airConditioning = true,
            infotainmentOptions = listOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            costPerDay = 50.0
        )
        val exception = assertThrows(Exception::class.java) {
            carModelService.updateCarModel(2L, carModelDTO)
        }
        assertTrue(exception.message!!.contains("already exists"))
    }

    /* deleteCarModel */
    @Test
    fun `deleteCarModel with valid ID`() {
        carModelService.deleteCarModel(1L)
        val exception = assertThrows(Exception::class.java) {
            carModelService.getCarModelById(1L)
        }

        val vehicleException = assertThrows(Exception::class.java) {
            vehicleService.getVehicleById(1L)
        }

        assertTrue(exception.message!!.contains("not found"))
        assertTrue(vehicleException.message!!.contains("not found"))
    }

    @Test
    fun `deleteCarModel with invalid ID`() {
        val exception = assertThrows(Exception::class.java) {
            carModelService.deleteCarModel(9999L)
        }
        assertTrue(exception.message!!.contains("not found"))
    }
}


@Transactional
@Rollback
class ServiceTestMaintenance : IntegrationTest() {
    @Autowired
    private lateinit var maintenanceService: MaintenanceService

    /* getFilteredMaintenances */
    @Test
    fun `getFilteredMaintenances with valid filters`() {
        val result = maintenanceService.getFilteredMaintenances(
            vehicleId = 3L,
            from = LocalDate.of(2025, 1, 1),
            to = LocalDate.of(2025, 12, 31),
            pageable = PageRequest.of(0, 10)
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.serviceDate.isAfter(LocalDate.of(2025, 1, 1)) })
    }

    @Test
    fun `getFilteredMaintenances with invalid vehicle ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.getFilteredMaintenances(
                vehicleId = 9999L,
                from = LocalDate.of(2025, 1, 1),
                to = LocalDate.of(2025, 12, 31),
                pageable = PageRequest.of(0, 10)
            )
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    @Test
    fun `getFilteredMaintenances with invalid date range`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            maintenanceService.getFilteredMaintenances(
                vehicleId = 3L,
                from = LocalDate.of(2025, 12, 31),
                to = LocalDate.of(2025, 1, 1),
                pageable = PageRequest.of(0, 10)
            )
        }
        assertEquals("'from' date cannot be after 'to' date.", exception.message)
    }

    /* createMaintenance */
    @Test
    fun `createMaintenance with valid input`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Brake issue",
            maintenanceDescription = "Brake pads replaced",
            serviceDate = LocalDate.of(2025, 5, 1),
            nextServiceDate = LocalDate.of(2025, 11, 1)
        )
        val result = maintenanceService.createMaintenance(vehicleId = 1L, dto = dto)
        assertNotNull(result)
        assertEquals("Brake issue", result.defectDescription)
    }

    @Test
    fun `createMaintenance with invalid vehicle ID`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Brake issue",
            maintenanceDescription = "Brake pads replaced",
            serviceDate = LocalDate.of(2025, 5, 1),
            nextServiceDate = LocalDate.of(2025, 11, 1)
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.createMaintenance(vehicleId = 9999L, dto = dto)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* getMaintenanceById */
    @Test
    fun `getMaintenanceById with valid IDs`() {
        val result = maintenanceService.getMaintenanceById(vehicleId = 3L, maintenanceId = 1L)
        assertNotNull(result)
        assertEquals(1L, result.maintenanceId)
    }

    @Test
    fun `getMaintenanceById with invalid vehicle ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.getMaintenanceById(vehicleId = 9999L, maintenanceId = 1L)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    @Test
    fun `getMaintenanceById with invalid maintenance ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.getMaintenanceById(vehicleId = 3L, maintenanceId = 9999L)
        }
        assertEquals("Maintenance record with id 9999 not found", exception.message)
    }

    @Test
    fun `getMaintenanceById with mismatched vehicle and maintenance IDs`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            maintenanceService.getMaintenanceById(vehicleId = 1L, maintenanceId = 1L)
        }
        assertEquals("Maintenance record does not belong to vehicle 1", exception.message)
    }

    /* updateMaintenance */
    @Test
    fun `updateMaintenance with valid input`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 6, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )
        val result = maintenanceService.updateMaintenance(vehicleId = 3L, maintenanceId = 1L, dto = dto)
        assertNotNull(result)
        assertEquals("Updated defect", result.defectDescription)
    }

    @Test
    fun `updateMaintenance with invalid vehicle ID`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 6, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.updateMaintenance(vehicleId = 9999L, maintenanceId = 1L, dto = dto)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    @Test
    fun `updateMaintenance with invalid maintenance ID`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 6, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            maintenanceService.updateMaintenance(vehicleId = 3L, maintenanceId = 9999L, dto = dto)
        }
        assertEquals("Maintenance record with id 9999 not found", exception.message)
    }

    @Test
    fun `updateMaintenance with mismatched vehicle and maintenance IDs`() {
        val dto = CreateMaintenanceRecordDTO(
            defectDescription = "Updated defect",
            maintenanceDescription = "Updated maintenance",
            serviceDate = LocalDate.of(2025, 6, 1),
            nextServiceDate = LocalDate.of(2025, 12, 1)
        )
        val exception = assertThrows(IllegalArgumentException::class.java) {
            maintenanceService.updateMaintenance(vehicleId = 1L, maintenanceId = 1L, dto = dto)
        }
        assertEquals("Maintenance record does not belong to vehicle 1", exception.message)
    }
}

@Transactional
@Rollback
class ServiceTestNote : IntegrationTest() {
    @Autowired
    private lateinit var noteService: NoteService

    /* createNote */
    @Test
    fun `createNote with valid input`() {
        val dto = CreateNoteDTO(
            content = "New note for vehicle",
            author = "TestUser"
        )
        val result = noteService.createNote(vehicleId = 1L, dto = dto)
        assertNotNull(result)
        assertEquals("New note for vehicle", result.content)
        assertEquals("TestUser", result.author)
    }

    @Test
    fun `createNote with invalid vehicle ID`() {
        val dto = CreateNoteDTO(
            content = "New note for vehicle",
            author = "TestUser"
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            noteService.createNote(vehicleId = 9999L, dto = dto)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* getFilteredNotes */
    @Test
    fun `getFilteredNotes with valid filters`() {
        val result = noteService.getFilteredNotes(
            vehicleId = 1L,
            author = null,
            from = LocalDateTime.of(2025, 1, 1, 0, 0),
            to = LocalDateTime.of(2025, 12, 31, 23, 59),
            pageable = PageRequest.of(0, 10)
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.createdAt.isAfter(LocalDateTime.of(2025, 1, 1, 0, 0)) })
    }

    @Test
    fun `getFilteredNotes with invalid vehicle ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            noteService.getFilteredNotes(
                vehicleId = 9999L,
                author = null,
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 12, 31, 23, 59),
                pageable = PageRequest.of(0, 10)
            )
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    @Test
    fun `getFilteredNotes with valid author filter`() {
        val result = noteService.getFilteredNotes(
            vehicleId = 1L,
            author = "Admin",
            from = null,
            to = null,
            pageable = PageRequest.of(0, 10)
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.author == "Admin" })
    }

    @Test
    fun `getFilteredNotes with invalid date range`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            noteService.getFilteredNotes(
                vehicleId = 1L,
                author = null,
                from = LocalDateTime.of(2025, 12, 31, 23, 59),
                to = LocalDateTime.of(2025, 1, 1, 0, 0),
                pageable = PageRequest.of(0, 10)
            )
        }
        assertEquals("'from' datetime cannot be after 'to' datetime.", exception.message)
    }

    @Test
    fun `getFilteredNotes with no results`() {
        val result = noteService.getFilteredNotes(
            vehicleId = 1L,
            author = "NonExistentAuthor",
            from = null,
            to = null,
            pageable = PageRequest.of(0, 10)
        )
        assertNotNull(result)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getFilteredNotes with invalid page size`() {
        assertThrows(IllegalArgumentException::class.java) {
            noteService.getFilteredNotes(
                vehicleId = 1L,
                author = null,
                from = null,
                to = null,
                pageable = PageRequest.of(0, -10)
            )
        }
    }

    @Test
    fun `getFilteredNotes with invalid page number`() {
        assertThrows(IllegalArgumentException::class.java) {
            noteService.getFilteredNotes(
                vehicleId = 1L,
                author = null,
                from = null,
                to = null,
                pageable = PageRequest.of(-1, 10)
            )
        }
    }
}


@Transactional
@Rollback
class ServiceTestReservation : IntegrationTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var reservationService: ReservationService

    @Autowired
    private lateinit var restTemplate: RestTemplate

    private lateinit var mockServer: MockRestServiceServer

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository
    @Autowired
    private lateinit var outboxRepository: OutboxRepository


    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        mockServer = MockRestServiceServer.createServer(restTemplate)
    }

    /* getAllReservations */
    @Test
    fun `getAllReservations with valid filters`() {
        val result = reservationService.getAllReservations(
            page = 0,
            size = 10,
            sortDirection = "ASC",
            sortBy = "startDate",
            userId = null,
            vehicleId = null,
            startDate = LocalDateTime.of(2025, 1, 1, 0, 0),
            endDate = LocalDateTime.of(2025, 12, 31, 23, 59)
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `getAllReservations with invalid sort direction`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.getAllReservations(
                page = 0,
                size = 10,
                sortDirection = "INVALID",
                sortBy = "startDate",
                userId = null,
                vehicleId = null,
                startDate = null,
                endDate = null
            )
        }
        assertEquals("Invalid sort direction: INVALID. Allowed values are 'ASC' or 'DESC'.", exception.message)
    }

    @Test
    fun `getAllReservations with invalid sort field`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.getAllReservations(
                page = 0,
                size = 10,
                sortDirection = "ASC",
                sortBy = "invalidField",
                userId = null,
                vehicleId = null,
                startDate = null,
                endDate = null
            )
        }
        assertEquals("Invalid sort field: invalidField.", exception.message)
    }

    @Test
    fun `getAllReservations with invalid page`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.getAllReservations(
                page = -1,
                size = 10,
                sortDirection = "ASC",
                sortBy = "startDate",
                userId = null,
                vehicleId = null,
                startDate = null,
                endDate = null
            )
        }
        assertEquals("Page must be greater than or equal to 0 and size must be greater than 0", exception.message)
    }

    @Test
    fun `getAllReservations with invalid size`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.getAllReservations(
                page = 0,
                size = 0,
                sortDirection = "ASC",
                sortBy = "startDate",
                userId = null,
                vehicleId = null,
                startDate = null,
                endDate = null
            )
        }
        assertEquals("Page must be greater than or equal to 0 and size must be greater than 0", exception.message)
    }

    @Test
    fun `getAllReservations with invalid date range`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.getAllReservations(
                page = 0,
                size = 10,
                sortDirection = "ASC",
                sortBy = "startDate",
                userId = null,
                vehicleId = null,
                startDate = LocalDateTime.of(2025, 12, 31, 23, 59),
                endDate = LocalDateTime.of(2025, 1, 1, 0, 0)
            )
        }
        assertEquals("Start date must be before end date", exception.message)
    }

    @Test
    fun `getAllReservations with only startDate`() {
        val result = reservationService.getAllReservations(
                page = 0,
                size = 10,
                sortDirection = "ASC",
                sortBy = "startDate",
                userId = null,
                vehicleId = null,
                startDate = LocalDateTime.of(2025, 1, 31, 23, 59),
                endDate = null
            )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    /* getReservationById */
    @Test
    fun `getReservationById with valid ID`() {
        val result = reservationService.getReservationById(1L)
        assertNotNull(result)
        assertEquals(1L, result!!.reservationId)
    }

    @Test
    fun `getReservationById with invalid ID`() {
        val exception = assertThrows(Exception::class.java) {
            reservationService.getReservationById(9999L)
        }
        assertTrue(exception.message!!.contains("Reservation with 9999 ID not found"))
    }

    /* createReservation */
    @Test
    fun `createReservation with valid input`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 1, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 7, 5, 10, 0)
        val reliabilityScore = 91

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andExpect(method(org.springframework.http.HttpMethod.GET))
            .andRespond(
                withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
            )

        val initialOutboxCount = outboxRepository.count()

        val result = reservationService.createReservation(
            userId = userId,
            vehicleId = vehicleId,
            startDate = startDate,
            endDate = endDate
        )

        assertNotNull(result)
        assertEquals(vehicleId, result.vehicleId)
        assertEquals(userId, result.userId)
        assertEquals(ReservationStatus.PENDING_PAYMENT, result.status, "Reservation status should be PENDING_PAYMENT")
        assertNotNull(result.reservationId, "Saved reservation should have a DB-assigned ID")
        assertTrue(result.reservationId > 0, "Reservation ID should be greater than 0")

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())

        assertTrue(outboxEvents.isNotEmpty(), "Failed to find the created Outbox event by aggregateId.")
        assertEquals(1, outboxEvents.size, "Exactly one Outbox event should be found for the reservation ID.")

        val outboxEvent = outboxEvents.first()

        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationCreation", outboxEvent.type)
        assertNotNull(outboxEvent.payload)
        assertEquals(false, outboxEvent.processed)

        val payloadNode: JsonNode = objectMapper.readTree(outboxEvent.payload)

        val vehicleFromDb = vehicleRepository.findById(vehicleId).orElseThrow { NoSuchElementException("Vehicle not found in DB") }
        val carModelFromDb = vehicleFromDb.carModel
        val realCostPerDay = carModelFromDb.costPerDay
        val expectedCarModelName = carModelFromDb.model

        val days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate())
        val expectedPrice = BigDecimal(realCostPerDay).multiply(BigDecimal(days)).setScale(2, RoundingMode.HALF_UP)

        val payloadReservationIdNode = payloadNode.get("reservationId")
        assertNotNull(payloadReservationIdNode, "The 'reservationId' field should be present in the payload JSON")
        assertEquals(result.reservationId, payloadReservationIdNode.asLong())

        val payloadUserIdNode = payloadNode.get("userId")
        assertNotNull(payloadUserIdNode, "The 'userId' field should be present in the payload JSON")
        assertEquals(userId, payloadUserIdNode.asLong())

        val payloadCarModelNode = payloadNode.get("carModel")
        assertNotNull(payloadCarModelNode, "The 'carModel' field should be present in the payload JSON")
        assertEquals(expectedCarModelName, payloadCarModelNode.asText())

        val priceNode = payloadNode.get("price")
        assertNotNull(priceNode, "The 'price' field should be present in the payload JSON")
        assertTrue(priceNode.isDouble || priceNode.isLong || priceNode.isInt, "The 'price' field in the payload JSON should be a number")
        assertEquals(expectedPrice.toDouble(), priceNode.asDouble(), 0.001, "Verify price in payload JSON")

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount + 1, finalOutboxCount, "Total Outbox count should increase by 1")
    }


    @Test
    fun `createReservation with no reliabilityScore`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 5, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(UserNotEligible::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId is not elegible to book this vehicle"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with reliabilityScore less than 20`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 5, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":10}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(UserNotEligible::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId is not elegible to book this vehicle"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with reliabilityScore more than 20`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 6, 9, 0)

        val reliabilityScore = 21

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val result = reservationService.createReservation(
            userId = userId,
            vehicleId = vehicleId,
            startDate = startDate,
            endDate = endDate
        )

        assertNotNull(result)
        assertEquals(vehicleId, result.vehicleId)
        assertEquals(userId, result.userId)
        assertEquals(ReservationStatus.PENDING_PAYMENT, result.status)
        assertNotNull(result.reservationId)
        assertTrue(result.reservationId > 0)

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())
        assertTrue(outboxEvents.isNotEmpty(), "At least one Outbox event should have been created for the reservation")
        assertEquals(1, outboxEvents.size, "Exactly one Outbox event should be found for the reservation ID.")
        val outboxEvent = outboxEvents.first()

        assertNotNull(outboxEvent)
        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationCreation", outboxEvent.type)
        assertNotNull(outboxEvent.payload)

        val payloadNode: JsonNode = objectMapper.readTree(outboxEvent.payload)

        val vehicleFromDb = vehicleRepository.findById(vehicleId).orElseThrow { NoSuchElementException("Vehicle not found in DB") }
        val carModelFromDb = vehicleFromDb.carModel
        val realCostPerDay = carModelFromDb.costPerDay
        val expectedCarModelName = carModelFromDb.model

        val days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate())
        val expectedPrice = BigDecimal(realCostPerDay).multiply(BigDecimal(days)).setScale(2, RoundingMode.HALF_UP)

        val payloadReservationIdNode = payloadNode.get("reservationId")
        assertNotNull(payloadReservationIdNode, "The 'reservationId' field should be present in the payload")
        assertEquals(result.reservationId, payloadReservationIdNode.asLong())

        val payloadUserIdNode = payloadNode.get("userId")
        assertNotNull(payloadUserIdNode, "The 'userId' field should be present in the payload")
        assertEquals(userId, payloadUserIdNode.asLong())

        val payloadCarModelNode = payloadNode.get("carModel")
        assertNotNull(payloadCarModelNode, "The 'carModel' field should be present in the payload")
        assertEquals(expectedCarModelName, payloadCarModelNode.asText())

        val priceNode = payloadNode.get("price")
        assertNotNull(priceNode, "The 'price' field should be present in the payload")
        assertTrue(priceNode.isDouble || priceNode.isLong || priceNode.isInt, "The 'price' field in the payload should be a number")
        assertEquals(expectedPrice.toDouble(), priceNode.asDouble(), 0.001, "Verify price in payload")

        assertFalse(outboxEvent.processed)
        assertEquals(initialOutboxCount + 1, outboxRepository.count())
    }

    @Test
    fun `createReservation with reliabilityScore less than 50`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 20, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":49}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(UserNotEligible::class.java){
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId is not elegible to book this vehicle"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with reliabilityScore more than 50`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 20, 9, 0)

        val reliabilityScore = 51

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val result = reservationService.createReservation(
            userId = userId,
            vehicleId = vehicleId,
            startDate = startDate,
            endDate = endDate
        )

        assertNotNull(result)
        assertEquals(vehicleId, result.vehicleId)
        assertEquals(userId, result.userId)
        assertEquals(ReservationStatus.PENDING_PAYMENT, result.status)
        assertNotNull(result.reservationId)
        assertTrue(result.reservationId > 0)

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())
        assertTrue(outboxEvents.isNotEmpty(), "At least one Outbox event should have been created for the reservation")
        assertEquals(1, outboxEvents.size, "Exactly one Outbox event should be found for the reservation ID.")
        val outboxEvent = outboxEvents.first()

        assertNotNull(outboxEvent)
        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationCreation", outboxEvent.type)
        assertNotNull(outboxEvent.payload)

        val payloadNode: JsonNode = objectMapper.readTree(outboxEvent.payload)

        val vehicleFromDb = vehicleRepository.findById(vehicleId).orElseThrow { NoSuchElementException("Vehicle not found in DB") }
        val carModelFromDb = vehicleFromDb.carModel
        val realCostPerDay = carModelFromDb.costPerDay
        val expectedCarModelName = carModelFromDb.model

        val days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate())
        val expectedPrice = BigDecimal(realCostPerDay).multiply(BigDecimal(days)).setScale(2, RoundingMode.HALF_UP)

        val payloadReservationIdNode = payloadNode.get("reservationId")
        assertNotNull(payloadReservationIdNode, "The 'reservationId' field should be present in the payload")
        assertEquals(result.reservationId, payloadReservationIdNode.asLong())

        val payloadUserIdNode = payloadNode.get("userId")
        assertNotNull(payloadUserIdNode, "The 'userId' field should be present in the payload")
        assertEquals(userId, payloadUserIdNode.asLong())

        val payloadCarModelNode = payloadNode.get("carModel")
        assertNotNull(payloadCarModelNode, "The 'carModel' field should be present in the payload")
        assertEquals(expectedCarModelName, payloadCarModelNode.asText())

        val priceNode = payloadNode.get("price")
        assertNotNull(priceNode, "The 'price' field should be present in the payload")
        assertTrue(priceNode.isDouble || priceNode.isLong || priceNode.isInt, "The 'price' field in the payload should be a number")
        assertEquals(expectedPrice.toDouble(), priceNode.asDouble(), 0.001, "Verify price in payload")

        assertFalse(outboxEvent.processed)
        assertEquals(initialOutboxCount + 1, outboxRepository.count())
    }


    @Test
    fun `createReservation with reliabilityScore less than 70`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 30, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":69}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(UserNotEligible::class.java){
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId is not elegible to book this vehicle"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with reliabilityScore more than 70`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 30, 9, 0)

        val reliabilityScore = 71

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val result = reservationService.createReservation(
            userId = userId,
            vehicleId = vehicleId,
            startDate = startDate,
            endDate = endDate
        )

        assertNotNull(result)
        assertEquals(vehicleId, result.vehicleId)
        assertEquals(userId, result.userId)
        assertEquals(ReservationStatus.PENDING_PAYMENT, result.status)
        assertNotNull(result.reservationId)
        assertTrue(result.reservationId > 0)

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())
        assertTrue(outboxEvents.isNotEmpty(), "At least one Outbox event should have been created for the reservation")
        assertEquals(1, outboxEvents.size, "Exactly one Outbox event should be found for the reservation ID.")
        val outboxEvent = outboxEvents.first()

        assertNotNull(outboxEvent)
        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationCreation", outboxEvent.type)
        assertNotNull(outboxEvent.payload)

        val payloadNode: JsonNode = objectMapper.readTree(outboxEvent.payload)

        val vehicleFromDb = vehicleRepository.findById(vehicleId).orElseThrow { NoSuchElementException("Vehicle not found in DB") }
        val carModelFromDb = vehicleFromDb.carModel
        val realCostPerDay = carModelFromDb.costPerDay
        val expectedCarModelName = carModelFromDb.model

        val days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate())
        val expectedPrice = BigDecimal(realCostPerDay).multiply(BigDecimal(days)).setScale(2, RoundingMode.HALF_UP)

        val payloadReservationIdNode = payloadNode.get("reservationId")
        assertNotNull(payloadReservationIdNode, "The 'reservationId' field should be present in the payload")
        assertEquals(result.reservationId, payloadReservationIdNode.asLong())

        val payloadUserIdNode = payloadNode.get("userId")
        assertNotNull(payloadUserIdNode, "The 'userId' field should be present in the payload")
        assertEquals(userId, payloadUserIdNode.asLong())

        val payloadCarModelNode = payloadNode.get("carModel")
        assertNotNull(payloadCarModelNode, "The 'carModel' field should be present in the payload")
        assertEquals(expectedCarModelName, payloadCarModelNode.asText())

        val priceNode = payloadNode.get("price")
        assertNotNull(priceNode, "The 'price' field should be present in the payload")
        assertTrue(priceNode.isDouble || priceNode.isLong || priceNode.isInt, "The 'price' field in the payload should be a number")
        assertEquals(expectedPrice.toDouble(), priceNode.asDouble(), 0.001, "Verify price in payload")

        assertFalse(outboxEvent.processed)
        assertEquals(initialOutboxCount + 1, outboxRepository.count())
    }


    @Test
    fun `createReservation with unavailable vehicle (same date range)`() {
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 5, 10, 0)

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(VehicleNotAvailable::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("Vehicle not available"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with unavailable vehicle (overlapping date range start)`() {
        val userId = 101L
        val vehicleId = 2L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 14, 10, 0)

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(VehicleNotAvailable::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("Vehicle not available"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with unavailable vehicle (overlapping date range end)`() {
        val userId = 101L
        val vehicleId = 2L
        val startDate = LocalDateTime.of(2025, 8, 11, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 16, 10, 0)

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(VehicleNotAvailable::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("Vehicle not available"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with unavailable vehicle (overlapping date range)`() {
        val userId = 101L
        val vehicleId = 3L
        val startDate = LocalDateTime.of(2025, 8, 21, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 24, 10, 0)

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(VehicleNotAvailable::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("Vehicle not available"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    @Test
    fun `createReservation with invalid user`() {
        val userId = 9999L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 5, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 5, 5, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withStatus(HttpStatus.NOT_FOUND).body("""{"error":"User with id $userId not found"}""").contentType(MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(NoSuchElementException::class.java) {
            reservationService.createReservation(
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId not found"))

        assertEquals(initialOutboxCount, outboxRepository.count(), "No Outbox events should have been created on error")
    }

    /* updateReservation */
    @Test
    @Transactional
    fun `updateReservation with valid input`() {
        val reservationId = 1L
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 5, 10, 0)

        val newStartDate = LocalDateTime.of(2025, 9, 1, 10, 0)
        val newEndDate = LocalDateTime.of(2025, 9, 10, 10, 0)
        val reliabilityScore = 100

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andExpect(method(org.springframework.http.HttpMethod.GET))
            .andRespond(
                withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
            )

        val initialOutboxCount = outboxRepository.count()

        val result = reservationService.updateReservation(
            reservationId = reservationId,
            userId = userId,
            vehicleId = vehicleId,
            startDate = newStartDate,
            endDate = newEndDate
        )

        assertNotNull(result)
        assertEquals(reservationId, result.reservationId)
        assertEquals(userId, result.userId)
        assertEquals(vehicleId, result.vehicleId)
        assertEquals(ReservationStatus.PENDING_PAYMENT, result.status)
        assertEquals(newStartDate, result.startDate)
        assertEquals(newEndDate, result.endDate)

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())

        assertTrue(outboxEvents.isNotEmpty())
        assertEquals(1, outboxEvents.size)

        val outboxEvent = outboxEvents.first()

        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationUpdate", outboxEvent.type)
        assertNotNull(outboxEvent.payload)
        assertEquals(false, outboxEvent.processed)

        val payloadNode: JsonNode = objectMapper.readTree(outboxEvent.payload)

        val vehicleFromDb = vehicleRepository.findById(vehicleId).orElseThrow { NoSuchElementException("Vehicle not found in DB") }
        val carModelFromDb = vehicleFromDb.carModel
        val realCostPerDay = carModelFromDb.costPerDay

        val days = ChronoUnit.DAYS.between(newStartDate.toLocalDate(), newEndDate.toLocalDate())
        val expectedPrice = BigDecimal(realCostPerDay).multiply(BigDecimal(days)).setScale(2, RoundingMode.HALF_UP)

        val payloadReservationIdNode = payloadNode.get("reservationId")
        assertNotNull(payloadReservationIdNode)
        assertEquals(result.reservationId, payloadReservationIdNode.asLong())

        val payloadUserIdNode = payloadNode.get("userId")
        assertNotNull(payloadUserIdNode)
        assertEquals(userId, payloadUserIdNode.asLong())

        val payloadCarModelNode = payloadNode.get("carModel")
        assertNotNull(payloadCarModelNode)
        assertEquals(carModelFromDb.model, payloadCarModelNode.asText())

        val priceNode = payloadNode.get("price")
        assertNotNull(priceNode)
        assertTrue(priceNode.isDouble || priceNode.isLong || priceNode.isInt)
        assertEquals(expectedPrice.toDouble(), priceNode.asDouble(), 0.001)


        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount + 1, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with unavailable vehicle (same date range)`() {
        val reservationId = 4L // This reservation in data-test.sql should cause a conflict
        val userId = 104L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2026, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2026, 8, 5, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/101")
        ).andRespond(
            withSuccess("""{"id":101, "reliabilityScore":100}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(VehicleNotAvailable::class.java) {
            reservationService.updateReservation(
                reservationId = 1L, // Tentiamo di aggiornare la prenotazione 1
                userId = 101L, // Con l'utente 101
                vehicleId = vehicleId,
                startDate = LocalDateTime.of(2026, 8, 2, 10, 0), // Date che si sovrappongono alla prenotazione 4
                endDate = LocalDateTime.of(2026, 8, 4, 10, 0)
            )
        }
        assertTrue(exception.message!!.contains("Vehicle with id 1 is not available for the selected dates."))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with valid overlapping date range`() {
        val reservationId = 1L
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 5, 10, 0)

        val newStartDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val newEndDate = LocalDateTime.of(2025, 8, 12, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":100}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()


        val result = reservationService.updateReservation(
            reservationId = reservationId,
            userId = userId,
            vehicleId = vehicleId,
            startDate = newStartDate,
            endDate = newEndDate
        )
        assertNotNull(result)
        assertEquals(reservationId, result.reservationId)
        assertEquals(newStartDate, result.startDate)
        assertEquals(newEndDate, result.endDate)

        val outboxEvents = outboxRepository.findByAggregateId(result.reservationId.toString())

        assertTrue(outboxEvents.isNotEmpty())
        assertEquals(1, outboxEvents.size)

        val outboxEvent = outboxEvents.first()

        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(result.reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationUpdate", outboxEvent.type)
        assertNotNull(outboxEvent.payload)
        assertEquals(false, outboxEvent.processed)

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount + 1, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with invalid state`(){
        val reservationId = 2L
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 12, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":100}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(ReservationStatusNotValid::class.java) {
            reservationService.updateReservation(
                reservationId = reservationId,
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("Reservation with id $reservationId is not in a state that allows updates"))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with invalid user`() {
        val reservationId = 1L
        val userId = 9999L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 12, 10, 0)

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withStatus(HttpStatus.NOT_FOUND).body("""{"error":"User with id $userId not found"}""").contentType(MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(NoSuchElementException::class.java) {
            reservationService.updateReservation(
                reservationId = reservationId,
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId not found"))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with user ID mismatch`() {
        val reservationId = 1L
        val userId = 102L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 12, 10, 0)
        val reliabilityScore = 100

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(IllegalArgumentException::class.java) {
            reservationService.updateReservation(
                reservationId = reservationId,
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User ID does not match the reservation's user ID"))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `updateReservation with reliabilityScore less than required`() {
        val reservationId = 1L
        val userId = 101L
        val vehicleId = 1L
        val startDate = LocalDateTime.of(2025, 8, 1, 10, 0)
        val endDate = LocalDateTime.of(2025, 8, 12, 10, 0)

        val reliabilityScore = 10

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/$userId")
        ).andRespond(
            withSuccess("""{"id":$userId, "reliabilityScore":$reliabilityScore}""", MediaType.APPLICATION_JSON)
        )

        val initialOutboxCount = outboxRepository.count()


        val exception = assertThrows(UserNotEligible::class.java) {
            reservationService.updateReservation(
                reservationId = reservationId,
                userId = userId,
                vehicleId = vehicleId,
                startDate = startDate,
                endDate = endDate
            )
        }
        assertTrue(exception.message!!.contains("User with id $userId is not elegible to book this vehicle"))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount)
    }

    @Test
    @Transactional
    fun `deleteReservation with valid ID`() {
        val reservationId = 1L

        val initialOutboxCount = outboxRepository.count()

        reservationService.deleteReservation(reservationId)

        val exception = assertThrows(ReservationNotFound::class.java) {
            reservationService.getReservationById(reservationId)
        }
        assertTrue(exception.message!!.contains("Reservation with $reservationId ID not found"))


        val outboxEvents = outboxRepository.findByAggregateId(reservationId.toString())

        assertTrue(outboxEvents.isNotEmpty(), "Failed to find the created Outbox event by aggregateId after delete.")
        assertEquals(1, outboxEvents.size, "Exactly one Outbox event should be found for the reservation ID after delete.")

        val outboxEvent = outboxEvents.first()

        assertEquals("reservation", outboxEvent.aggregateType)
        assertEquals(reservationId.toString(), outboxEvent.aggregateId)
        assertEquals("ReservationDeletion", outboxEvent.type, "Outbox event type should be ReservationDeletion")
        assertNotNull(outboxEvent.payload)
        assertEquals(false, outboxEvent.processed)

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount + 1, finalOutboxCount, "Total Outbox count should increase by 1 after delete")

    }

    @Test
    @Transactional
    fun `deleteReservation with invalid ID`() {
        val reservationId = 9999L

        val initialOutboxCount = outboxRepository.count()

        val exception = assertThrows(ReservationNotFound::class.java) {
            reservationService.deleteReservation(reservationId)
        }
        assertTrue(exception.message!!.contains("Reservation with $reservationId ID not found"))

        val finalOutboxCount = outboxRepository.count()
        assertEquals(initialOutboxCount, finalOutboxCount, "No Outbox events should have been created on error")


    }

    /* pickupReservation */
    @Test
    fun `pickupReservation with valid ID`() {
        reservationService.pickupReservation(4L)
        val result = reservationService.getReservationById(4L)
        assertEquals("IN_USE", result?.status?.name)
    }

    @Test
    fun `pickupReservation with invalid state`() {
        val exception = assertThrows(Exception::class.java) {
            reservationService.pickupReservation(2L)
        }
        assertTrue(exception.message!!.contains("Reservation with id 2 is not in a state that allows pickup"))
    }

    @Test
    fun `pickupReservation with invalid ID`() {
        val exception = assertThrows(Exception::class.java) {
            reservationService.pickupReservation(9999L)
        }
        assertTrue(exception.message!!.contains("Reservation with 9999 ID not found"))
    }

    /* returnReservation */
    @Test
    fun `returnReservation with valid input`() {
        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102")
        ).andRespond(
            withSuccess("""{"id":102, "reliabilityScore":100}""", MediaType.APPLICATION_JSON)
        )

        mockServer.expect(
            once(), requestTo("http://localhost:9090/realms/car_rental/protocol/openid-connect/token")
        ).andRespond(
            withSuccess("""{"access_token":"fake-token"}""", MediaType.APPLICATION_JSON)
        )


        mockServer.expect(
            once(), requestTo("http://localhost:8081/api/v1/users/102/reliability")
        ).andRespond(
            withSuccess("""""", MediaType.APPLICATION_JSON)
        )

        reservationService.returnReservation(2L, arrayOf(0))
        val result = reservationService.getReservationById(2L)
        assertEquals("COMPLETED", result?.status?.name)
    }

    @Test
    fun `returnReservation with invalid state`() {
        val exception = assertThrows(Exception::class.java) {
            reservationService.returnReservation(1L, arrayOf(0))
        }
        assertTrue(exception.message!!.contains("Reservation with id 1 is not in a state that allows return"))
    }

    @Test
    fun `returnReservation with invalid ID`() {
        val exception = assertThrows(Exception::class.java) {
            reservationService.returnReservation(9999L, arrayOf(0))
        }
        assertTrue(exception.message!!.contains("Reservation with 9999 ID not found"))
    }
}


@Transactional
@Rollback
class ServiceTestVehicle : IntegrationTest() {
    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    /* getAllVehicles */
    @Test
    fun `getAllVehicles with valid filters`() {
        val result = vehicleService.getAllVehicles(
            pageable = PageRequest.of(0, 10),
            status = "AVAILABLE",
            carModelId = 1L,
            pendingCleaningOrRepairs = false
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.status == VehicleStatus.AVAILABLE })
    }

    @Test
    fun `getAllVehicles with no filters`() {
        val result = vehicleService.getAllVehicles(
                pageable = PageRequest.of(0, 10),
                status = "INVALID_STATUS",
                carModelId = null,
                pendingCleaningOrRepairs = null
        )

        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    /* getVehicleById */
    @Test
    fun `getVehicleById with valid ID`() {
        val result = vehicleService.getVehicleById(1L)
        assertNotNull(result)
        assertEquals("ABC123", result!!.licensePlate)
    }

    @Test
    fun `getVehicleById with invalid ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.getVehicleById(9999L)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* createVehicle */
    @Test
    fun `createVehicle with valid input`() {
        val result = vehicleService.createVehicle(
            carModelId = 1L,
            licensePlate = "NEW123",
            vin = "NEWVIN123456",
            pendingCleaningOrRepairs = false,
            kilometresTravelled = 1000
        )
        assertNotNull(result)
        assertEquals("NEW123", result.licensePlate)
        assertEquals("NEWVIN123456", result.vin)
    }

    @Test
    fun `createVehicle with duplicate license plate`() {
        val exception = assertThrows(Exception::class.java) {
            vehicleService.createVehicle(
                carModelId = 1L,
                licensePlate = "ABC123",
                vin = "NEWVIN123456",
                pendingCleaningOrRepairs = false,
                kilometresTravelled = 1000
            )
        }
        assertTrue(exception.message!!.contains("Vehicle with license plate ABC123 already exists"))
    }

    @Test
    fun `createVehicle with duplicate VIN`() {
        val exception = assertThrows(Exception::class.java) {
            vehicleService.createVehicle(
                carModelId = 1L,
                licensePlate = "NEW123",
                vin = "1HGCM82633A123456",
                pendingCleaningOrRepairs = false,
                kilometresTravelled = 1000
            )
        }
        assertTrue(exception.message!!.contains("Vehicle with vin 1HGCM82633A123456 already exists"))
    }

    @Test
    fun `createVehicle with invalid car model ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.createVehicle(
                carModelId = 9999L,
                licensePlate = "NEW123",
                vin = "NEWVIN123456",
                pendingCleaningOrRepairs = false,
                kilometresTravelled = 1000
            )
        }
        assertEquals("Car model with id 9999 not found", exception.message)
    }

    /* updateVehicle */
    @Test
    fun `updateVehicle with valid input`() {
        val dto = UpdateVehicleDTO(
            status = VehicleStatus.RENTED,
            kilometresTravelled = 20000,
            pendingCleaningOrRepairs = true
        )
        val result = vehicleService.updateVehicle(1L, dto)
        assertNotNull(result)
        assertEquals(VehicleStatus.RENTED, result.status)
        assertEquals(20000, result.kilometresTravelled)
        assertTrue(result.pendingCleaningOrRepairs)
    }

    @Test
    fun `updateVehicle with invalid ID`() {
        val dto = UpdateVehicleDTO(
            status = VehicleStatus.RENTED,
            kilometresTravelled = 20000,
            pendingCleaningOrRepairs = true
        )
        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.updateVehicle(9999L, dto)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* deleteVehicle */
    @Test
    fun `deleteVehicle with valid ID`() {
        vehicleService.deleteVehicle(1L)
        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.getVehicleById(1L)
        }
        assertEquals("Vehicle with id 1 not found", exception.message)
    }

    @Test
    fun `deleteVehicle with invalid ID`() {
        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.deleteVehicle(9999L)
        }
        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* updatePatchedVehicle */
    @Test
    fun `updatePatchedVehicle with valid patch`() {
        val patch = JsonPatch.fromJson(
            objectMapper.readTree(
                """
                [
                    { "op": "replace", "path": "/status", "value": "RENTED" },
                    { "op": "replace", "path": "/kilometresTravelled", "value": 15000 }
                ]
                """
            )
        )

        val result = vehicleService.updatePatchedVehicle(1L, patch)

        assertNotNull(result)
        assertEquals(VehicleStatus.RENTED, result.status)
        assertEquals(15000, result.kilometresTravelled)
    }

    @Test
    fun `updatePatchedVehicle with invalid ID`() {
        val patch = JsonPatch.fromJson(
            objectMapper.readTree(
                """
                [
                    { "op": "replace", "path": "/status", "value": "RENTED" }
                ]
                """
            )
        )

        val exception = assertThrows(NoSuchElementException::class.java) {
            vehicleService.updatePatchedVehicle(9999L, patch)
        }

        assertEquals("Vehicle with id 9999 not found", exception.message)
    }

    /* getAvailableVehicles */
    @Test
    fun `getAvailableVehicles with valid input`() {
        val result = vehicleService.getAvailableVehicles(
            page = 0,
            size = 10,
            sortBy = "licensePlate",
            sortDirection = "ASC",
            startDate = LocalDateTime.of(2025, 8, 1, 10, 0),
            endDate = LocalDateTime.of(2025, 8, 5, 10, 0)
        )
        assertNotNull(result)
        assertTrue(result.isNotEmpty())
        //assertTrue(result.all { it.status == VehicleStatus.AVAILABLE })
    }

    @Test
    fun `getAvailableVehicles with invalid sort direction`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            vehicleService.getAvailableVehicles(
                page = 0,
                size = 10,
                sortBy = "licensePlate",
                sortDirection = "INVALID",
                startDate = LocalDateTime.of(2025, 8, 1, 10, 0),
                endDate = LocalDateTime.of(2025, 8, 5, 10, 0)
            )
        }
        assertEquals("Invalid sort direction: INVALID. Allowed values are 'ASC' or 'DESC'.", exception.message)
    }

    @Test
    fun `getAvailableVehicles with invalid date range`() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            vehicleService.getAvailableVehicles(
                page = 0,
                size = 10,
                sortBy = "licensePlate",
                sortDirection = "ASC",
                startDate = LocalDateTime.of(2025, 8, 5, 10, 0),
                endDate = LocalDateTime.of(2025, 8, 1, 10, 0)
            )
        }
        assertEquals("Start date must be before end date", exception.message)
    }

    /* applyPatchToVehicle */
    @Test
    fun `applyPatchToVehicle with valid patch`() {
        val targetVehicle = VehicleDTO(
            vehicleId = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            status = VehicleStatus.AVAILABLE,
            kilometresTravelled = 10000,
            pendingCleaningOrRepairs = false,
            carModel = "Toyota",
            maintenanceHistory = emptyList(),
            notes = emptyList()
        )

        val patch = JsonPatch.fromJson(
            objectMapper.readTree(
                """
                [
                    { "op": "replace", "path": "/status", "value": "RENTED" },
                    { "op": "replace", "path": "/kilometresTravelled", "value": 20000 }
                ]
                """
            )
        )

        val result = vehicleService.applyPatchToVehicle(patch, targetVehicle)

        assertNotNull(result)
        assertEquals(VehicleStatus.RENTED, result.status)
        assertEquals(20000, result.kilometresTravelled)
    }

    @Test
    fun `applyPatchToVehicle with invalid patch`() {
        val targetVehicle = VehicleDTO(
            vehicleId = 1L,
            licensePlate = "ABC123",
            vin = "1HGCM82633A123456",
            status = VehicleStatus.AVAILABLE,
            kilometresTravelled = 10000,
            pendingCleaningOrRepairs = false,
            carModel = "Toyota",
            maintenanceHistory = emptyList(),
            notes = emptyList()
        )

        val patch = JsonPatch.fromJson(
            objectMapper.readTree(
                """
                [
                    { "op": "replace", "path": "/nonExistentField", "value": "INVALID" }
                ]
                """
            )
        )

        val exception = assertThrows(Exception::class.java) {
            vehicleService.applyPatchToVehicle(patch, targetVehicle)
        }

        assertTrue(exception.message!!.contains("no such path in target"))
    }
}