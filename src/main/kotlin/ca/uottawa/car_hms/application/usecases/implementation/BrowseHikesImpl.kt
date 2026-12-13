package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.BrowseHikesRequest
import ca.uottawa.car_hms.application.dtos.responses.HikeSummary
import ca.uottawa.car_hms.application.usecases.BrowseHikes
import ca.uottawa.car_hms.domain.hikers.facade.HikerFacade
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade

/** Requête : aucun changement d'état, donc aucun événement de domaine. */
class BrowseHikesImpl(
    private val hikeFacade: HikeFacade,
    private val hikerFacade: HikerFacade
) : BrowseHikes {

    override fun execute(request: BrowseHikesRequest): List<HikeSummary> {
        val hikerId = request.hikerId?.takeIf { hikerFacade.exists(it) }
        return hikeFacade.findOpenHikes()
            .filter { request.trailName == null || it.trailName.contains(request.trailName, ignoreCase = true) }
            .filter { request.date == null || it.date == request.date }
            .filter { request.difficulty == null || it.difficulty.name.equals(request.difficulty, ignoreCase = true) }
            .map { hike ->
                HikeSummary(
                    hikeId = hike.hikeId,
                    title = hike.title,
                    date = hike.date,
                    startTime = hike.startTime,
                    trailName = hike.trailName,
                    organizerName = hikerFacade.getFullName(hike.organizerId) ?: "",
                    organizerId = hike.organizerId,
                    remainingPlaces = hike.remainingPlaces,
                    matchesSkillLevel = hikerId?.let { hikerFacade.canJoinHike(it, hike.difficulty) }
                )
            }
    }
}
