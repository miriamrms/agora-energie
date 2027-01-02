package fr.agoraenergie.interfaces;

/** Élément capable de stocker de l'énergie puis de la restituer. */
public interface Stockable {

    /** Ajoute de l'énergie au stock, en kWh. */
    void stocker(double quantite);

    /** @return l'énergie réellement restituée, en kWh, parfois inférieure à la demande */
    double destocker(double quantite);

    /** @return l'énergie actuellement stockée, en kWh */
    double niveauStock();
}
