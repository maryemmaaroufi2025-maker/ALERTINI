package tn.alertini.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import tn.alertini.App;
import tn.alertini.service.AuthService;

public class ConnexionController {
    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Label message;
    @FXML private TextField motDePasseVisible;
    @FXML private CheckBox caseAfficher;

    @FXML private void initialize() {
        motDePasseVisible.textProperty().bindBidirectional(motDePasse.textProperty());
        var coche = caseAfficher.selectedProperty();
        motDePasseVisible.visibleProperty().bind(coche);
        motDePasseVisible.managedProperty().bind(coche);
        motDePasse.visibleProperty().bind(coche.not());
        motDePasse.managedProperty().bind(coche.not());
    }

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
