package ca.uottawa.car_hms.domain.common

/** Objet-valeur partagé : niveau de difficulté d'un sentier (et donc d'une randonnée). */
enum class DifficultyLevel(val rank: Int) {
    EASY(1),
    MODERATE(2),
    DIFFICULT(3)
}
