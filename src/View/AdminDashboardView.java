package View;

import Service.NotificationService;
import javafx.geometry.Insets;       // pour les marges
import javafx.scene.Parent;          // "Parent" = un contenu affichable
import javafx.scene.control.Button;  // un bouton
import javafx.scene.control.Label;   // un texte
import javafx.scene.layout.VBox;     // une colonne : les éléments l'un sous l'autre

public class AdminDashboardView {

    private final NotificationService notificationService;     // pour lire les chiffres
    private final Runnable retour;   // action « revenir à l'accuei »

    // Constructeur : on lui donne ce dont l'écran a besoin
    public AdminDashboardView(NotificationService notificationService, Runnable retour) {
        this.notificationService = notificationService; // "this." = celui de cette classe
        this.retour = retour;
    }

    public Parent creer() {
        // Deux cartes avec les chiffres
        VBox envoyees = Style.carte(Style.texte("Notifications envoyées"),
                Style.titre("" + notificationService.compterTout()));    // "" transforme en texte
        VBox nonLues = Style.carte(Style.texte("Notifications non lues"),
                Style.titre("" + notificationService.compterNonLues()));

        Button bouton = Style.boutonSecondaire("Retour à l'accueil");
        bouton.setOnAction(e -> retour.run());                          // revenir

        // nombre de coupures (code du Membre 3)
        VBox nbCoupures = Style.carte(Style.texte("Coupures enregistrées"),
                Style.titre("" + MainApp.getCoupures().toutesLesCoupures().size()));

        VBox page = new VBox(14, Style.titre("Tableau de bord"), nbCoupures, envoyees, nonLues, bouton);
        page.setStyle(Style.PAGE);
        return page;
    }
}
