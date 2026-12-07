package ca.uottawa.car_hms.contracts.steps

import ca.uottawa.car_hms.application.dtos.queries.BrowseHikesRequest
import ca.uottawa.car_hms.application.dtos.responses.HikeSummary
import ca.uottawa.car_hms.contracts.steps.TestWorld as W
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikers.core.SkillLevel
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrowseHikesSteps {
    private var byTrailName: List<HikeSummary> = emptyList()
    private var byDate: List<HikeSummary> = emptyList()
    private var byDifficulty: List<HikeSummary> = emptyList()

    @Given("open hikes exist in the system")
    fun openHikesExistInTheSystem() {
        W.addHike("randonnee-tardive", "Lac Pink en soirée", W.today.plusDays(20), "Sentier du Lac Pink", DifficultyLevel.EASY)
        W.addHike("randonnee-proche", "Crête King", W.today.plusDays(7), "Sentier King Mountain", DifficultyLevel.DIFFICULT)
        W.addHike("randonnee-annulee", "Sortie annulée", W.today.plusDays(8))
            .cancel(W.ORGANIZER_ID, "Sentier inondé", W.SETUP_TIME)
    }

    @When("a visitor browses hikes")
    fun aVisitorBrowsesHikes() {
        W.summaries = W.browseHikes.execute(BrowseHikesRequest())
    }

    @Then("the system displays open hikes sorted by date")
    fun theSystemDisplaysOpenHikesSortedByDate() {
        assertEquals(
            listOf("randonnee-proche", W.hikeId, "randonnee-tardive"),
            W.summaries.map { it.hikeId },
            "Seules les randonnées ouvertes sont affichées, de la plus proche à la plus lointaine"
        )
    }

    @Then("each hike shows its title, date, time, trail, organizer, and remaining capacity")
    fun eachHikeShowsItsTitleDateTimeTrailOrganizerAndRemainingCapacity() {
        assertTrue(W.summaries.isNotEmpty())
        W.summaries.forEach { summary ->
            val hike = W.hikeFacade.getHike(summary.hikeId)!!
            assertEquals(hike.title, summary.title)
            assertEquals(hike.date, summary.date)
            assertEquals(hike.startTime, summary.startTime)
            assertEquals(hike.trailName, summary.trailName)
            assertEquals(W.hikerFacade.getFullName(W.ORGANIZER_ID), summary.organizerName)
            assertEquals(W.HIKE_CAPACITY, summary.remainingPlaces)
            assertNull(summary.matchesSkillLevel, "Un visiteur ne voit pas d'indication de niveau")
        }
    }

    @When("a user searches by trail name, date, or difficulty")
    fun aUserSearchesByTrailNameDateOrDifficulty() {
        byTrailName = W.browseHikes.execute(BrowseHikesRequest(trailName = "lac pink"))
        byDate = W.browseHikes.execute(BrowseHikesRequest(date = W.today.plusDays(7)))
        byDifficulty = W.browseHikes.execute(BrowseHikesRequest(difficulty = "MODERATE"))
    }

    @Then("the system displays hikes matching the selected criteria")
    fun theSystemDisplaysHikesMatchingTheSelectedCriteria() {
        assertEquals(listOf("randonnee-tardive"), byTrailName.map { it.hikeId })
        assertEquals(listOf("randonnee-proche"), byDate.map { it.hikeId })
        assertEquals(listOf(W.hikeId), byDifficulty.map { it.hikeId })
    }

    @Given("a hiker is authenticated")
    fun aHikerIsAuthenticated() {
        W.addHiker("randonneur-debutant", SkillLevel.BEGINNER)
        W.hikerId = "randonneur-debutant"
        W.addHike("randonnee-difficile", "Crête King", W.today.plusDays(7), "Sentier King Mountain", DifficultyLevel.DIFFICULT)
    }

    @When("the hiker browses open hikes")
    fun theHikerBrowsesOpenHikes() {
        W.summaries = W.browseHikes.execute(BrowseHikesRequest(hikerId = W.hikerId))
    }

    @Then("the system indicates which hikes match the hiker's skill level")
    fun theSystemIndicatesWhichHikesMatchTheHikerSSkillLevel() {
        val suitability = W.summaries.associate { it.hikeId to it.matchesSkillLevel }
        assertEquals(2, suitability.size)
        assertNotNull(suitability[W.hikeId])
        assertTrue(suitability[W.hikeId]!!, "Une randonnée modérée convient à un débutant (un niveau au-dessus)")
        assertFalse(suitability["randonnee-difficile"]!!, "Une randonnée difficile ne convient pas à un débutant")
    }
}
