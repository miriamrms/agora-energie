package fr.agoraenergie.modele.membre;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReleveTest {

    private static final LocalDate jour = LocalDate.of(2027, 1, 7);

    @Test
    void gardeLesValeurs() {
        Releve releve = new Releve(jour, 6, 10);
        assertEquals(jour, releve.getDate());
        assertEquals(6, releve.getConsommation());
        assertEquals(10, releve.getProduction());
    }

    @Test
    void refuseUneConsommationNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new Releve(jour, -5, 10));
    }

    @Test
    void refuseUneProductionNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new Releve(jour, 6, -10));
    }

    @Test
    void refuseUneDateVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new Releve(null, 6, 10));
    }
}
