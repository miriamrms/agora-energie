package fr.agoraenergie.modele.equipement;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class LaveLingeTest {

    private static final LocalDateTime MIDI = LocalDateTime.of(2027, 1, 7, 12, 0);
    private final ZoneReseau zone = new ZoneReseau(50);
    private final LaveLinge normal = new LaveLinge("L1", "Lave-linge", 2.5, zone, 2, 0.15, "NORMAL");

    @Test
    void leProgrammeEcoConsommeMoins() {
        LaveLinge eco = new LaveLinge("L2", "Lave-linge éco", 2.5, zone, 2, 0.15, "ECO");
        assertEquals(2, normal.consommerEnergie(MIDI), 0.001);
        assertEquals(1.2, eco.consommerEnergie(MIDI), 0.001);
    }

    @Test
    void eteintNeConsommeRien() {
        normal.desactiver();
        assertEquals(0, normal.consommerEnergie(MIDI), 0.001);
    }

    @Test
    void attendLHeureProgrammee() {
        normal.reprogrammer(MIDI.plusHours(2));
        assertEquals(0, normal.consommerEnergie(MIDI), 0.001);
        assertEquals(2, normal.consommerEnergie(MIDI.plusHours(2)), 0.001);
    }

    @Test
    void sArreteQuandLePrixEstTropCher() {
        normal.decalerSelonPrix(0.20);
        assertFalse(normal.estActif());
        normal.decalerSelonPrix(0.10);
        assertTrue(normal.estActif());
    }

    @Test
    void refuseUneConsommationNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new LaveLinge("L1", "Lave-linge", 2.5, zone, -1, 0.15, "ECO"));
    }
}