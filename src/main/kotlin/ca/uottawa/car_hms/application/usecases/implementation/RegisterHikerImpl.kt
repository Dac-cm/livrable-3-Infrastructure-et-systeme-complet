package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.RegisterHikerRequest
import ca.uottawa.car_hms.application.usecases.RegisterHiker
import ca.uottawa.car_hms.domain.hikers.core.HikerRegistrationData
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import java.time.Clock
import java.time.LocalDate

class RegisterHikerImpl(
    private val hikerFacade: HikerFacade,
    private val clock: Clock
) : RegisterHiker {

    override fun execute(request: RegisterHikerRequest): String? {
        val data = HikerRegistrationData(
            invitationCode = request.invitationCode,
            email = request.email,
            password = request.password,
            firstName = request.firstName,
            lastName = request.lastName,
            phone = request.phone,
            address = request.address,
            dateOfBirth = request.dateOfBirth,
            emergencyContactName = request.emergencyContactName,
            emergencyContactPhone = request.emergencyContactPhone,
            skillLevel = request.skillLevel,
            liabilityWaiverAccepted = request.liabilityWaiverAccepted,
            guardianAcceptance = request.guardianAcceptance,
            guardianName = request.guardianName
        )
        return hikerFacade.registerHiker(data, LocalDate.now(clock))
    }
}
