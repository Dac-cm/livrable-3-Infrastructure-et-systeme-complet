package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.UpdateHikerRequest
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.hikers.core.MembershipStatus
import ca.uottawa.car_hms.domain.hikers.core.OrganizerCertification
import ca.uottawa.car_hms.domain.hikers.core.OrganizerLevel
import ca.uottawa.car_hms.domain.hikers.events.HikerPersonalInformationUpdated
import ca.uottawa.car_hms.domain.hikers.events.MembershipStatusChanged
import ca.uottawa.car_hms.domain.hikers.events.OrganizerCertificationRecorded
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateHikerSteps {
    private val newPhone = "613-555-0199"
    private val newAddress = "75 avenue Laurier Est, Ottawa"
    private val certification = OrganizerCertification(
        "CERT-2026-042", LocalDate.of(2026, 1, 15), LocalDate.of(2028, 1, 15), OrganizerLevel.LEVEL_2
    )
    private var phoneBefore: String? = null

    @Given("a registered hiker is authenticated")
    fun aRegisteredHikerIsAuthenticated() {
        W.actorId = W.HIKER_ID
        assertTrue(W.hikerFacade.exists(W.HIKER_ID))
    }

    @When("the hiker submits valid updated personal information")
    fun theHikerSubmitsValidUpdatedPersonalInformation() {
        W.lastSuccess = W.updateHiker.execute(
            UpdateHikerRequest(actorId = W.actorId, hikerId = W.HIKER_ID, phone = newPhone, address = newAddress)
        )
    }

    @Then("the system saves the updated information")
    fun theSystemSavesTheUpdatedInformation() {
        assertEquals(true, W.lastSuccess)
        assertEquals(newPhone, W.hiker(W.HIKER_ID).phone)
        assertEquals(newAddress, W.hiker(W.HIKER_ID).address)
        assertEquals(W.HIKER_ID, W.events.emitted<HikerPersonalInformationUpdated>().single().hikerId)
    }

    @Given("an administrator is authenticated")
    fun anAdministratorIsAuthenticated() {
        W.actorId = W.ADMIN_ID
        assertTrue(W.authorization.isAdministrator(W.ADMIN_ID))
    }

    @Given("the hiker exists")
    fun theHikerExists() {
        assertTrue(W.hikerFacade.exists(W.HIKER_ID))
    }

    @When("the administrator changes the hiker's membership status")
    fun theAdministratorChangesTheHikerSMembershipStatus() {
        W.lastSuccess = W.updateHiker.execute(
            UpdateHikerRequest(actorId = W.actorId, hikerId = W.HIKER_ID, membershipStatus = "INACTIVE")
        )
    }

    @Then("the system saves the new membership status")
    fun theSystemSavesTheNewMembershipStatus() {
        assertEquals(true, W.lastSuccess)
        assertEquals(MembershipStatus.INACTIVE, W.hiker(W.HIKER_ID).membershipStatus)
        assertEquals("INACTIVE", W.events.emitted<MembershipStatusChanged>().single().newStatus)
    }

    @When("the administrator records valid certification details and organizer level")
    fun theAdministratorRecordsValidCertificationDetailsAndOrganizerLevel() {
        W.lastSuccess = W.updateHiker.execute(
            UpdateHikerRequest(
                actorId = W.actorId,
                hikerId = W.HIKER_ID,
                organizerCertificationNumber = certification.number,
                organizerCertificationIssueDate = certification.issueDate,
                organizerCertificationExpiryDate = certification.expiryDate,
                organizerLevel = certification.level.name
            )
        )
    }

    @Then("the system saves the certification number, issue date, expiry date, and level")
    fun theSystemSavesTheCertificationNumberIssueDateExpiryDateAndLevel() {
        assertEquals(true, W.lastSuccess)
        assertEquals(certification, W.hiker(W.HIKER_ID).certification)
        assertEquals(certification.number, W.events.emitted<OrganizerCertificationRecorded>().single().certificationNumber)
    }

    @Given("a user is authenticated without permission to modify the requested fields")
    fun aUserIsAuthenticatedWithoutPermissionToModifyTheRequestedFields() {
        W.actorId = W.OTHER_HIKER_ID
        assertFalse(W.authorization.isAdministrator(W.actorId))
        phoneBefore = W.hiker(W.HIKER_ID).phone
    }

    @When("the user submits an unauthorized update")
    fun theUserSubmitsAnUnauthorizedUpdate() {
        // Un randonneur ne modifie ni le profil d'un autre, ni son propre statut d'adhésion ou sa certification.
        val otherProfile = W.updateHiker.execute(
            UpdateHikerRequest(actorId = W.actorId, hikerId = W.HIKER_ID, phone = newPhone)
        )
        val ownMembership = W.updateHiker.execute(
            UpdateHikerRequest(actorId = W.HIKER_ID, hikerId = W.HIKER_ID, membershipStatus = "INACTIVE")
        )
        val ownCertification = W.updateHiker.execute(
            UpdateHikerRequest(
                actorId = W.HIKER_ID,
                hikerId = W.HIKER_ID,
                organizerCertificationNumber = certification.number,
                organizerCertificationIssueDate = certification.issueDate,
                organizerCertificationExpiryDate = certification.expiryDate,
                organizerLevel = certification.level.name
            )
        )
        W.lastSuccess = otherProfile || ownMembership || ownCertification
    }

    @Then("the system rejects the update")
    fun theSystemRejectsTheUpdate() {
        assertEquals(false, W.lastSuccess)
    }

    @Then("the hiker's information remains unchanged")
    fun theHikerSInformationRemainsUnchanged() {
        val hiker = W.hiker(W.HIKER_ID)
        assertEquals(phoneBefore, hiker.phone)
        assertEquals(MembershipStatus.ACTIVE, hiker.membershipStatus)
        assertNull(hiker.certification)
        assertTrue(W.events.events.isEmpty())
    }
}
