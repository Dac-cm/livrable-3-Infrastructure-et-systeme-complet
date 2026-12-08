
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.hikers.core.InvitationCode
import ca.uottawa.car_hms.domain.hikers.repositories.InvitationCodeRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class JdbcInvitationCodeRepository(
    private val jdbcTemplate: JdbcTemplate
) : InvitationCodeRepository {

    override fun findByCode(code: String): InvitationCode? {
        return jdbcTemplate.query(
            "SELECT code, used FROM invitation_codes WHERE code = ?",
            { rs, _ ->
                InvitationCode(
                    code = rs.getString("code"),
                    used = rs.getBoolean("used")
                )
            },
            code.trim()
        ).firstOrNull()
    }

    override fun save(invitationCode: InvitationCode): InvitationCode {
        jdbcTemplate.update(
            """
            INSERT INTO invitation_codes (code, used)
            VALUES (?, ?)
            ON CONFLICT (code)
            DO UPDATE SET used = EXCLUDED.used
            """.trimIndent(),
            invitationCode.code,
            invitationCode.used
        )

        return invitationCode
    }
}
