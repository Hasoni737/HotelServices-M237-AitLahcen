package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Couverture des branches de datesValides() :
 * arrivee != null && depart != null && arrivee.isBefore(depart).
 * (La méthode s'appelle datesValides() dans le code fourni.)
 */
class DemandeTest {

    @Test
    @DisplayName("Cas 1 : arrivée nulle -> dates invalides")
    void arriveeNulleRendLesDatesInvalides() {
        // Arrange
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        // Act + Assert
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 2 : départ nul -> dates invalides")
    void departNulRendLesDatesInvalides() {
        // Arrange
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        // Act + Assert
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 3 : arrivée = départ (0 nuit) -> dates invalides (isBefore strict)")
    void arriveeEgaleAuDepartRendLesDatesInvalides() {
        // Arrange
        Demande demande = demande(10, 10, 2);

        // Act + Assert
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 4 : arrivée après le départ (dates inversées) -> dates invalides")
    void datesInverseesRendentLesDatesInvalides() {
        // Arrange
        Demande demande = demande(12, 10, 2);

        // Act + Assert
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas de contrôle : arrivée avant le départ -> dates valides")
    void arriveeAvantDepartRendLesDatesValides() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act + Assert
        assertTrue(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
