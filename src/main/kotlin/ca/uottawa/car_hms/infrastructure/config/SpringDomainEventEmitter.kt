
package ca.uottawa.car_hms.infrastructure.config

import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.domain.common.DomainEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component

@Component
class SpringDomainEventEmitter(
    private val publisher: ApplicationEventPublisher
) : DomainEventEmitter {

    override fun emit(event: DomainEvent) {
        publisher.publishEvent(event)
    }
}
