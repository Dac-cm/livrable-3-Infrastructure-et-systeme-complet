package ca.uottawa.car_hms.application.usecases

import ca.uottawa.car_hms.application.dtos.queries.BrowseHikesRequest
import ca.uottawa.car_hms.application.dtos.responses.HikeSummary

interface BrowseHikes {
    fun execute(request: BrowseHikesRequest): List<HikeSummary>
}
