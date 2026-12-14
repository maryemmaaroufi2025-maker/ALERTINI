package View;

import Service.ChatBotGestionnaire;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChatBotDemoApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ChatBotGestionnaire gestionnaire = new ChatBotGestionnaire();
        gestionnaire.chargerQuestionsReponses();
        gestionnaire.chargerMeteo();

        ChatBotView vue = new ChatBotView(gestionnaire);
        Scene scene = new Scene(vue.getRoot(), 950, 620);
        scene.getStylesheets().add(new java.io.File("alertini.css").toURI().toString());
        primaryStage.setTitle("Assistant Virtuel de Alertini - ");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}