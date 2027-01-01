package fr.agoraenergie.gui;

import fr.agoraenergie.marche.Offre;
import fr.agoraenergie.marche.StatutTransaction;
import fr.agoraenergie.marche.Transaction;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Vue du marché: les offres en attente et les dernières transactions */
public class VueMarche extends VBox {

    private static final int NB_TRANSACTIONS = 4;

    private final DonneesDemo donnees;

    /** @param donnees marché et membres à afficher */
    public VueMarche(DonneesDemo donnees) {
        this.donnees = donnees;
        setSpacing(28);
        setPadding(new Insets(28, 40, 28, 40));
        afficher();
    }

    /** Relit le marché et redessine toute la vue. */
    private void afficher() {
        HBox offres = new HBox(48,
                creerListeOffres("À vendre", donnees.getMarche().getOffresVente()),
                creerListeOffres("Recherché", donnees.getMarche().getDemandesAchat()));
        getChildren().clear();
        getChildren().addAll(creerTitre(), offres, creerTransactions());
    }

    private BorderPane creerTitre() {
        Label titre = new Label("Marché de l'énergie");
        titre.getStyleClass().add("titre");

        Button apparier = new Button("Apparier");
        apparier.setOnAction(this::onApparier);

        Button nouvelle = new Button("Nouvelle offre");
        nouvelle.getStyleClass().add("bouton-principal");
        nouvelle.setOnAction(this::onNouvelleOffre);

        BorderPane ligne = new BorderPane();
        ligne.setLeft(titre);
        ligne.setRight(new HBox(16, apparier, nouvelle));
        return ligne;
    }

    private VBox creerListeOffres(String titre, List<Offre> offres) {
        GridPane grille = new GridPane();
        for (int i = 0; i < offres.size(); i++) {
            Offre offre = offres.get(i);
            double reste = donnees.getMarche().getQuantiteRestante(offre);
            grille.add(cellule(donnees.nomDe(offre.getEmetteur()), 240, Pos.CENTER_LEFT), 0, i);
            grille.add(cellule(nombre("%.1f kWh", reste), 110, Pos.CENTER_RIGHT), 1, i);
            grille.add(cellule(nombre("%.2f €/kWh", offre.getPrixUnitaire()), 130, Pos.CENTER_RIGHT), 2, i);
        }
        if (offres.isEmpty()) {
            grille.add(cellule("Aucune offre", 480, Pos.CENTER_LEFT), 0, 0);
        }

        ScrollPane zone = new ScrollPane(grille);
        zone.setPrefHeight(168);
        zone.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return new VBox(sousTitre(titre, 496), zone);
    }

    private VBox creerTransactions() {
        List<Transaction> toutes = donnees.getMarche().getTransactions();
        GridPane grille = new GridPane();
        for (int i = 0; i < Math.min(NB_TRANSACTIONS, toutes.size()); i++) {
            // La plus récente est à la fin de la liste : on lit à l'envers
            Transaction t = toutes.get(toutes.size() - 1 - i);
            String heure = t.getHorodatage().format(DateTimeFormatter.ofPattern("HH:mm"));
            String membres = donnees.nomDe(t.getVendeur()) + " → " + donnees.nomDe(t.getAcheteur());
            Label statut = cellule(texteStatut(t.getStatut()), 220, Pos.CENTER_RIGHT);
            statut.getStyleClass().add(styleStatut(t.getStatut()));

            grille.add(cellule(heure, 90, Pos.CENTER_LEFT), 0, i);
            grille.add(cellule(membres, 470, Pos.CENTER_LEFT), 1, i);
            grille.add(cellule(nombre("%.1f kWh", t.getQuantite()), 130, Pos.CENTER_RIGHT), 2, i);
            grille.add(cellule(nombre("%.2f €", t.montantTotal()), 130, Pos.CENTER_RIGHT), 3, i);
            grille.add(statut, 4, i);
        }
        return new VBox(sousTitre("Dernières transactions", 1040), grille);
    }

    private Label sousTitre(String texte, double largeur) {
        Label label = new Label(texte);
        label.setPrefWidth(largeur);
        label.getStyleClass().add("sous-titre");
        return label;
    }

    private Label cellule(String texte, double largeur, Pos position) {
        Label label = new Label(texte);
        label.setPrefWidth(largeur);
        label.setAlignment(position);
        label.getStyleClass().add("cellule");
        return label;
    }

    private String nombre(String format, double valeur) {
        return String.format(Locale.FRENCH, format, valeur);
    }

    private String texteStatut(StatutTransaction statut) {
        return switch (statut) {
            case PROPOSEE -> "Proposée";
            case ACCEPTEE -> "Acceptée";
            case EXECUTEE -> "Exécutée";
            case ANNULEE -> "Annulée";
            case REJETEE_RESEAU -> "Refusée par le réseau";
        };
    }

    private String styleStatut(StatutTransaction statut) {
        return switch (statut) {
            case EXECUTEE -> "statut-ok";
            case REJETEE_RESEAU, ANNULEE -> "statut-refus";
            case PROPOSEE, ACCEPTEE -> "statut-attente";
        };
    }

    private void onApparier(ActionEvent e) {
        donnees.getMarche().apparier(donnees.getInstant());
        afficher();
    }

    private void onNouvelleOffre(ActionEvent e) {
        new FenetreOffre(donnees).showAndWait(); //provisoire
        afficher();
    }
}