package ca.uottawa.car_hms.domain.hikes.facade.implementation

import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import ca.uottawa.car_hms.domain.hikes.core.HikeDetails
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.events.HikeBecameFull
import ca.uottawa.car_hms.domain.hikes.events.HikeCancelled
import ca.uottawa.car_hms.domain.hikes.events.HikeClosed
import ca.uottawa.car_hms.domain.hikes.events.HikeCreated
import ca.uottawa.car_hms.domain.hikes.events.HikeReopened
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.hikes.factories.HikeFactory
import ca.uottawa.car_hms.domain.hikes.repositories.HikeRepository
import ca.uottawa.car_hms.domain.hikes.services.HikeCreationPolicy
import java.time.LocalDateTime
import java.time.LocalDate

class HikeFacadeImpl(
    private val hikeFactory: HikeFactory,
    private val hikeRepository: HikeRepository,
    private val eventEmitter: DomainEventEmitter
) : HikeFacade {

    override fun createHike(data: HikeCreationData, now: LocalDateTime): String? {
        if (!HikeCreationPolicy.isSatisfiedBy(data, now)) return null
        val hike = hikeFactory.createHike(data, now)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(hike.id, hike.organizerId, now))
        return hike.id
    }

    override fun closeHike(hikeId: String, closedBy: String, now: LocalDateTime): Boolean {
        val hike = hikeRepository.findById(hikeId) ?: return false
        if (!hike.close(closedBy, now)) return false
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(hike.id, closedBy, now))
        return true
    }

    override fun cancelHike(hikeId: String, cancelledBy: String, reason: String, now: LocalDateTime): Boolean {
        val hike = hikeRepository.findById(hikeId) ?: return false
        if (!hike.cancel(cancelledBy, reason, now)) return false
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCancelled(hike.id, cancelledBy, reason, now))
        return true
    }

    override fun takePlace(hikeId: String, takenBy: String, now: LocalDateTime): Boolean {
        val hike = hikeRepository.findById(hikeId) ?: return false
        if (!hike.takePlace(takenBy, now)) return false
        hikeRepository.save(hike)
        if (hike.status == HikeStatus.FULL) eventEmitter.emit(HikeBecameFull(hike.id, now))
        return true
    }

    override fun releasePlace(hikeId: String, releasedBy: String, now: LocalDateTime): Boolean {
        val hike = hikeRepository.findById(hikeId) ?: return false
        val wasFull = hike.status == HikeStatus.FULL
        if (!hike.releasePlace(releasedBy, now)) return false
        hikeRepository.save(hike)
        if (wasFull) eventEmitter.emit(HikeReopened(hike.id, now))
        return true
    }

    override fun isRegistrationOpen(hikeId: String, now: LocalDateTime): Boolean =
        hikeRepository.findById(hikeId)?.isRegistrationOpen(now) ?: false

    override fun getHike(hikeId: String): HikeDetails? = hikeRepository.findById(hikeId)?.let { toDetails(it) }

    override fun findOpenHikes(): List<HikeDetails> =
        hikeRepository.findAll()
            .filter { it.status == HikeStatus.OPEN }
            .sortedBy { it.schedule.startsAt() }
            .map { toDetails(it) }

    override fun findHikesDueForClosure(now: LocalDateTime): List<HikeDetails> =
        hikeRepository.findAll()
        .filter {
            (it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL) &&
                !it.registrationDeadline.isAfter(now)
        }
        .sortedBy { it.schedule.startsAt() }
        .map { toDetails(it) }

    override fun findHikesOnDate(date: LocalDate): List<HikeDetails> =
        hikeRepository.findAll()
        .filter { it.schedule.date == date }
        .sortedBy { it.schedule.startsAt() }
        .map { toDetails(it) }

    private fun toDetails(hike: Hike) = HikeDetails(
        hikeId = hike.id,
        title = hike.title,
        date = hike.schedule.date,
        startTime = hike.schedule.startTime,
        trailId = hike.trail.trailId,
        trailName = hike.trail.name,
        difficulty = hike.trail.difficulty,
        startingPoint = hike.trail.startingPoint,
        organizerId = hike.organizerId,
        status = hike.status,
        registrationDeadline = hike.registrationDeadline,
        capacity = hike.capacity.total,
        remainingPlaces = hike.capacity.remaining(),
        cancellationReason = hike.cancellationReason
    )
}
