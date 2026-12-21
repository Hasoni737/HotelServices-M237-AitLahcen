package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Indique si la chambre peut accueillir la demande.
     *
     * @param chambre la chambre testée (refus si null)
     * @param demande la demande de séjour (refus si null ou dates incohérentes)
     * @param reservations les réservations existantes (null est traité comme une liste vide)
     * @return true si la capacité convient et qu'aucune réservation active ne chevauche
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeAcceptable(chambre, demande)) {
            return false;
        }
        return aucunConflit(chambre, demande, reservations);
    }

    private boolean demandeAcceptable(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null || !demande.datesValides()) {
            return false;
        }
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean aucunConflit(Chambre chambre, Demande demande,
                                 List<Reservation> reservations) {
        if (reservations == null) {
            return true;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return false;
            }
        }
        return true;
    }
}
