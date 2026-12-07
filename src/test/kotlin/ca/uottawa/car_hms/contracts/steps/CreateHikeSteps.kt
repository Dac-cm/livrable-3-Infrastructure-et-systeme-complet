package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.OrganizerCertification
import ca.uottawa.car_hms.domain.hikers.core.OrganizerLevel
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.hikes.events.HikeCreated
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateHikeSteps {

    private fun submit() {
        W.lastId = W.createHike.execute(W.createHikeRequest)
        W.actionExecuted = true
    }

    private fun assertNothingCreated() {
        assertTrue(W.actionExecuted)
        assertNull(W.lastId)
        assertEquals(W.hikeCountBefore, W.hikeRepository.count())
        assertTrue(W.events.emitted<HikeCreated>().isEmpty())
    }

    @Given("an approved organizer has a certification valid on the hike date")
    fun anApprovedOrganizerHasACertificationValidOnTheHikeDate() {
        val certification = assertNotNull(W.hiker(W.ORGANIZER_ID).certification)
        assertTrue(certification.isValidOn(W.createHikeRequest.date))
    }

    @Given("the organizer's level is sufficient for the hike difficulty")
    fun theOrganizerSLevelIsSufficientForTheHikeDifficulty() {
        assertTrue(W.hikerFacade.canLeadHike(W.ORGANIZER_ID, W.createHikeRequest.date, DifficultyLevel.MODERATE))
    }

    @Given("the selected NCC trail permits hiking during the selected season")
    fun theSelectedNccTrailPermitsHikingDuringTheSelectedSeason() {
        assertTrue(W.trailFacade.isHikeAllowed(W.createHikeRequest.trailId, W.createHikeRequest.date))
    }

    @Given("all required hike details are valid")
    fun allRequiredHikeDetailsAreValid() {
        assertTrue(W.createHikeRequest.title.isNotBlank())
        assertTrue(W.createHikeRequest.durationMinutes > 0)
        assertTrue(W.createHikeRequest.capacity > 0)
    }

    @Given("the registration deadline is within the permitted two-week period before the hike")
    fun theRegistrationDeadlineIsWithinThePermittedTwoWeekPeriodBeforeTheHike() {
        val deadline = W.createHikeRequest.registrationDeadline.toLocalDate()
        assertFalse(deadline.isBefore(W.createHikeRequest.date.minusWeeks(2)))
        assertFalse(deadline.isAfter(W.createHikeRequest.date))
    }

    @When("the organizer submits the hike details")
    fun theOrganizerSubmitsTheHikeDetails() = submit()

    @Then("the system creates the hike with a unique identifier")
    fun theSystemCreatesTheHikeWithAUniqueIdentifier() {
        val createdId = assertNotNull(W.lastId)
        assertNotEquals(W.hikeId, createdId)
        assertEquals(W.hikeCountBefore + 1, W.hikeRepository.count())
        assertEquals(createdId, W.events.emitted<HikeCreated>().single().hikeId)
    }

    @Then("the hike status is open")
    fun theHikeStatusIsOpen() {
        assertEquals(HikeStatus.OPEN, W.hikeFacade.getHike(W.lastId!!)!!.status)
    }

    @Then("the system records the creating organizer")
    fun theSystemRecordsTheCreatingOrganizer() {
        val created = W.hikeRepository.findById(W.lastId!!)!!
        assertEquals(W.ORGANIZER_ID, created.organizerId)
        assertEquals(W.ORGANIZER_ID, created.statusHistory.first().changedBy)
    }

    @Given("the selected trail is not permitted for the proposed hike")
    fun theSelectedTrailIsNotPermittedForTheProposedHike() {
        W.createHikeRequest = W.createHikeRequest.copy(trailId = W.CLOSED_TRAIL_ID)
    }

    @Then("the system rejects hike creation")
    fun theSystemRejectsHikeCreation() = assertNothingCreated()

    @Given("the organizer's certification is expired or insufficient for the hike")
    fun theOrganizerSCertificationIsExpiredOrInsufficientForTheHike() {
        val expired = OrganizerCertification(
            "CERT-0001", W.today.minusYears(2), W.today.minusDays(1), OrganizerLevel.LEVEL_3
        )
        W.hiker(W.ORGANIZER_ID).recordCertification(expired)
    }

    @Given("the NCC trail data cannot be validated")
    fun theNccTrailDataCannotBeValidated() {
        W.trailRepository.available = false
    }

    @Then("the system does not create an unvalidated hike")
    fun theSystemDoesNotCreateAnUnvalidatedHike() = assertNothingCreated()

    @Then("the operation is rejected or deferred until validation is possible")
    fun theOperationIsRejectedOrDeferredUntilValidationIsPossible() {
        // La même demande est acceptée une fois les données de la CCN de nouveau disponibles.
        W.trailRepository.available = true
        submit()
        assertNotNull(W.lastId)
    }
}
