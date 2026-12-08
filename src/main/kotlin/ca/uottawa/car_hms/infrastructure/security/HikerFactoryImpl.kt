
package ca.uottawa.car_hms.infrastructure.security

import ca.uottawa.car_hms.domain.hikers.core.*
import ca.uottawa.car_hms.domain.hikers.factories.HikerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class HikerFactoryImpl(
    private val passwordEncoder: PasswordEncoder
) : HikerFactory {

    override fun createHiker(data: HikerRegistrationData): Hiker {
        return Hiker(
            id = UUID.randomUUID().toString(),
            email = EmailAddress(data.email.trim().lowercase()),
            password = passwordEncoder.encode(data.password)
                ?: throw IllegalStateException("Password encoder returned null"),
            name = PersonName(
                data.firstName.trim(),
                data.lastName.trim()
            ),
            phone = data.phone.trim(),
            address = data.address.trim(),
            dateOfBirth = data.dateOfBirth,
            emergencyContact = EmergencyContact(
                data.emergencyContactName.trim(),
                data.emergencyContactPhone.trim()
            ),
            skillLevel = SkillLevel.valueOf(data.skillLevel.trim().uppercase()),
            membershipStatus = MembershipStatus.ACTIVE,
            waiver = LiabilityWaiver(
                accepted = data.liabilityWaiverAccepted,
                guardianName = data.guardianName ?: ""
            )
        )
    }
}
