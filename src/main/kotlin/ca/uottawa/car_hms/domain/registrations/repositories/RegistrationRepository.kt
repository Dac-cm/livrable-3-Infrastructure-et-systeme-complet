package ca.uottawa.car_hms.domain.registrations.repositories

import ca.uottawa.car_hms.domain.registrations.core.Registration

interface RegistrationRepository {
    /** Toutes les inscriptions d'une randonnée, dans l'ordre des demandes. */
    fun findByHikeId(hikeId: String): List<Registration>
    fun save(registration: Registration): Registration
}
