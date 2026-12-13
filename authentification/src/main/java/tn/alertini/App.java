package tn.alertini;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.alertini.dao.ZoneDAO;
import tn.alertini.service.AuthService;

public class App extends Application {
    private static Stage stage;

    @Override public void start(Stage s) {
        stage = s;
        new AuthService().creerAdminSiAbsent(new ZoneDAO().lister().get(0));
        stage.setTitle("Alertini");
        afficher("connexion");
        stage.show();
    }
    public static void afficher(String vue) {
        try {
            Scene scene = new Scene(FXMLLoader.load(App.class.getResource(vue + ".fxml")), 460, 560);
            scene.getStylesheets().add(App.class.getResource("style.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public static void main(String[] args) { launch(args); }
}
