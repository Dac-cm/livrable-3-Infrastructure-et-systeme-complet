
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.factories.RegistrationFactory
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

@Component
class RegistrationFactoryImpl : RegistrationFactory {

    override fun createRegistration(
        hikeId: String,
        hikerId: String,
        status: RegistrationStatus,
        requestedAt: LocalDateTime
    ): Registration {
        return Registration(
            id = UUID.randomUUID().toString(),
            hikeId = hikeId,
            hikerId = hikerId,
            status = status,
            requestedAt = requestedAt
        )
    }
}
