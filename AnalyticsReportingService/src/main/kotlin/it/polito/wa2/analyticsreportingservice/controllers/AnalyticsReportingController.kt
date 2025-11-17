package it.polito.wa2.analyticsreportingservice.controllers

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.dto.StatisticsDTO
import it.polito.wa2.analyticsreportingservice.services.AnalyticsReportingService
import org.slf4j.LoggerFactory
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import java.time.LocalDateTime
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import it.polito.wa2.analyticsreportingservice.dto.UsageDTO

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics Reporting", description = "Operations for retrieving reservation data, statistics, and vehicle usage for analytical purposes.")
class AnalyticsReportingController(
    private val analyticsReportingService: AnalyticsReportingService
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Operation(
        summary = "Get all reservations with optional filters",
        description = "Retrieves a list of reservations. Results can be filtered by vehicle features (air conditioning, USB, radio, bluetooth) and/or a date range (start date, end date). Requires 'ANALYTICS_ROLE'."
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of reservations.")
    @ApiResponse(responseCode = "403", description = "Access denied due to missing or insufficient role.")
    @GetMapping("/reservations")
    @PreAuthorize("hasAnyRole('MANAGER', 'ANALYTICS_ROLE')")    fun getAllReservations(
        @RequestParam(required = false) airConditioning: Boolean?,
        @RequestParam(required = false) usb: Boolean?,
        @RequestParam(required = false) radio: Boolean?,
        @RequestParam(required = false) bluetooth: Boolean?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?
    ): ResponseEntity<List<AnalyticsReportingDTO>> {
        logger.info("Getting all reservations with filters: airConditioning=$airConditioning, usb=$usb, radio=$radio, bluetooth=$bluetooth, startDate=$startDate, endDate=$endDate")

        val reservations = analyticsReportingService.getReservationsWithFilters(
            airConditioning = airConditioning,
            usb = usb,
            radio = radio,
            bluetooth = bluetooth,
            startDate = startDate,
            endDate = endDate
        )

        return ResponseEntity.ok(reservations)
    }

    /**
     * GET /api/analytics/statistics
     * Recupera statistiche aggregate sulle prenotazioni con percentuali per ogni categoria
     *
     * Query params:
     * - startDate: LocalDateTime (formato: yyyy-MM-dd HH:mm:ss)
     * - endDate: LocalDateTime (formato: yyyy-MM-dd HH:mm:ss )
     *
     * Esempio per capirci tutti TODO DA ELIMINARE IN CONSEGNA:
    {
    // QUI I VALORI SONO (descrizione, percentuale, conteggio delle occorrenze di quel tipo)
        "carModel": [
            {
            "description": "A4",
            "firstValue": 0.1,
            "secondValue": 3
            }, // descrizione, percentuale di A4 sul totale, quante A4 ci sono
            {
            "description": "208",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Astra",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "C-Class",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Clio",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Corolla",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Focus",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Golf",
            "firstValue": 0.0666666666666667,
            "secondValue": 2
            },
            {
            "description": "i30",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Model 3",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Octavia",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Panda",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Qashqai",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Sportage",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "X3",
            "firstValue": 0.1,
            "secondValue": 3
            }
            ],
            "brand": [
            {
            "description": "Audi",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "BMW",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Fiat",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Ford",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Hyundai",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Kia",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Mercedes",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Nissan",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Opel",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Peugeot",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Renault",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Skoda",
            "firstValue": 0.0333333333333333,
            "secondValue": 1
            },
            {
            "description": "Tesla",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Toyota",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Volkswagen",
            "firstValue": 0.0666666666666667,
            "secondValue": 2
            }
        ],

        "modelYear": [
            {
            "description": "2017",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "2018",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "2019",
            "firstValue": 0.166666666666667,
            "secondValue": 5
            },
            {
            "description": "2020",
            "firstValue": 0.266666666666667,
            "secondValue": 8
            },
            {
            "description": "2021",
            "firstValue": 0.133333333333333,
            "secondValue": 4
            },
            {
            "description": "2022",
            "firstValue": 0.133333333333333,
            "secondValue": 4
            },
            {
            "description": "2023",
            "firstValue": 0.1,
            "secondValue": 3
            }
        ],

        "engineType": [
            {
            "description": "Diesel",
            "firstValue": 0.3,
            "secondValue": 9
            },
            {
            "description": "Electric",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Hybrid",
            "firstValue": 0.133333333333333,
            "secondValue": 4
            },
            {
            "description": "Petrol",
            "firstValue": 0.466666666666667,
            "secondValue": 14
            }
        ],

        "transmissionType": [
            {
            "description": "Automatic",
            "firstValue": 0.633333333333333,
            "secondValue": 19
            },
            {
            "description": "Manual",
            "firstValue": 0.366666666666667,
            "secondValue": 11
            }
        ],

        "category": [
            {
            "description": "Economy",
            "firstValue": 0.566666666666667,
            "secondValue": 17
            },
            {
            "description": "Electric",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "Luxury",
            "firstValue": 0.333333333333333,
            "secondValue": 10
            }
        ],

        "segment": [
            {
            "description": "City",
            "firstValue": 0.133333333333333,
            "secondValue": 4
            },
            {
            "description": "Compact",
            "firstValue": 0.366666666666667,
            "secondValue": 11
            },
            {
            "description": "Sedan",
            "firstValue": 0.333333333333333,
            "secondValue": 10
            },
            {
            "description": "SUV",
            "firstValue": 0.166666666666667,
            "secondValue": 5
            }
        ],

        "status": [
            {
            "description": "BOOKED",
            "firstValue": 0.4,
            "secondValue": 12
            },
            {
            "description": "CANCELED",
            "firstValue": 0.1,
            "secondValue": 3
            },
            {
            "description": "USED",
            "firstValue": 0.5,
            "secondValue": 15
            }
        ],

    // QUI I VALORI SONO (segmento auto, totali km guidati per quel segmento, conteggio dei noleggi totlai per quel segmento)
        "kmDriven": [
            {
            "description": "City",
            "firstValue": 500,
            "secondValue": 2
            },
            {
            "description": "Compact",
            "firstValue": 1810,
            "secondValue": 6
            },
            {
            "description": "Sedan",
            "firstValue": 2170,
            "secondValue": 5
            },
            {
            "description": "SUV",
            "firstValue": 890,
            "secondValue": 2
            }
        ],

    // DA QUI IN POI VALORI SONO (descrizione, totali occorrenze, conteggio delle occorrenze di quel tipo)
        "changedCar": [
            {
            "description": "updated",
            "firstValue": 30,
            "secondValue": 3
            }
        ], // (descirizione, numero totale di reservation, numero totale di reservation che hanno cambiato auto)

        "returnDate": [
            {
            "description": "returnedDate",
            "firstValue": 15,
            "secondValue": 14
            }
        ] // (descirizione, numero totale di reservation che hanno la return date, numero totale di reservation che hanno la return date diversa dalla end date)
    }
     */
    @Operation(
        summary = "Get general statistics for a time range",
        description = "Retrieves various operational statistics (e.g., popular vehicle types, total reservations) for the specified date and time range. Requires 'MANAGER' role."
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved statistics.")
    @ApiResponse(responseCode = "400", description = "Invalid date/time format or missing parameters.")
    @ApiResponse(responseCode = "403", description = "Access denied due to missing or insufficient role.")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('MANAGER')")
    fun getStatistics(
        @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startDate: LocalDateTime,
        @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endDate: LocalDateTime
    ): ResponseEntity<Map<String, List<StatisticsDTO>>> {
        logger.info("Getting statistics with filters: startDate=$startDate, endDate=$endDate")

        val statistics = analyticsReportingService.getStatistics(
            startDate = startDate,
            endDate = endDate
        )

        return ResponseEntity.ok(statistics)
    }

    /**
     * GET /api/analytics/vehicle-usage
     * Recupera statistiche di utilizzo dei veicoli suddivise per segmento
     *
     * Query params:
     * - startDate: LocalDateTime (formato: yyyy-MM-dd HH:mm:ss)
     * - endDate: LocalDateTime (formato: yyyy-MM-dd HH:mm:ss )
     *
     * Esempio di risposta:
    {
        "VIN004": {
            "brand": "Audi",
            "carModel": "A4",
            "modelYear": 2022,
            "segment": "Sedan",
            "category": "Luxury",
            "engineType": "Petrol",
            "transmissionType": "Automatic",
            "hours": "PT246H",
            "kmDriven": 830,
            "totalReservation": 2
        },

        "VIN003": {
            "brand": "BMW",
            "carModel": "X3",
            "modelYear": 2021,
            "segment": "SUV",
            "category": "Luxury",
            "engineType": "Hybrid",
            "transmissionType": "Automatic",
            "hours": "PT135H",
            "kmDriven": 520,
            "totalReservation": 1
        },

        "VIN007": {
            "brand": "Fiat",
            "carModel": "Panda",
            "modelYear": 2017,
            "segment": "City",
            "category": "Economy",
            "engineType": "Petrol",
            "transmissionType": "Manual",
            "hours": "PT63H",
            "kmDriven": 190,
            "totalReservation": 1
        },

        "VIN002": {
            "brand": "Ford",
            "carModel": "Focus",
            "modelYear": 2019,
            "segment": "Compact",
            "category": "Economy",
            "engineType": "Diesel",
            "transmissionType": "Manual",
            "hours": "PT110H",
            "kmDriven": 350,
            "totalReservation": 1
        },

        "VIN012": {
            "brand": "Hyundai",
            "carModel": "i30",
            "modelYear": 2021,
            "segment": "Compact",
            "category": "Economy",
            "engineType": "Petrol",
            "transmissionType": "Automatic",
            "hours": "PT111H",
            "kmDriven": 260,
            "totalReservation": 1
        },

        "VIN005": {
            "brand": "Mercedes",
            "carModel": "C-Class",
            "modelYear": 2020,
            "segment": "Sedan",
            "category": "Luxury",
            "engineType": "Diesel",
            "transmissionType": "Automatic",
            "hours": "PT135H",
            "kmDriven": 390,
            "totalReservation": 1
        },

        "VIN014": {
            "brand": "Nissan",
            "carModel": "Qashqai",
            "modelYear": 2019,
            "segment": "SUV",
            "category": "Economy",
            "engineType": "Diesel",
            "transmissionType": "Manual",
            "hours": "PT135H",
            "kmDriven": 370,
            "totalReservation": 1
        },

        "VIN010": {
            "brand": "Peugeot",
            "carModel": "208",
            "modelYear": 2020,
            "segment": "City",
            "category": "Economy",
            "engineType": "Petrol",
            "transmissionType": "Automatic",
            "hours": "PT111H",
            "kmDriven": 310,
            "totalReservation": 1
        },

        "VIN009": {
            "brand": "Renault",
            "carModel": "Clio",
            "modelYear": 2019,
            "segment": "Compact",
            "category": "Economy",
            "engineType": "Diesel",
            "transmissionType": "Manual",
            "hours": "PT111H",
            "kmDriven": 280,
            "totalReservation": 1
        },

        "VIN008": {
            "brand": "Tesla",
            "carModel": "Model 3",
            "modelYear": 2023,
            "segment": "Sedan",
            "category": "Electric",
            "engineType": "Electric",
            "transmissionType": "Automatic",
            "hours": "PT270H",
            "kmDriven": 950,
            "totalReservation": 2
        },

        "VIN001": {
            "brand": "Toyota",
            "carModel": "Corolla",
            "modelYear": 2020,
            "segment": "Compact",
            "category": "Economy",
            "engineType": "Petrol",
            "transmissionType": "Automatic",
            "hours": "PT111H",
            "kmDriven": 310,
            "totalReservation": 1
        },

        "VIN006": {
            "brand": "Volkswagen",
            "carModel": "Golf",
            "modelYear": 2018,
            "segment": "Compact",
            "category": "Economy",
            "engineType": "Petrol",
            "transmissionType": "Manual",
            "hours": "PT199H",
            "kmDriven": 610,
            "totalReservation": 2
        },

        "2052525": {
            "brand": "Fiat",
            "carModel": "500",
            "modelYear": 2016,
            "segment": "City",
            "category": "54545",
            "engineType": "DIESEL",
            "transmissionType": "MANUAL",
            "hours": "PT0S",
            "kmDriven": 0,
            "totalReservation": 0
        },
        "cszacsaca": {
            "brand": "Ferrari",
            "carModel": "Purosangue",
            "modelYear": 2018,
            "segment": "Luxury",
            "category": "050",
            "engineType": "DIESEL",
            "transmissionType": "AUTOMATIC",
            "hours": "PT0S",
            "kmDriven": 0,
            "totalReservation": 0
        }
    }
     */

    @Operation(
        summary = "Get vehicle usage statistics for a time range",
        description = "Retrieves detailed usage statistics for vehicles (e.g., total distance, number of uses) within the specified date and time range. Requires 'MANAGER' role."
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved vehicle usage statistics.")
    @ApiResponse(responseCode = "400", description = "Invalid date/time format or missing parameters.")
    @ApiResponse(responseCode = "403", description = "Access denied due to missing or insufficient role.")
    @GetMapping("/vehicle-usage")
    @PreAuthorize("hasRole('MANAGER')")
    fun getVehicleUsage(
        @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startDate: LocalDateTime,
        @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endDate: LocalDateTime
    ): ResponseEntity<Map<String, UsageDTO>> {

        logger.info("Getting vehicle usage statistics with filters: startDate=$startDate, endDate=$endDate")

        val statistics = analyticsReportingService.getVehicleUsage(
            startDate = startDate,
            endDate = endDate
        )

        return ResponseEntity.ok(statistics)
    }
}