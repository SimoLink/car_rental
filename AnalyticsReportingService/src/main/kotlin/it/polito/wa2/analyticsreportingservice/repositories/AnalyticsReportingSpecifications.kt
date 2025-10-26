package it.polito.wa2.analyticsreportingservice.repositories

import it.polito.wa2.analyticsreportingservice.entities.AnalyticsReportingEntity
import jakarta.persistence.criteria.Predicate
import org.springframework.data.jpa.domain.Specification
import java.time.LocalDate

object AnalyticsReportingSpecifications {

    fun withFilters(
        airConditioning: Boolean?,
        usb: Boolean?,
        radio: Boolean?,
        bluetooth: Boolean?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): Specification<AnalyticsReportingEntity> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            airConditioning?.let {
                predicates.add(cb.equal(root.get<Boolean>("airConditioning"), it))
            }

            usb?.let {
                predicates.add(cb.equal(root.get<Boolean>("usb"), it))
            }

            radio?.let {
                predicates.add(cb.equal(root.get<Boolean>("radio"), it))
            }

            bluetooth?.let {
                predicates.add(cb.equal(root.get<Boolean>("bluetooth"), it))
            }

            startDate?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), it.atStartOfDay()))
            }

            endDate?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), it.atTime(23, 59, 59)))
            }

            cb.and(*predicates.toTypedArray())
        }
    }

    fun withDateRange(
        startDate: LocalDate?,
        endDate: LocalDate?
    ): Specification<AnalyticsReportingEntity> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            startDate?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), it.atStartOfDay()))
            }

            endDate?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), it.atTime(23, 59, 59)))
            }

            if (predicates.isEmpty()) {
                cb.conjunction()
            } else {
                cb.and(*predicates.toTypedArray())
            }
        }
    }
}