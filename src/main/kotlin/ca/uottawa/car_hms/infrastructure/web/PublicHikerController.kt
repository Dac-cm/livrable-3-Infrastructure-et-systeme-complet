
package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.application.dtos.queries.RegisterHikerRequest
import ca.uottawa.car_hms.application.dtos.queries.UpdateHikerRequest
import ca.uottawa.car_hms.application.usecases.RegisterHiker
import ca.uottawa.car_hms.application.usecases.UpdateHiker
import ca.uottawa.car_hms.infrastructure.security.SessionUserProvider
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

data class UpdateHikerHttpRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val membershipStatus: String? = null,
    val organizerCertificationNumber: String? = null,
    val organizerCertificationIssueDate: LocalDate? = null,
    val organizerCertificationExpiryDate: LocalDate? = null,
    val organizerLevel: String? = null
)

@RestController
@RequestMapping("/api/hikers")
class PublicHikerController(
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker,
    private val sessionUserProvider: SessionUserProvider
) {

    @PostMapping
    fun register(
        @RequestBody request: RegisterHikerRequest
    ): ResponseEntity<Any> {
        val hikerId = registerHiker.execute(request)

        return if (hikerId != null) {
            ResponseEntity.status(HttpStatus.CREATED)
                .body(mapOf("hikerId" to hikerId))
        } else {
            ResponseEntity.badRequest()
                .body(mapOf("error" to "Registration could not be completed"))
        }
    }

    @PutMapping("/{hikerId}")
    fun update(
        @PathVariable hikerId: String,
        @RequestBody request: UpdateHikerHttpRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {

        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Authentication required"))

        val changesAdminFields =
            request.membershipStatus != null ||
            request.organizerCertificationNumber != null ||
            request.organizerCertificationIssueDate != null ||
            request.organizerCertificationExpiryDate != null ||
            request.organizerLevel != null

        if (changesAdminFields && user.role != "ADMIN") {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("error" to "Administrator privileges required"))
        }

        val updated = updateHiker.execute(
            UpdateHikerRequest(
                actorId = user.hikerId,
                hikerId = hikerId,
                firstName = request.firstName,
                lastName = request.lastName,
                phone = request.phone,
                address = request.address,
                emergencyContactName = request.emergencyContactName,
                emergencyContactPhone = request.emergencyContactPhone,
                membershipStatus = request.membershipStatus,
                organizerCertificationNumber = request.organizerCertificationNumber,
                organizerCertificationIssueDate = request.organizerCertificationIssueDate,
                organizerCertificationExpiryDate = request.organizerCertificationExpiryDate,
                organizerLevel = request.organizerLevel
            )
        )

        return if (updated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.badRequest()
                .body(mapOf("error" to "Hiker update could not be completed"))
        }
    }
}
