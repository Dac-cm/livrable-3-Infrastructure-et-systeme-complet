package ca.uottawa.car_hms.domain.hikes.facade

import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import ca.uottawa.car_hms.domain.hikes.core.HikeDetails
import java.time.LocalDateTime
import java.time.LocalDate

/** Façade du sous-domaine Randonnées. */
interface HikeFacade {
    /** @return l'identifiant de la randonnée créée, ou null si les renseignements sont invalides. */
    fun createHike(data: HikeCreationData, now: LocalDateTime): String?
    fun closeHike(hikeId: String, closedBy: String, now: LocalDateTime): Boolean
    fun cancelHike(hikeId: String, cancelledBy: String, reason: String, now: LocalDateTime): Boolean

    /** @return true si une place a été réservée, false si la randonnée est complète. */
    fun takePlace(hikeId: String, takenBy: String, now: LocalDateTime): Boolean
    fun releasePlace(hikeId: String, releasedBy: String, now: LocalDateTime): Boolean

    fun isRegistrationOpen(hikeId: String, now: LocalDateTime): Boolean
    fun getHike(hikeId: String): HikeDetails?
    fun findOpenHikes(): List<HikeDetails>
    fun findHikesDueForClosure(now: LocalDateTime): List<HikeDetails>
    fun findHikesOnDate(date: LocalDate): List<HikeDetails>
}
