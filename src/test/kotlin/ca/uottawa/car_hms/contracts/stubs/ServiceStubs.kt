package ca.uottawa.car_hms.contracts.stubs

import ca.uottawa.car_hms.application.services.AuthorizationService
import ca.uottawa.car_hms.application.services.DomainEventEmitter
import ca.uottawa.car_hms.application.services.EmailService
import ca.uottawa.car_hms.application.services.EmailServiceUnavailableException
import ca.uottawa.car_hms.application.services.Precipitation
import ca.uottawa.car_hms.application.services.WeatherForecast
import ca.uottawa.car_hms.application.services.WeatherService
import ca.uottawa.car_hms.application.services.WeatherServiceUnavailableException
import ca.uottawa.car_hms.domain.common.DomainEvent
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Garde les événements émis pour que les étapes Then puissent les vérifier. */
class DomainEventEmitterStub : DomainEventEmitter {
    val events = mutableListOf<DomainEvent>()

    override fun emit(event: DomainEvent) {
        events.add(event)
    }

    inline fun <reified E : DomainEvent> emitted(): List<E> = events.filterIsInstance<E>()
}

data class SentEmail(val recipientEmail: String, val subject: String, val body: String)

/** Enregistre les courriels livrés ; peut simuler une panne du service. */
class EmailServiceStub : EmailService {
    var available = true
    val sent = mutableListOf<SentEmail>()

    override fun send(recipientEmail: String, subject: String, body: String) {
        if (!available) throw EmailServiceUnavailableException()
        sent.add(SentEmail(recipientEmail, subject, body))
    }

    fun sentTo(recipientEmail: String): List<SentEmail> = sent.filter { it.recipientEmail == recipientEmail }
}

class WeatherServiceStub : WeatherService {
    var available = true
    var forecast = WeatherForecast(Precipitation.NONE, "Ciel dégagé.")

    override fun getForecast(location: String, date: LocalDate): WeatherForecast {
        if (!available) throw WeatherServiceUnavailableException()
        return forecast
    }
}

class AuthorizationServiceStub : AuthorizationService {
    val administratorIds = mutableSetOf<String>()

    override fun isAdministrator(userId: String): Boolean = userId in administratorIds
}

/** Horloge contrôlée par les tests. */
class TestClock(var current: LocalDateTime) : Clock() {
    private val zone: ZoneId = ZoneId.of("America/Toronto")

    override fun getZone(): ZoneId = zone
    override fun withZone(zone: ZoneId): Clock = this
    override fun instant(): Instant = current.atZone(zone).toInstant()
}
