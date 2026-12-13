package tn.alertini.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import tn.alertini.App;
import tn.alertini.model.Utilisateur;
import tn.alertini.service.AuthService;

public class AccueilController {
    @FXML private Label bienvenue, details;

    @FXML private void initialize() {
        Utilisateur u = AuthService.getConnecte();
        bienvenue.setText("Bienvenue " + u.getNom());
        String texte = switch (u.getRole()) {
            case "ADMIN" -> "Espace administrateur";
            case "PARTENAIRE" -> u.getStatutCompte().equals("VALIDE") ? "Espace partenaire"
                    : "Compte non validé : les fonctions partenaire sont indisponibles.";
            default -> "Espace citoyen, quartier " + u.getZone().getQuartier();
        };
        details.setText(texte);
    }
    @FXML private void deconnecter() {
        AuthService.deconnecter();
        App.afficher("connexion");
    }
    @FXML private void ouvrirProfil() { App.afficher("profil"); }
}