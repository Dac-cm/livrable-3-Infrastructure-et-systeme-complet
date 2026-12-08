
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.common.DifficultyLevel
import ca.uottawa.car_hms.domain.hikes.core.*
import ca.uottawa.car_hms.domain.hikes.repositories.HikeRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.sql.ResultSet
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Repository
class JdbcHikeRepository(
    private val jdbcTemplate: JdbcTemplate
) : HikeRepository {

    override fun findById(id: String): Hike? {
        val hike = jdbcTemplate.query(
            "SELECT * FROM hikes WHERE id = ?",
            hikeRowMapper,
            id
        ).firstOrNull() ?: return null

        return reconstituteHike(hike)
    }

    override fun findAll(): List<Hike> {
        return jdbcTemplate.query(
            "SELECT * FROM hikes ORDER BY hike_date, start_time",
            hikeRowMapper
        ).map { reconstituteHike(it) }
    }

    @Transactional
    override fun save(hike: Hike): Hike {
        val createdAt = hike.statusHistory.firstOrNull()?.at
            ?: LocalDateTime.now()

        val sql = """
            INSERT INTO hikes (
                id, title, description,
                trail_id, trail_name, trail_difficulty,
                trail_starting_point,
                organizer_id,
                hike_date, start_time, duration_minutes,
                registration_deadline,
                capacity_total, capacity_taken,
                status, cancellation_reason, created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                title = EXCLUDED.title,
                description = EXCLUDED.description,
                trail_id = EXCLUDED.trail_id,
                trail_name = EXCLUDED.trail_name,
                trail_difficulty = EXCLUDED.trail_difficulty,
                trail_starting_point = EXCLUDED.trail_starting_point,
                organizer_id = EXCLUDED.organizer_id,
                hike_date = EXCLUDED.hike_date,
                start_time = EXCLUDED.start_time,
                duration_minutes = EXCLUDED.duration_minutes,
                registration_deadline = EXCLUDED.registration_deadline,
                capacity_total = EXCLUDED.capacity_total,
                capacity_taken = EXCLUDED.capacity_taken,
                status = EXCLUDED.status,
                cancellation_reason = EXCLUDED.cancellation_reason
        """.trimIndent()

        jdbcTemplate.update(
            sql,
            hike.id,
            hike.title,
            hike.description,
            hike.trail.trailId,
            hike.trail.name,
            hike.trail.difficulty.name,
            hike.trail.startingPoint,
            hike.organizerId,
            hike.schedule.date,
            hike.schedule.startTime,
            hike.schedule.durationMinutes,
            hike.registrationDeadline,
            hike.capacity.total,
            hike.capacity.taken,
            hike.status.name,
            hike.cancellationReason,
            createdAt
        )

        // Replace the stored history with the aggregate's current history.
        jdbcTemplate.update(
            "DELETE FROM hike_status_history WHERE hike_id = ?",
            hike.id
        )

        val historySql = """
            INSERT INTO hike_status_history (
                hike_id, previous_status, new_status,
                changed_by, changed_at
            )
            VALUES (?, ?, ?, ?, ?)
        """.trimIndent()

        hike.statusHistory.forEach { transition ->
            jdbcTemplate.update(
                historySql,
                hike.id,
                transition.from?.name,
                transition.to.name,
                transition.changedBy,
                transition.at
            )
        }

        return hike
    }

    private fun reconstituteHike(row: HikeRow): Hike {
        val history = jdbcTemplate.query(
            """
            SELECT previous_status, new_status, changed_by, changed_at
            FROM hike_status_history
            WHERE hike_id = ?
            ORDER BY id
            """.trimIndent(),
            { rs, _ ->
                StatusTransition(
                    from = rs.getString("previous_status")?.let {
                        HikeStatus.valueOf(it)
                    },
                    to = HikeStatus.valueOf(rs.getString("new_status")),
                    changedBy = rs.getString("changed_by"),
                    at = rs.getObject(
                        "changed_at",
                        LocalDateTime::class.java
                    )
                )
            },
            row.id
        )

        return Hike.reconstitute(
            id = row.id,
            title = row.title,
            description = row.description,
            trail = TrailSnapshot(
                trailId = row.trailId,
                name = row.trailName,
                difficulty = DifficultyLevel.valueOf(row.trailDifficulty),
                startingPoint = row.trailStartingPoint
            ),
            organizerId = row.organizerId,
            schedule = HikeSchedule(
                date = row.hikeDate,
                startTime = row.startTime,
                durationMinutes = row.durationMinutes
            ),
            registrationDeadline = row.registrationDeadline,
            capacity = Capacity(
                total = row.capacityTotal,
                taken = row.capacityTaken
            ),
            createdAt = row.createdAt,
            status = row.status,
            cancellationReason = row.cancellationReason,
            statusHistory = history
        )
    }

    private data class HikeRow(
        val id: String,
        val title: String,
        val description: String,
        val trailId: String,
        val trailName: String,
        val trailDifficulty: String,
        val trailStartingPoint: String,
        val organizerId: String,
        val hikeDate: LocalDate,
        val startTime: LocalTime,
        val durationMinutes: Int,
        val registrationDeadline: LocalDateTime,
        val capacityTotal: Int,
        val capacityTaken: Int,
        val status: HikeStatus,
        val cancellationReason: String?,
        val createdAt: LocalDateTime
    )

    private val hikeRowMapper = RowMapper<HikeRow> { rs: ResultSet, _ ->
        HikeRow(
            id = rs.getString("id"),
            title = rs.getString("title"),
            description = rs.getString("description"),
            trailId = rs.getString("trail_id"),
            trailName = rs.getString("trail_name"),
            trailDifficulty = rs.getString("trail_difficulty"),
            trailStartingPoint = rs.getString("trail_starting_point"),
            organizerId = rs.getString("organizer_id"),
            hikeDate = rs.getObject("hike_date", LocalDate::class.java),
            startTime = rs.getObject("start_time", LocalTime::class.java),
            durationMinutes = rs.getInt("duration_minutes"),
            registrationDeadline = rs.getObject(
                "registration_deadline",
                LocalDateTime::class.java
            ),
            capacityTotal = rs.getInt("capacity_total"),
            capacityTaken = rs.getInt("capacity_taken"),
            status = HikeStatus.valueOf(rs.getString("status")),
            cancellationReason = rs.getString("cancellation_reason"),
            createdAt = rs.getObject("created_at", LocalDateTime::class.java)
        )
    }
}
