package tn.alertini.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import tn.alertini.App;
import tn.alertini.service.AuthService;

public class ConnexionController {
    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Label message;


    @FXML private void seConnecter() {
        try {
            new AuthService().connecter(email.getText(), motDePasse.getText());
            App.afficher("accueil");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
    @FXML private void ouvrirInscription() { App.afficher("inscription"); }
}
