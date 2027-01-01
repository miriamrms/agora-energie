package fr.agoraenergie.gui;

import fr.agoraenergie.exception.OffreInvalideException;
import fr.agoraenergie.marche.Offre;
import fr.agoraenergie.marche.TypeOffre;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.ResourceBundle;

/** Petite fenêtre pour publier une offre de vente ou d'achat. */
public class FenetreOffre extends Stage {

    private final DonneesDemo donnees;
    private final ResourceBundle textes;

    private final ComboBox<String> type = new ComboBox<>();
    private final ComboBox<String> membre = new ComboBox<>();
    private final TextField quantite = new TextField();
    private final TextField prix = new TextField();
    private final Label erreur = new Label();

    /**
     * @param donnees marché qui reçoit l'offre
     * @param textes textes dans la langue choisie
     */
    public FenetreOffre(DonneesDemo donnees, ResourceBundle textes) {
        this.donnees = donnees;
        this.textes = textes;

        Scene scene = new Scene(creerContenu());
        scene.getStylesheets().add("application.css");
        setScene(scene);
        setTitle(textes.getString("offre.titre"));
        setResizable(false);
        // Bloque la fenêtre principale tant que celle-ci est ouverte
        initModality(Modality.APPLICATION_MODAL);
    }

    private VBox creerContenu() {
        type.getItems().addAll(textes.getString("offre.vendre"), textes.getString("offre.acheter"));
        type.getSelectionModel().selectFirst();
        type.setPrefWidth(220);
        membre.getItems().addAll(donnees.getNomsMembres());
        membre.getSelectionModel().selectFirst();
        membre.setPrefWidth(220);

        GridPane formulaire = new GridPane();
        formulaire.setHgap(24);
        formulaire.setVgap(14);
        formulaire.add(new Label(textes.getString("offre.type")), 0, 0);
        formulaire.add(new Label(textes.getString("offre.membre")), 0, 1);
        formulaire.add(new Label(textes.getString("offre.quantite")), 0, 2);
        formulaire.add(new Label(textes.getString("offre.prix")), 0, 3);
        
        formulaire.add(type, 1, 0);
        formulaire.add(membre, 1, 1);
        formulaire.add(quantite, 1, 2);
        formulaire.add(prix, 1, 3);

        erreur.getStyleClass().add("statut-refus");

        Button annuler = new Button(textes.getString("offre.annuler"));
        annuler.setOnAction(this::onAnnuler);
        Button publier = new Button(textes.getString("offre.publier"));
        publier.getStyleClass().add("bouton-principal");
        publier.setOnAction(this::onPublier);

        VBox contenu = new VBox(20, formulaire, erreur, new HBox(12, annuler, publier));
        contenu.getStyleClass().add("formulaire");
        contenu.setPadding(new Insets(28));
        return contenu;
    }

    private void onAnnuler(ActionEvent e) {
        close();
    }

    private void onPublier(ActionEvent e) {
        boolean vendre = type.getSelectionModel().getSelectedIndex() == 0;
        try {
            Offre offre = new Offre(donnees.getMembre(membre.getValue()),
                    vendre ? TypeOffre.VENTE : TypeOffre.ACHAT,
                    lireNombre(quantite), lireNombre(prix), donnees.getInstant());
            donnees.getMarche().proposerOffre(offre);
            close();
        } catch (NumberFormatException | OffreInvalideException ex) {
            erreur.setText(textes.getString("offre.erreur"));
        }
    }

    /** Accepte "0,15" et "0.15". */
    private double lireNombre(TextField champ) {
        double valeur = Double.parseDouble(champ.getText().trim().replace(',', '.'));
        if (!Double.isFinite(valeur)) {
            throw new NumberFormatException("nombre infini ou indéfini");
        }
        return valeur;
    }
}