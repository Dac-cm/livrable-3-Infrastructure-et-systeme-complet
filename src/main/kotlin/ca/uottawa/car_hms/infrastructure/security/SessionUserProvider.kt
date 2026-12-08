package ca.uottawa.car_hms.infrastructure.security

import jakarta.servlet.http.HttpServletRequest
import org.springframework.stereotype.Component

data class SessionUser(
    val hikerId: String,
    val role: String
)

@Component
class SessionUserProvider {

    fun getCurrentUser(request: HttpServletRequest): SessionUser? {
        val session = request.getSession(false) ?: return null

        val hikerId = session.getAttribute("hikerId") as? String
            ?: return null

        val role = session.getAttribute("role") as? String
            ?: return null

        if (role != "HIKER" && role != "ADMIN") {
            return null
        }

        return SessionUser(
            hikerId = hikerId,
            role = role
        )
    }

    fun isAdministrator(request: HttpServletRequest): Boolean {
        return getCurrentUser(request)?.role == "ADMIN"
    }
}
