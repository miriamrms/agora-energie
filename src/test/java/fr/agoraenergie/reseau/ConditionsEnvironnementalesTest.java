package fr.agoraenergie.reseau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ConditionsEnvironnementalesTest {

    private ConditionsEnvironnementales meteo(int mois, int heure) {
        return ConditionsEnvironnementales.estimer(LocalDateTime.of(2027, mois, 21, heure, 0));
    }

    @Test
    void gardeLesValeursDonnees() {
        ConditionsEnvironnementales conditions = new ConditionsEnvironnementales(800, 5, -2);

        assertEquals(800, conditions.getEnsoleillement());
        assertEquals(5, conditions.getVitesseVent());
        assertEquals(-2, conditions.getTemperature());
    }

    @Test
    void refuseUnSoleilOuUnVentNegatif() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConditionsEnvironnementales(-1, 5, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new ConditionsEnvironnementales(800, -1, 10));
    }

    @Test
    void pasDeSoleilLaNuit() {
        assertEquals(0, meteo(6, 0).getEnsoleillement());
        assertEquals(0, meteo(6, 23).getEnsoleillement());
    }

    @Test
    void leSoleilEstPlusFortAMidi() {
        assertTrue(meteo(6, 12).getEnsoleillement() > meteo(6, 8).getEnsoleillement());
        assertTrue(meteo(6, 12).getEnsoleillement() > meteo(6, 17).getEnsoleillement());
    }

    @Test
    void lEteEstPlusEnsoleilleEtPlusChaudQueLHiver() {
        assertTrue(meteo(6, 12).getEnsoleillement() > meteo(12, 12).getEnsoleillement());
        assertTrue(meteo(7, 12).getTemperature() > meteo(1, 12).getTemperature());
    }

    @Test
    void leVentResteEntreTroisEtNeufMetresParSeconde() {
        for (int mois = 1; mois <= 12; mois++) {
            for (int heure = 0; heure < 24; heure++) {
                double vent = meteo(mois, heure).getVitesseVent();
                assertTrue(vent >= 3 && vent <= 9);
            }
        }
    }

    @Test
    void leMemeInstantDonneLaMemeMeteo() {
        assertEquals(meteo(3, 10).getVitesseVent(), meteo(3, 10).getVitesseVent());
    }
}
