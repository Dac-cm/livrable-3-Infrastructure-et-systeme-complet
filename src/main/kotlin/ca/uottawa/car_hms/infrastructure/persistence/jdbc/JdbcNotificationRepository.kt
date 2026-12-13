
package ca.uottawa.car_hms.infrastructure.persistence.jdbc

import ca.uottawa.car_hms.domain.notifications.core.Notification
import ca.uottawa.car_hms.domain.notifications.repositories.NotificationRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class JdbcNotificationRepository(
    private val jdbcTemplate: JdbcTemplate
) : NotificationRepository {

    override fun findPending(): List<Notification> {
        return jdbcTemplate.query(
            """
            SELECT id, recipient_email, subject, body
            FROM notifications
            WHERE status = 'PENDING'
            ORDER BY created_at ASC
            """.trimIndent()
        ) { rs, _ ->
            Notification(
                id = rs.getString("id"),
                recipientEmail = rs.getString("recipient_email"),
                subject = rs.getString("subject"),
                body = rs.getString("body")
            )
        }
    }

    override fun findByRecipientEmail(email: String): List<Notification> {
        return jdbcTemplate.query(
            """
            SELECT id, recipient_email, subject, body
            FROM notifications
            WHERE LOWER(recipient_email) = LOWER(?)
            ORDER BY created_at DESC
            """.trimIndent(),
            { rs, _ ->
                Notification(
                    id = rs.getString("id"),
                    recipientEmail = rs.getString("recipient_email"),
                    subject = rs.getString("subject"),
                    body = rs.getString("body")
                )
            },
            email
        )
    }

    override fun save(notification: Notification): Notification {
        jdbcTemplate.update(
            """
            INSERT INTO notifications (
                id, recipient_email, subject, body, status
            )
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                recipient_email = EXCLUDED.recipient_email,
                subject = EXCLUDED.subject,
                body = EXCLUDED.body,
                status = EXCLUDED.status
            """.trimIndent(),
            notification.id,
            notification.recipientEmail,
            notification.subject,
            notification.body,
            notification.status.name
        )

        return notification
    }
}
