package ca.uottawa.car_hms.application.usecases.implementation

import ca.uottawa.car_hms.application.dtos.queries.CloseHikeRequest
import ca.uottawa.car_hms.application.usecases.CloseHike
import ca.uottawa.car_hms.domain.hikes.facade.HikeFacade
import java.time.Clock
import java.time.LocalDateTime

class CloseHikeImpl(
    private val hikeFacade: HikeFacade,
    private val clock: Clock
) : CloseHike {

    override fun execute(request: CloseHikeRequest): Boolean =
        hikeFacade.closeHike(request.hikeId, SYSTEM_ACTOR, LocalDateTime.now(clock))

    companion object {
        /** La fermeture est automatique : la transition est attribuée au système, pas à un utilisateur. */
        const val SYSTEM_ACTOR = "SYSTEM"
    }
}
