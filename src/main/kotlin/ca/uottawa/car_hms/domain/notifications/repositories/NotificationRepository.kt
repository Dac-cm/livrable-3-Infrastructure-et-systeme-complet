package ca.uottawa.car_hms.domain.notifications.repositories

import ca.uottawa.car_hms.domain.notifications.core.Notification

interface NotificationRepository {
    fun findPending(): List<Notification>
    fun findByRecipientEmail(email: String): List<Notification>
    fun save(notification: Notification): Notification
}
