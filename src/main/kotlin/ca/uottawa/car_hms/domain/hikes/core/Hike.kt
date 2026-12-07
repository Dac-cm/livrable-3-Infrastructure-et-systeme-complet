package ca.uottawa.car_hms.domain.hikes.core

import java.time.LocalDateTime

/** Entité racine de l'agrégat Randonnée. */
class Hike(
    val id: String,
    val title: String,
    val description: String,
    val trail: TrailSnapshot,
    val organizerId: String,
    val schedule: HikeSchedule,
    val registrationDeadline: LocalDateTime,
    capacity: Capacity,
    createdAt: LocalDateTime
) {
    var capacity: Capacity = capacity
        private set
    var status: HikeStatus = HikeStatus.OPEN
        private set
    var cancellationReason: String? = null
        private set

    private val transitions = mutableListOf(StatusTransition(null, HikeStatus.OPEN, organizerId, createdAt))
    val statusHistory: List<StatusTransition>
        get() = transitions.toList()

    /** Les inscriptions et annulations sont acceptées tant que la randonnée est ouverte ou complète, avant la date limite. */
    fun isRegistrationOpen(now: LocalDateTime): Boolean =
        (status == HikeStatus.OPEN || status == HikeStatus.FULL) && now.isBefore(registrationDeadline)

    fun hasStarted(now: LocalDateTime): Boolean = !now.isBefore(schedule.startsAt())

    /** Réserve une place. @return false si aucune place n'est disponible ou si les inscriptions sont fermées. */
    fun takePlace(takenBy: String, now: LocalDateTime): Boolean {
        if (!isRegistrationOpen(now) || capacity.isFull()) return false
        capacity = capacity.takeOne()
        if (capacity.isFull()) transitionTo(HikeStatus.FULL, takenBy, now)
        return true
    }

    /** Libère une place confirmée. Une randonnée complète redevient ouverte. */
    fun releasePlace(releasedBy: String, now: LocalDateTime): Boolean {
        if (!isRegistrationOpen(now) || capacity.taken == 0) return false
        capacity = capacity.releaseOne()
        if (status == HikeStatus.FULL) transitionTo(HikeStatus.OPEN, releasedBy, now)
        return true
    }

    /** Ferme la randonnée quand la date limite d'inscription est atteinte. La capacité est conservée. */
    fun close(closedBy: String, now: LocalDateTime): Boolean {
        if (status != HikeStatus.OPEN && status != HikeStatus.FULL) return false
        if (now.isBefore(registrationDeadline)) return false
        transitionTo(HikeStatus.CLOSED, closedBy, now)
        return true
    }

    fun cancel(cancelledBy: String, reason: String, now: LocalDateTime): Boolean {
        if (status == HikeStatus.CANCELLED || status == HikeStatus.COMPLETED) return false
        if (hasStarted(now) || reason.isBlank()) return false
        cancellationReason = reason
        transitionTo(HikeStatus.CANCELLED, cancelledBy, now)
        return true
    }

    private fun transitionTo(newStatus: HikeStatus, changedBy: String, at: LocalDateTime) {
        transitions.add(StatusTransition(status, newStatus, changedBy, at))
        status = newStatus
    }
}
