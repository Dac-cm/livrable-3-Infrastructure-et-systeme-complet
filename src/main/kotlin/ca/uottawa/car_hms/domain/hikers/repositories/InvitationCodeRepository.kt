package ca.uottawa.car_hms.domain.hikers.repositories

import ca.uottawa.car_hms.domain.hikers.core.InvitationCode

interface InvitationCodeRepository {
    fun findByCode(code: String): InvitationCode?
    fun save(invitationCode: InvitationCode): InvitationCode
}
