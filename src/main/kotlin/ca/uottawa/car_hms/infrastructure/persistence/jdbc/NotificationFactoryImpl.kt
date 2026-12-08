
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.notifications.core.Notification
import ca.uottawa.car_hms.domain.notifications.factories.NotificationFactory
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class NotificationFactoryImpl : NotificationFactory {

    override fun createNotification(
        recipientEmail: String,
        subject: String,
        body: String
    ): Notification {
        return Notification(
            id = UUID.randomUUID().toString(),
            recipientEmail = recipientEmail,
            subject = subject,
            body = body
        )
    }
}
