package fr.agoraenergie.interfaces;

import java.time.LocalDateTime;

/** Élément qui consomme de l'énergie. */
public interface Consommateur {

    /** @return l'énergie consommée pendant l'heure qui commence à cet instant, en kWh */
    double consommerEnergie(LocalDateTime instant);

    /** @return l'énergie nécessaire pour une heure de fonctionnement, en kWh */
    double besoinEnergie();
}
