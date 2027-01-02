package fr.agoraenergie.gui;

import fr.agoraenergie.marche.Offre;
import fr.agoraenergie.marche.StatutTransaction;
import fr.agoraenergie.marche.Transaction;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

/** Vue du marché: les offres en attente et les dernières transactions */
public class VueMarche extends VBox {

    private static final int NB_TRANSACTIONS = 4;

    private final DonneesDemo donnees;
    private final ResourceBundle textes;

    /**
     * @param donnees marché et membres à afficher
     * @param textes textes dans la langue choisie
     */
    public VueMarche(DonneesDemo donnees, ResourceBundle textes) {
        this.donnees = donnees;
        this.textes = textes;
        setSpacing(28);
        setPadding(new Insets(28, 40, 28, 40));
        afficher();
    }

    /** Relit le marché et redessine toute la vue. */
    private void afficher() {
        HBox offres = new HBox(48,
            creerListeOffres("marche.ventes", donnees.getMarche().getOffresVente()),
            creerListeOffres("marche.achats", donnees.getMarche().getDemandesAchat()));
        getChildren().clear();
        getChildren().addAll(creerTitre(), offres, creerTransactions());
    }

    private BorderPane creerTitre() {
        Label titre = new Label(textes.getString("marche.titre"));
        titre.getStyleClass().add("titre");

        Button apparier = new Button(textes.getString("marche.apparier"));
        apparier.setOnAction(this::onApparier);

        Button nouvelle = new Button(textes.getString("offre.titre"));
        nouvelle.getStyleClass().add("bouton-principal");
        nouvelle.setOnAction(this::onNouvelleOffre);

        BorderPane ligne = new BorderPane();
        ligne.setLeft(titre);
        ligne.setRight(new HBox(16, apparier, nouvelle));
        return ligne;
    }

    private VBox creerListeOffres(String cleTitre, List<Offre> offres) {
        GridPane grille = new GridPane();
        for (int i = 0; i < offres.size(); i++) {
            Offre offre = offres.get(i);
            double reste = donnees.getMarche().getQuantiteRestante(offre);
            SVGPath icone = new SVGPath();
            icone.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
            icone.getStyleClass().add("icone-retirer");
            Button retirer = new Button();
            retirer.setGraphic(icone);
            retirer.getStyleClass().add("bouton-retirer");
            retirer.setAccessibleText(textes.getString("offre.retirer"));
            retirer.setOnAction(e -> onRetirer(offre));

            grille.add(cellule(donnees.nomDe(offre.getEmetteur()), 170, Pos.CENTER_LEFT), 0, i);
            grille.add(cellule(nombre("%.1f kWh", reste), 100, Pos.CENTER_RIGHT), 1, i);
            Label prix = cellule(nombre("%.2f €/kWh", offre.getPrixUnitaire()), 120, Pos.CENTER_RIGHT);
            prix.getStyleClass().add("cellule-prix");
            grille.add(prix, 2, i);
            grille.add(retirer, 3, i);
            GridPane.setHalignment(retirer, HPos.RIGHT);
        }

        if (offres.isEmpty()) {
            grille.add(cellule(textes.getString("marche.vide"), 480, Pos.CENTER_LEFT), 0, 0);
        }

        ScrollPane zone = new ScrollPane(grille);
        zone.setPrefHeight(168);
        zone.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return new VBox(sousTitre(cleTitre, 496), zone);
    }

    private VBox creerTransactions() {
        List<Transaction> toutes = donnees.getMarche().getTransactions();
        GridPane grille = new GridPane();
        for (int i = 0; i < Math.min(NB_TRANSACTIONS, toutes.size()); i++) {
            // La plus récente est à la fin de la liste : on lit à l'envers
            Transaction t = toutes.get(toutes.size() - 1 - i);
            String heure = t.getHorodatage().format(DateTimeFormatter.ofPattern("HH:mm"));
            String membres = donnees.nomDe(t.getVendeur()) + " → " + donnees.nomDe(t.getAcheteur());
            Label statut = cellule(textes.getString("statut." + t.getStatut()), 220, Pos.CENTER_RIGHT);
            statut.getStyleClass().add(styleStatut(t.getStatut()));

            grille.add(cellule(heure, 90, Pos.CENTER_LEFT), 0, i);
            grille.add(cellule(membres, 470, Pos.CENTER_LEFT), 1, i);
            grille.add(cellule(nombre("%.1f kWh", t.getQuantite()), 130, Pos.CENTER_RIGHT), 2, i);
            grille.add(cellule(nombre("%.2f €", t.montantTotal()), 130, Pos.CENTER_RIGHT), 3, i);
            grille.add(statut, 4, i);
        }
        return new VBox(sousTitre("marche.transactions", 1040), grille);
    }

    private Label sousTitre(String cle, double largeur) {
        Label label = new Label(textes.getString(cle));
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
        return String.format(textes.getLocale(), format, valeur);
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

    private void onRetirer(Offre offre) {
        donnees.getMarche().retirerOffre(offre);
        afficher();
    }

    private void onNouvelleOffre(ActionEvent e) {
        new FenetreOffre(donnees, textes).showAndWait();
        afficher();
    }
}