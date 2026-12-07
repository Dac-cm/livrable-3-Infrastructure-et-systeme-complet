package ca.uottawa.car_hms.domain.registrations.events

import ca.uottawa.car_hms.domain.common.DomainEvent
import java.time.LocalDateTime

data class RegistrationConfirmed(
    val registrationId: String,
    val hikeId: String,
    val hikerId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikerWaitlisted(
    val registrationId: String,
    val hikeId: String,
    val hikerId: String,
    val position: Int,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class RegistrationCancelled(
    val registrationId: String,
    val hikeId: String,
    val hikerId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class WaitlistedHikerPromoted(
    val registrationId: String,
    val hikeId: String,
    val hikerId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent
