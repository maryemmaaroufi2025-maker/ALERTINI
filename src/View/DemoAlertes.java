package View;

import Service.CoupureService;

import Service.CoupureService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DemoAlertes extends Application {

    // Lit data/zones.csv (idZone;gouvernorat;delegation;zone;0, sans en-tête)
    // et donne 60 minutes de durée moyenne à chaque zone.
    private static Map<Integer, Integer> chargerZones(Path fichier) {
        Map<Integer, Integer> moyennes = new HashMap<>();
        try {
            for (String ligne : Files.readAllLines(fichier)) {
                String[] c = ligne.split(";", -1);
                if (c.length < 5 || !c[0].strip().matches("[0-9]+")) continue;
                int moyenne = c[4].strip().matches("[0-9]+") ? Integer.parseInt(c[4].strip()) : 0;
                moyennes.put(Integer.parseInt(c[0].strip()), moyenne > 0 ? moyenne : 60);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return moyennes;
    }

    public void start(Stage stage) {
        var service = new CoupureService(chargerZones(Path.of("data/zones.csv")),
                Clock.system(ZoneId.of("Africa/Tunis")));
        var rapport = service.importerCsv(Path.of("data/coupures_officielles.csv"));
        ComboBox<String> profil = new ComboBox<>();
        profil.getItems().addAll("Invité", "Citoyen 1", "Citoyen 2", "Citoyen 3", "Citoyen 4", "Administrateur");
        BorderPane racine = new BorderPane();
        var logo = new javafx.scene.image.Image(DemoAlertes.class.getResource("visuel/logo.jpg").toExternalForm());
        stage.getIcons().add(logo);
        var marque = new javafx.scene.image.ImageView(logo);
        marque.setFitWidth(30);
        marque.setFitHeight(30);
        HBox barre = new HBox(12, marque, new Label("Session fictive"), profil);
        barre.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        barre.getStyleClass().add("session");
        racine.setTop(barre);
        racine.getStylesheets().add(DemoAlertes.class.getResource("visuel/theme.css").toExternalForm());
        profil.setOnAction(e -> {
            int id = profil.getSelectionModel().getSelectedIndex();
            racine.setCenter(new AlertesView(new AlertesController(service, id == 0 ? Integer.MAX_VALUE : id, id == 0 ? 0 : (id == 2 ? 2 : 1), id == 5)));
        });
        profil.getSelectionModel().selectFirst();
        stage.setScene(new Scene(racine, 1100, 670));
        stage.setTitle("ALERTINI • Démonstration du membre 3");
        stage.show();
        if (!rapport.erreurs().isEmpty())
            new Alert(Alert.AlertType.INFORMATION, rapport.importees() + " coupures importées · " + rapport.erreurs().size() + " lignes ignorées.").show();
    }

    public static void main(String[] args) { launch(args); }
}


