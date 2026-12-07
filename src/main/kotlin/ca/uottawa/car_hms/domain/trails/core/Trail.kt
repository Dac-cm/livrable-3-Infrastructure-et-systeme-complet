package ca.uottawa.car_hms.domain.trails.core

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate
import java.time.MonthDay

/** Entité racine de l'agrégat Sentier. Donnée de référence publiée par la CCN, en lecture seule. */
class Trail(
    val id: String,
    val name: String,
    val difficulty: DifficultyLevel,
    val hikingPermitted: Boolean,
    val openSeason: OpenSeason,
    val startingPoint: String,
    val surface: String,
    val parkingAvailable: Boolean
) {
    fun allowsHikeOn(date: LocalDate): Boolean = hikingPermitted && openSeason.contains(date)
}

/** Objet-valeur : saison d'ouverture d'un sentier (bornes incluses, peut chevaucher le Nouvel An). */
data class OpenSeason(val start: MonthDay, val end: MonthDay) {
    fun contains(date: LocalDate): Boolean {
        val day = MonthDay.from(date)
        return if (!start.isAfter(end)) !day.isBefore(start) && !day.isAfter(end)
        else !day.isBefore(start) || !day.isAfter(end)
    }
}

/** Objet-valeur exposé par la façade aux autres sous-domaines. */
data class TrailInfo(
    val trailId: String,
    val name: String,
    val difficulty: DifficultyLevel,
    val startingPoint: String
)

class TrailDataUnavailableException(message: String = "Données de la CCN indisponibles") : RuntimeException(message)
