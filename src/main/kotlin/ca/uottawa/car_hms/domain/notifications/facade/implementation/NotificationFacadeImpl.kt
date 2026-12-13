package ca.uottawa.car_hms.domain.notifications.facade.implementation

import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.application.services.EmailService
import ca.uottawa.car_hms.application.services.EmailServiceUnavailableException
import ca.uottawa.car_hms.domain.notifications.events.NotificationRetainedForRetry
import ca.uottawa.car_hms.domain.notifications.events.NotificationSent
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.notifications.factories.NotificationFactory
import ca.uottawa.car_hms.domain.notifications.repositories.NotificationRepository

class NotificationFacadeImpl(
    private val notificationFactory: NotificationFactory,
    private val notificationRepository: NotificationRepository,
    private val emailService: EmailService,
    private val eventEmitter: DomainEventEmitter
) : NotificationFacade {

    override fun findForRecipient(email: String) = notificationRepository.findByRecipientEmail(email)

    override fun notify(recipientEmail: String, subject: String, body: String): Boolean {
        val notification = notificationFactory.createNotification(recipientEmail, subject, body)
        return try {
            emailService.send(recipientEmail, subject, body)
            notification.markSent()
            notificationRepository.save(notification)
            eventEmitter.emit(NotificationSent(notification.id, recipientEmail))
            true
        } catch (unavailable: EmailServiceUnavailableException) {
            notificationRepository.save(notification)
            eventEmitter.emit(NotificationRetainedForRetry(notification.id, recipientEmail))
            false
        }
    }
}
