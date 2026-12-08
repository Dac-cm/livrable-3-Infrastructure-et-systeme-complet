package ca.uottawa.car_hms.application.dtos.queries

data class AuthenticateHikerRequest(
    val email: String,
    val password: String
)
