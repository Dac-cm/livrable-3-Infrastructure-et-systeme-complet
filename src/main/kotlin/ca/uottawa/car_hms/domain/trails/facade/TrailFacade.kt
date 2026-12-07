package ca.uottawa.car_hms.domain.trails.facade

import ca.uottawa.car_hms.domain.trails.core.TrailInfo
import java.time.LocalDate

/**
 * Façade du sous-domaine Sentiers.
 * Les deux opérations lancent TrailDataUnavailableException si les données de la CCN sont indisponibles.
 */
interface TrailFacade {
    fun getTrail(trailId: String): TrailInfo?
    fun isHikeAllowed(trailId: String, date: LocalDate): Boolean
}
