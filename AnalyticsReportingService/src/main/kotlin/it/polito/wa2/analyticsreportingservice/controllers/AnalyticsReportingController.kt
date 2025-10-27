package it.polito.wa2.analyticsreportingservice.controllers

import it.polito.wa2.analyticsreportingservice.dto.AnalyticsReportingDTO
import it.polito.wa2.analyticsreportingservice.services.AnalyticsReportingService
import org.slf4j.LoggerFactory
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping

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
     * - startDate: LocalDate (formato: yyyy-MM-dd)
     * - endDate: LocalDate (formato: yyyy-MM-dd)
     *
     * Esempio per capirci tutti TODO DA ELIMINARE IN CONSEGNA:
     * {
     *   "totalReservations": 100,
     *   "brand": {
     *     "Toyota": {"count": 70, "percentage": 70.0},
     *     "Peugeot": {"count": 30, "percentage": 30.0}
     *   },
     *   "carModel": {
     *     "Corolla": {"count": 50, "percentage": 50.0},
     *     "Yaris": {"count": 20, "percentage": 20.0}
     *   },
     *   "modelYear": {
     *     "2023": {"count": 40, "percentage": 40.0},
     *     "2024": {"count": 60, "percentage": 60.0}
     *   },
     *   "engineType": {
     *     "Electric": {"count": 30, "percentage": 30.0},
     *     "Hybrid": {"count": 50, "percentage": 50.0},
     *     "Gasoline": {"count": 20, "percentage": 20.0}
     *   },
     *   "transmissionType": {
     *     "Automatic": {"count": 80, "percentage": 80.0},
     *     "Manual": {"count": 20, "percentage": 20.0}
     *   },
     *   "category": {
     *     "Economy": {"count": 60, "percentage": 60.0},
     *     "Luxury": {"count": 40, "percentage": 40.0}
     *   },
     *   "segment": {
     *     "A": {"count": 20, "percentage": 20.0},
     *     "B": {"count": 50, "percentage": 50.0},
     *     "C": {"count": 30, "percentage": 30.0}
     *   }
     * }
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ANALYTICS_ROLE')")
    fun getStatistics(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?
    ): ResponseEntity<Map<String, Any>> {
        logger.info("Getting statistics with filters: startDate=$startDate, endDate=$endDate")

        val statistics = analyticsReportingService.getStatistics(
            startDate = startDate,
            endDate = endDate
        )

        return ResponseEntity.ok(statistics)
    }
}