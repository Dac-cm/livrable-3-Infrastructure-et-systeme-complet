package ca.uottawa.car_hms.application.dtos.responses

data class AuthenticatedHiker(
    val hikerId: String,
    val email: String,
    val fullName: String?,
    val role: String,
    val isOrganizer: Boolean
)
