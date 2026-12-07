package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.CancelSignUpRequest
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.events.HikeReopened
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.events.RegistrationCancelled
import ca.uottawa.car_hms.domain.registrations.events.WaitlistedHikerPromoted
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CancelSignUpSteps {

    private fun cancelRegistration() {
        W.lastSuccess = W.cancelSignUp.execute(CancelSignUpRequest(W.hikerId, W.hikeId))
        W.actionExecuted = true
    }

    @Given("a hiker has a confirmed registration")
    fun aHikerHasAConfirmedRegistration() {
        W.confirm(W.hikerId)
    }

    @Given("the registration deadline has not been reached")
    fun theRegistrationDeadlineHasNotBeenReached() {
        assertTrue(W.now.isBefore(W.hike().registrationDeadline))
    }

    @When("the hiker cancels the registration")
    fun theHikerCancelsTheRegistration() = cancelRegistration()

    @Then("the registration status becomes cancelled")
    fun theRegistrationStatusBecomesCancelled() {
        assertEquals(true, W.lastSuccess)
        assertEquals(RegistrationStatus.CANCELLED, W.registrationOf(W.hikerId).status)
        assertEquals(W.hikerId, W.events.emitted<RegistrationCancelled>().single().hikerId)
        assertEquals(W.HIKE_CAPACITY, W.hikeDetails().remainingPlaces, "La place confirmée est libérée")
    }

    @Given("a hiker is on a hike waitlist")
    fun aHikerIsOnAHikeWaitlist() {
        W.fillHike()
        W.waitlist(W.hikerId)
    }

    @Then("the registration is removed from the active waitlist")
    fun theRegistrationIsRemovedFromTheActiveWaitlist() {
        assertEquals(true, W.lastSuccess)
        assertFalse(W.registrationFacade.hasActiveRegistration(W.hikeId, W.hikerId))
        assertTrue(W.registrations().none { it.isWaitlisted() })
        assertEquals(HikeStatus.FULL, W.hike().status, "Aucune place confirmée n'est libérée")
        assertTrue(W.events.emitted<WaitlistedHikerPromoted>().isEmpty())
    }

    @Given("a confirmed registration is cancelled before the deadline")
    fun aConfirmedRegistrationIsCancelledBeforeTheDeadline() {
        W.confirm(W.hikerId)
        W.fillHike()
        assertTrue(W.now.isBefore(W.hike().registrationDeadline))
    }

    @Given("at least one hiker is waiting on the waitlist")
    fun atLeastOneHikerIsWaitingOnTheWaitlist() {
        W.waitlist(W.OTHER_HIKER_ID)
        W.waitlist(W.THIRD_HIKER_ID)
    }

    @When("the system processes the cancellation")
    fun theSystemProcessesTheCancellation() = cancelRegistration()

    @Then("the first hiker on the waitlist receives the available place")
    fun theFirstHikerOnTheWaitlistReceivesTheAvailablePlace() {
        assertEquals(true, W.lastSuccess)
        assertEquals(RegistrationStatus.CONFIRMED, W.registrationOf(W.OTHER_HIKER_ID).status)
        assertEquals(RegistrationStatus.WAITLISTED, W.registrationOf(W.THIRD_HIKER_ID).status)
        assertEquals(W.OTHER_HIKER_ID, W.events.emitted<WaitlistedHikerPromoted>().single().hikerId)
        assertEquals(HikeStatus.FULL, W.hike().status, "La place libérée est aussitôt reprise")
        assertTrue(W.events.emitted<HikeReopened>().isEmpty())
    }

    @Then("the promoted hiker is notified")
    fun thePromotedHikerIsNotified() {
        assertEquals(1, W.emails.sentTo(W.emailOf(W.OTHER_HIKER_ID)).size)
        assertTrue(W.emails.sentTo(W.emailOf(W.THIRD_HIKER_ID)).isEmpty())
    }

    @Given("the registration deadline has been reached")
    fun theRegistrationDeadlineHasBeenReached() {
        W.reachRegistrationDeadline()
    }

    @Given("a hiker has an active registration")
    fun aHikerHasAnActiveRegistration() {
        W.confirm(W.hikerId)
    }

    @When("the hiker attempts to cancel the registration")
    fun theHikerAttemptsToCancelTheRegistration() {
        cancelRegistration()
        assertTrue(W.registrationOf(W.hikerId).isConfirmed(), "L'inscription reste active après le refus")
    }
}
