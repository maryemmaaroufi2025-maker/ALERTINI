package View;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {             // stage = la fenêtre
        Label titre = new Label("Bienvenue sur Alertini");
        StackPane racine = new StackPane(titre); // place le texte au centre
        stage.setScene(new Scene(racine, 800, 500));
        stage.setTitle("Alertini");
        stage.show();                            // affiche la fenêtre
    }

    public static void main(String[] args) {
        launch(args);                            // démarre JavaFX
    }
}