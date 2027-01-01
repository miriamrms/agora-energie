package fr.agoraenergie.marche;

import fr.agoraenergie.exception.DepassementCapaciteReseauException;
import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.exception.SoldeInsuffisantException;
import fr.agoraenergie.interfaces.Negociable;
import fr.agoraenergie.reseau.ZoneReseau;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarcheEnergie implements Negociable {

    /** Offres de vente en attente. */
    private final List<Offre> offresVente = new ArrayList<>();
    /** Demandes d'achat en attente. */
    private final List<Offre> demandesAchat = new ArrayList<>();
    /** Historique de toutes les transactions. */
    private final List<Transaction> transactions = new ArrayList<>();
    /** Quantité (kWh) pas encore échangée de chaque offre du carnet. */
    private final Map<Offre, Double> quantitesRestantes = new HashMap<>();
    /** Réseau local qui transporte l'énergie. */
    private final ZoneReseau zone;
    /** Méthode de calcul des prix. */
    private StrategieTarification strategie;

    /**
     * @param strategie méthode de calcul des prix
     * @param zone réseau local
     */
    public MarcheEnergie(StrategieTarification strategie, ZoneReseau zone) {
        this.strategie = strategie;
        this.zone = zone;
    }

    /** @param strategie nouvelle méthode de calcul des prix */
    public void setStrategie(StrategieTarification strategie) {
        this.strategie = strategie;
    }

    @Override
    public void proposerOffre(Offre offre) throws OffreInvalideException {
        if (offre == null || offre.getEmetteur() == null || offre.getType() == null) {
            throw new OffreInvalideException("offre incomplète");
        }
        if (offre.getQuantite() <= 0 || offre.getPrixUnitaire() <= 0) {
            throw new OffreInvalideException("quantité et prix doivent être positifs");
        }
        if (quantitesRestantes.containsKey(offre)) {
            throw new OffreInvalideException("offre déjà publiée");
        }
        carnet(offre.getType()).add(offre);
        quantitesRestantes.put(offre, offre.getQuantite());
    }

    @Override
    public void retirerOffre(Offre offre) {
        offresVente.remove(offre);
        demandesAchat.remove(offre);
        quantitesRestantes.remove(offre);
    }

    @Override
    public Transaction accepterOffre(Offre offre) throws OffreInvalideException {
        if (!quantitesRestantes.containsKey(offre)) {
            throw new OffreInvalideException("offre absente du carnet");
        }
        boolean estVente = offre.getType() == TypeOffre.VENTE;
        List<Offre> contreparties = estVente ? acheteursTries() : vendeursTries();
        for (Offre autre : contreparties) {
            Offre vente = estVente ? offre : autre;
            Offre achat = estVente ? autre : offre;
            if (compatibles(vente, achat)) {
                return echanger(vente, achat, LocalDateTime.now());
            }
        }
        throw new OffreInvalideException("aucune contrepartie compatible");
    }

    /**
     * Apparie les offres : vente la moins chère avec achat le plus offrant.
     *
     * @param instant date des échanges
     * @return les transactions créées pendant cet appariement
     */
    public List<Transaction> apparier(LocalDateTime instant) {
        List<Transaction> creees = new ArrayList<>();
        for (Offre vente : vendeursTries()) {
            for (Offre achat : acheteursTries()) {
                if (quantitesRestantes.containsKey(vente) && compatibles(vente, achat)) {
                    creees.add(echanger(vente, achat, instant));
                }
            }
        }
        return creees;
    }

    /** @return une copie non modifiable de l'historique */
    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

     /** @return une copie non modifiable des offres de vente en attente */
    public List<Offre> getOffresVente() {
        return List.copyOf(offresVente);
    }

    /** @return une copie non modifiable des demandes d'achat en attente */
    public List<Offre> getDemandesAchat() {
        return List.copyOf(demandesAchat);
    }

    /**
     * @param offre offre du carnet
     * @return la quantité (kWh) pas encore échangée, ou 0 si l'offre n'est plus dans le carnet
     */
    public double getQuantiteRestante(Offre offre) {
        return quantitesRestantes.getOrDefault(offre, 0.0);
    }

    private List<Offre> carnet(TypeOffre type) {
        return type == TypeOffre.VENTE ? offresVente : demandesAchat;
    }

    private List<Offre> vendeursTries() {
        List<Offre> copie = new ArrayList<>(offresVente);
        copie.sort(Comparator.comparingDouble(Offre::getPrixUnitaire));
        return copie;
    }

    private List<Offre> acheteursTries() {
        List<Offre> copie = new ArrayList<>(demandesAchat);
        copie.sort(Comparator.comparingDouble(Offre::getPrixUnitaire).reversed());
        return copie;
    }

    private boolean compatibles(Offre vente, Offre achat) {
        return vente.getEmetteur() != achat.getEmetteur()
                && vente.getPrixUnitaire() <= achat.getPrixUnitaire();
    }

    private double ratioOffreDemande() {
        return total(offresVente) / total(demandesAchat);
    }

    private double total(List<Offre> offres) {
        return offres.stream().mapToDouble(quantitesRestantes::get).sum();
    }

    private Transaction echanger(Offre vente, Offre achat, LocalDateTime instant) {
        double quantite = Math.min(quantitesRestantes.get(vente), quantitesRestantes.get(achat));
        double prix = strategie.calculerPrix(vente, achat, ratioOffreDemande());
        // Le prix reste entre le minimum du vendeur et le maximum de l'acheteur
        prix = Math.max(vente.getPrixUnitaire(), Math.min(achat.getPrixUnitaire(), prix));
        double distance = zone.distanceEntre(vente.getEmetteur(), achat.getEmetteur());
        Transaction transaction = new Transaction(vente.getEmetteur(), achat.getEmetteur(),
                quantite, prix, zone.calculerPertes(quantite, distance), instant);
        transactions.add(transaction);
        try {
            zone.verifierCapacite(quantite, instant);
        } catch (DepassementCapaciteReseauException e) {
            transaction.rejeterReseau();
            return transaction;
        }
        transaction.accepter();
        try {
            achat.getEmetteur().debiter(transaction.montantTotal());
        } catch (SoldeInsuffisantException e) {
            transaction.annuler();
            return transaction;
        }
        vente.getEmetteur().crediter(transaction.montantTotal());
        transaction.executer();
        consommer(vente, quantite);
        consommer(achat, quantite);
        return transaction;
    }

    private void consommer(Offre offre, double quantite) {
        double reste = quantitesRestantes.get(offre) - quantite;
        if (reste <= 1e-9) {
            retirerOffre(offre);
        } else {
            quantitesRestantes.put(offre, reste);
        }
    }

}
