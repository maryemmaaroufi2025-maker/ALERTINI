package tn.alertini.controller;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import tn.alertini.App;
import tn.alertini.dao.ZoneDAO;
import tn.alertini.model.Utilisateur;
import tn.alertini.model.Zone;
import tn.alertini.service.AuthService;

public class ProfilController {
    @FXML private TextField nom;
    @FXML private Label email, message;
    @FXML private ComboBox<String> gouvernorat, delegation;
    @FXML private ComboBox<Zone> quartier;
    private final List<Zone> zones = new ZoneDAO().lister();

    @FXML private void initialize() {
        Utilisateur u = AuthService.getConnecte();
        nom.setText(u.getNom());
        email.setText(u.getEmail());
        gouvernorat.getItems().setAll(zones.stream().map(Zone::getGouvernorat).distinct().sorted().toList());
        gouvernorat.setOnAction(e -> {
            delegation.getItems().setAll(zones.stream()
                    .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue()))
                    .map(Zone::getDelegation).distinct().sorted().toList());
            quartier.getItems().clear();
        });
        delegation.setOnAction(e -> quartier.getItems().setAll(zones.stream()
                .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue())
                        && z.getDelegation().equals(delegation.getValue())).toList()));

        // afficher la zone actuelle
        gouvernorat.setValue(u.getZone().getGouvernorat());
        delegation.setValue(u.getZone().getDelegation());
        quartier.setValue(zones.stream()
                .filter(z -> z.getIdZone() == u.getZone().getIdZone()).findFirst().orElse(null));
    }

    @FXML private void enregistrer() {
        try {
            new AuthService().modifierProfil(nom.getText(), quartier.getValue());
            message.setText("Profil mis à jour.");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }

    @FXML private void retour() { App.afficher("accueil"); }

    @FXML private PasswordField ancien, nouveau, confirmation;

    @FXML private void changerMotDePasse() {
        try {
            new AuthService().changerMotDePasse(ancien.getText(), nouveau.getText(), confirmation.getText());
            ancien.clear();
            nouveau.clear();
            confirmation.clear();
            message.setText("Mot de passe modifié.");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
}