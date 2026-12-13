package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.responses.HikerNotification
import ca.uottawa.car_hms.application.usecases.GetHikerNotifications
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade

class GetHikerNotificationsImpl(
    private val hikerFacade: HikerFacade,
    private val notificationFacade: NotificationFacade
) : GetHikerNotifications {

    override fun execute(hikerId: String): List<HikerNotification> {
        val email = hikerFacade.getEmail(hikerId) ?: return emptyList()

        return notificationFacade.findForRecipient(email).map {
            HikerNotification(
                id = it.id,
                subject = it.subject,
                body = it.body
            )
        }
    }
}
