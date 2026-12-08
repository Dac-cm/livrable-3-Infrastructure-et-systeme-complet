package ca.uottawa.car_hms.infrastructure.scheduling

import ca.uottawa.car_hms.application.dtos.queries.CloseHikeRequest
import ca.uottawa.car_hms.application.dtos.queries.SendHikeReminderRequest
import ca.uottawa.car_hms.application.usecases.CloseHike
import ca.uottawa.car_hms.application.usecases.SendHikeReminder
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikes.core.HikeDetails
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class HikeSchedulerTest {

    private val zone = ZoneId.of("America/Toronto")
    private val clock = Clock.fixed(
        Instant.parse("2026-12-08T19:32:00Z"),
        zone
    )

    private val hikeFacade = Mockito.mock(HikeFacade::class.java)
    private val closeHike = Mockito.mock(CloseHike::class.java)
    private val sendHikeReminder = Mockito.mock(SendHikeReminder::class.java)

    private val scheduler = HikeScheduler(
        hikeFacade,
        closeHike,
        sendHikeReminder,
        clock
    )

    private fun createHike(
        id: String,
        status: HikeStatus
    ) = HikeDetails(
        hikeId = id,
        title = "Test hike $id",
        date = LocalDate.of(2026, 12, 9),
        startTime = LocalTime.of(9, 0),
        trailId = "trail-easy",
        trailName = "Easy Trail",
        difficulty = DifficultyLevel.EASY,
        startingPoint = "Ottawa",
        organizerId = "organizer-1",
        status = status,
        registrationDeadline = LocalDateTime.of(2026, 12, 8, 12, 0),
        capacity = 10,
        remainingPlaces = 10,
        cancellationReason = null
    )

    @Test
    fun `closeExpiredRegistrations delegates every expired hike to close use case`() {
        val now = LocalDateTime.now(clock)
        val hikes = listOf(
            createHike("hike-1", HikeStatus.OPEN),
            createHike("hike-2", HikeStatus.FULL)
        )

        Mockito.`when`(hikeFacade.findHikesDueForClosure(now))
            .thenReturn(hikes)

        scheduler.closeExpiredRegistrations()

        Mockito.verify(hikeFacade).findHikesDueForClosure(now)
        Mockito.verify(closeHike).execute(CloseHikeRequest("hike-1"))
        Mockito.verify(closeHike).execute(CloseHikeRequest("hike-2"))
    }

    @Test
    fun `sendTomorrowReminders delegates hikes scheduled for tomorrow`() {
        val tomorrow = LocalDate.now(clock).plusDays(1)
        val hikes = listOf(
            createHike("hike-1", HikeStatus.OPEN),
            createHike("hike-2", HikeStatus.CANCELLED)
        )

        Mockito.`when`(hikeFacade.findHikesOnDate(tomorrow))
            .thenReturn(hikes)

        scheduler.sendTomorrowReminders()

        Mockito.verify(hikeFacade).findHikesOnDate(tomorrow)
        Mockito.verify(sendHikeReminder)
            .execute(SendHikeReminderRequest("hike-1"))
        Mockito.verify(sendHikeReminder)
            .execute(SendHikeReminderRequest("hike-2"))
    }
}
