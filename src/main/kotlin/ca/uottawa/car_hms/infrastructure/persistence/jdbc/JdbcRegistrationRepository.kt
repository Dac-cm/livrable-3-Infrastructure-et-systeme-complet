
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.registrations.core.Registration
import ca.uottawa.car_hms.domain.registrations.core.RegistrationStatus
import ca.uottawa.car_hms.domain.registrations.repositories.RegistrationRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.LocalDateTime

@Repository
class JdbcRegistrationRepository(
    private val jdbcTemplate: JdbcTemplate
) : RegistrationRepository {

    override fun findByHikeId(hikeId: String): List<Registration> {
        return jdbcTemplate.query(
            """
            SELECT id, hike_id, hiker_id, status, requested_at
            FROM registrations
            WHERE hike_id = ?
            ORDER BY requested_at ASC, id ASC
            """.trimIndent(),
            registrationRowMapper,
            hikeId
        )
    }

    override fun save(registration: Registration): Registration {
        jdbcTemplate.update(
            """
            INSERT INTO registrations (
                id, hike_id, hiker_id, status, requested_at
            )
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                status = EXCLUDED.status,
                requested_at = EXCLUDED.requested_at
            """.trimIndent(),
            registration.id,
            registration.hikeId,
            registration.hikerId,
            registration.status.name,
            registration.requestedAt
        )

        return registration
    }

    private val registrationRowMapper = RowMapper<Registration> {
            rs: ResultSet, _ ->

        Registration(
            id = rs.getString("id"),
            hikeId = rs.getString("hike_id"),
            hikerId = rs.getString("hiker_id"),
            status = RegistrationStatus.valueOf(
                rs.getString("status")
            ),
            requestedAt = rs.getObject(
                "requested_at",
                LocalDateTime::class.java
            )
        )
    }
}

