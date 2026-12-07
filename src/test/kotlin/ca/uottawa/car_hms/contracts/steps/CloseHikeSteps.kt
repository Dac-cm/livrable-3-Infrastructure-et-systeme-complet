package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.CancelSignUpRequest
import ca.uottawa.car_hms.application.dtos.queries.CloseHikeRequest
import ca.uottawa.car_hms.application.dtos.queries.SignUpForHikeRequest
import ca.uottawa.car_hms.application.usecases.implementation.CloseHikeImpl
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.events.HikeClosed
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CloseHikeSteps {

    @Given("a hike has not been cancelled")
    fun aHikeHasNotBeenCancelled() {
        W.confirm(W.OTHER_HIKER_ID)
        assertEquals(HikeStatus.OPEN, W.hike().status)
    }

    @Given("its registration deadline has been reached")
    fun itsRegistrationDeadlineHasBeenReached() {
        W.reachRegistrationDeadline()
    }

    @When("the system closes the hike")
    fun theSystemClosesTheHike() {
        W.snapshotHike()
        W.lastSuccess = W.closeHike.execute(CloseHikeRequest(W.hikeId))
        W.actionExecuted = true
    }

    @Then("the hike status becomes closed")
    fun theHikeStatusBecomesClosed() {
        assertEquals(true, W.lastSuccess)
        assertEquals(HikeStatus.CLOSED, W.hike().status)
        assertEquals(W.hikeId, W.events.emitted<HikeClosed>().single().hikeId)
    }

    @Then("new sign-ups and cancellations are no longer accepted")
    fun newSignUpsAndCancellationsAreNoLongerAccepted() {
        assertNull(W.signUpForHike.execute(SignUpForHikeRequest(W.HIKER_ID, W.hikeId)))
        assertFalse(W.cancelSignUp.execute(CancelSignUpRequest(W.OTHER_HIKER_ID, W.hikeId)))
        assertTrue(W.registrationOf(W.OTHER_HIKER_ID).isConfirmed())
    }

    @Then("the status transition and its time are recorded")
    fun theStatusTransitionAndItsTimeAreRecorded() {
        val transition = W.hike().statusHistory.last()
        assertEquals(HikeStatus.OPEN, transition.from)
        assertEquals(HikeStatus.CLOSED, transition.to)
        assertEquals(CloseHikeImpl.SYSTEM_ACTOR, transition.changedBy)
        assertEquals(W.now, transition.at)
    }

    @Given("a hike is full and has not been cancelled")
    fun aHikeIsFullAndHasNotBeenCancelled() {
        W.fillHike()
        assertEquals(HikeStatus.FULL, W.hike().status)
    }

    @Then("the hike's capacity information is preserved")
    fun theHikeSCapacityInformationIsPreserved() {
        assertEquals(W.HIKE_CAPACITY, W.hikeDetails().capacity)
        assertEquals(0, W.hikeDetails().remainingPlaces)
        assertEquals(HikeStatus.FULL, W.hike().statusHistory.last().from)
    }
}
