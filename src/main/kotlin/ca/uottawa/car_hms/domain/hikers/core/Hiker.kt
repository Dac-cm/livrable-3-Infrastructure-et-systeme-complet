package ca.uottawa.car_hms.domain.hikers.core

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate

/** Entité racine de l'agrégat Randonneur. */
class Hiker(
    val id: String,
    val email: EmailAddress,
    val password: String,
    var name: PersonName,
    var phone: String,
    var address: String,
    val dateOfBirth: LocalDate,
    var emergencyContact: EmergencyContact,
    val skillLevel: SkillLevel,
    var membershipStatus: MembershipStatus,
    val waiver: LiabilityWaiver,
    var certification: OrganizerCertification? = null
) {
    fun hasActiveMembership(): Boolean = membershipStatus == MembershipStatus.ACTIVE

    /** Un randonneur peut s'inscrire si la difficulté dépasse son niveau d'au plus un niveau. */
    fun canJoin(difficulty: DifficultyLevel): Boolean = skillLevel.allows(difficulty)

    /** Un organisateur doit avoir une certification valide à la date de la randonnée et un niveau suffisant. */
    fun canLead(hikeDate: LocalDate, difficulty: DifficultyLevel): Boolean {
        val current = certification ?: return false
        return hasActiveMembership() && current.isValidOn(hikeDate) && current.level.covers(difficulty)
    }

    fun updatePersonalInformation(update: PersonalInformationUpdate) {
        name = PersonName(update.firstName ?: name.firstName, update.lastName ?: name.lastName)
        phone = update.phone ?: phone
        address = update.address ?: address
        emergencyContact = EmergencyContact(
            update.emergencyContactName ?: emergencyContact.name,
            update.emergencyContactPhone ?: emergencyContact.phone
        )
    }

    fun changeMembershipStatus(newStatus: MembershipStatus) {
        membershipStatus = newStatus
    }

    fun recordCertification(newCertification: OrganizerCertification) {
        certification = newCertification
    }
}
