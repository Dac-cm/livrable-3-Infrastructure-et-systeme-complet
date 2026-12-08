package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.infrastructure.scheduling.HikeScheduler
import ca.uottawa.car_hms.infrastructure.security.SessionUserProvider
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin/scheduler")
class AdminSchedulerController(
    private val hikeScheduler: HikeScheduler,
    private val sessionUserProvider: SessionUserProvider
) {

    @PostMapping("/close-expired")
    fun closeExpiredRegistrations(
        request: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(request)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Authentication required"))

        if (user.role != "ADMIN") {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("error" to "Administrator access required"))
        }

        hikeScheduler.closeExpiredRegistrations()

        return ResponseEntity.ok(
            mapOf("message" to "Expired registration deadlines processed.")
        )
    }

    @PostMapping("/send-tomorrow-reminders")
    fun sendTomorrowReminders(
        request: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(request)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Authentication required"))

        if (user.role != "ADMIN") {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("error" to "Administrator access required"))
        }

        hikeScheduler.sendTomorrowReminders()

        return ResponseEntity.ok(
            mapOf("message" to "Tomorrow's hike reminders processed.")
        )
    }
}
