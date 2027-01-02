package fr.agoraenergie.modele.membre;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProsommateurProfessionnelTest {
    private final ProsommateurProfessionnel boulangerie =
            new ProsommateurProfessionnel("P1", "Boulangerie ", "Paris", "12345678900012", 500);

    @Test
    void gardeSesInformations() {
        assertEquals("12345678900012", boulangerie.getSiret());
        assertEquals(500, boulangerie.getVolumeMax(), 0.001);
    }

    @Test
    void calculeLeBilan() {
        boulangerie.ajouterReleve(new Releve(LocalDate.of(2027, 1, 7), 400, 300));
        assertEquals(-100, boulangerie.calculerBilan(), 0.001);
    }

    @Test
    void refuseUnSiretVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProsommateurProfessionnel("P1", "boulangerie", "Paris", null, 500));
    }
}