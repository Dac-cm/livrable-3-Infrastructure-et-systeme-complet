package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.CreateHikeRequest
import ca.uottawa.car_hms.application.usecases.CreateHike
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import ca.uottawa.car_hms.domain.hikes.core.TrailSnapshot
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.trails.core.TrailDataUnavailableException
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade
import java.time.Clock
import java.time.LocalDateTime

class CreateHikeImpl(
    private val hikerFacade: HikerFacade,
    private val trailFacade: TrailFacade,
    private val hikeFacade: HikeFacade,
    private val clock: Clock
) : CreateHike {

    override fun execute(request: CreateHikeRequest): String? {
        val trail = try {
            val found = trailFacade.getTrail(request.trailId) ?: return null
            if (!trailFacade.isHikeAllowed(request.trailId, request.date)) return null
            found
        } catch (unavailable: TrailDataUnavailableException) {
            // Sans validation de la CCN, la randonnée n'est pas créée.
            return null
        }
        if (!hikerFacade.canLeadHike(request.organizerId, request.date, trail.difficulty)) return null

        val data = HikeCreationData(
            organizerId = request.organizerId,
            title = request.title,
            description = request.description,
            trail = TrailSnapshot(trail.trailId, trail.name, trail.difficulty, trail.startingPoint),
            date = request.date,
            startTime = request.startTime,
            durationMinutes = request.durationMinutes,
            registrationDeadline = request.registrationDeadline,
            capacity = request.capacity
        )
        return hikeFacade.createHike(data, LocalDateTime.now(clock))
    }
}
