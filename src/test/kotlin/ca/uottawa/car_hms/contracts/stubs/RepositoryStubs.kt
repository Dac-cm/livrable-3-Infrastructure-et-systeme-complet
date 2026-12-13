package ca.uottawa.car_hms.contracts.stubs

import ca.uottawa.car_hms.domain.hikers.core.Hiker
import ca.uottawa.car_hms.domain.hikers.core.InvitationCode
import ca.uottawa.car_hms.domain.hikers.repositories.HikerRepository
import ca.uottawa.car_hms.domain.hikers.repositories.InvitationCodeRepository
import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.repositories.HikeRepository
import ca.uottawa.car_hms.domain.notifications.core.Notification
import ca.uottawa.car_hms.domain.notifications.repositories.NotificationRepository
import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.repositories.RegistrationRepository
import ca.uottawa.car_hms.domain.trails.core.Trail
import ca.uottawa.car_hms.domain.trails.core.TrailDataUnavailableException
import ca.uottawa.car_hms.domain.trails.repositories.TrailRepository

/** Dépôts en mémoire. Les LinkedHashMap conservent l'ordre d'insertion. */
class HikerRepositoryStub : HikerRepository {
    private val hikers = LinkedHashMap<String, Hiker>()

    override fun findById(id: String): Hiker? = hikers[id]
    override fun findByEmail(email: String): Hiker? = hikers.values.firstOrNull { it.email.value == email }
    override fun save(hiker: Hiker): Hiker {
        hikers[hiker.id] = hiker
        return hiker
    }

    fun count(): Int = hikers.size
    fun countByEmail(email: String): Int = hikers.values.count { it.email.value == email }
}

class InvitationCodeRepositoryStub : InvitationCodeRepository {
    private val codes = LinkedHashMap<String, InvitationCode>()

    override fun findByCode(code: String): InvitationCode? = codes[code]
    override fun save(invitationCode: InvitationCode): InvitationCode {
        codes[invitationCode.code] = invitationCode
        return invitationCode
    }
}

class HikeRepositoryStub : HikeRepository {
    private val hikes = LinkedHashMap<String, Hike>()

    override fun findById(id: String): Hike? = hikes[id]
    override fun findAll(): List<Hike> = hikes.values.toList()
    override fun save(hike: Hike): Hike {
        hikes[hike.id] = hike
        return hike
    }

    fun count(): Int = hikes.size
}

class RegistrationRepositoryStub : RegistrationRepository {
    private val registrations = LinkedHashMap<String, Registration>()

    override fun findByHikeId(hikeId: String): List<Registration> =
        registrations.values.filter { it.hikeId == hikeId }

    override fun save(registration: Registration): Registration {
        registrations[registration.id] = registration
        return registration
    }
}

class NotificationRepositoryStub : NotificationRepository {
    private val notifications = LinkedHashMap<String, Notification>()

    override fun findPending(): List<Notification> = notifications.values.filter { it.isPending() }
    override fun findByRecipientEmail(email: String): List<Notification> =
        notifications.values.filter { it.recipientEmail.equals(email, ignoreCase = true) }

    override fun save(notification: Notification): Notification {
        notifications[notification.id] = notification
        return notification
    }
}

/** Simule les données de la CCN ; peut simuler leur indisponibilité. */
class TrailRepositoryStub : TrailRepository {
    var available = true
    private val trails = LinkedHashMap<String, Trail>()

    override fun findById(id: String): Trail? {
        if (!available) throw TrailDataUnavailableException()
        return trails[id]
    }

    fun add(trail: Trail) {
        trails[trail.id] = trail
    }
}
