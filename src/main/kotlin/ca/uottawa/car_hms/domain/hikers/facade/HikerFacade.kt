package ca.uottawa.car_hms.domain.hikers.facade

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.HikerRegistrationData
import ca.uottawa.car_hms.domain.hikers.core.HikerUpdate
import java.time.LocalDate

/** Façade du sous-domaine Randonneurs (inclut les certifications d'organisateur). */
interface HikerFacade {
    /** @return l'identifiant du randonneur créé, ou null si l'enregistrement est refusé. */
    fun registerHiker(data: HikerRegistrationData, today: LocalDate): String?

    /** Applique toutes les modifications ou aucune. @return false si une modification est invalide. */
    fun updateHiker(hikerId: String, update: HikerUpdate): Boolean

    fun exists(hikerId: String): Boolean
    fun hasActiveMembership(hikerId: String): Boolean
    fun canJoinHike(hikerId: String, difficulty: DifficultyLevel): Boolean
    fun canLeadHike(hikerId: String, hikeDate: LocalDate, difficulty: DifficultyLevel): Boolean
    fun getEmail(hikerId: String): String?
    fun getFullName(hikerId: String): String?
}
