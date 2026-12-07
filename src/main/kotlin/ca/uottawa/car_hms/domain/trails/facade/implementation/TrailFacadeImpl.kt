package ca.uottawa.car_hms.domain.trails.facade.implementation

import ca.uottawa.car_hms.domain.trails.core.TrailInfo
import ca.uottawa.car_hms.domain.trails.facade.TrailFacade
import ca.uottawa.car_hms.domain.trails.repositories.TrailRepository
import java.time.LocalDate

class TrailFacadeImpl(private val trailRepository: TrailRepository) : TrailFacade {

    override fun getTrail(trailId: String): TrailInfo? =
        trailRepository.findById(trailId)?.let { TrailInfo(it.id, it.name, it.difficulty, it.startingPoint) }

    override fun isHikeAllowed(trailId: String, date: LocalDate): Boolean =
        trailRepository.findById(trailId)?.allowsHikeOn(date) ?: false
}
