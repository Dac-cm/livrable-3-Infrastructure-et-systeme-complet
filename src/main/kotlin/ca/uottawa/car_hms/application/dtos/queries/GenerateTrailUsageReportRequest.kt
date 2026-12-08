package ca.uottawa.car_hms.application.dtos.queries

import java.time.LocalDate

data class GenerateTrailUsageReportRequest(
    val administratorId: String,
    val trailId: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)
