
package ca.uottawa.car_hms.domain.registrations.core

import java.time.LocalDateTime

enum class RegistrationStatus { CONFIRMED, WAITLISTED, CANCELLED }

/** Entité racine de l'agrégat Inscription. Référence la randonnée et le randonneur par id. */
class Registration(
    val id: String,
    val hikeId: String,
    val hikerId: String,
    status: RegistrationStatus,
    requestedAt: LocalDateTime
) {
    var status: RegistrationStatus = status
        private set

    var requestedAt: LocalDateTime = requestedAt
        private set

    fun isActive(): Boolean = status != RegistrationStatus.CANCELLED
    fun isConfirmed(): Boolean = status == RegistrationStatus.CONFIRMED
    fun isWaitlisted(): Boolean = status == RegistrationStatus.WAITLISTED

    fun cancel(): Boolean {
        if (!isActive()) return false
        status = RegistrationStatus.CANCELLED
        return true
    }

    /** Réactive une inscription annulée avec son identifiant existant. */
    fun reactivate(newStatus: RegistrationStatus, now: LocalDateTime): Boolean {
        if (isActive() || newStatus == RegistrationStatus.CANCELLED) return false
        status = newStatus
        requestedAt = now
        return true
    }

    /** Fait passer une inscription de la liste d'attente à confirmée. */
    fun promote(): Boolean {
        if (!isWaitlisted()) return false
        status = RegistrationStatus.CONFIRMED
        return true
    }
}

/** Résultat d'une demande d'inscription, exposé par la façade. */
data class SignUpResult(
    val registrationId: String,
    val confirmed: Boolean,
    val waitlistPosition: Int?
)
