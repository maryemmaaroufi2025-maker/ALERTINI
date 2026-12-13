package tn.alertini.controller;

import java.util.List;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import tn.alertini.App;
import tn.alertini.dao.ZoneDAO;
import tn.alertini.model.Zone;
import tn.alertini.service.AuthService;

public class InscriptionController {
    @FXML private TextField nom, email;
    @FXML private PasswordField motDePasse;
    @FXML private ComboBox<String> role, gouvernorat, delegation;
    @FXML private ComboBox<Zone> quartier;
    @FXML private Label message;
    @FXML private ProgressBar barre;
    @FXML private Label niveau;
    private final List<Zone> zones = new ZoneDAO().lister();

    @FXML private void initialize() {
        motDePasse.textProperty().addListener((obs, avant, mdp) -> afficherForce(mdp));
        role.getItems().setAll("CITOYEN", "PARTENAIRE");
        gouvernorat.getItems().setAll(distinct(zones, Zone::getGouvernorat));
        gouvernorat.setOnAction(e -> {
            delegation.getItems().setAll(distinct(zones.stream()
                    .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue())).toList(), Zone::getDelegation));
            quartier.getItems().clear();
        });
        delegation.setOnAction(e -> quartier.getItems().setAll(zones.stream()
                .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue())
                        && z.getDelegation().equals(delegation.getValue())).toList()));
    }
    private List<String> distinct(List<Zone> liste, Function<Zone, String> champ) {
        return liste.stream().map(champ).distinct().sorted().toList();
    }
    @FXML private void creerCompte() {
        try {
            new AuthService().inscrire(nom.getText(), email.getText(), motDePasse.getText(),
                    role.getValue(), quartier.getValue());
            new Alert(Alert.AlertType.INFORMATION, role.getValue().equals("PARTENAIRE")
                    ? "Compte créé. Il doit être validé par un administrateur."
                    : "Compte créé. Vous pouvez vous connecter.").showAndWait();
            App.afficher("connexion");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
    @FXML private void retour() { App.afficher("connexion"); }
    private void afficherForce(String mdp) {
        int types = 0;
        for (String motif : new String[]{"[a-z]", "[A-Z]", "[0-9]", "[^a-zA-Z0-9]"})
            if (mdp.matches(".*" + motif + ".*")) types++;
        boolean fort = mdp.length() >= 10 && types >= 3;
        boolean moyen = mdp.length() >= 8 && types >= 2;
        barre.setProgress(mdp.isEmpty() ? 0 : fort ? 1 : moyen ? 0.66 : 0.33);
        barre.setStyle("-fx-accent: " + (fort ? "green" : moyen ? "orange" : "red") + ";");
        niveau.setText(mdp.isEmpty() ? "" : fort ? "Fort" : moyen ? "Moyen" : "Faible");
    }
}
