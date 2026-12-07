package ca.uottawa.car_hms.domain.hikes.factories

import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import java.time.LocalDateTime

interface HikeFactory {
    /** Crée une randonnée ouverte avec un identifiant unique. Les données sont déjà validées. */
    fun createHike(data: HikeCreationData, createdAt: LocalDateTime): Hike
}
