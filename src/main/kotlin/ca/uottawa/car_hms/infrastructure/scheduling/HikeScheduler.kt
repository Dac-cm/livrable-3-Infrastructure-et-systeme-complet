package ca.uottawa.car_hms.infrastructure.scheduling

import ca.uottawa.car_hms.application.dtos.queries.CloseHikeRequest
import ca.uottawa.car_hms.application.dtos.queries.SendHikeReminderRequest
import ca.uottawa.car_hms.application.usecases.CloseHike
import ca.uottawa.car_hms.application.usecases.SendHikeReminder
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

@Component
class HikeScheduler(
    private val hikeFacade: HikeFacade,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val clock: Clock
) {

    /**
     * Vérifie périodiquement les dates limites d'inscription.
     * Les randonnées OPEN et FULL sont fermées dès que leur délai est atteint.
     */
    @Scheduled(fixedDelay = 60_000)
    fun closeExpiredRegistrations() {
        val now = LocalDateTime.now(clock)

        hikeFacade.findHikesDueForClosure(now).forEach { hike ->
            closeHike.execute(CloseHikeRequest(hike.hikeId))
        }
    }

    /**
     * Envoie chaque matin les rappels des randonnées prévues le lendemain.
     */
    @Scheduled(cron = "0 0 8 * * *")
    fun sendTomorrowReminders() {
        val tomorrow = LocalDate.now(clock).plusDays(1)

        hikeFacade.findHikesOnDate(tomorrow).forEach { hike ->
            sendHikeReminder.execute(
                SendHikeReminderRequest(hike.hikeId)
            )
        }
    }
}
