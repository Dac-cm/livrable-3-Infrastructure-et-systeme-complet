package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import java.time.LocalDate
import ca.uottawa.car_hms.application.dtos.queries.AuthenticateHikerRequest
import ca.uottawa.car_hms.application.usecases.AuthenticateHiker
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticateHiker: AuthenticateHiker,
    private val hikerFacade: HikerFacade
) {

    @PostMapping("/login")
    fun login(
        @RequestBody request: AuthenticateHikerRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {

        val hiker = authenticateHiker.execute(request)
            ?: return unauthorized()

        // Invalidate any previous session before creating a new one.
        servletRequest.getSession(false)?.invalidate()

        val session = servletRequest.getSession(true)
        session.setAttribute("hikerId", hiker.hikerId)
        session.setAttribute("role", hiker.role)

        return ResponseEntity.ok(hiker)
    }

    @PostMapping("/logout")
    fun logout(request: HttpServletRequest): ResponseEntity<Void> {
        request.getSession(false)?.invalidate()
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/me")
    fun currentUser(request: HttpServletRequest): ResponseEntity<Any> {
        val session = request.getSession(false)
            ?: return unauthorized()

        val hikerId = session.getAttribute("hikerId") as? String
            ?: return unauthorized()

        val role = session.getAttribute("role") as? String
            ?: return unauthorized()

        return ResponseEntity.ok(
            mapOf(
                "hikerId" to hikerId,
                "email" to hikerFacade.getEmail(hikerId),
                "fullName" to hikerFacade.getFullName(hikerId),
                "role" to role,
            "isOrganizer" to hikerFacade.canLeadHike(
                hikerId,
                LocalDate.now(),
                DifficultyLevel.EASY
            )
            )
        )
    }

    private fun unauthorized(): ResponseEntity<Any> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(mapOf("error" to "Invalid email or password"))
}