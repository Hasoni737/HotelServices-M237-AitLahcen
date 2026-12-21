package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TP2 - Partie 3 : intégration réelle Recherche + Réservation (4 vrais services, sans mock). */
class RechercheIntegrationTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;
    private List<Chambre> catalogue;
    private Reservation reservationCh101;

    @BeforeEach
    void assembler() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
        catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4),
                new Chambre("CH103", 2));
        reservationCh101 = reservationService.reserver(catalogue.get(0),
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");
    }

    @Test
    @DisplayName("Scénario A : la chambre réservée est exclue et la capacité est filtrée")
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        // Act
        List<Chambre> pour2 = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(), dispo);
        List<Chambre> pour3 = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3),
                reservationService.getReservations(), dispo);

        // Assert
        assertEquals(List.of("CH102", "CH103"), numeros(pour2));
        assertEquals(List.of("CH102"), numeros(pour3));
    }

    @Test
    @DisplayName("Scénario B : après annulation, la chambre réapparaît dans la recherche")
    void annulationReintegreLaChambreDansLaRecherche() {
        // Act
        boolean annulee = reservationService.annuler(reservationCh101.getId(), "C01", false);
        List<Chambre> resultat = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(), dispo);

        // Assert
        assertTrue(annulee);
        assertEquals(List.of("CH101", "CH102", "CH103"), numeros(resultat));
    }

    private static List<String> numeros(List<Chambre> chambres) {
        return chambres.stream().map(Chambre::getNumero).collect(Collectors.toList());
    }
}
