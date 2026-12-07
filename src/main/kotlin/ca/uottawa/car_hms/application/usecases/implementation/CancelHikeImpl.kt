package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.CancelHikeRequest
import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.usecases.CancelHike
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import java.time.Clock
import java.time.LocalDateTime

class CancelHikeImpl(
    private val hikeFacade: HikeFacade,
    private val authorizationService: AuthorizationService,
    private val registrationFacade: RegistrationFacade,
    private val hikerFacade: HikerFacade,
    private val notificationFacade: NotificationFacade,
    private val clock: Clock
) : CancelHike {

    override fun execute(request: CancelHikeRequest): Boolean {
        val hike = hikeFacade.getHike(request.hikeId) ?: return false
        val authorized = request.actorId == hike.organizerId || authorizationService.isAdministrator(request.actorId)
        if (!authorized) return false
        if (!hikeFacade.cancelHike(request.hikeId, request.actorId, request.reason, LocalDateTime.now(clock))) return false

        val affectedHikerIds = registrationFacade.cancelAllForHike(request.hikeId)
        affectedHikerIds.mapNotNull { hikerFacade.getEmail(it) }.forEach { email ->
            notificationFacade.notify(
                email,
                "Randonnée annulée : ${hike.title}",
                "La randonnée « ${hike.title} » du ${hike.date} est annulée. Motif : ${request.reason}"
            )
        }
        return true
    }
}
