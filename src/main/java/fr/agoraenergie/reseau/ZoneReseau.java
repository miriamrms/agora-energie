package fr.agoraenergie.reseau;

import fr.agoraenergie.exception.DepassementCapaciteReseauException;
import fr.agoraenergie.modele.membre.MembreCommunaute;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Réseau local qui relie les membres autour d'un transformateur. */
public class ZoneReseau {

    /** Distance entre deux membres quand elle n'a pas été définie, en km. */
    private static final double DISTANCE_PAR_DEFAUT = 0.5;
    /** Part de l'énergie perdue par km. */
    private static final double PERTES_PAR_DEFAUT = 0.02;
    /** Écart accepté à cause des arrondis, en kW. */
    private static final double TOLERANCE = 1e-9;

    /** Nom du réseau. */
    private final String nom;
    /** Capacité du transformateur, en kW. */
    private final double capaciteMaxTransit;
    /** Part de l'énergie perdue par km de ligne. */
    private final double coefPertesParKm;
    /** Membres raccordés. */
    private final List<MembreCommunaute> membres = new ArrayList<>();
    /** Distances en km, par paire de membres. */
    private final Map<String, Double> distances = new HashMap<>();
    /** Somme des flux acceptés pour chaque heure, en kW. */
    private final Map<LocalDateTime, Double> fluxParHeure = new HashMap<>();
    /** Historique des surcharges. */
    private final List<AlerteReseau> alertes = new ArrayList<>();
    /** Météo actuelle. */
    private ConditionsEnvironnementales conditions = new ConditionsEnvironnementales(0, 0, 15);

    /** Crée un réseau avec sa capacité en kW, un nom et des pertes par défaut. */
    public ZoneReseau(double capaciteMaxTransit) {
        this("Réseau local", capaciteMaxTransit, PERTES_PAR_DEFAUT);
    }

    /** Crée un réseau avec sa capacité en kW et la part d'énergie perdue par km. */
    public ZoneReseau(String nom, double capaciteMaxTransit, double coefPertesParKm) {
        if (capaciteMaxTransit <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
        refuserNegatif(coefPertesParKm);
        this.nom = nom;
        this.capaciteMaxTransit = capaciteMaxTransit;
        this.coefPertesParKm = coefPertesParKm;
    }

    /** Raccorde un membre dont l'identifiant est encore absent du réseau. */
    public void ajouterMembre(MembreCommunaute membre) {
        if (membre == null) {
            throw new IllegalArgumentException("Membre absent");
        }
        if (estRaccorde(membre)) {
            throw new IllegalArgumentException("Membre déjà raccordé : " + membre.getId());
        }
        membres.add(membre);
    }

    private boolean estRaccorde(MembreCommunaute membre) {
        return membres.stream().anyMatch(present -> present.getId().equals(membre.getId()));
    }

    /** Enregistre la distance en km entre deux membres, valable dans les deux sens. */
    public void definirDistance(MembreCommunaute a, MembreCommunaute b, double distanceKm) {
        refuserNegatif(distanceKm);
        distances.put(clePaire(a, b), distanceKm);
    }

    /** @return la distance entre deux membres, en km */
    public double distanceEntre(MembreCommunaute a, MembreCommunaute b) {
        if (a == b) {
            return 0;
        }
        return distances.getOrDefault(clePaire(a, b), DISTANCE_PAR_DEFAUT);
    }

    private String clePaire(MembreCommunaute a, MembreCommunaute b) {
        List<String> idsTries = Stream.of(a.getId(), b.getId()).sorted().toList();
        return String.join("|", idsTries);
    }

    /** @return l'énergie perdue en ligne, en kWh, jamais plus que la quantité transportée */
    public double calculerPertes(double quantite, double distanceKm) {
        refuserNegatif(quantite);
        refuserNegatif(distanceKm);
        return Math.min(quantite, quantite * coefPertesParKm * distanceKm);
    }

    /**
     * Ajoute un flux au total de l'heure, ou enregistre une alerte si le réseau est saturé.
     *
     * @throws DepassementCapaciteReseauException si le total de l'heure dépasse la capacité
     */
    public void verifierCapacite(double flux, LocalDateTime instant)
            throws DepassementCapaciteReseauException {
        refuserNegatif(flux);
        double total = fluxTotal(instant) + flux;
        if (total > capaciteMaxTransit + TOLERANCE) {
            alertes.add(new AlerteReseau(instant, total, capaciteMaxTransit));
            throw new DepassementCapaciteReseauException(total, capaciteMaxTransit);
        }
        fluxParHeure.put(debutHeure(instant), total);
    }

    /** @return la somme des flux acceptés pendant cette heure, en kW */
    public double fluxTotal(LocalDateTime instant) {
        return fluxParHeure.getOrDefault(debutHeure(instant), 0.0);
    }

    private void refuserNegatif(double valeur) {
        if (valeur < 0) {
            throw new IllegalArgumentException("Valeur négative refusée : " + valeur);
        }
    }

    private LocalDateTime debutHeure(LocalDateTime instant) {
        return instant.truncatedTo(ChronoUnit.HOURS);
    }

    /** Met à jour la météo de la zone pour cet instant. */
    public void mettreAJourConditions(LocalDateTime instant) {
        conditions = ConditionsEnvironnementales.estimer(instant);
    }

    /** @return la météo actuelle */
    public ConditionsEnvironnementales getConditions() {
        return conditions;
    }

    /** @return le nom du réseau */
    public String getNom() {
        return nom;
    }

    /** @return la capacité du transformateur, en kW */
    public double getCapaciteMaxTransit() {
        return capaciteMaxTransit;
    }

    /** @return les membres raccordés */
    public List<MembreCommunaute> getMembres() {
        return List.copyOf(membres);
    }

    /** @return les alertes, de la plus ancienne à la plus récente */
    public List<AlerteReseau> getAlertes() {
        return List.copyOf(alertes);
    }
}
