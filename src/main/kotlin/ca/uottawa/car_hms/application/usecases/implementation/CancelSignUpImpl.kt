package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.CancelSignUpRequest
import ca.uottawa.car_hms.application.usecases.CancelSignUp
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import java.time.Clock
import java.time.LocalDateTime

class CancelSignUpImpl(
    private val hikeFacade: HikeFacade,
    private val registrationFacade: RegistrationFacade,
    private val hikerFacade: HikerFacade,
    private val notificationFacade: NotificationFacade,
    private val clock: Clock
) : CancelSignUp {

    override fun execute(request: CancelSignUpRequest): Boolean {
        val now = LocalDateTime.now(clock)
        val hike = hikeFacade.getHike(request.hikeId) ?: return false
        if (!hikeFacade.isRegistrationOpen(request.hikeId, now)) return false

        val previousStatus = registrationFacade.cancelRegistration(request.hikeId, request.hikerId) ?: return false
        if (previousStatus != RegistrationStatus.CONFIRMED) return true

        // Une place confirmée se libère : elle va au premier de la liste d'attente, sinon la randonnée la récupère.
        val promotedHikerId = registrationFacade.promoteFirstWaitlisted(request.hikeId)
        if (promotedHikerId == null) {
            hikeFacade.releasePlace(request.hikeId, request.hikerId, now)
            return true
        }
        hikerFacade.getEmail(promotedHikerId)?.let { email ->
            notificationFacade.notify(
                email,
                "Une place s'est libérée : ${hike.title}",
                "Vous quittez la liste d'attente : votre inscription à la randonnée « ${hike.title} » du ${hike.date} est confirmée."
            )
        }
        return true
    }
}
