package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.AuthenticateHikerRequest
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate
import ca.uottawa.car_hms.application.dtos.responses.AuthenticatedHiker
import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.services.HikerCredentialService
import ca.uottawa.car_hms.application.usecases.AuthenticateHiker
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade

class AuthenticateHikerImpl(
    private val credentialService: HikerCredentialService,
    private val hikerFacade: HikerFacade,
    private val authorizationService: AuthorizationService
) : AuthenticateHiker {

    override fun execute(
        request: AuthenticateHikerRequest
    ): AuthenticatedHiker? {
        val hikerId = credentialService.authenticate(
            request.email,
            request.password
        ) ?: return null

        return AuthenticatedHiker(
            hikerId = hikerId,
            email = hikerFacade.getEmail(hikerId) ?: return null,
            fullName = hikerFacade.getFullName(hikerId),
            role = if (authorizationService.isAdministrator(hikerId)) {
                "ADMIN"
            } else {
                "HIKER"
            },
            isOrganizer = hikerFacade.canLeadHike(
                hikerId,
                LocalDate.now(),
                DifficultyLevel.EASY
            )
        )
    }
}
