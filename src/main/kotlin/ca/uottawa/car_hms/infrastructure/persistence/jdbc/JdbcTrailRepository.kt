
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.trails.core.OpenSeason
import ca.uottawa.car_hms.domain.trails.core.Trail
import ca.uottawa.car_hms.domain.trails.repositories.TrailRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.MonthDay

@Repository
class JdbcTrailRepository(
    private val jdbcTemplate: JdbcTemplate
) : TrailRepository {

    override fun findById(id: String): Trail? {
        return try {
            jdbcTemplate.query(
                "SELECT * FROM trails WHERE id = ?",
                trailRowMapper,
                id
            ).firstOrNull()
        } catch (exception: Exception) {
            throw ca.uottawa.car_hms.domain.trails.core.TrailDataUnavailableException(
                "Unable to retrieve trail data: ${exception.message}"
            )
        }
    }

    private val trailRowMapper = RowMapper<Trail> { rs: ResultSet, _ ->
        Trail(
            id = rs.getString("id"),
            name = rs.getString("name"),
            difficulty = DifficultyLevel.valueOf(
                rs.getString("difficulty")
            ),
            hikingPermitted = rs.getBoolean("hiking_permitted"),
            openSeason = OpenSeason(
                start = MonthDay.parse(
                    "--${rs.getString("open_season_start")}"
                ),
                end = MonthDay.parse(
                    "--${rs.getString("open_season_end")}"
                )
            ),
            startingPoint = rs.getString("starting_point"),
            surface = rs.getString("surface"),
            parkingAvailable = rs.getBoolean("parking_available")
        )
    }
}
