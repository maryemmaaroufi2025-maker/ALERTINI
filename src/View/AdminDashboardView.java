package View;

import Service.NotificationService;
import Service.UtilisateurDAO;               // lit et enregistre les comptes
import javafx.geometry.Insets;               // pour les marges
import javafx.scene.Parent;                  // un contenu affichable
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;      // permet de faire défiler la page
import javafx.scene.layout.HBox;             // éléments en ligne
import javafx.scene.layout.VBox;             // éléments en colonne
import models.Utilisateur;

public class AdminDashboardView {

    private final NotificationService notificationService;     // pour lire les chiffres
    private final Runnable retour;                              // action « revenir à l'accueil »

    public AdminDashboardView(NotificationService notificationService, Runnable retour) {
        this.notificationService = notificationService;
        this.retour = retour;
    }

    public Parent creer() {
        // Cartes avec les chiffres
        VBox nbCoupures = Style.carte(Style.texte("Coupures enregistrées"),
                Style.titre("" + MainApp.getCoupures().toutesLesCoupures().size()));
        VBox envoyees = Style.carte(Style.texte("Notifications envoyées"),
                Style.titre("" + notificationService.compterTout()));
        VBox nonLues = Style.carte(Style.texte("Notifications non lues"),
                Style.titre("" + notificationService.compterNonLues()));

        // Zone où l'administrateur valide ou refuse les partenaires (règle RG10)
        VBox partenaires = new VBox(8);
        partenaires.setStyle(Style.CADRE + "-fx-padding: 14;");
        afficherPartenaires(partenaires);

        Button bouton = Style.boutonSecondaire("Retour à l'accueil");
        bouton.setOnAction(e -> retour.run());

        VBox page = new VBox(14, Style.titre("Tableau de bord"), nbCoupures, envoyees, nonLues,
                partenaires, bouton);
        page.setPadding(new Insets(24));
        page.setStyle(Style.PAGE);

        ScrollPane defilement = new ScrollPane(page);   // la page défile si elle est trop longue
        defilement.setFitToWidth(true);
        defilement.setStyle("-fx-background: #e8f5ea; -fx-background-color: #e8f5ea;");
        return defilement;
    }

    // Remplit la zone avec les comptes partenaires « EN_ATTENTE »
    private void afficherPartenaires(VBox zone) {
        zone.getChildren().clear();                      // on repart d'une zone vide
        zone.getChildren().add(Style.texte("Comptes partenaires à valider"));
        UtilisateurDAO dao = new UtilisateurDAO();
        boolean aucun = true;
        for (Utilisateur u : dao.lister()) {
            // on ne garde que les partenaires qui attendent une réponse
            if (!"PARTENAIRE".equals(u.getRole()) || !"EN_ATTENTE".equals(u.getStatutCompte())) continue;
            aucun = false;
            Button valider = Style.boutonPrincipal("Valider");
            valider.setOnAction(e -> {
                u.setStatutCompte("VALIDE");             // le partenaire pourra se connecter
                dao.enregistrer(u);                      // sauvegarde dans utilisateurs.csv
                afficherPartenaires(zone);               // on met la liste à jour
            });
            Button refuser = Style.boutonSecondaire("Refuser");
            refuser.setOnAction(e -> {
                u.setStatutCompte("REFUSE");
                dao.enregistrer(u);
                afficherPartenaires(zone);
            });
            zone.getChildren().add(new HBox(10,
                    new Label(u.getNom() + " (" + u.getEmail() + ")"), valider, refuser));
        }
        if (aucun) zone.getChildren().add(new Label("Aucun compte en attente"));
    }
}

