package fr.agoraenergie.modele.membre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.agoraenergie.exception.SoldeInsuffisantException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProsommateurResidentielTest {

    private final ProsommateurResidentiel miriam =
            new ProsommateurResidentiel("M1", "Maison miriam", "brest");

    @Test
    void gardeSesInformations() {
        assertEquals("M1", miriam.getId());
        assertEquals("Maison miriam", miriam.getNom());
        assertEquals("brest", miriam.getAdresse());
    }

    @Test
    void refuseUnNomVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProsommateurResidentiel("M1", null, "brest"));
    }

    @Test
    void crediterPuisDebiterChangeLeSolde() throws SoldeInsuffisantException {
        miriam.crediter(20);
        miriam.debiter(5);
        assertEquals(15, miriam.getSolde(), 0.001);
    }

    @Test
    void refuseUnDebitTropGrand() {
        miriam.crediter(10);
        assertThrows(SoldeInsuffisantException.class, () -> miriam.debiter(50));
    }

    @Test
    void refuseLesMontantsNegatifs() {
        assertThrows(IllegalArgumentException.class, () -> miriam.crediter(-5));
        assertThrows(IllegalArgumentException.class, () -> miriam.debiter(-5));
    }

    @Test
    void calculeLeBilanDeTousLesReleves() {
        miriam.ajouterReleve(new Releve(LocalDate.of(2027, 1, 1), 6, 10));
        miriam.ajouterReleve(new Releve(LocalDate.of(2027, 1, 2), 7, 5));
        assertEquals(2, miriam.calculerBilan(), 0.001);
    }
}