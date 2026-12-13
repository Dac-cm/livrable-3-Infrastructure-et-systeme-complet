package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.application.usecases.GetHikerNotifications
import ca.uottawa.car_hms.infrastructure.security.SessionUserProvider
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/notifications")
class HikerNotificationController(
    private val getHikerNotifications: GetHikerNotifications,
    private val sessionUserProvider: SessionUserProvider
) {

    @GetMapping
    fun notifications(request: HttpServletRequest): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(request)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Authentication required"))

        return ResponseEntity.ok(
            getHikerNotifications.execute(user.hikerId)
        )
    }
}
