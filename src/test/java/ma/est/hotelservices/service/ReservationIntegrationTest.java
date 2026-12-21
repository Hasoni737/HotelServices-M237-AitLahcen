package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TP2 - Partie 3 : intégration réelle de ReservationService, DisponibiliteService et NotificationService (sans mock). */
class ReservationIntegrationTest {
    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;
    private Chambre ch101;

    @BeforeEach
    void assembler() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
        ch101 = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Référence : conflit entre deux clients, la seconde réservation est bloquée")
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        // Arrange
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    @DisplayName("Scénario A : l'annulation libère immédiatement la chambre pour un autre client")
    void annulationLibereLaChambre_pourUnAutreClient() {
        // Arrange
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        // Act
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r2);
        List<Reservation> actives = reservationService.getReservations().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .collect(Collectors.toList());
        assertEquals(List.of(r2), actives);
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    @DisplayName("Scénario B : la consultation d'un client est cloisonnée, la réception voit tout")
    void consultationClient_filtreUniquementSesReservations() {
        // Arrange
        Chambre ch102 = new Chambre("CH102", 4);

        // Act
        Reservation a = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 3), 2), "C01");
        Reservation b = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 12), 2), "C01");
        Reservation c = reservationService.reserver(ch102,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 3), 2), "C02");

        // Assert : consultation filtrée par client via consulter(id, client, false)
        List<Reservation> vueC01 = consulterCommeClient("C01");
        List<Reservation> vueC02 = consulterCommeClient("C02");
        assertEquals(List.of(a, b), vueC01);
        assertEquals(List.of(c), vueC02);
        assertEquals(3, reservationService.getReservations().size());
    }

    private List<Reservation> consulterCommeClient(String idClient) {
        return reservationService.getReservations().stream()
                .map(r -> reservationService.consulter(r.getId(), idClient, false))
                .filter(r -> r != null)
                .collect(Collectors.toList());
    }
}
