package ca.uottawa.car_hms.application.services

/**
 * Vérifie les identifiants d'un randonneur.
 * L'implémentation concrète appartient à l'infrastructure.
 */
interface HikerCredentialService {
    fun authenticate(email: String, password: String): String?
}
