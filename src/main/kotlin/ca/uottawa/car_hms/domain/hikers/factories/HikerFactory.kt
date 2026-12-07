package ca.uottawa.car_hms.domain.hikers.factories

import ca.uottawa.car_hms.domain.hikers.core.Hiker
import ca.uottawa.car_hms.domain.hikers.core.HikerRegistrationData

interface HikerFactory {
    /** Crée un randonneur avec un identifiant unique et une adhésion active. Les données sont déjà validées. */
    fun createHiker(data: HikerRegistrationData): Hiker
}
