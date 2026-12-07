package ca.uottawa.car_hms.domain.hikers.core

/** Entité racine de l'agrégat Code d'invitation (remis par un administrateur, utilisable une seule fois). */
class InvitationCode(val code: String, used: Boolean = false) {
    var used: Boolean = used
        private set

    fun isUsable(): Boolean = !used

    fun markUsed() {
        used = true
    }
}
