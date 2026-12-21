package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Assemble le service avec ses collaborateurs.
     *
     * @param disponibiliteService le service de disponibilité
     * @param notificationService le service de notification
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Crée une réservation si la chambre est disponible.
     *
     * @param chambre la chambre demandée
     * @param demande la demande de séjour
     * @param idClient l'identifiant du client (obligatoire)
     * @return la réservation créée, ou null si la chambre n'est pas disponible
     * @throws IllegalArgumentException si idClient est null ou vide
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du client est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation : un client ne voit que les siennes, la réception voit tout.
     *
     * @param idReservation l'identifiant recherché
     * @param idActeur le client ou le réceptionniste
     * @param reception true si l'acteur est la réception
     * @return la réservation, ou null si elle n'existe pas ou n'est pas accessible
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation confirmée et notifie son client propriétaire.
     *
     * @param idReservation l'identifiant de la réservation
     * @param idActeur le client ou le réceptionniste
     * @param reception true si l'acteur est la réception
     * @return true si l'annulation a eu lieu
     */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();
        notificationService.simuler(reservation.getIdClient(),
                "Réservation annulée : " + reservation.getId());
        return true;
    }

    /**
     * Retourne toutes les réservations (vue réception).
     *
     * @return une vue non modifiable des réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}
