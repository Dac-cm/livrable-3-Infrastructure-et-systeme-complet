package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.SignUpForHikeRequest
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.MembershipStatus
import ca.uottawa.car_hms.domain.hikers.core.SkillLevel
import ca.uottawa.car_hms.domain.hikes.core.HikeStatus
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.events.HikerWaitlisted
import ca.uottawa.car_hms.domain.registrations.events.RegistrationConfirmed
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SignUpForHikeSteps {
    private val inactiveHikerId = "randonneur-inactif"
    private val beginnerHikerId = "randonneur-debutant"
    private val difficultHikeId = "randonnee-difficile"

    private fun signUp() {
        W.lastId = W.signUpForHike.execute(SignUpForHikeRequest(W.hikerId, W.hikeId))
        W.actionExecuted = true
    }

    @Given("an authenticated hiker has active membership")
    fun anAuthenticatedHikerHasActiveMembership() {
        assertTrue(W.hikerFacade.hasActiveMembership(W.hikerId))
    }

    @Given("the hiker's skill level is eligible for an open hike")
    fun theHikerSSkillLevelIsEligibleForAnOpenHike() {
        assertEquals(HikeStatus.OPEN, W.hike().status)
        assertTrue(W.hikerFacade.canJoinHike(W.hikerId, W.hikeDetails().difficulty))
    }

    @Given("the hike has an available place")
    fun theHikeHasAnAvailablePlace() {
        assertTrue(W.hikeDetails().remainingPlaces > 0)
    }

    @When("the hiker signs up for the hike")
    fun theHikerSignsUpForTheHike() = signUp()

    @Then("the registration is confirmed")
    fun theRegistrationIsConfirmed() {
        val registrationId = assertNotNull(W.lastId)
        assertEquals(RegistrationStatus.CONFIRMED, W.registrationOf(W.hikerId).status)
        assertEquals(registrationId, W.events.emitted<RegistrationConfirmed>().single().registrationId)
        assertEquals(W.HIKE_CAPACITY - 1, W.hikeDetails().remainingPlaces)
    }

    @Then("a confirmation email is sent")
    fun aConfirmationEmailIsSent() {
        val email = W.emails.sentTo(W.emailOf(W.hikerId)).single()
        assertTrue(email.subject.contains("confirmée"))
    }

    @Given("the hiker is eligible for a full hike")
    fun theHikerIsEligibleForAFullHike() {
        W.fillHike()
        W.waitlist(W.OTHER_HIKER_ID)
        assertEquals(HikeStatus.FULL, W.hike().status)
        assertTrue(W.hikerFacade.canJoinHike(W.hikerId, W.hikeDetails().difficulty))
    }

    @Then("the registration is added to the end of the waitlist")
    fun theRegistrationIsAddedToTheEndOfTheWaitlist() {
        assertNotNull(W.lastId)
        assertEquals(RegistrationStatus.WAITLISTED, W.registrationOf(W.hikerId).status)
        val waitlistedHikerIds = W.registrations().filter { it.isWaitlisted() }.map { it.hikerId }
        assertEquals(listOf(W.OTHER_HIKER_ID, W.hikerId), waitlistedHikerIds)
        assertEquals(2, W.events.emitted<HikerWaitlisted>().last().position)
        assertEquals(HikeStatus.FULL, W.hike().status)
    }

    @Then("the hiker receives their waitlist position")
    fun theHikerReceivesTheirWaitlistPosition() {
        val email = W.emails.sentTo(W.emailOf(W.hikerId)).single()
        assertTrue(email.body.contains("liste d'attente : 2"))
    }

    @Given("a hiker has inactive membership or an insufficient skill level")
    fun aHikerHasInactiveMembershipOrAnInsufficientSkillLevel() {
        W.addHiker(inactiveHikerId, SkillLevel.ADVANCED, MembershipStatus.INACTIVE)
        W.addHiker(beginnerHikerId, SkillLevel.BEGINNER)
        W.addHike(difficultHikeId, "Crête King", W.today.plusDays(12), "Sentier King Mountain", DifficultyLevel.DIFFICULT)
    }

    @When("the hiker attempts to sign up for a hike")
    fun theHikerAttemptsToSignUpForAHike() {
        val inactiveMembership = W.signUpForHike.execute(SignUpForHikeRequest(inactiveHikerId, W.hikeId))
        val insufficientSkill = W.signUpForHike.execute(SignUpForHikeRequest(beginnerHikerId, difficultHikeId))
        W.lastId = inactiveMembership ?: insufficientSkill
        W.actionExecuted = true
        assertTrue(W.registrations().isEmpty())
        assertTrue(W.registrationRepository.findByHikeId(difficultHikeId).isEmpty())
    }

    @When("a hiker attempts to sign up for the hike")
    fun aHikerAttemptsToSignUpForTheHike() {
        signUp()
        assertTrue(W.registrations().isEmpty())
    }
}
