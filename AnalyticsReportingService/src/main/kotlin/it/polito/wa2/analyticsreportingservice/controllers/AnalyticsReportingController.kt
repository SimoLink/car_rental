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

@RestController
@RequestMapping("/api/analytics")
class AnalyticsReportingController(
    private val analyticsReportingService: AnalyticsReportingService
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @GetMapping("/reservations")
    @PreAuthorize("hasRole('ANALYTICS_ROLE')")
    fun getAllReservations(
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
     * {
     *   carModel = [
     *     StatisticsDTO(carModel=Clio, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Golf, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Model 3, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Panda, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=X1, percentual=0.2, totalCount=1)
     *   ],
     *   brand = [
     *     StatisticsDTO(carModel=BMW, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Fiat, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Renault, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Tesla, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Volkswagen, percentual=0.2, totalCount=1)
     *   ],
     *   modelYear = [
     *     StatisticsDTO(carModel=2019, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=2020, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=2021, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=2022, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=2023, percentual=0.2, totalCount=1)
     *   ],
     *   engineType = [
     *     StatisticsDTO(carModel=Diesel, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Electric, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Hybrid, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Petrol, percentual=0.4, totalCount=2)
     *   ],
     *   transmissionType = [
     *     StatisticsDTO(carModel=Automatic, percentual=0.6, totalCount=3),
     *     StatisticsDTO(carModel=Manual, percentual=0.4, totalCount=2)
     *   ],
     *   category = [
     *     StatisticsDTO(carModel=Citycar, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=Compact, percentual=0.4, totalCount=2),
     *     StatisticsDTO(carModel=Electric, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=SUV, percentual=0.2, totalCount=1)
     *   ],
     *   segment = [
     *     StatisticsDTO(carModel=A, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=B, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=C, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=D, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=SUV, percentual=0.2, totalCount=1)
     *   ],
     *   status = [
     *     StatisticsDTO(carModel=BOOKED, percentual=0.2, totalCount=1),
     *     StatisticsDTO(carModel=USED, percentual=0.8, totalCount=4)
     *   ],
     *   changedCar = [
     *     StatisticsDTO(carModel=updated, percentual=5.0, totalCount=3)
     *   ],
     *   returnDate = [
     *     StatisticsDTO(carModel=returnedDate, percentual=4.0, totalCount=2)
     *   ]
     * }
     */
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
}