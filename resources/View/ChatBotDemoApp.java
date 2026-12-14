package View;

import Service.ChatBotGestionnaire;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Lanceur autonome de l'ecran assistant (Working directory = dossier du projet). */
public class ChatBotDemoApp extends Application {
    @Override
    public void start(Stage stage) {
        ChatBotGestionnaire gestionnaire = new ChatBotGestionnaire();
        gestionnaire.chargerQuestionsReponsesCSV("data/questions_reponses.csv");
        gestionnaire.chargerMeteoCSV("data/meteo.csv");
        stage.setScene(new Scene(new ChatBotView(gestionnaire).getRoot(), 960, 560));
        stage.setTitle("Alertini - Assistant virtuel");
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
