package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.CancelHikeRequest
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.events.HikeCancelled
import ca.uottawa.car_hms.domain.notifications.events.NotificationRetainedForRetry
import ca.uottawa.car_hms.domain.registrations.events.RegistrationCancelled
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CancelHikeSteps {
    private val reason = "Orage violent prévu"
    private val participants = listOf(W.HIKER_ID, W.OTHER_HIKER_ID, W.THIRD_HIKER_ID)

    /** Deux inscriptions confirmées (randonnée complète) et une en liste d'attente. */
    private fun registerParticipants() {
        W.confirm(W.HIKER_ID)
        W.confirm(W.OTHER_HIKER_ID)
        W.waitlist(W.THIRD_HIKER_ID)
    }

    private fun cancelHike() {
        W.snapshotHike()
        W.lastSuccess = W.cancelHike.execute(CancelHikeRequest(W.hikeId, W.actorId, reason))
        W.actionExecuted = true
    }

    @Given("an organizer or administrator is authorized to cancel a hike")
    fun anOrganizerOrAdministratorIsAuthorizedToCancelAHike() {
        W.actorId = W.ORGANIZER_ID
        assertEquals(W.ORGANIZER_ID, W.hikeDetails().organizerId)
    }

    @Given("the hike exists and has not started or already been cancelled")
    fun theHikeExistsAndHasNotStartedOrAlreadyBeenCancelled() {
        registerParticipants()
        assertFalse(W.hike().hasStarted(W.now))
        assertTrue(W.hike().status != HikeStatus.CANCELLED)
    }

    @When("the user cancels the hike with a reason")
    fun theUserCancelsTheHikeWithAReason() = cancelHike()

    @Then("the hike status becomes cancelled")
    fun theHikeStatusBecomesCancelled() {
        assertEquals(true, W.lastSuccess)
        assertEquals(HikeStatus.CANCELLED, W.hike().status)
        val event = W.events.emitted<HikeCancelled>().single()
        assertEquals(W.hikeId, event.hikeId)
        assertEquals(W.actorId, event.cancelledBy)
        assertEquals(W.actorId, W.hike().statusHistory.last().changedBy)
    }

    @Then("the cancellation reason is recorded")
    fun theCancellationReasonIsRecorded() {
        assertEquals(reason, W.hikeDetails().cancellationReason)
    }

    @Then("all confirmed and waitlisted registrations are cancelled")
    fun allConfirmedAndWaitlistedRegistrationsAreCancelled() {
        assertEquals(participants.size, W.registrations().size)
        assertTrue(W.registrations().none { it.isActive() })
        assertEquals(participants.size, W.events.emitted<RegistrationCancelled>().size)
    }

    @Then("affected participants are notified of the reason")
    fun affectedParticipantsAreNotifiedOfTheReason() {
        participants.forEach { hikerId ->
            val email = W.emails.sentTo(W.emailOf(hikerId)).single()
            assertTrue(email.body.contains(reason))
        }
    }

    @Given("the user is neither the hike's organizer nor an administrator")
    fun theUserIsNeitherTheHikeSOrganizerNorAnAdministrator() {
        W.actorId = W.FOURTH_HIKER_ID
        W.confirm(W.HIKER_ID)
        assertFalse(W.authorization.isAdministrator(W.actorId))
    }

    @When("the user attempts to cancel the hike")
    fun theUserAttemptsToCancelTheHike() = cancelHike()

    @Then("the system rejects the cancellation")
    fun theSystemRejectsTheCancellation() {
        assertTrue(W.actionExecuted)
        assertEquals(false, W.lastSuccess)
    }

    @Then("the hike remains unchanged")
    fun theHikeRemainsUnchanged() {
        assertEquals(W.hikeSnapshot, W.hikeDetails())
        assertTrue(W.events.emitted<HikeCancelled>().isEmpty())
    }

    @Given("an authorized user cancels a hike before it starts")
    fun anAuthorizedUserCancelsAHikeBeforeItStarts() {
        W.actorId = W.ADMIN_ID
        registerParticipants()
    }

    @Given("the email service is unavailable")
    fun theEmailServiceIsUnavailable() {
        W.emails.available = false
    }

    @When("the system processes cancellation notifications")
    fun theSystemProcessesCancellationNotifications() = cancelHike()

    @Then("the hike and its registrations remain cancelled")
    fun theHikeAndItsRegistrationsRemainCancelled() {
        assertEquals(true, W.lastSuccess)
        assertEquals(HikeStatus.CANCELLED, W.hike().status)
        assertTrue(W.registrations().none { it.isActive() })
    }

    @Then("unsent notifications are retained for retry")
    fun unsentNotificationsAreRetainedForRetry() {
        assertTrue(W.emails.sent.isEmpty())
        val pending = W.notificationRepository.findPending()
        assertEquals(participants.map { W.emailOf(it) }.toSet(), pending.map { it.recipientEmail }.toSet())
        assertEquals(participants.size, W.events.emitted<NotificationRetainedForRetry>().size)
    }
}
