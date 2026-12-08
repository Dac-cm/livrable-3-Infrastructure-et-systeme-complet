package ca.uottawa.car_hms.domain.registrations.facade.implementation

import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.core.SignUpResult
import ca.uottawa.car_hms.domain.registrations.events.HikerWaitlisted
import ca.uottawa.car_hms.domain.registrations.events.RegistrationCancelled
import ca.uottawa.car_hms.domain.registrations.events.RegistrationConfirmed
import ca.uottawa.car_hms.domain.registrations.events.WaitlistedHikerPromoted
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import ca.uottawa.car_hms.domain.registrations.factories.RegistrationFactory
import ca.uottawa.car_hms.domain.registrations.repositories.RegistrationRepository
import java.time.LocalDateTime

class RegistrationFacadeImpl(
    private val registrationFactory: RegistrationFactory,
    private val registrationRepository: RegistrationRepository,
    private val eventEmitter: DomainEventEmitter
) : RegistrationFacade {

    override fun hasActiveRegistration(hikeId: String, hikerId: String): Boolean =
        findActive(hikeId, hikerId) != null


override fun signUp(
    hikeId: String,
    hikerId: String,
    placeAvailable: Boolean,
    now: LocalDateTime
): SignUpResult {
    val status = if (placeAvailable) {
        RegistrationStatus.CONFIRMED
    } else {
        RegistrationStatus.WAITLISTED
    }

    val existing = registrationRepository.findByHikeId(hikeId)
        .firstOrNull { it.hikerId == hikerId }

    val registration = when {
        existing == null -> {
            registrationFactory.createRegistration(hikeId, hikerId, status, now)
        }

        existing.isActive() -> {
            val position = if (existing.isWaitlisted()) {
                waitlist(hikeId).indexOfFirst { it.id == existing.id } + 1
            } else {
                null
            }

            return SignUpResult(
                existing.id,
                confirmed = existing.isConfirmed(),
                waitlistPosition = position
            )
        }

        else -> {
            existing.reactivate(status, now)
            existing
        }
    }

    registrationRepository.save(registration)

    if (placeAvailable) {
        eventEmitter.emit(
            RegistrationConfirmed(registration.id, hikeId, hikerId, now)
        )
        return SignUpResult(
            registration.id,
            confirmed = true,
            waitlistPosition = null
        )
    }

    val position = waitlist(hikeId)
        .indexOfFirst { it.id == registration.id } + 1

    eventEmitter.emit(
        HikerWaitlisted(registration.id, hikeId, hikerId, position, now)
    )

    return SignUpResult(
        registration.id,
        confirmed = false,
        waitlistPosition = position
    )
}


    override fun cancelRegistration(hikeId: String, hikerId: String): RegistrationStatus? {
        val registration = findActive(hikeId, hikerId) ?: return null
        val previousStatus = registration.status
        registration.cancel()
        registrationRepository.save(registration)
        eventEmitter.emit(RegistrationCancelled(registration.id, hikeId, hikerId))
        return previousStatus
    }

    override fun promoteFirstWaitlisted(hikeId: String): String? {
        val first = waitlist(hikeId).firstOrNull() ?: return null
        first.promote()
        registrationRepository.save(first)
        eventEmitter.emit(WaitlistedHikerPromoted(first.id, hikeId, first.hikerId))
        return first.hikerId
    }

    override fun cancelAllForHike(hikeId: String): List<String> {
        val active = registrationRepository.findByHikeId(hikeId).filter { it.isActive() }
        active.forEach { registration ->
            registration.cancel()
            registrationRepository.save(registration)
            eventEmitter.emit(RegistrationCancelled(registration.id, hikeId, registration.hikerId))
        }
        return active.map { it.hikerId }
    }

    override fun getConfirmedHikerIds(hikeId: String): List<String> =
        registrationRepository.findByHikeId(hikeId).filter { it.isConfirmed() }.map { it.hikerId }

    private fun findActive(hikeId: String, hikerId: String): Registration? =
        registrationRepository.findByHikeId(hikeId).firstOrNull { it.hikerId == hikerId && it.isActive() }

    /** La liste d'attente, dans l'ordre des demandes. */
    private fun waitlist(hikeId: String): List<Registration> =
        registrationRepository.findByHikeId(hikeId).filter { it.isWaitlisted() }.sortedBy { it.requestedAt }
}
