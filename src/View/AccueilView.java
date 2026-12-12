package View;

import Service.AppSessionService;
import Service.NotificationService;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.Notification;

public class AccueilView {

    private final AppSessionService session;                // qui est connecté
    private final NotificationService notificationService;  // les messages

    public AccueilView(AppSessionService session, NotificationService notificationService) {
        this.session = session;
        this.notificationService = notificationService;
    }

    public Parent creer() {
        int id = session.getIdUtilisateur();   // numéro de la personne connectée

        // Deux cartes côte à côte (HBox = en ligne)
        HBox cartes = new HBox(12,
                Style.carte(Style.texte("État de votre zone"), new Label("Bientôt disponible")),
                Style.carte(Style.texte("Météo"), new Label("Bientôt disponible")));

        Label compteur = Style.texte("Notifications non lues : "
                + notificationService.getNonLues(id).size());

        ListView<String> liste = new ListView<>();   // la liste des messages
        liste.setStyle(Style.CADRE);
        liste.setPrefHeight(250);                    // sa hauteur
        liste.setPlaceholder(new Label("Aucune notification affichée"));

        Button ouvrir = Style.boutonPrincipal("Ouvrir mes notifications");
        ouvrir.setOnAction(e -> {                    // au clic :
            for (Notification n : notificationService.getNonLues(id)) {
                liste.getItems().add(n.getMessage());      // on affiche chaque message
            }
            notificationService.marquerToutesCommeLues(id); // puis on les marque lus
            compteur.setText("Notifications non lues : 0");
            ouvrir.setDisable(true);                        // bouton grisé
        });

        HBox boutons = new HBox(10, ouvrir);         // la rangée de boutons

        VBox page = new VBox(14, Style.titre("Bonjour " + session.getNom()),
                cartes, compteur, liste, boutons);   // tout, de haut en bas
        page.setStyle(Style.PAGE);


        if (session.estAdmin()) {                    // seulement pour l'admin
            Button admin = Style.boutonSecondaire("Tableau de bord");
            admin.setOnAction(e -> {
                Scene scene = page.getScene();       // on retient la fenêtre
                scene.setRoot(new AdminDashboardView(notificationService,
                        () -> scene.setRoot(creer())).creer());
            });
            boutons.getChildren().add(admin);
        }
        return page;
    }
}