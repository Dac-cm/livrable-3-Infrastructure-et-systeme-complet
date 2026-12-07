package ca.uottawa.car_hms.domain.hikes.core

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class HikeStatus { OPEN, FULL, CLOSED, CANCELLED, COMPLETED }

data class HikeSchedule(val date: LocalDate, val startTime: LocalTime, val durationMinutes: Int) {
    fun startsAt(): LocalDateTime = LocalDateTime.of(date, startTime)
}

data class Capacity(val total: Int, val taken: Int = 0) {
    init {
        require(total > 0) { "La capacité doit être positive" }
        require(taken in 0..total) { "Le nombre de places prises doit être entre 0 et la capacité" }
    }

    fun remaining(): Int = total - taken
    fun isFull(): Boolean = taken == total
    fun takeOne(): Capacity = copy(taken = taken + 1)
    fun releaseOne(): Capacity = copy(taken = taken - 1)
}

/** Une transition de statut, avec son responsable (utilisateur ou mécanisme « SYSTEM ») et son moment. */
data class StatusTransition(
    val from: HikeStatus?,
    val to: HikeStatus,
    val changedBy: String,
    val at: LocalDateTime
)

/** Copie des données du sentier (CCN) prise à la création, avec la référence par id vers le sentier. */
data class TrailSnapshot(
    val trailId: String,
    val name: String,
    val difficulty: DifficultyLevel,
    val startingPoint: String
)
