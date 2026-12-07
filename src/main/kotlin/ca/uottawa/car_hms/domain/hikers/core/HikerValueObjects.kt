package ca.uottawa.car_hms.domain.hikers.core

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate

enum class SkillLevel(val rank: Int) {
    BEGINNER(1),
    INTERMEDIATE(2),
    ADVANCED(3);

    fun allows(difficulty: DifficultyLevel): Boolean = difficulty.rank <= rank + 1
}

enum class OrganizerLevel(val rank: Int) {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3);

    fun covers(difficulty: DifficultyLevel): Boolean = difficulty.rank <= rank
}

enum class MembershipStatus { ACTIVE, INACTIVE }

data class EmailAddress(val value: String) {
    init {
        require(isValid(value)) { "Adresse courriel invalide" }
    }

    companion object {
        private val PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        fun isValid(value: String): Boolean = PATTERN.matches(value)
    }
}

data class PersonName(val firstName: String, val lastName: String) {
    fun fullName(): String = "$firstName $lastName"
}

data class EmergencyContact(val name: String, val phone: String)

data class LiabilityWaiver(val accepted: Boolean, val guardianName: String?)

data class OrganizerCertification(
    val number: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val level: OrganizerLevel
) {
    fun isValidOn(date: LocalDate): Boolean = !date.isBefore(issueDate) && !date.isAfter(expiryDate)
}
