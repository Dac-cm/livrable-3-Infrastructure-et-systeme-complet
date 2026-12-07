package ca.uottawa.car_hms.domain.notifications.events

import ca.uottawa.car_hms.domain.common.DomainEvent
import java.time.LocalDateTime

data class NotificationSent(
    val notificationId: String,
    val recipientEmail: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class NotificationRetainedForRetry(
    val notificationId: String,
    val recipientEmail: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent
