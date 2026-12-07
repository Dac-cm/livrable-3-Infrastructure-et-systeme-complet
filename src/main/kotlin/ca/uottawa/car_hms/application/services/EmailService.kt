package ca.uottawa.car_hms.application.services

/** Service de courriel, extérieur au domaine. L'implémentation réelle viendra au livrable 3. */
interface EmailService {
    /** @throws EmailServiceUnavailableException si le service ne peut pas livrer le courriel. */
    fun send(recipientEmail: String, subject: String, body: String)
}

class EmailServiceUnavailableException(message: String = "Service de courriel indisponible") : RuntimeException(message)
