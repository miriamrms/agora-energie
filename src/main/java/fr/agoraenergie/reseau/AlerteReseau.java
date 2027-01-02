package fr.agoraenergie.reseau;

import java.time.LocalDateTime;
import java.util.Locale;

/** Trace d'une surcharge détectée sur le réseau local. */
public class AlerteReseau {

    /** Moment de la surcharge. */
    private final LocalDateTime horodatage;
    /** Flux refusé, en kW. */
    private final double fluxDemande;
    /** Capacité du transformateur, en kW. */
    private final double capaciteMax;
    /** Texte à afficher. */
    private final String message;

    /** Crée une alerte avec le flux refusé et la capacité, en kW. */
    public AlerteReseau(LocalDateTime horodatage, double fluxDemande, double capaciteMax) {
        this.horodatage = horodatage;
        this.fluxDemande = fluxDemande;
        this.capaciteMax = capaciteMax;
        this.message = String.format(Locale.FRANCE,
                "Surcharge : %.1f kW demandés pour %.1f kW disponibles",
                fluxDemande, capaciteMax);
    }

    /** @return le moment de la surcharge */
    public LocalDateTime getHorodatage() {
        return horodatage;
    }

    /** @return le flux refusé, en kW */
    public double getFluxDemande() {
        return fluxDemande;
    }

    /** @return la capacité du transformateur, en kW */
    public double getCapaciteMax() {
        return capaciteMax;
    }

    /** @return le texte à afficher */
    public String getMessage() {
        return message;
    }
}
