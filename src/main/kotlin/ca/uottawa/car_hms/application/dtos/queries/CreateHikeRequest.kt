package ca.uottawa.car_hms.application.dtos.queries

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class CreateHikeRequest(
    val organizerId: String,
    val trailId: String,
    val title: String,
    val description: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val durationMinutes: Int,
    val registrationDeadline: LocalDateTime,
    val capacity: Int
)
