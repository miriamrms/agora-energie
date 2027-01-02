package fr.agoraenergie.interfaces;

import java.time.LocalDateTime;

/** Appareil que l'on peut allumer, éteindre ou programmer à distance. */
public interface Pilotable {

    /** Met l'appareil en marche. */
    void activer();

    /** Arrête l'appareil. */
    void desactiver();

    /** Décale le démarrage de l'appareil à cet instant. */
    void reprogrammer(LocalDateTime instant);
}
