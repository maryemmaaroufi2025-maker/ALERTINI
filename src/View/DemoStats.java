package View;

import Service.LieuStatService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import models.Coupure;
import models.Utilisateur;

import java.util.ArrayList;

public class DemoStats extends Application {

    @Override
    public void start(Stage stage) {
        LieuStatService service = new LieuStatService();
        ServicesStatsController controller = new ServicesStatsController(service);

        ArrayList<Coupure> coupures = new ArrayList<>();
        ArrayList<Utilisateur> utilisateurs = new ArrayList<>();

        ServicesStatsView view = new ServicesStatsView(controller, coupures, utilisateurs);

        stage.getIcons().add(Style.imageLogo());
        stage.setTitle("ALERTINI - Lieux de repli & Statistiques");
        stage.setScene(new Scene(view.getView(), 950, 620));
        stage.show();
    }
}