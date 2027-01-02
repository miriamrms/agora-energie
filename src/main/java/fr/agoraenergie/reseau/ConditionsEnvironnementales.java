package fr.agoraenergie.reseau;

import java.time.LocalDateTime;

/** Météo de la zone à un moment donné. */
public class ConditionsEnvironnementales {

    /** Puissance solaire reçue au sol, en W/m². */
    private final double ensoleillement;
    /** Vitesse du vent, en m/s. */
    private final double vitesseVent;
    /** Température de l'air, en °C. */
    private final double temperature;

    /** Crée une météo avec le soleil en W/m², le vent en m/s et la température en °C. */
    public ConditionsEnvironnementales(double ensoleillement, double vitesseVent,
                                       double temperature) {
        if (ensoleillement < 0 || vitesseVent < 0) {
            throw new IllegalArgumentException("Ensoleillement et vent doivent être positifs");
        }
        this.ensoleillement = ensoleillement;
        this.vitesseVent = vitesseVent;
        this.temperature = temperature;
    }

    /** @return la météo estimée selon l'heure et la saison, toujours la même pour un instant */
    public static ConditionsEnvironnementales estimer(LocalDateTime instant) {
        double heure = instant.getHour() + instant.getMinute() / 60.0;
        int jour = instant.getDayOfYear();
        return new ConditionsEnvironnementales(
                estimerEnsoleillement(heure, jour),
                estimerVent(heure, jour),
                estimerTemperature(heure, jour));
    }

    private static double estimerEnsoleillement(double heure, int jour) {
        double dureeJour = 12 + 4 * saison(jour);
        double lever = 12 - dureeJour / 2;
        double coucher = 12 + dureeJour / 2;
        if (heure <= lever || heure >= coucher) {
            return 0;
        }
        double maximum = 600 + 300 * saison(jour);
        return maximum * Math.sin(Math.PI * (heure - lever) / dureeJour);
    }

    private static double estimerVent(double heure, int jour) {
        double moyenne = 6;
        double variation = 3 * Math.sin(2 * Math.PI * heure / 24 + jour);
        return moyenne + variation;
    }

    private static double estimerTemperature(double heure, int jour) {
        double moyenne = 11;
        double variationAnnuelle = 6 * saison(jour - 30);
        double variationJournaliere = 4 * Math.sin(2 * Math.PI * (heure - 9) / 24);
        return moyenne + variationAnnuelle + variationJournaliere;
    }

    private static double saison(int jour) {
        int equinoxePrintemps = 80;
        return Math.sin(2 * Math.PI * (jour - equinoxePrintemps) / 365);
    }

    /** @return la puissance solaire reçue au sol, en W/m² */
    public double getEnsoleillement() {
        return ensoleillement;
    }

    /** @return la vitesse du vent, en m/s */
    public double getVitesseVent() {
        return vitesseVent;
    }

    /** @return la température de l'air, en °C */
    public double getTemperature() {
        return temperature;
    }
}
