package ca.uottawa.car_hms.domain.hikers.facade.implementation

import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.EmailAddress
import ca.uottawa.car_hms.domain.hikers.core.HikerRegistrationData
import ca.uottawa.car_hms.domain.hikers.core.HikerUpdate
import ca.uottawa.car_hms.domain.hikers.core.MembershipStatus
import ca.uottawa.car_hms.domain.hikers.core.OrganizerCertification
import ca.uottawa.car_hms.domain.hikers.core.OrganizerLevel
import ca.uottawa.car_hms.domain.hikers.core.SkillLevel
import ca.uottawa.car_hms.domain.hikers.events.HikerPersonalInformationUpdated
import ca.uottawa.car_hms.domain.hikers.events.HikerRegistered
import ca.uottawa.car_hms.domain.hikers.events.MembershipStatusChanged
import ca.uottawa.car_hms.domain.hikers.events.OrganizerCertificationRecorded
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikers.factories.HikerFactory
import ca.uottawa.car_hms.domain.hikers.repositories.HikerRepository
import ca.uottawa.car_hms.domain.hikers.repositories.InvitationCodeRepository
import java.time.LocalDate
import java.time.Period

class HikerFacadeImpl(
    private val hikerFactory: HikerFactory,
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val eventEmitter: DomainEventEmitter
) : HikerFacade {

    override fun registerHiker(data: HikerRegistrationData, today: LocalDate): String? {
        val invitation = invitationCodeRepository.findByCode(data.invitationCode) ?: return null
        if (!invitation.isUsable()) return null
        if (!hasValidRequiredDetails(data, today)) return null
        if (hikerRepository.findByEmail(data.email) != null) return null
        if (!data.liabilityWaiverAccepted) return null
        if (isMinor(data.dateOfBirth, today) && !hasGuardianAcceptance(data)) return null

        val hiker = hikerFactory.createHiker(data)
        hikerRepository.save(hiker)
        invitation.markUsed()
        invitationCodeRepository.save(invitation)
        eventEmitter.emit(HikerRegistered(hiker.id, hiker.email.value))
        return hiker.id
    }

    override fun updateHiker(hikerId: String, update: HikerUpdate): Boolean {
        val hiker = hikerRepository.findById(hikerId) ?: return false
        val personal = update.personalInformation
        if (personal.isEmpty() && update.membershipStatus == null && update.certification == null) return false
        if (personal.hasBlankValue()) return false

        val newStatus = update.membershipStatus?.let { parse<MembershipStatus>(it) ?: return false }
        val newCertification = update.certification?.let { data ->
            val level = parse<OrganizerLevel>(data.level) ?: return false
            if (data.number.isBlank() || !data.expiryDate.isAfter(data.issueDate)) return false
            OrganizerCertification(data.number, data.issueDate, data.expiryDate, level)
        }

        if (!personal.isEmpty()) hiker.updatePersonalInformation(personal)
        newStatus?.let { hiker.changeMembershipStatus(it) }
        newCertification?.let { hiker.recordCertification(it) }
        hikerRepository.save(hiker)

        if (!personal.isEmpty()) eventEmitter.emit(HikerPersonalInformationUpdated(hiker.id))
        newStatus?.let { eventEmitter.emit(MembershipStatusChanged(hiker.id, it.name)) }
        newCertification?.let { eventEmitter.emit(OrganizerCertificationRecorded(hiker.id, it.number, it.level.name)) }
        return true
    }

    override fun exists(hikerId: String): Boolean = hikerRepository.findById(hikerId) != null

    override fun hasActiveMembership(hikerId: String): Boolean =
        hikerRepository.findById(hikerId)?.hasActiveMembership() ?: false

    override fun canJoinHike(hikerId: String, difficulty: DifficultyLevel): Boolean =
        hikerRepository.findById(hikerId)?.canJoin(difficulty) ?: false

    override fun canLeadHike(hikerId: String, hikeDate: LocalDate, difficulty: DifficultyLevel): Boolean =
        hikerRepository.findById(hikerId)?.canLead(hikeDate, difficulty) ?: false

    override fun getEmail(hikerId: String): String? = hikerRepository.findById(hikerId)?.email?.value

    override fun getFullName(hikerId: String): String? = hikerRepository.findById(hikerId)?.name?.fullName()

    private fun hasValidRequiredDetails(data: HikerRegistrationData, today: LocalDate): Boolean {
        val required = listOf(
            data.password, data.firstName, data.lastName, data.phone, data.address,
            data.emergencyContactName, data.emergencyContactPhone
        )
        return required.none { it.isBlank() } &&
            EmailAddress.isValid(data.email) &&
            parse<SkillLevel>(data.skillLevel) != null &&
            !data.dateOfBirth.isAfter(today)
    }

    private fun isMinor(dateOfBirth: LocalDate, today: LocalDate): Boolean =
        Period.between(dateOfBirth, today).years < 18

    private fun hasGuardianAcceptance(data: HikerRegistrationData): Boolean =
        data.guardianAcceptance && !data.guardianName.isNullOrBlank()

    private inline fun <reified E : Enum<E>> parse(value: String): E? =
        enumValues<E>().firstOrNull { it.name == value.trim().uppercase() }
}
