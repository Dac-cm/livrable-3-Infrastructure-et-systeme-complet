package ca.uottawa.car_hms.application.services

import ca.uottawa.car_hms.domain.common.DomainEvent

/** Émetteur d'événements de domaine. L'implémentation réelle viendra au livrable 3. */
interface DomainEventEmitter {
    fun emit(event: DomainEvent)
}
