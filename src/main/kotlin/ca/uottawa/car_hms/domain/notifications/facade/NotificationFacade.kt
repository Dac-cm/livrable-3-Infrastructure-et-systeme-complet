package ca.uottawa.car_hms.domain.notifications.facade

/** Façade du sous-domaine Notifications et rappels. */
interface NotificationFacade {
    /**
     * Envoie un courriel. Si le service de courriel est indisponible, la notification est conservée
     * pour une nouvelle tentative et l'opération en cours n'est pas annulée.
     * @return true si le courriel a été livré, false s'il a été conservé.
     */
    fun notify(recipientEmail: String, subject: String, body: String): Boolean
    fun findForRecipient(email: String): List<ca.uottawa.car_hms.domain.notifications.core.Notification>
}
