package ca.uottawa.car_hms.domain.hikers.core

import java.time.LocalDate

/** Données reçues par la façade pour enregistrer un randonneur. */
data class HikerRegistrationData(
    val invitationCode: String,
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val address: String,
    val dateOfBirth: LocalDate,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val skillLevel: String,
    val liabilityWaiverAccepted: Boolean,
    val guardianAcceptance: Boolean,
    val guardianName: String?
)

data class PersonalInformationUpdate(
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null
) {
    fun isEmpty(): Boolean = values().all { it == null }
    fun hasBlankValue(): Boolean = values().any { it != null && it.isBlank() }
    private fun values() = listOf(firstName, lastName, phone, address, emergencyContactName, emergencyContactPhone)
}

data class CertificationData(
    val number: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val level: String
)

/** Données reçues par la façade pour mettre à jour un randonneur (tout ou rien). */
data class HikerUpdate(
    val personalInformation: PersonalInformationUpdate = PersonalInformationUpdate(),
    val membershipStatus: String? = null,
    val certification: CertificationData? = null
)
