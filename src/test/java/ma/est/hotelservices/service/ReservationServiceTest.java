package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    // ----------------------------------------------------------------- reserver()

    @Test
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        // Act
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Assert
        assertNotNull(reservation);
        assertAll("état de la réservation créée",
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()));
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("idClient null : IllegalArgumentException et aucune réservation")
    void identifiantClientNulDoitEtreRefuse() {
        // Arrange
        Demande demande = demande(5, 10, 2);

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande, null));
        assertEquals(0, service.getReservations().size());
        assertEquals(0, notificationService.getNotifications().size());
    }

    // ----------------------------------------------------------------- consulter()

    @Test
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Un autre client (C02) ne peut pas consulter la réservation de C01")
    void autreClientNeDoitPasConsulterLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        // Assert
        assertNull(resultat);
    }

    @Test
    @DisplayName("La réception (REC01) peut consulter la réservation de C01")
    void receptionDoitPouvoirConsulterLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        // Assert
        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Consultation de R99 sur une liste vide : null")
    void consultationIdentifiantInexistantSurListeVide() {
        // Act
        Reservation resultat = service.consulter("R99", "REC01", true);

        // Assert
        assertNull(resultat);
    }

    @Test
    @DisplayName("Consultation de R99 sur une liste non vide : null")
    void consultationIdentifiantInexistantSurListeNonVide() {
        // Arrange
        service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter("R99", "REC01", true);

        // Assert
        assertNull(resultat);
    }

    // ----------------------------------------------------------------- annuler()

    @Test
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Le propriétaire C01 annule sa réservation : true, ANNULEE, 2e notification")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertAll("annulation par le propriétaire",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size()),
                () -> assertEquals("C01", notificationService.getNotifications().get(1)
                        .getDestinataire()));
    }

    @Test
    @DisplayName("La réception REC01 peut annuler la réservation de C01")
    void receptionDoitPouvoirAnnulerLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        // Assert
        assertAll("annulation par la réception",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size()));
    }

    @Test
    @DisplayName("Double annulation : false et pas de notification supplémentaire")
    void doubleAnnulationDoitEtreRefusee() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        service.annuler(reservation.getId(), "C01", false);

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertAll("seconde annulation",
                () -> assertFalse(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size()));
    }

    @Test
    @DisplayName("Annulation de R99 (inexistante) : false")
    void annulationIdentifiantInexistantDoitEtreRefusee() {
        // Arrange
        service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler("R99", "REC01", true);

        // Assert
        assertFalse(resultat);
        assertEquals(1, notificationService.getNotifications().size());
    }

    // ----------------------------------------------------------------- TP3 : corrections de la revue

    @Test
    @DisplayName("Identifiant reconstruit (autre instance de String) : la réservation est retrouvée")
    void identifiantReconstruitDoitRetrouverLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        String idReconstruit = new String("R01");

        // Act
        Reservation resultat = service.consulter(idReconstruit, "C01", false);

        // Assert
        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Annulation par la réception : la notification part vers le client C01, pas vers REC01")
    void annulationParLaReceptionDoitNotifierLeClient() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        service.annuler(reservation.getId(), "REC01", true);

        // Assert
        assertAll("notification d'annulation",
                () -> assertEquals("C01", notificationService.getNotifications().get(1)
                        .getDestinataire()),
                () -> assertEquals("Réservation annulée : R01",
                        notificationService.getNotifications().get(1).getMessage()));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
