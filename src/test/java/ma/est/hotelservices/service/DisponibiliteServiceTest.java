package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    // ----------------------------------------------------------------- tests fournis (TP1)

    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of(reservation)));
    }

    @Test
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(chambre, demande, List.of(reservation)));
    }

    // ----------------------------------------------------------------- TP2 - Partie 1

    @ParameterizedTest(name = "{0} personne(s) pour une capacité de 2 -> refus")
    @ValueSource(ints = {0, -1, 3})
    @DisplayName("Capacité invalide (<= 0 ou > capacité) : la chambre est refusée")
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        // Arrange
        Demande demande = demande(8, 12, nbPersonnes);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Capacité exacte (2 personnes pour une capacité de 2) : acceptée")
    void capaciteExacteDoitEtreAcceptee() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertTrue(resultat);
    }

    @ParameterizedTest(name = "arrivée le {0}, départ le {1} -> refus")
    @CsvSource({"10, 10", "12, 10"})
    @DisplayName("Dates invalides (arrivée = départ ou arrivée après départ) : refus")
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        // Arrange
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Date d'arrivée absente : refus")
    void arriveeNulleDoitEtreRefusee() {
        // Arrange
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        // Act + Assert
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    @DisplayName("Date de départ absente : refus")
    void departNulDoitEtreRefuse() {
        // Arrange
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        // Act + Assert
        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @ParameterizedTest(name = "séjour du {0} au {1} face à R01 (5 -> 10) : disponible = {2}")
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    @DisplayName("Bornes de séjour face à une réservation existante du 5 au 10 juin")
    void bornesDeSejourFaceAUneReservationExistante(int jourArrivee, int jourDepart,
                                                   boolean attendu) {
        // Arrange
        Reservation r01 = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of(r01));

        // Assert
        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Liste de réservations nulle : disponible sans NullPointerException")
    void listeDeReservationsNulleDoitRendreLaChambreDisponible() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act + Assert
        assertDoesNotThrow(() -> service.disponible(chambre, demande, null));
        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}
