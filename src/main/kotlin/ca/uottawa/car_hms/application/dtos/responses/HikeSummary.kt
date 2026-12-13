package ca.uottawa.car_hms.application.dtos.responses

import java.time.LocalDate
import java.time.LocalTime

/** Une randonnée ouverte telle qu'affichée par Parcourir les randonnées. */
data class HikeSummary(
    val hikeId: String,
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val trailName: String,
    val organizerName: String,
    val organizerId: String,
    val remainingPlaces: Int,
    /** Null pour un visiteur ; pour un randonneur connecté, indique si la randonnée convient à son niveau. */
    val matchesSkillLevel: Boolean?
)
