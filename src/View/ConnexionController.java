package View;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import View.MainApp;
import Service.AuthService;

public class ConnexionController {
    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Label message;

    @FXML private void seConnecter() {
        try {
            new AuthService().connecter(email.getText(), motDePasse.getText());
            MainApp.afficher("accueil");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
    @FXML private void ouvrirInscription() { MainApp.afficher("inscription"); }
}
