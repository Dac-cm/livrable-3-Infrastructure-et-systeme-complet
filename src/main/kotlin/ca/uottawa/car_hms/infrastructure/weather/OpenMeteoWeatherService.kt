package ca.uottawa.car_hms.infrastructure.weather

import ca.uottawa.car_hms.application.services.Precipitation
import ca.uottawa.car_hms.application.services.WeatherForecast
import ca.uottawa.car_hms.application.services.WeatherService
import ca.uottawa.car_hms.application.services.WeatherServiceUnavailableException
import org.springframework.stereotype.Service
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.client.RestClient
import tools.jackson.databind.ObjectMapper
import java.time.LocalDate

@Service
class OpenMeteoWeatherService(
    @Value("\${app.weather.geocoding-host:geocoding-api.open-meteo.com}")
    private val geocodingHost: String,
    @Value("\${app.weather.forecast-host:api.open-meteo.com}")
    private val forecastHost: String
) : WeatherService {

    private val restClient = RestClient.create()
    private val objectMapper = ObjectMapper()

    override fun getForecast(
        location: String,
        date: LocalDate
    ): WeatherForecast {
        if (location.isBlank()) {
            throw WeatherServiceUnavailableException("Emplacement météo manquant")
        }

        try {
            val coordinates = findCoordinates(location)
            val forecast = retrieveForecast(
                coordinates.first,
                coordinates.second,
                date
            )

            val daily = forecast.path("daily")
            val precipitation = daily
                .path("precipitation_sum")
                .path(0)
                .asDouble(Double.NaN)

            val snowfall = daily
                .path("snowfall_sum")
                .path(0)
                .asDouble(Double.NaN)

            if (precipitation.isNaN() || snowfall.isNaN()) {
                throw WeatherServiceUnavailableException(
                    "Prévisions de précipitations indisponibles"
                )
            }

            return when {
                snowfall > 0.1 -> WeatherForecast(
                    Precipitation.SNOW,
                    "Chutes de neige prévues : $snowfall mm"
                )

                precipitation > 0.1 -> WeatherForecast(
                    Precipitation.RAIN,
                    "Précipitations prévues : $precipitation mm"
                )

                else -> WeatherForecast(
                    Precipitation.NONE,
                    "Aucune précipitation importante prévue"
                )
            }
        } catch (exception: WeatherServiceUnavailableException) {
            throw exception
        } catch (exception: Exception) {
            throw WeatherServiceUnavailableException(
                "Impossible de récupérer les prévisions météo : ${exception.message}"
            )
        }
    }

    private fun findCoordinates(location: String): Pair<Double, Double> {
        val response = restClient.get()
            .uri { builder ->
                builder
                    .scheme("https")
                    .host(geocodingHost)
                    .path("/v1/search")
                    .queryParam("name", location)
                    .queryParam("count", 1)
                    .queryParam("language", "en")
                    .queryParam("format", "json")
                    .build()
            }
            .retrieve()
            .body(String::class.java)
            ?: throw WeatherServiceUnavailableException(
                "Réponse de géolocalisation vide"
            )

        val results = objectMapper.readTree(response).path("results")

        if (!results.isArray || results.isEmpty) {
            throw WeatherServiceUnavailableException(
                "Emplacement introuvable : $location"
            )
        }

        val result = results.path(0)
        val latitude = result.path("latitude").asDouble(Double.NaN)
        val longitude = result.path("longitude").asDouble(Double.NaN)

        if (latitude.isNaN() || longitude.isNaN()) {
            throw WeatherServiceUnavailableException(
                "Coordonnées indisponibles pour : $location"
            )
        }

        return Pair(latitude, longitude)
    }

    private fun retrieveForecast(
        latitude: Double,
        longitude: Double,
        date: LocalDate
    ) = restClient.get()
        .uri { builder ->
            builder
                .scheme("https")
                .host(forecastHost)
                .path("/v1/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("daily", "precipitation_sum,snowfall_sum")
                .queryParam("start_date", date)
                .queryParam("end_date", date)
                .queryParam("timezone", "auto")
                .build()
        }
        .retrieve()
        .body(String::class.java)
        ?.let { objectMapper.readTree(it) }
        ?: throw WeatherServiceUnavailableException(
            "Réponse météo vide"
        )
}
