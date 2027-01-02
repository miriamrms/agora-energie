package fr.agoraenergie.interfaces;

import java.time.LocalDateTime;

/** Élément capable de produire de l'énergie. */
public interface Producteur {

    /** @return l'énergie produite pendant l'heure qui commence à cet instant, en kWh */
    double produireEnergie(LocalDateTime instant);

    /** @return la production maximale en une heure, en kWh */
    double capaciteProduction();
}
