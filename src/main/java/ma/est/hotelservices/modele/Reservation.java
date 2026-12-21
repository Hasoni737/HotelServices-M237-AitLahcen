package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /**
     * Crée une réservation confirmée.
     *
     * @param id l'identifiant de la réservation
     * @param idClient l'identifiant du client
     * @param numeroChambre le numéro de la chambre réservée
     * @param arrivee la date d'arrivée
     * @param depart la date de départ (exclue)
     */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /**
     * Retourne l'identifiant.
     *
     * @return l'identifiant de la réservation
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le client propriétaire.
     *
     * @return l'identifiant du client
     */
    public String getIdClient() {
        return idClient;
    }

    /**
     * Retourne la chambre réservée.
     *
     * @return le numéro de la chambre
     */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /**
     * Retourne la date d'arrivée.
     *
     * @return la date d'arrivée
     */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /**
     * Retourne la date de départ.
     *
     * @return la date de départ
     */
    public LocalDate getDepart() {
        return depart;
    }

    /**
     * Retourne le statut courant.
     *
     * @return CONFIRMEE ou ANNULEE
     */
    public StatutReservation getStatut() {
        return statut;
    }

    /**
     * Passe la réservation au statut ANNULEE.
     */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /**
     * Indique si la réservation appartient au client.
     *
     * @param idClient l'identifiant à comparer
     * @return true si c'est le client propriétaire
     */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /**
     * Les intervalles utilisés sont de la forme [arrivée, départ[.
     *
     * @param demande la demande comparée
     * @return true si les deux séjours ont au moins une nuit commune
     */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /**
     * Indique si cette réservation bloque la chambre pour la demande.
     *
     * @param chambre la chambre demandée
     * @param demande la demande de séjour
     * @return true si la réservation est active, sur la même chambre et chevauchante
     */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}
