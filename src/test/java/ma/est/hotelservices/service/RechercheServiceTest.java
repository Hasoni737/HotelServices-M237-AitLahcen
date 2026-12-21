package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheServiceTest {
    private final RechercheService service = new RechercheService();
    private final DisponibiliteService disponibiliteService =
            new DisponibiliteService();

    @Test
    void seuleLaChambreSansConflitDoitEtreRetournee() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Reservation reservation = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102),
                demande, List.of(reservation), disponibiliteService);

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    void listeDeChambresAbsenteDoitRetournerUneListeVide() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(null, demande,
                List.of(), disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Service de disponibilité absent : liste vide")
    void serviceDeDisponibiliteAbsentDoitRetournerUneListeVide() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        // Act
        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                List.of(), null);

        // Assert
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("convertirCapacite(\"4\") retourne 4")
    void convertirCapaciteValideDoitRetournerLeNombre() {
        // Act
        int capacite = service.convertirCapacite("4");

        // Assert
        assertEquals(4, capacite);
    }

    @Test
    @DisplayName("convertirCapacite(\"invalide\") retourne 0 sans propager d'exception")
    void convertirCapaciteInvalideDoitRetournerZero() {
        // Act + Assert
        assertDoesNotThrow(() -> service.convertirCapacite("invalide"));
        assertEquals(0, service.convertirCapacite("invalide"));
    }
}
