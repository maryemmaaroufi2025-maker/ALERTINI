package View;

import Service.AppSessionService;
import Service.NotificationService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        NotificationService notificationService = new NotificationService();
        notificationService.chargerCsv();

        AppSessionService session = new AppSessionService();
        // PROVISOIRE : sera remplacé par l'écran de connexion
        session.ouvrirSession(1, "Utilisateur test", "CITOYEN", 1);
        //session.ouvrirSession(4, "Admin", "ADMIN", 1);

        AccueilView accueil = new AccueilView(session, notificationService);
        stage.setScene(new Scene(accueil.creer(), 1000, 700));
        stage.setTitle("Alertini");
        stage.getIcons().add(Style.imageLogo());   // notre logo dans la barre du haut
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


