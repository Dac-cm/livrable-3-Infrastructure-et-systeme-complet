package ca.uottawa.car_hms.domain.hikes.repositories

import ca.uottawa.car_hms.domain.hikes.core.Hike

interface HikeRepository {
    fun findById(id: String): Hike?
    fun findAll(): List<Hike>
    fun save(hike: Hike): Hike
}
