package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.application.services.TrailUsageReportService
import ca.uottawa.car_hms.application.services.TrailUsageStatistics
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class JdbcTrailUsageReportService(
    private val jdbcTemplate: JdbcTemplate
) : TrailUsageReportService {

    override fun generate(
        trailId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): TrailUsageStatistics {
        return jdbcTemplate.queryForObject(
            """
            SELECT
                COUNT(DISTINCT h.id) AS number_of_hikes,
                COUNT(r.id) FILTER (
                    WHERE r.status = 'CONFIRMED'
                      AND h.status <> 'CANCELLED'
                ) AS number_of_participants,
                COUNT(DISTINCT h.id) FILTER (
                    WHERE h.status = 'CANCELLED'
                ) AS number_of_cancelled_hikes
            FROM hikes h
            LEFT JOIN registrations r ON r.hike_id = h.id
            WHERE h.trail_id = ?
              AND h.hike_date >= ?
              AND h.hike_date <= ?
            """.trimIndent(),
            { rs, _ ->
                TrailUsageStatistics(
                    numberOfHikes = rs.getLong("number_of_hikes"),
                    numberOfParticipants = rs.getLong("number_of_participants"),
                    numberOfCancelledHikes = rs.getLong("number_of_cancelled_hikes")
                )
            },
            trailId,
            startDate,
            endDate
        )
    }
}
