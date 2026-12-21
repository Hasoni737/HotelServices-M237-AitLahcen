package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TP2 - Partie 3 : tests de système de bout en bout (vrais services, sans mock). */
class HotelServicesSystemTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;

    @BeforeEach
    void assembler() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    @DisplayName("Référence : parcours complet client C01, client C02 puis réception")
    void parcoursCompletClientEtReception() {
        // Arrange
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4));
        Demande sejour = new Demande(LocalDate.of(2027, 8, 10), LocalDate.of(2027, 8, 15), 2);

        // Act
        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);
        // 2. Réservation par C01 sur CH101
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        // 3. Tentative concurrente de C02 sur CH101 -> refusée
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        // 4. Annulation par la réception (signature réelle : annuler(id, acteur, reception))
        boolean annulee = reservationService.annuler(r1.getId(), "REC01", true);
        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);

        // Assert
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Scénario A : erreurs de saisie du client C03 puis réservation alternative")
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        // Act
        // 1. Recherche avec des dates invalides (15/09 -> 10/09)
        List<Chambre> rechercheInvalide = recherche.rechercher(catalogue,
                new Demande(LocalDate.of(2027, 9, 15), LocalDate.of(2027, 9, 10), 4),
                reservationService.getReservations(), dispo);
        // 2. Recherche corrigée (10/09 -> 14/09, 4 personnes)
        Demande demandeCorrigee = new Demande(LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14), 4);
        List<Chambre> rechercheCorrigee = recherche.rechercher(catalogue, demandeCorrigee,
                reservationService.getReservations(), dispo);
        // 3. Tentative directe sur CH101 (capacité 2 < 4 personnes)
        Reservation surCh101 = reservationService.reserver(ch101, demandeCorrigee, "C03");
        // 4. Réservation finale sur CH102
        Reservation surCh102 = reservationService.reserver(ch102, demandeCorrigee, "C03");

        // Assert
        assertAll(
                () -> assertEquals(0, rechercheInvalide.size()),
                () -> assertEquals(List.of(ch102), rechercheCorrigee),
                () -> assertNull(surCh101),
                () -> assertNotNull(surCh102),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Scénario B : recherche sur 500 chambres / 200 réservations en moins de 100 ms")
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        // Arrange
        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), 2));
        }
        Demande periode = new Demande(LocalDate.of(2027, 10, 1), LocalDate.of(2027, 10, 5), 2);
        for (int i = 0; i < 200; i++) {
            assertNotNull(reservationService.reserver(catalogue.get(i), periode, "C" + i));
        }

        // Act + Assert
        List<Chambre> resultat = assertTimeout(Duration.ofMillis(100),
                () -> recherche.rechercher(catalogue, periode,
                        reservationService.getReservations(), dispo));
        assertEquals(300, resultat.size());
    }
}
