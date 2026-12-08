package ca.uottawa.car_hms.application.services

import java.time.LocalDate

data class TrailUsageStatistics(
    val numberOfHikes: Long,
    val numberOfParticipants: Long,
    val numberOfCancelledHikes: Long
)

interface TrailUsageReportService {
    fun generate(
        trailId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): TrailUsageStatistics
}
