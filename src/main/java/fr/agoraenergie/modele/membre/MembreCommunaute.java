package fr.agoraenergie.modele.membre;

import fr.agoraenergie.exception.SoldeInsuffisantException;
import fr.agoraenergie.modele.equipement.Equipement;
import java.util.ArrayList;
import java.util.List;
public abstract class MembreCommunaute {
    private final String id;
    private final String nom;
    private final String adresse;
    private final List<Releve> historique = new ArrayList<>();
    private final List<Equipement> equipements = new ArrayList<>();
    private double solde;

    protected MembreCommunaute(String id, String nom, String adresse) {
        if (id == null || nom == null) {
            throw new IllegalArgumentException("Membre invalide");
        }
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;}

    public String getId() {
        return id;}

    public String getNom() {
        return nom;}

    public String getAdresse() {
        return adresse;}

    public double getSolde() {
        return solde;
    }

    public void crediter(double montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        solde += montant;
    }

    public void debiter(double montant) throws SoldeInsuffisantException {
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (montant > solde) {
            throw new SoldeInsuffisantException(montant, solde);
        }
        solde -= montant;
    }
    public void ajouterReleve (Releve releve){
        historique.add(releve);
    }
    public void ajouterEquipement(Equipement equip){
        equipements.add(equip);
    }
    public abstract double calculerBilan();
    protected double difference() {
        double total = 0;
        for (Releve releve : historique) {
            total += releve.getProduction() - releve.getConsommation();
        }
        return total;
    }
}