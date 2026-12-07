package ca.uottawa.car_hms.application.services

/** Contrôle d'accès (sous-domaine générique d'authentification et d'autorisation). */
interface AuthorizationService {
    fun isAdministrator(userId: String): Boolean
}
