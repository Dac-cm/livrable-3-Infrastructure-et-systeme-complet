package ca.uottawa.car_hms.application.dtos.queries

data class SignUpForHikeRequest(
    val hikerId: String,
    val hikeId: String
)