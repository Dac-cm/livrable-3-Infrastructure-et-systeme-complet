package ca.uottawa.car_hms.domain.hikes.services

import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import java.time.LocalDateTime

/** Service de domaine : règles de validité des renseignements d'une nouvelle randonnée. */
object HikeCreationPolicy {
    const val MAX_WEEKS_BETWEEN_DEADLINE_AND_HIKE = 2L

    fun isSatisfiedBy(data: HikeCreationData, now: LocalDateTime): Boolean {
        val startsAt = LocalDateTime.of(data.date, data.startTime)
        return data.title.isNotBlank() &&
            data.durationMinutes > 0 &&
            data.capacity > 0 &&
            startsAt.isAfter(now) &&
            isDeadlineValid(data)
    }

    /** La date limite ne suit pas le début de la randonnée et ne la précède pas de plus de deux semaines. */
    fun isDeadlineValid(data: HikeCreationData): Boolean {
        val startsAt = LocalDateTime.of(data.date, data.startTime)
        val earliest = data.date.minusWeeks(MAX_WEEKS_BETWEEN_DEADLINE_AND_HIKE)
        return !data.registrationDeadline.isAfter(startsAt) &&
            !data.registrationDeadline.toLocalDate().isBefore(earliest)
    }
}
