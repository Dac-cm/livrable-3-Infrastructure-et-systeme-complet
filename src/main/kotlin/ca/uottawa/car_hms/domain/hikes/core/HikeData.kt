package ca.uottawa.car_hms.domain.hikes.core

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Données reçues par la façade pour créer une randonnée. */
data class HikeCreationData(
    val organizerId: String,
    val title: String,
    val description: String,
    val trail: TrailSnapshot,
    val date: LocalDate,
    val startTime: LocalTime,
    val durationMinutes: Int,
    val registrationDeadline: LocalDateTime,
    val capacity: Int
)

/** Vue en lecture seule d'une randonnée, exposée par la façade. */
data class HikeDetails(
    val hikeId: String,
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val trailId: String,
    val trailName: String,
    val difficulty: DifficultyLevel,
    val startingPoint: String,
    val organizerId: String,
    val status: HikeStatus,
    val registrationDeadline: LocalDateTime,
    val capacity: Int,
    val remainingPlaces: Int,
    val cancellationReason: String?
)
