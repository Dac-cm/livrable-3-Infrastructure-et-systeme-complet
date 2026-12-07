package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.SendHikeReminderRequest
import ca.uottawa.car_hms.application.services.Precipitation
import ca.uottawa.car_hms.application.services.WeatherForecast
import ca.uottawa.car_hms.application.usecases.implementation.SendHikeReminderImpl
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.notifications.events.NotificationRetainedForRetry
import ca.uottawa.car_hms.domain.notifications.events.NotificationSent
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SendHikeReminderSteps {
    private val confirmed = listOf(W.HIKER_ID, W.OTHER_HIKER_ID)
    private val waitlisted = W.THIRD_HIKER_ID

    private fun sendReminder() {
        W.snapshotHike()
        W.lastSuccess = W.sendHikeReminder.execute(SendHikeReminderRequest(W.hikeId))
        W.actionExecuted = true
    }

    private fun reminderBodies(): List<String> =
        confirmed.map { W.emails.sentTo(W.emailOf(it)).single().body }

    private fun assertConfirmedParticipantsReceiveDetails() {
        assertEquals(true, W.lastSuccess)
        val hike = W.hikeDetails()
        reminderBodies().forEach { body ->
            assertTrue(body.contains(hike.date.toString()))
            assertTrue(body.contains(hike.startTime.toString()))
            assertTrue(body.contains(hike.trailName))
            assertTrue(body.contains(hike.startingPoint))
        }
        assertTrue(W.emails.sentTo(W.emailOf(waitlisted)).isEmpty(), "La liste d'attente ne reçoit pas de rappel")
        assertEquals(confirmed.size, W.events.emitted<NotificationSent>().size)
    }

    @Given("a non-cancelled hike is scheduled for the following day")
    fun aNonCancelledHikeIsScheduledForTheFollowingDay() {
        W.clock.current = W.hike().schedule.date.minusDays(1).atTime(8, 0)
        assertEquals(W.today.plusDays(1), W.hikeDetails().date)
        assertTrue(W.hike().status != HikeStatus.CANCELLED)
    }

    @Given("confirmed participants exist")
    fun confirmedParticipantsExist() {
        confirmed.forEach { W.confirm(it) }
        W.waitlist(waitlisted)
    }

    @Given("the weather service provides a forecast of rain or snow")
    fun theWeatherServiceProvidesAForecastOfRainOrSnow() {
        W.weather.forecast = WeatherForecast(Precipitation.RAIN, "Averses en matinée.")
    }

    @When("the system sends the hike reminder")
    fun theSystemSendsTheHikeReminder() = sendReminder()

    @Then("confirmed participants receive the hike date, time, trail, and starting point")
    fun confirmedParticipantsReceiveTheHikeDateTimeTrailAndStartingPoint() = assertConfirmedParticipantsReceiveDetails()

    @Then("the reminder includes a weather warning")
    fun theReminderIncludesAWeatherWarning() {
        reminderBodies().forEach { assertTrue(it.contains(SendHikeReminderImpl.WEATHER_WARNING_PREFIX)) }
    }

    @Given("the weather service is unavailable")
    fun theWeatherServiceIsUnavailable() {
        W.weather.available = false
    }

    @Then("confirmed participants receive the hike details")
    fun confirmedParticipantsReceiveTheHikeDetails() = assertConfirmedParticipantsReceiveDetails()

    @Then("no weather warning is included")
    fun noWeatherWarningIsIncluded() {
        reminderBodies().forEach { assertFalse(it.contains(SendHikeReminderImpl.WEATHER_WARNING_PREFIX)) }
    }

    @When("the system attempts to send reminders")
    fun theSystemAttemptsToSendReminders() = sendReminder()

    @Then("unsent reminders are retained for retry")
    fun unsentRemindersAreRetainedForRetry() {
        assertTrue(W.emails.sent.isEmpty())
        val pending = W.notificationRepository.findPending()
        assertEquals(confirmed.map { W.emailOf(it) }.toSet(), pending.map { it.recipientEmail }.toSet())
        assertEquals(confirmed.size, W.events.emitted<NotificationRetainedForRetry>().size)
    }
}
