package ca.uottawa.car_hms.application.usecases

import ca.uottawa.car_hms.application.dtos.responses.HikerNotification

interface GetHikerNotifications {
    fun execute(hikerId: String): List<HikerNotification>
}
