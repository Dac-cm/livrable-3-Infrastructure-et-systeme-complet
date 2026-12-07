package ca.uottawa.car_hms.domain.registrations.facade

import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.core.SignUpResult
import java.time.LocalDateTime

/** Façade du sous-domaine Inscriptions et listes d'attente. */
interface RegistrationFacade {
    fun hasActiveRegistration(hikeId: String, hikerId: String): Boolean

    /** Enregistre une inscription confirmée si une place est disponible, sinon en liste d'attente. */
    fun signUp(hikeId: String, hikerId: String, placeAvailable: Boolean, now: LocalDateTime): SignUpResult

    /** @return le statut qu'avait l'inscription avant l'annulation, ou null s'il n'y a pas d'inscription active. */
    fun cancelRegistration(hikeId: String, hikerId: String): RegistrationStatus?

    /** @return l'identifiant du randonneur promu, ou null si la liste d'attente est vide. */
    fun promoteFirstWaitlisted(hikeId: String): String?

    /** @return les identifiants des randonneurs dont l'inscription active a été annulée. */
    fun cancelAllForHike(hikeId: String): List<String>

    fun getConfirmedHikerIds(hikeId: String): List<String>
}
