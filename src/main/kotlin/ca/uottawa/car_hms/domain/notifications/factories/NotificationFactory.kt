package ca.uottawa.car_hms.domain.notifications.factories

import ca.uottawa.car_hms.domain.notifications.core.Notification

interface NotificationFactory {
    fun createNotification(recipientEmail: String, subject: String, body: String): Notification
}
