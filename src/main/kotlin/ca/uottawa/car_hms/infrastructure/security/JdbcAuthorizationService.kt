package ca.uottawa.car_hms.infrastructure.security

import ca.uottawa.car_hms.application.services.AuthorizationService
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service

@Service
class JdbcAuthorizationService(
    private val jdbcTemplate: JdbcTemplate
) : AuthorizationService {

    override fun isAdministrator(userId: String): Boolean {
        return jdbcTemplate.queryForObject(
            """
            SELECT EXISTS (
                SELECT 1
                FROM hiker_roles
                WHERE hiker_id = ?
                  AND role = 'ADMIN'
            )
            """.trimIndent(),
            Boolean::class.java,
            userId
        ) ?: false
    }
}