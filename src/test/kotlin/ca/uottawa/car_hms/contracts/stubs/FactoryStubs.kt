package ca.uottawa.car_hms.contracts.stubs

import ca.uottawa.car_hms.domain.hikers.core.EmailAddress
import ca.uottawa.car_hms.domain.hikers.core.EmergencyContact
import ca.uottawa.car_hms.domain.hikers.core.Hiker
import ca.uottawa.car_hms.domain.hikers.core.HikerRegistrationData
import ca.uottawa.car_hms.domain.hikers.core.LiabilityWaiver
import ca.uottawa.car_hms.domain.hikers.core.MembershipStatus
import ca.uottawa.car_hms.domain.hikers.core.PersonName
import ca.uottawa.car_hms.domain.hikers.core.SkillLevel
import ca.uottawa.car_hms.domain.hikers.factories.HikerFactory
import ca.uottawa.car_hms.domain.hikes.core.Capacity
import ca.uottawa.car_hms.domain.hikes.core.Hike
import ca.uottawa.car_hms.domain.hikes.core.HikeCreationData
import ca.uottawa.car_hms.domain.hikes.core.HikeSchedule
import ca.uottawa.car_hms.domain.hikes.factories.HikeFactory
import ca.uottawa.car_hms.domain.notifications.core.Notification
import ca.uottawa.car_hms.domain.notifications.factories.NotificationFactory
import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.factories.RegistrationFactory
import java.time.LocalDateTime
import java.util.UUID

class HikerFactoryStub : HikerFactory {
    override fun createHiker(data: HikerRegistrationData): Hiker = Hiker(
        id = UUID.randomUUID().toString(),
        email = EmailAddress(data.email),
        password = data.password,
        name = PersonName(data.firstName, data.lastName),
        phone = data.phone,
        address = data.address,
        dateOfBirth = data.dateOfBirth,
        emergencyContact = EmergencyContact(data.emergencyContactName, data.emergencyContactPhone),
        skillLevel = SkillLevel.valueOf(data.skillLevel.trim().uppercase()),
        membershipStatus = MembershipStatus.ACTIVE,
        waiver = LiabilityWaiver(data.liabilityWaiverAccepted, data.guardianName)
    )
}

class HikeFactoryStub : HikeFactory {
    override fun createHike(data: HikeCreationData, createdAt: LocalDateTime): Hike = Hike(
        id = UUID.randomUUID().toString(),
        title = data.title,
        description = data.description,
        trail = data.trail,
        organizerId = data.organizerId,
        schedule = HikeSchedule(data.date, data.startTime, data.durationMinutes),
        registrationDeadline = data.registrationDeadline,
        capacity = Capacity(data.capacity),
        createdAt = createdAt
    )
}

class RegistrationFactoryStub : RegistrationFactory {
    override fun createRegistration(
        hikeId: String,
        hikerId: String,
        status: RegistrationStatus,
        requestedAt: LocalDateTime
    ): Registration = Registration(UUID.randomUUID().toString(), hikeId, hikerId, status, requestedAt)
}

class NotificationFactoryStub : NotificationFactory {
    override fun createNotification(recipientEmail: String, subject: String, body: String): Notification =
        Notification(UUID.randomUUID().toString(), recipientEmail, subject, body)
}
