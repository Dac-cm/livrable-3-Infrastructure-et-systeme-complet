package ca.uottawa.car_hms.infrastructure.email

import ca.uottawa.car_hms.application.services.EmailService
import ca.uottawa.car_hms.application.services.EmailServiceUnavailableException
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

@Service
class SmtpEmailService(
    private val mailSender: JavaMailSender?,
    @Value("\${app.mail.from:}") private val fromAddress: String
) : EmailService {

    override fun send(recipientEmail: String, subject: String, body: String) {
        val sender = mailSender
            ?: throw EmailServiceUnavailableException("SMTP n'est pas configuré")

        if (fromAddress.isBlank()) {
            throw EmailServiceUnavailableException("Adresse d'expédition SMTP non configurée")
        }

        try {
            val message = SimpleMailMessage().apply {
                from = fromAddress
                setTo(recipientEmail)
                setSubject(subject)
                setText(body)
            }

            sender.send(message)
        } catch (exception: Exception) {
            throw EmailServiceUnavailableException(
                "Échec de livraison du courriel : ${exception.message}"
            )
        }
    }
}