package ca.uottawa.car_hms.application.services

import java.time.LocalDate

enum class Precipitation { NONE, RAIN, SNOW }

data class WeatherForecast(val precipitation: Precipitation, val summary: String)

/** Service météorologique externe. */
interface WeatherService {
    /** @throws WeatherServiceUnavailableException si les prévisions ne peuvent pas être obtenues. */
    fun getForecast(location: String, date: LocalDate): WeatherForecast
}

class WeatherServiceUnavailableException(message: String = "Service météo indisponible") : RuntimeException(message)
