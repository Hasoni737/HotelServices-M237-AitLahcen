package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une notification.
     *
     * @param destinataire l'identifiant du destinataire
     * @param message le texte de la notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /**
     * Retourne le destinataire.
     *
     * @return l'identifiant du destinataire
     */
    public String getDestinataire() {
        return destinataire;
    }

    /**
     * Retourne le message.
     *
     * @return le texte de la notification
     */
    public String getMessage() {
        return message;
    }
}
