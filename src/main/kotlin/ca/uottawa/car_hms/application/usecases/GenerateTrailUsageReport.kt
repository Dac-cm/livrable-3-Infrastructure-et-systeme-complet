package ca.uottawa.car_hms.application.usecases

import ca.uottawa.car_hms.application.dtos.queries.GenerateTrailUsageReportRequest
import ca.uottawa.car_hms.application.dtos.responses.TrailUsageReport

interface GenerateTrailUsageReport {
    fun execute(request: GenerateTrailUsageReportRequest): TrailUsageReport?
}
