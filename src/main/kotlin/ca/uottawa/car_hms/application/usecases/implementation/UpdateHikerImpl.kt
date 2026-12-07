package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.UpdateHikerRequest
import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.usecases.UpdateHiker
import ca.uottawa.car_hms.domain.hikers.core.CertificationData
import ca.uottawa.car_hms.domain.hikers.core.HikerUpdate
import ca.uottawa.car_hms.domain.hikers.core.PersonalInformationUpdate
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade

class UpdateHikerImpl(
    private val hikerFacade: HikerFacade,
    private val authorizationService: AuthorizationService
) : UpdateHiker {

    override fun execute(request: UpdateHikerRequest): Boolean {
        if (!hikerFacade.exists(request.hikerId)) return false

        val personal = PersonalInformationUpdate(
            request.firstName, request.lastName, request.phone, request.address,
            request.emergencyContactName, request.emergencyContactPhone
        )
        val certificationFields = listOf(
            request.organizerCertificationNumber, request.organizerCertificationIssueDate,
            request.organizerCertificationExpiryDate, request.organizerLevel
        )
        val changesCertification = certificationFields.any { it != null }
        val changesAdminFields = request.membershipStatus != null || changesCertification

        // Le randonneur modifie ses renseignements personnels ; seul un administrateur modifie
        // le statut d'adhésion et la certification.
        if (!personal.isEmpty() && request.actorId != request.hikerId) return false
        if (changesAdminFields && !authorizationService.isAdministrator(request.actorId)) return false
        if (changesCertification && certificationFields.any { it == null }) return false

        val certification = if (changesCertification) {
            CertificationData(
                request.organizerCertificationNumber!!,
                request.organizerCertificationIssueDate!!,
                request.organizerCertificationExpiryDate!!,
                request.organizerLevel!!
            )
        } else null

        return hikerFacade.updateHiker(request.hikerId, HikerUpdate(personal, request.membershipStatus, certification))
    }
}
