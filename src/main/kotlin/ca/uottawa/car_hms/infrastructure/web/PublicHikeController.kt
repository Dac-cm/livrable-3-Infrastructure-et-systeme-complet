
package ca.uottawa.car_hms.infrastructure.web

import ca.uottawa.car_hms.application.dtos.queries.*
import ca.uottawa.car_hms.application.usecases.*
import ca.uottawa.car_hms.infrastructure.security.SessionUserProvider
import jakarta.servlet.http.HttpServletRequest
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class CreateHikeHttpRequest(
    val trailId: String,
    val title: String,
    val description: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val durationMinutes: Int,
    val registrationDeadline: LocalDateTime,
    val capacity: Int
)

data class CancelHikeHttpRequest(
    val reason: String
)

@RestController
@RequestMapping("/api/hikes")
class PublicHikeController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp,
    private val cancelHike: CancelHike,
    private val sessionUserProvider: SessionUserProvider
) {

    // PUBLIC: Browse open hikes.
    @GetMapping
    fun browse(
        @RequestParam(required = false) trailName: String?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        date: LocalDate?,
        @RequestParam(required = false) difficulty: String?
    ) = browseHikes.execute(
        BrowseHikesRequest(
            hikerId = null,
            trailName = trailName,
            date = date,
            difficulty = difficulty
        )
    )

    // PROTECTED: Create a hike as the currently authenticated user.
    @PostMapping
    fun create(
        @RequestBody request: CreateHikeHttpRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return unauthorized()

        val hikeId = createHike.execute(
            CreateHikeRequest(
                organizerId = user.hikerId,
                trailId = request.trailId,
                title = request.title,
                description = request.description,
                date = request.date,
                startTime = request.startTime,
                durationMinutes = request.durationMinutes,
                registrationDeadline = request.registrationDeadline,
                capacity = request.capacity
            )
        ) ?: return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(mapOf("error" to "Hike could not be created"))

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapOf("hikeId" to hikeId))
    }

    // PROTECTED: Sign up the currently authenticated hiker.
    @PostMapping("/{hikeId}/signup")
    fun signUp(
        @PathVariable hikeId: String,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return unauthorized()

        val registrationId = signUpForHike.execute(
            SignUpForHikeRequest(
                hikerId = user.hikerId,
                hikeId = hikeId
            )
        ) ?: return ResponseEntity.badRequest()
            .body(mapOf("error" to "Signup could not be completed"))

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapOf("registrationId" to registrationId))
    }

    // PROTECTED: Cancel the current user's signup.
    @DeleteMapping("/{hikeId}/signup")
    fun cancelSignup(
        @PathVariable hikeId: String,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return unauthorized()

        val cancelled = cancelSignUp.execute(
            CancelSignUpRequest(
                hikerId = user.hikerId,
                hikeId = hikeId
            )
        )

        return if (cancelled) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.badRequest()
                .body(mapOf("error" to "Signup could not be cancelled"))
        }
    }

    // PROTECTED: Cancel a hike as its organizer or an administrator.
    @PostMapping("/{hikeId}/cancel")
    fun cancel(
        @PathVariable hikeId: String,
        @RequestBody request: CancelHikeHttpRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Any> {
        val user = sessionUserProvider.getCurrentUser(servletRequest)
            ?: return unauthorized()

        val cancelled = cancelHike.execute(
            CancelHikeRequest(
                hikeId = hikeId,
                actorId = user.hikerId,
                reason = request.reason
            )
        )

        return if (cancelled) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("error" to "Hike could not be cancelled"))
        }
    }

    private fun unauthorized(): ResponseEntity<Any> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(mapOf("error" to "Authentication required"))
}
