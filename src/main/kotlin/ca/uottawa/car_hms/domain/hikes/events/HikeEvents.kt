package ca.uottawa.car_hms.domain.hikes.events

import ca.uottawa.car_hms.domain.common.DomainEvent
import java.time.LocalDateTime

data class HikeCreated(
    val hikeId: String,
    val organizerId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikeBecameFull(
    val hikeId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikeReopened(
    val hikeId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikeClosed(
    val hikeId: String,
    val closedBy: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikeCancelled(
    val hikeId: String,
    val cancelledBy: String,
    val reason: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent
