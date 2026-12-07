package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.SendHikeReminderRequest
import ca.uottawa.car_hms.application.services.Precipitation
import ca.uottawa.car_hms.application.services.WeatherService
import ca.uottawa.car_hms.application.services.WeatherServiceUnavailableException
import ca.uottawa.car_hms.application.usecases.SendHikeReminder
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.core.HikeDetails
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import ca.uottawa.car_hms.domain.notifications.facade.NotificationFacade
import ca.uottawa.car_hms.domain.registrations.facade.RegistrationFacade
import java.time.Clock
import java.time.LocalDate

class SendHikeReminderImpl(
    private val hikeFacade: HikeFacade,
    private val registrationFacade: RegistrationFacade,
    private val hikerFacade: HikerFacade,
    private val weatherService: WeatherService,
    private val notificationFacade: NotificationFacade,
    private val clock: Clock
) : SendHikeReminder {

    override fun execute(request: SendHikeReminderRequest): Boolean {
        val hike = hikeFacade.getHike(request.hikeId) ?: return false
        if (hike.status == HikeStatus.CANCELLED) return false
        if (hike.date != LocalDate.now(clock).plusDays(1)) return false

        val confirmedHikerIds = registrationFacade.getConfirmedHikerIds(request.hikeId)
        if (confirmedHikerIds.isEmpty()) return false

        val body = reminderBody(hike, weatherWarning(hike))
        confirmedHikerIds.mapNotNull { hikerFacade.getEmail(it) }.forEach { email ->
            notificationFacade.notify(email, "Rappel : ${hike.title} demain", body)
        }
        return true
    }

    /** L'indisponibilité du service météo n'empêche pas l'envoi du rappel : il part sans avertissement. */
    private fun weatherWarning(hike: HikeDetails): String? =
        try {
            val forecast = weatherService.getForecast(hike.startingPoint, hike.date)
            when (forecast.precipitation) {
                Precipitation.RAIN -> "$WEATHER_WARNING_PREFIX de la pluie est prévue. ${forecast.summary}"
                Precipitation.SNOW -> "$WEATHER_WARNING_PREFIX de la neige est prévue. ${forecast.summary}"
                Precipitation.NONE -> null
            }
        } catch (unavailable: WeatherServiceUnavailableException) {
            null
        }

    private fun reminderBody(hike: HikeDetails, warning: String?): String {
        val details = "Rappel de votre randonnée « ${hike.title} ».\n" +
            "Date : ${hike.date}\n" +
            "Heure : ${hike.startTime}\n" +
            "Sentier : ${hike.trailName}\n" +
            "Point de départ : ${hike.startingPoint}"
        return if (warning == null) details else "$details\n$warning"
    }

    companion object {
        const val WEATHER_WARNING_PREFIX = "Avertissement météo :"
    }
}
