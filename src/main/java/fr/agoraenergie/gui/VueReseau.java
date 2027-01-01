// TODO : Rania, compléter ce fichier
package fr.agoraenergie.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Version provisoire, à compléter par Rania. */
public class VueReseau extends VBox {

    public VueReseau() {
        setSpacing(28);
        setPadding(new Insets(28, 40, 28, 40));

        Label titre = new Label("Réseau local");
        titre.getStyleClass().add("titre");
        getChildren().add(titre);
    }
}