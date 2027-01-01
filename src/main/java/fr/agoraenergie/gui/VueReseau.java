// TODO : Rania, compléter ce fichier
package fr.agoraenergie.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.ResourceBundle;

/** Version provisoire, à compléter par Rania. */
public class VueReseau extends VBox {

    /** @param textes textes dans la langue choisie */
    public VueReseau(ResourceBundle textes) {
        setSpacing(28);
        setPadding(new Insets(28, 40, 28, 40));

        Label titre = new Label(textes.getString("reseau.titre"));
        titre.getStyleClass().add("titre");
        getChildren().add(titre);
    }
}