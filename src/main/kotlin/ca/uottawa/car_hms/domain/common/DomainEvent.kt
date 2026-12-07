package ca.uottawa.car_hms.domain.common

import java.time.LocalDateTime

/** Événement de domaine : un changement d'état survenu dans le domaine. */
interface DomainEvent {
    val occurredAt: LocalDateTime
}
