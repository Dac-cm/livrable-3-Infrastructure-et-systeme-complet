package ca.uottawa.car_hms.application.usecases

import ca.uottawa.car_hms.application.dtos.queries.AuthenticateHikerRequest
import ca.uottawa.car_hms.application.dtos.responses.AuthenticatedHiker

interface AuthenticateHiker {
    fun execute(request: AuthenticateHikerRequest): AuthenticatedHiker?
}
