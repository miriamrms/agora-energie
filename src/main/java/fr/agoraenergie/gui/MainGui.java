package fr.agoraenergie.gui;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MainGui extends Application{
    
    private final BorderPane racine = new BorderPane();
    private final DonneesDemo donnees = new DonneesDemo();

    private boolean surMarche = true;

    /** Textes de l'interface dans la langue choisie. */
    private ResourceBundle textes;

    @Override
    public void start(Stage fenetre) {

        changerLangue(Locale.FRENCH);

        Scene scene = new Scene(racine, 1120, 720);
        scene.getStylesheets().add("application.css");
        fenetre.setTitle("AGORA-ÉNERGIE");
        fenetre.setScene(scene);
        fenetre.show();
    }

    private void afficher() {
        racine.setTop(creerHaut());
        if (surMarche) {
            racine.setCenter(new VueMarche(donnees, textes));
        } else {
            racine.setCenter(new VueReseau(textes));
        }
        racine.setBottom(creerBas());
    }

    private BorderPane creerHaut() {
        Label nom = new Label("AGORA-ÉNERGIE");
        nom.getStyleClass().add("nom-app");

        Button marche = new Button(textes.getString("onglet.marche"));
        marche.getStyleClass().add(surMarche ? "onglet-actif" : "onglet");
        marche.setOnAction(this::onMarche);

        Button reseau = new Button(textes.getString("onglet.reseau"));
        reseau.getStyleClass().add(surMarche ? "onglet" : "onglet-actif");
        reseau.setOnAction(this::onReseau);

        HBox gauche = new HBox(32, nom, marche, reseau);
        gauche.setAlignment(Pos.CENTER_LEFT);

        boolean enFrancais = textes.getLocale().equals(Locale.FRENCH);
        Button fr = new Button("FR");
        fr.getStyleClass().add(enFrancais ? "langue-active" : "langue");
        fr.setOnAction(this::onFrancais);

        Button en = new Button("EN");
        en.getStyleClass().add(enFrancais ? "langue" : "langue-active");
        en.setOnAction(this::onAnglais);

        HBox droite = new HBox(8, fr, en);
        droite.setAlignment(Pos.CENTER_RIGHT);

        BorderPane haut = new BorderPane();
        haut.setLeft(gauche);
        haut.setRight(droite);
        haut.setPadding(new Insets(0, 40, 0, 40));
        haut.getStyleClass().add("haut");

        return haut;
    }

    private BorderPane creerBas() {

        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEEE d MMMM, HH:mm", textes.getLocale());
        Label date = new Label(donnees.getInstant().format(format));
        BorderPane.setAlignment(date, Pos.CENTER_LEFT);

        Button heureSuivante = new Button(textes.getString("heure.suivante"));
        heureSuivante.setDisable(true);   

        BorderPane bas = new BorderPane();
        bas.getStyleClass().add("bas");
        bas.setPadding(new Insets(12, 40, 12, 40));
        bas.setLeft(date);
        bas.setRight(heureSuivante);
        return bas;
    }

    private void changerLangue(Locale langue) {
        textes = ResourceBundle.getBundle("i18n.messages", langue);
        afficher();
    }

    private void onFrancais(ActionEvent e) {
        changerLangue(Locale.FRENCH);
    }

    private void onAnglais(ActionEvent e) {
        changerLangue(Locale.ENGLISH);
    }

    private void onMarche(ActionEvent e) {
        surMarche = true;
        afficher();
    }

    private void onReseau(ActionEvent e) {
        surMarche = false;
        afficher();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
