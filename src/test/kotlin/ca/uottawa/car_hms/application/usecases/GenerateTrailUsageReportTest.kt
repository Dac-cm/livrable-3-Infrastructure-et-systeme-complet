package ca.uottawa.car_hms.application.usecases

import ca.uottawa.car_hms.application.dtos.queries.GenerateTrailUsageReportRequest
import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.services.TrailUsageReportService
import ca.uottawa.car_hms.application.services.TrailUsageStatistics
import ca.uottawa.car_hms.application.usecases.implementation.GenerateTrailUsageReportImpl
import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.trails.core.TrailInfo
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDate

class GenerateTrailUsageReportTest {

    private val trailId = "trail-easy"
    private val startDate = LocalDate.parse("2026-01-01")
    private val endDate = LocalDate.parse("2026-12-31")

    private val trailInfo = TrailInfo(
        trailId = trailId,
        name = "Easy Trail",
        difficulty = DifficultyLevel.EASY,
        startingPoint = "Parking lot"
    )

    private class AuthorizationStub(
        private val isAdmin: Boolean
    ) : AuthorizationService {
        override fun isAdministrator(userId: String): Boolean = isAdmin
    }

    private class TrailFacadeStub(
        private val trail: TrailInfo?
    ) : TrailFacade {
        override fun getTrail(trailId: String): TrailInfo? = trail
        override fun isHikeAllowed(trailId: String, date: LocalDate): Boolean = true
    }

    private class ReportServiceStub : TrailUsageReportService {
        var receivedTrailId: String? = null
        var receivedStartDate: LocalDate? = null
        var receivedEndDate: LocalDate? = null

        override fun generate(
            trailId: String,
            startDate: LocalDate,
            endDate: LocalDate
        ): TrailUsageStatistics {
            receivedTrailId = trailId
            receivedStartDate = startDate
            receivedEndDate = endDate

            return TrailUsageStatistics(
                numberOfHikes = 12,
                numberOfParticipants = 38,
                numberOfCancelledHikes = 2
            )
        }
    }

    private fun request(
        start: LocalDate = startDate,
        end: LocalDate = endDate
    ) = GenerateTrailUsageReportRequest(
        administratorId = "admin-1",
        trailId = trailId,
        startDate = start,
        endDate = end
    )

    @Test
    fun `administrator receives trail usage statistics`() {
        val reportService = ReportServiceStub()
        val useCase = GenerateTrailUsageReportImpl(
            AuthorizationStub(true),
            TrailFacadeStub(trailInfo),
            reportService
        )

        val report = useCase.execute(request())

        assertNotNull(report)
        assertEquals(trailId, report!!.trailId)
        assertEquals("Easy Trail", report.trailName)
        assertEquals(startDate, report.startDate)
        assertEquals(endDate, report.endDate)
        assertEquals(12L, report.numberOfHikes)
        assertEquals(38L, report.numberOfParticipants)
        assertEquals(2L, report.numberOfCancelledHikes)

        assertEquals(trailId, reportService.receivedTrailId)
        assertEquals(startDate, reportService.receivedStartDate)
        assertEquals(endDate, reportService.receivedEndDate)
    }

    @Test
    fun `non administrator cannot generate report`() {
        val reportService = ReportServiceStub()
        val useCase = GenerateTrailUsageReportImpl(
            AuthorizationStub(false),
            TrailFacadeStub(trailInfo),
            reportService
        )

        val report = useCase.execute(request())

        assertNull(report)
        assertNull(reportService.receivedTrailId)
    }

    @Test
    fun `invalid date range is rejected`() {
        val reportService = ReportServiceStub()
        val useCase = GenerateTrailUsageReportImpl(
            AuthorizationStub(true),
            TrailFacadeStub(trailInfo),
            reportService
        )

        val report = useCase.execute(
            request(
                start = LocalDate.parse("2026-12-31"),
                end = LocalDate.parse("2026-01-01")
            )
        )

        assertNull(report)
        assertNull(reportService.receivedTrailId)
    }

    @Test
    fun `unknown trail is rejected`() {
        val reportService = ReportServiceStub()
        val useCase = GenerateTrailUsageReportImpl(
            AuthorizationStub(true),
            TrailFacadeStub(null),
            reportService
        )

        val report = useCase.execute(request())

        assertNull(report)
        assertNull(reportService.receivedTrailId)
    }
}
