package View;

import Service.AppSessionService;
import Service.NotificationService;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import models.Notification;

public class AccueilView {

    private final AppSessionService session;
    private final NotificationService notificationService;

    public AccueilView(AppSessionService session, NotificationService notificationService) {
        this.session = session;
        this.notificationService = notificationService;
    }

    public Parent creer() {
        Label bienvenue = new Label("Bonjour " + session.getNom());
        bienvenue.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label statut = new Label("État de votre zone : bientôt disponible");
        Label meteo = new Label("Météo : bientôt disponible");

        int nombre = notificationService.getNonLues(session.getIdUtilisateur()).size();
        Label compteur = new Label("Notifications non lues : " + nombre);

        ListView<String> liste = new ListView<>();
        Button ouvrir = new Button("Ouvrir mes notifications");

        ouvrir.setOnAction(e -> {   // ce qui se passe quand on clique
            for (Notification n : notificationService.getNonLues(session.getIdUtilisateur())) {
                liste.getItems().add(n.getMessage());
            }
            notificationService.marquerToutesCommeLues(session.getIdUtilisateur());
            compteur.setText("Notifications non lues : 0");
            ouvrir.setDisable(true);
        });

        VBox page = new VBox(12, bienvenue, statut, meteo, compteur, ouvrir, liste);
        page.setPadding(new Insets(20));   // marge autour
        return page;
    }
}

