package ca.uottawa.car_hms.domain.hikers.repositories

import ca.uottawa.car_hms.domain.hikers.core.Hiker

interface HikerRepository {
    fun findById(id: String): Hiker?
    fun findByEmail(email: String): Hiker?
    fun save(hiker: Hiker): Hiker
}
