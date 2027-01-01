package fr.agoraenergie.gui;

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

    @Override
    public void start(Stage fenetre) {
        afficher();

        Scene scene = new Scene(racine, 1120, 720);
        scene.getStylesheets().add("application.css");
        fenetre.setTitle("AGORA-ÉNERGIE");
        fenetre.setScene(scene);
        fenetre.show();
    }

    private void afficher() {
        racine.setTop(creerHaut());
        if (surMarche) {
            racine.setCenter(new VueMarche(donnees));
        } else {
            racine.setCenter(new VueReseau());
        }
        racine.setBottom(creerBas());
    }

    private HBox creerHaut() {
        Label nom = new Label("AGORA-ÉNERGIE");
        nom.getStyleClass().add("nom-app");

        Button marche = new Button("Marché");
        marche.getStyleClass().add(surMarche ? "onglet-actif" : "onglet");
        marche.setOnAction(this::onMarche);

        Button reseau = new Button("Réseau");
        reseau.getStyleClass().add(surMarche ? "onglet" : "onglet-actif");
        reseau.setOnAction(this::onReseau);

        HBox haut = new HBox(32, nom, marche, reseau);
        haut.setAlignment(Pos.CENTER_LEFT);
        haut.setPadding(new Insets(0, 40, 0, 40));
        haut.getStyleClass().add("haut");
        return haut;
    }

    private BorderPane creerBas() {
        Label date = new Label("jeudi 7 janvier, 14:00");
        BorderPane.setAlignment(date, Pos.CENTER_LEFT);

        Button heureSuivante = new Button("Heure suivante");
        heureSuivante.setDisable(true);   

        BorderPane bas = new BorderPane();
        bas.getStyleClass().add("bas");
        bas.setPadding(new Insets(12, 40, 12, 40));
        bas.setLeft(date);
        bas.setRight(heureSuivante);
        return bas;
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
