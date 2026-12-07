package ca.uottawa.car_hms.domain.notifications.core

enum class NotificationStatus { PENDING, SENT }

/** Entité racine de l'agrégat Notification. Une notification non livrée reste PENDING pour une nouvelle tentative. */
class Notification(
    val id: String,
    val recipientEmail: String,
    val subject: String,
    val body: String
) {
    var status: NotificationStatus = NotificationStatus.PENDING
        private set

    fun isPending(): Boolean = status == NotificationStatus.PENDING

    fun markSent() {
        status = NotificationStatus.SENT
    }
}
