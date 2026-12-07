package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikers.core.InvitationCode
import ca.uottawa.car_hms.domain.hikers.events.HikerRegistered
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegisterHikerSteps {
    private val guardianName = "Marie Tremblay"
    private var existingName: String? = null
    private var existingPhone: String? = null

    private fun submit() {
        W.lastId = W.registerHiker.execute(W.registerHikerRequest)
        W.actionExecuted = true
    }

    @Given("a club member has a valid invitation code")
    fun aClubMemberHasAValidInvitationCode() {
        W.registerHikerRequest = W.registerHikerRequest.copy(invitationCode = W.VALID_INVITATION)
        assertTrue(W.invitationCodeRepository.findByCode(W.VALID_INVITATION)!!.isUsable())
    }

    @Given("the email address is not already associated with an account")
    fun theEmailAddressIsNotAlreadyAssociatedWithAnAccount() {
        assertNull(W.hikerRepository.findByEmail(W.registerHikerRequest.email))
    }

    @Given("the member accepts the liability waiver")
    fun theMemberAcceptsTheLiabilityWaiver() {
        W.registerHikerRequest = W.registerHikerRequest.copy(liabilityWaiverAccepted = true)
    }

    @When("the member submits valid required hiker details")
    fun theMemberSubmitsValidRequiredHikerDetails() = submit()

    @Then("the system creates an active hiker account")
    fun theSystemCreatesAnActiveHikerAccount() {
        val createdId = assertNotNull(W.lastId)
        assertTrue(W.hikerFacade.hasActiveMembership(createdId))
        assertEquals(W.hikerCountBefore + 1, W.hikerRepository.count())
        assertEquals(createdId, W.events.emitted<HikerRegistered>().single().hikerId)
    }

    @Then("the account has a unique email address")
    fun theAccountHasAUniqueEmailAddress() {
        assertEquals(1, W.hikerRepository.countByEmail(W.registerHikerRequest.email))
        // Un second enregistrement avec la même adresse est refusé, même avec un autre code valide.
        W.invitationCodeRepository.save(InvitationCode("INVITATION-2"))
        assertNull(W.registerHiker.execute(W.registerHikerRequest.copy(invitationCode = "INVITATION-2")))
        assertEquals(1, W.hikerRepository.countByEmail(W.registerHikerRequest.email))
    }

    @Given("a club member has an invalid invitation code")
    fun aClubMemberHasAnInvalidInvitationCode() {
        W.registerHikerRequest = W.registerHikerRequest.copy(invitationCode = W.INVALID_INVITATION)
    }

    @When("the member submits the registration form")
    fun theMemberSubmitsTheRegistrationForm() = submit()

    @Then("the system rejects the registration")
    fun theSystemRejectsTheRegistration() {
        assertTrue(W.actionExecuted)
        assertNull(W.lastId)
    }

    @Then("no hiker account is created")
    fun noHikerAccountIsCreated() {
        assertEquals(W.hikerCountBefore, W.hikerRepository.count())
        assertNull(W.hikerRepository.findByEmail(W.registerHikerRequest.email))
        assertTrue(W.events.emitted<HikerRegistered>().isEmpty())
    }

    @Given("an account already uses the submitted email address")
    fun anAccountAlreadyUsesTheSubmittedEmailAddress() {
        val existing = W.hiker(W.HIKER_ID)
        existingName = existing.name.fullName()
        existingPhone = existing.phone
        W.registerHikerRequest = W.registerHikerRequest.copy(email = existing.email.value)
    }

    @When("a club member submits the registration form")
    fun aClubMemberSubmitsTheRegistrationForm() = submit()

    @Then("the existing account remains unchanged")
    fun theExistingAccountRemainsUnchanged() {
        val existing = W.hiker(W.HIKER_ID)
        assertEquals(existingName, existing.name.fullName())
        assertEquals(existingPhone, existing.phone)
        assertEquals(W.hikerCountBefore, W.hikerRepository.count())
        assertEquals(1, W.hikerRepository.countByEmail(existing.email.value))
    }

    @Given("a club member is under 18 years old")
    fun aClubMemberIsUnder18YearsOld() {
        W.registerHikerRequest = W.registerHikerRequest.copy(dateOfBirth = W.today.minusYears(16))
        // Sans l'acceptation du tuteur légal, l'enregistrement d'un mineur est refusé.
        assertNull(W.registerHiker.execute(W.registerHikerRequest))
    }

    @Given("the member has a valid invitation code")
    fun theMemberHasAValidInvitationCode() {
        assertTrue(W.invitationCodeRepository.findByCode(W.registerHikerRequest.invitationCode)!!.isUsable())
    }

    @When("the member submits valid details and guardian acceptance")
    fun theMemberSubmitsValidDetailsAndGuardianAcceptance() {
        W.registerHikerRequest = W.registerHikerRequest.copy(guardianAcceptance = true, guardianName = guardianName)
        submit()
    }

    @Then("the system records the guardian's name")
    fun theSystemRecordsTheGuardianSName() {
        assertEquals(guardianName, W.hiker(W.lastId!!).waiver.guardianName)
    }
}
