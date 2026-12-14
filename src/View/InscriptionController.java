package View;

import Service.AuthService;
import Service.CarteService;                  // affiche la carte
import Service.ZoneDAO;                       // lit zones.csv
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebView;
import models.Zone;
import java.net.URL;
import java.util.List;
import java.util.function.Function;

public class InscriptionController {
    @FXML private TextField nom, email;
    @FXML private PasswordField motDePasse;
    @FXML private ComboBox<String> role, gouvernorat, delegation;
    @FXML private ComboBox<Zone> quartier;
    @FXML private Label message;
    @FXML private ProgressBar barre;          // force du mot de passe
    @FXML private Label niveau;
    @FXML private WebView mapWebView;         // la carte en fond
    @FXML private ImageView logoImage;        // le logo
    private final List<Zone> zones = new ZoneDAO().lister();

    @FXML private void initialize() {         // lancé à l'ouverture de l'écran
        URL logoUrl = getClass().getResource("/View/logo.png");
        if (logoUrl != null && logoImage != null) {
            logoImage.setImage(new Image(logoUrl.toExternalForm()));
        }
        CarteService.chargerCarte(mapWebView);                    // affiche la carte

        // à chaque lettre tapée, on mesure la force du mot de passe
        motDePasse.textProperty().addListener((obs, avant, mdp) -> afficherForce(mdp));
        role.getItems().setAll("CITOYEN", "PARTENAIRE");
        gouvernorat.getItems().setAll(distinct(zones, Zone::getGouvernorat));
        // choisir un gouvernorat remplit les délégations
        gouvernorat.setOnAction(e -> {
            delegation.getItems().setAll(distinct(zones.stream()
                            .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue())).toList(),
                    Zone::getDelegation));
            quartier.getItems().clear();
        });
        // choisir une délégation remplit les quartiers
        delegation.setOnAction(e -> quartier.getItems().setAll(zones.stream()
                .filter(z -> z.getGouvernorat().equals(gouvernorat.getValue())
                        && z.getDelegation().equals(delegation.getValue())).toList()));
    }

    // liste sans doublons, triée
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
            MainApp.afficher("connexion");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }

    @FXML private void retour() { MainApp.afficher("connexion"); }

    // Faible (rouge), Moyen (orange) ou Fort (vert)
    private void afficherForce(String mdp) {
        int types = 0;                        // minuscules, majuscules, chiffres, symboles
        for (String motif : new String[]{"[a-z]", "[A-Z]", "[0-9]", "[^a-zA-Z0-9]"})
            if (mdp.matches(".*" + motif + ".*")) types++;
        boolean fort = mdp.length() >= 10 && types >= 3;
        boolean moyen = mdp.length() >= 8 && types >= 2;
        barre.setProgress(mdp.isEmpty() ? 0 : fort ? 1 : moyen ? 0.66 : 0.33);
        barre.setStyle("-fx-accent: " + (fort ? "green" : moyen ? "orange" : "red") + ";");
        niveau.setText(mdp.isEmpty() ? "" : fort ? "Fort" : moyen ? "Moyen" : "Faible");
    }
}