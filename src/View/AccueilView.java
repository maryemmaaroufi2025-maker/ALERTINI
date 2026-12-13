package View;                                    // dossier View

import Service.AppSessionService;                // qui est connecté
import Service.NotificationService;              // les messages
import javafx.scene.Parent;                      // un contenu affichable
import javafx.scene.Scene;                       // l'intérieur de la fenêtre
import javafx.scene.control.Button;              // bouton
import javafx.scene.control.Label;               // texte
import javafx.scene.control.ListView;            // liste
import javafx.scene.layout.HBox;                 // éléments en ligne
import javafx.scene.layout.Priority;             // qui prend la place libre
import javafx.scene.layout.VBox;                 // éléments en colonne
import models.Notification;

public class AccueilView {

    private final AppSessionService session;
    private final NotificationService notificationService;
    private ChecklistView vueChecklist;          // gardée pour ne pas perdre la saisie

    public AccueilView(AppSessionService session, NotificationService notificationService) {
        this.session = session;
        this.notificationService = notificationService;
    }

    public Parent creer() {                      // fabrique l'écran d'accueil
        int id = session.getIdUtilisateur();

        HBox cartes = new HBox(12,               // deux cartes côte à côte
                Style.carte(Style.texte("État de votre zone"), new Label("Bientôt disponible")),
                Style.carte(Style.texte("Météo"), new Label("Bientôt disponible")));

        Label compteur = Style.texte("Notifications non lues : "
                + notificationService.getNonLues(id).size());

        ListView<String> liste = new ListView<>();
        liste.setStyle(Style.CADRE);
        liste.setPrefHeight(250);
        liste.setPlaceholder(new Label("Aucune notification affichée"));

        Button ouvrir = Style.boutonPrincipal("Ouvrir mes notifications");
        ouvrir.setOnAction(e -> {                // au clic
            for (Notification n : notificationService.getNonLues(id)) {
                liste.getItems().add(n.getMessage());
            }
            notificationService.marquerToutesCommeLues(id);
            compteur.setText("Notifications non lues : 0");
            ouvrir.setDisable(true);             // bouton grisé
        });

        HBox boutons = new HBox(10, ouvrir);     // la rangée de boutons

        VBox page = new VBox(14, Style.titre("Bonjour " + session.getNom()),
                cartes, compteur, liste, boutons);
        page.setStyle(Style.PAGE);

        // ----- Bouton vers la checklist (Membre 2) -----
        Button checklist = Style.boutonSecondaire("Ma checklist");
        checklist.setOnAction(e -> {
            Scene scene = page.getScene();       // retenir la fenêtre
            if (vueChecklist == null) {          // créée la première fois seulement
                vueChecklist = new ChecklistView();
            }
            Button retour = Style.boutonSecondaire("Retour à l'accueil");
            retour.setOnAction(ev -> scene.setRoot(creer()));

            VBox ecran = new VBox(10, retour, vueChecklist);
            VBox.setVgrow(vueChecklist, Priority.ALWAYS); // remplit la place restante
            ecran.setStyle(Style.PAGE);
            scene.setRoot(ecran);                // afficher la checklist
        });
        boutons.getChildren().add(checklist);

        // ----- Bouton réservé à l'administrateur -----
        if (session.estAdmin()) {
            Button admin = Style.boutonSecondaire("Tableau de bord");
            admin.setOnAction(e -> {
                Scene scene = page.getScene();
                scene.setRoot(new AdminDashboardView(notificationService,
                        () -> scene.setRoot(creer())).creer());
            });
            boutons.getChildren().add(admin);
        }
        // Bouton de déconnexion
        Button quitter = Style.boutonSecondaire("Se déconnecter");
        quitter.setOnAction(e -> MainApp.deconnecter());   // retour à la connexion
        boutons.getChildren().add(quitter);
        return page;
    }
}