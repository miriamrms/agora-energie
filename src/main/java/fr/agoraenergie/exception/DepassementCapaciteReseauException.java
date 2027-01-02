package fr.agoraenergie.exception;

/** Le flux demandé dépasse la capacité du réseau. */
public class DepassementCapaciteReseauException extends AgoraEnergieException {

    /** Flux refusé, en kW. */
    private final double fluxDemande;
    /** Capacité du transformateur, en kW. */
    private final double capaciteMax;

    /** Crée l'exception avec le flux refusé et la capacité, en kW. */
    public DepassementCapaciteReseauException(double fluxDemande, double capaciteMax) {
        super("Capacité dépassée : " + fluxDemande + " > " + capaciteMax);
        this.fluxDemande = fluxDemande;
        this.capaciteMax = capaciteMax;
    }

    /** @return le flux refusé, en kW */
    public double getFluxDemande() {
        return fluxDemande;
    }

    /** @return la capacité du transformateur, en kW */
    public double getCapaciteMax() {
        return capaciteMax;
    }
}
