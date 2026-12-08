package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.application.dtos.queries.GenerateTrailUsageReportRequest
import ca.uottawa.car_hms.application.usecases.GenerateTrailUsageReport
import ca.uottawa.car_hms.infrastructure.security.SessionUserProvider
import jakarta.servlet.http.HttpServletRequest
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/admin/reports")
class AdminReportController(
    private val generateTrailUsageReport: GenerateTrailUsageReport,
    private val sessionUserProvider: SessionUserProvider
) {

    @GetMapping("/trail-usage")
    fun trailUsage(
        @RequestParam trailId: String,
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        startDate: LocalDate,
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        endDate: LocalDate,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Authentication required"))

        if (user.role != "ADMIN") {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("error" to "Administrator access required"))
        }

        val report = generateTrailUsageReport.execute(
            GenerateTrailUsageReportRequest(
                administratorId = user.hikerId,
                trailId = trailId,
                startDate = startDate,
                endDate = endDate
            )
        ) ?: return ResponseEntity.badRequest()
            .body(mapOf("error" to "Invalid date range or trail"))

        return ResponseEntity.ok(report)
    }
}
