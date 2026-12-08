
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.hikers.core.*
import ca.uottawa.car_hms.domain.hikers.repositories.HikerRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.LocalDate

@Repository
class JdbcHikerRepository(
    private val jdbcTemplate: JdbcTemplate
) : HikerRepository {

    override fun findById(id: String): Hiker? =
        jdbcTemplate.query(
            "SELECT * FROM hikers WHERE id = ?",
            hikerRowMapper,
            id
        ).firstOrNull()

    override fun findByEmail(email: String): Hiker? =
        jdbcTemplate.query(
            "SELECT * FROM hikers WHERE LOWER(email) = LOWER(?)",
            hikerRowMapper,
            email.trim()
        ).firstOrNull()

    override fun save(hiker: Hiker): Hiker {
        val certification = hiker.certification

        val sql = """
            INSERT INTO hikers (
                id, email, password_hash,
                first_name, last_name, phone, address,
                date_of_birth,
                emergency_contact_name, emergency_contact_phone,
                skill_level, membership_status,
                waiver_accepted, guardian_name,
                certification_number, certification_issue_date,
                certification_expiry_date, certification_level
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                email = EXCLUDED.email,
                password_hash = EXCLUDED.password_hash,
                first_name = EXCLUDED.first_name,
                last_name = EXCLUDED.last_name,
                phone = EXCLUDED.phone,
                address = EXCLUDED.address,
                date_of_birth = EXCLUDED.date_of_birth,
                emergency_contact_name = EXCLUDED.emergency_contact_name,
                emergency_contact_phone = EXCLUDED.emergency_contact_phone,
                skill_level = EXCLUDED.skill_level,
                membership_status = EXCLUDED.membership_status,
                waiver_accepted = EXCLUDED.waiver_accepted,
                guardian_name = EXCLUDED.guardian_name,
                certification_number = EXCLUDED.certification_number,
                certification_issue_date = EXCLUDED.certification_issue_date,
                certification_expiry_date = EXCLUDED.certification_expiry_date,
                certification_level = EXCLUDED.certification_level
        """.trimIndent()

        jdbcTemplate.update(
            sql,
            hiker.id,
            hiker.email.value,
            hiker.password,
            hiker.name.firstName,
            hiker.name.lastName,
            hiker.phone,
            hiker.address,
            hiker.dateOfBirth,
            hiker.emergencyContact.name,
            hiker.emergencyContact.phone,
            hiker.skillLevel.name,
            hiker.membershipStatus.name,
            hiker.waiver.accepted,
            hiker.waiver.guardianName,
            certification?.number,
            certification?.issueDate,
            certification?.expiryDate,
            certification?.level?.name
            )

            // Ensure every saved hiker has the default role.
            // Existing ADMIN roles are preserved.
            jdbcTemplate.update(
                """
                INSERT INTO hiker_roles (hiker_id, role)
                VALUES (?, 'HIKER')
                ON CONFLICT DO NOTHING
                """.trimIndent(),
                hiker.id
            )
    
            return hiker
    }

    private val hikerRowMapper = RowMapper<Hiker> { rs: ResultSet, _ ->
        val certificationNumber = rs.getString("certification_number")

        val certification = if (certificationNumber == null) {
            null
        } else {
            OrganizerCertification(
                number = certificationNumber,
                issueDate = rs.getObject(
                    "certification_issue_date",
                    LocalDate::class.java
                ),
                expiryDate = rs.getObject(
                    "certification_expiry_date",
                    LocalDate::class.java
                ),
                level = OrganizerLevel.valueOf(
                    rs.getString("certification_level")
                )
            )
        }

        Hiker(
            id = rs.getString("id"),
            email = EmailAddress(rs.getString("email")),
            password = rs.getString("password_hash"),
            name = PersonName(
                rs.getString("first_name"),
                rs.getString("last_name")
            ),
            phone = rs.getString("phone"),
            address = rs.getString("address"),
            dateOfBirth = rs.getObject(
                "date_of_birth",
                LocalDate::class.java
            ),
            emergencyContact = EmergencyContact(
                rs.getString("emergency_contact_name"),
                rs.getString("emergency_contact_phone")
            ),
            skillLevel = SkillLevel.valueOf(rs.getString("skill_level")),
            membershipStatus = MembershipStatus.valueOf(
                rs.getString("membership_status")
            ),
            waiver = LiabilityWaiver(
                accepted = rs.getBoolean("waiver_accepted"),
                guardianName = rs.getString("guardian_name")
            ),
            certification = certification
        )
    }
}
