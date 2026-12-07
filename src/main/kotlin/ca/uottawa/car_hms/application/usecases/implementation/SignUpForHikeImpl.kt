package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.SignUpForHikeRequest
import ca.uottawa.car_hms.application.usecases.SignUpForHike
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import java.time.Clock
import java.time.LocalDateTime

class SignUpForHikeImpl(
    private val hikerFacade: HikerFacade,
    private val hikeFacade: HikeFacade,
    private val registrationFacade: RegistrationFacade,
    private val notificationFacade: NotificationFacade,
    private val clock: Clock
) : SignUpForHike {

    override fun execute(request: SignUpForHikeRequest): String? {
        val now = LocalDateTime.now(clock)
        val hike = hikeFacade.getHike(request.hikeId) ?: return null
        if (!hikerFacade.hasActiveMembership(request.hikerId)) return null
        if (!hikeFacade.isRegistrationOpen(request.hikeId, now)) return null
        if (!hikerFacade.canJoinHike(request.hikerId, hike.difficulty)) return null
        if (registrationFacade.hasActiveRegistration(request.hikeId, request.hikerId)) return null

        val placeAvailable = hikeFacade.takePlace(request.hikeId, request.hikerId, now)
        val result = registrationFacade.signUp(request.hikeId, request.hikerId, placeAvailable, now)

        hikerFacade.getEmail(request.hikerId)?.let { email ->
            if (result.confirmed) {
                notificationFacade.notify(
                    email,
                    "Inscription confirmée : ${hike.title}",
                    "Votre inscription à la randonnée « ${hike.title} » du ${hike.date} est confirmée."
                )
            } else {
                notificationFacade.notify(
                    email,
                    "Liste d'attente : ${hike.title}",
                    "La randonnée « ${hike.title} » est complète. Votre position sur la liste d'attente : ${result.waitlistPosition}."
                )
            }
        }
        return result.registrationId
    }
}
