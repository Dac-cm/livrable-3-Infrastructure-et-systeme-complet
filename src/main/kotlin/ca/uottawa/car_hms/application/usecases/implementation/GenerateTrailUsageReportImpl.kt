package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.GenerateTrailUsageReportRequest
import ca.uottawa.car_hms.application.dtos.responses.TrailUsageReport
import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.services.TrailUsageReportService
import ca.uottawa.car_hms.application.usecases.GenerateTrailUsageReport
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade

class GenerateTrailUsageReportImpl(
    private val authorizationService: AuthorizationService,
    private val trailFacade: TrailFacade,
    private val reportService: TrailUsageReportService
) : GenerateTrailUsageReport {

    override fun execute(
        request: GenerateTrailUsageReportRequest
    ): TrailUsageReport? {
        if (request.startDate.isAfter(request.endDate)) return null

        if (!authorizationService.isAdministrator(request.administratorId)) {
            return null
        }

        val trail = trailFacade.getTrail(request.trailId) ?: return null

        val statistics = reportService.generate(
            request.trailId,
            request.startDate,
            request.endDate
        )

        return TrailUsageReport(
            trailId = trail.trailId,
            trailName = trail.name,
            startDate = request.startDate,
            endDate = request.endDate,
            numberOfHikes = statistics.numberOfHikes,
            numberOfParticipants = statistics.numberOfParticipants,
            numberOfCancelledHikes = statistics.numberOfCancelledHikes
        )
    }
}
