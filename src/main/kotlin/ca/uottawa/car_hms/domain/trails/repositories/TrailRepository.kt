package ca.uottawa.car_hms.domain.trails.repositories

import ca.uottawa.car_hms.domain.trails.core.Trail

/** Dépôt des sentiers, alimenté par les données de la CCN. */
interface TrailRepository {
    /** @throws ca.uottawa.car_hms.domain.trails.core.TrailDataUnavailableException si les données sont indisponibles. */
    fun findById(id: String): Trail?
}
