package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Retourne les chambres disponibles pour la demande, dans l'ordre du catalogue.
     *
     * @param chambres le catalogue de chambres
     * @param demande la demande de séjour (rejetée sans appel au service si invalide)
     * @param reservations les réservations existantes
     * @param disponibiliteService le service qui décide de la disponibilité
     * @return la liste des chambres disponibles, vide si une entrée est invalide
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (entreeInvalide(chambres, demande, disponibiliteService)) {
            return resultat;
        }
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    private static boolean entreeInvalide(List<Chambre> chambres, Demande demande,
                                          DisponibiliteService disponibiliteService) {
        return chambres == null || disponibiliteService == null
                || demande == null || !demande.datesValides();
    }

    /**
     * Convertit une capacité saisie en texte.
     *
     * @param texte la capacité saisie
     * @return la capacité, ou 0 si le texte n'est pas un entier
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
