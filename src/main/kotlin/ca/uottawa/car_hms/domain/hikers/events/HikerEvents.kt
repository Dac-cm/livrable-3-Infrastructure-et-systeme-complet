package ca.uottawa.car_hms.domain.hikers.events

import ca.uottawa.car_hms.domain.common.DomainEvent
import java.time.LocalDateTime

data class HikerRegistered(
    val hikerId: String,
    val email: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class HikerPersonalInformationUpdated(
    val hikerId: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class MembershipStatusChanged(
    val hikerId: String,
    val newStatus: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class OrganizerCertificationRecorded(
    val hikerId: String,
    val certificationNumber: String,
    val level: String,
    override val occurredAt: LocalDateTime = LocalDateTime.now()
) : DomainEvent
