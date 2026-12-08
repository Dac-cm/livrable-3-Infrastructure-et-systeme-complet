
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.hikes.core.Capacity
import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import ca.uottawa.car_hms.domain.hikes.core.HikeSchedule
import ca.uottawa.car_hms.domain.hikes.factories.HikeFactory
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

@Component
class HikeFactoryImpl : HikeFactory {

    override fun createHike(
        data: HikeCreationData,
        createdAt: LocalDateTime
    ): Hike {
        return Hike(
            id = UUID.randomUUID().toString(),
            title = data.title.trim(),
            description = data.description.trim(),
            trail = data.trail,
            organizerId = data.organizerId,
            schedule = HikeSchedule(
                date = data.date,
                startTime = data.startTime,
                durationMinutes = data.durationMinutes
            ),
            registrationDeadline = data.registrationDeadline,
            capacity = Capacity(total = data.capacity),
            createdAt = createdAt
        )
    }
}
