package ca.uottawa.car_hms.infrastructure.security

import ca.uottawa.car_hms.application.services.HikerCredentialService
import ca.uottawa.car_hms.domain.hikers.repositories.HikerRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class JdbcHikerCredentialService(
    private val hikerRepository: HikerRepository,
    private val passwordEncoder: PasswordEncoder
) : HikerCredentialService {

    override fun authenticate(email: String, password: String): String? {
        val hiker = hikerRepository.findByEmail(email) ?: return null

        return if (passwordEncoder.matches(password, hiker.password)) {
            hiker.id
        } else {
            null
        }
    }
}
