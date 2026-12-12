package View;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class ChecklistApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Instancie notre vue principale (BorderPane)
        ChecklistView root = new ChecklistView();

        // 2. Crée la scène intérieure avec une taille de fenêtre de 960 x 560 pixels
        Scene scene = new Scene(root, 960, 560);

        // 3. Configure le titre et l'icône de la fenêtre Windows
        primaryStage.setTitle("ALERTINI - Checklist Énergétique & Quota");
        primaryStage.getIcons().add(new Image(new java.io.File("data/icone.jpg").toURI().toString()));

        // 4. Place la scène dans la fenêtre et l'affiche à l'écran
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}