package ca.uottawa.car_hms.domain.registrations.factories

import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import java.time.LocalDateTime

interface RegistrationFactory {
    fun createRegistration(
        hikeId: String,
        hikerId: String,
        status: RegistrationStatus,
        requestedAt: LocalDateTime
    ): Registration
}
