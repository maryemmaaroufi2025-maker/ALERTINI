package View;

import Service.AppSessionService;
import Service.AuthService;              // connexion (Membre 1)
import Service.NotificationService;
import Service.ZoneDAO;                  // lit zones.csv (Membre 1)
import javafx.application.Application;
import javafx.fxml.FXMLLoader;           // lit les fichiers .fxml
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Utilisateur;

import java.io.IOException;
import java.io.UncheckedIOException;

public class MainApp extends Application {

    private static Stage stage;          // la fenêtre, partagée par les écrans
    private static final NotificationService notifications = new NotificationService();
    private static final AppSessionService session = new AppSessionService();

    @Override
    public void start(Stage s) {
        stage = s;
        notifications.chargerCsv();      // lit les notifications
        // crée le compte administrateur la première fois
        new AuthService().creerAdminSiAbsent(new ZoneDAO().lister().get(0));

        stage.setScene(new Scene(new VBox(), 1000, 700)); // fenêtre vide
        stage.setTitle("Alertini");
        stage.getIcons().add(Style.imageLogo());          // notre icône
        afficher("connexion");                            // premier écran
        stage.show();
    }

    // Change d'écran : "connexion", "inscription" ou "accueil"
    public static void afficher(String vue) {
        Parent ecran;
        if (vue.equals("accueil")) {
            Utilisateur u = AuthService.getConnecte();    // qui s'est connecté
            session.ouvrirSession(u.getIdUtilisateur(), u.getNom(), u.getRole(),
                    u.getZone().getIdZone());
            ecran = new AccueilView(session, notifications).creer();
        } else {
            try {                                         // lit le fichier .fxml
                ecran = FXMLLoader.load(MainApp.class.getResource("/View/" + vue + ".fxml"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            ecran.getStylesheets().add(                   // ajoute ses couleurs
                    MainApp.class.getResource("/View/style.css").toExternalForm());
        }
        stage.getScene().setRoot(ecran);                  // change le contenu
    }

    // Déconnexion : on oublie la personne et on revient à la connexion
    public static void deconnecter() {
        AuthService.deconnecter();
        session.fermerSession();
        afficher("connexion");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
