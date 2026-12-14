package View;

import Service.AuthService;
import Service.CarteService;                  // affiche la carte
import javafx.fxml.FXML;                      // relie le code au .fxml
import javafx.scene.control.*;
import javafx.scene.image.Image;              // une image
import javafx.scene.image.ImageView;          // le cadre de l'image
import javafx.scene.layout.VBox;              // boîte en colonne
import javafx.scene.web.WebView;              // affiche une page web (la carte)
import java.net.URL;                          // adresse d'un fichier

public class ConnexionController {
    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Label message;
    @FXML private TextField motDePasseVisible;
    @FXML private CheckBox caseAfficher;
    @FXML private WebView mapWebView;         // la carte en fond
    @FXML private VBox loginCard;             // le formulaire
    @FXML private Button retourBtn;           // le bouton retour
    @FXML private ImageView logoImage;        // le logo

    @FXML private void initialize() {         // lancé à l'ouverture de l'écran
        // « Afficher le mot de passe » : on montre l'un ou l'autre champ
        motDePasseVisible.textProperty().bindBidirectional(motDePasse.textProperty());
        var coche = caseAfficher.selectedProperty();
        motDePasseVisible.visibleProperty().bind(coche);
        motDePasseVisible.managedProperty().bind(coche);
        motDePasse.visibleProperty().bind(coche.not());
        motDePasse.managedProperty().bind(coche.not());

        URL logoUrl = getClass().getResource("/View/logo.png");   // cherche le logo
        if (logoUrl != null && logoImage != null) {
            logoImage.setImage(new Image(logoUrl.toExternalForm()));
        }
        CarteService.chargerCarte(mapWebView);                    // affiche la carte
    }

    @FXML private void seConnecter() {
        try {
            new AuthService().connecter(email.getText(), motDePasse.getText());
            MainApp.afficher("accueil");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());  // e-mail ou mot de passe faux
        }
    }

    @FXML private void ouvrirInscription() { MainApp.afficher("inscription"); }

    // cache le formulaire pour regarder la carte
    @FXML private void explorerCarte() {
        loginCard.setVisible(false);
        loginCard.setManaged(false);
        retourBtn.setVisible(true);
        retourBtn.setManaged(true);
    }

    // réaffiche le formulaire
    @FXML private void retourConnexion() {
        loginCard.setVisible(true);
        loginCard.setManaged(true);
        retourBtn.setVisible(false);
        retourBtn.setManaged(false);
    }
}