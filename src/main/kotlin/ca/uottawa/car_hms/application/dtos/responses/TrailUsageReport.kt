package ca.uottawa.car_hms.application.dtos.responses

import java.time.LocalDate

data class TrailUsageReport(
    val trailId: String,
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val numberOfHikes: Long,
    val numberOfParticipants: Long,
    val numberOfCancelledHikes: Long
)
