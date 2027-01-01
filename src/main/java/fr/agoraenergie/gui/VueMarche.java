package fr.agoraenergie.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class VueMarche extends VBox {
    
    public VueMarche() {
        setSpacing(28);
        setPadding(new Insets(28, 40, 28, 40));

    Label titre = new Label("Marché de l'énergie");
        titre.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        getChildren().add(titre);
    }
}
