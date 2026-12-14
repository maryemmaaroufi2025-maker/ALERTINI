package View;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.Coupure;
import models.LieuRepli;
import models.Utilisateur;

import java.time.LocalTime;
import java.util.ArrayList;

public class ServicesStatsView {
    private ServicesStatsController controller;
    private ArrayList<Coupure> coupures;
    private ArrayList<Utilisateur> utilisateurs;

    public ServicesStatsView(ServicesStatsController controller, ArrayList<Coupure> coupures, ArrayList<Utilisateur> utilisateurs) {
        this.controller = controller;
        this.coupures = coupures;
        this.utilisateurs = utilisateurs;
    }

    public Parent getView() {
        TabPane tabPane = new TabPane();

        Tab tabLieux = new Tab("Lieux de repli", creerOngletLieux());
        tabLieux.setClosable(false);

        Tab tabStats = new Tab("Statistiques", creerOngletStats());
        tabStats.setClosable(false);

        tabPane.getTabs().addAll(tabLieux, tabStats);
        return tabPane;
    }

    private VBox creerOngletLieux() {
        ComboBox<String> comboZone = new ComboBox<String>();
        comboZone.getItems().addAll("TOUTES", "Z1", "Z2", "Z3", "Z4");
        comboZone.setValue("TOUTES");

        CheckBox chkGen = new CheckBox("Avec groupe électrogène");
        CheckBox chkOuvert = new CheckBox("Ouvert maintenant");
        Button btnRechercher = new Button("Rechercher");

        HBox barreFiltres = new HBox(10, new Label("Zone :"), comboZone, chkGen, chkOuvert, btnRechercher);

        TableView<LieuRepli> table = new TableView<LieuRepli>();

        TableColumn<LieuRepli, String> colNom = new TableColumn<LieuRepli, String>("Nom");
        colNom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNom()));

        TableColumn<LieuRepli, String> colZone = new TableColumn<LieuRepli, String>("Zone");
        colZone.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdZone()));

        TableColumn<LieuRepli, String> colAdresse = new TableColumn<LieuRepli, String>("Adresse");
        colAdresse.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAdresse()));

        TableColumn<LieuRepli, String> colHoraires = new TableColumn<LieuRepli, String>("Horaires");
        colHoraires.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHoraires()));

        TableColumn<LieuRepli, String> colGen = new TableColumn<LieuRepli, String>("Groupe électrogène");
        colGen.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isGroupeElectrogene() ? "Oui" : "Non"
        ));

        TableColumn<LieuRepli, String> colStatut = new TableColumn<LieuRepli, String>("Statut");
        colStatut.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().estOuvertMaintenant(LocalTime.now()) ? "Ouvert maintenant" : "Fermé"
        ));

        table.getColumns().addAll(colNom, colZone, colAdresse, colHoraires, colGen, colStatut);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Chargement initial
        ArrayList<LieuRepli> init = this.controller.rechercherLieux("TOUTES", false, false);
        table.setItems(FXCollections.observableArrayList(init));

        btnRechercher.setOnAction(e -> {
            ArrayList<LieuRepli> res = this.controller.rechercherLieux(
                    comboZone.getValue(),
                    chkGen.isSelected(),
                    chkOuvert.isSelected()
            );
            table.setItems(FXCollections.observableArrayList(res));
        });

        VBox box = new VBox(15, barreFiltres, table);
        box.setPadding(new Insets(15));
        return box;
    }

    private VBox creerOngletStats() {
        // 1. PieChart par type de coupure
        int[] statsType = this.controller.getStatsParType(this.coupures);
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Coupures par type");
        pieChart.getData().add(new PieChart.Data("Officielles (" + statsType[0] + ")", statsType[0]));
        pieChart.getData().add(new PieChart.Data("Imprévues (" + statsType[1] + ")", statsType[1]));
        pieChart.getData().add(new PieChart.Data("Confirmées (" + statsType[2] + ")", statsType[2]));

        // 2. BarChart par zone
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Zone");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Nombre de coupures");

        BarChart<String, Number> barChart = new BarChart<String, Number>(xAxis, yAxis);
        barChart.setTitle("Coupures par zone");

        XYChart.Series<String, Number> serie = new XYChart.Series<String, Number>();
        serie.setName("Coupures");
        // les 5 premières zones qui ont des coupures
        String[] zones = this.coupures.stream().map(c -> String.valueOf(c.getIdZone()))
                .distinct().limit(5).toArray(String[]::new);
        for (int i = 0; i < zones.length; i++) {
            int nb = this.controller.getNbCoupuresZone(this.coupures, zones[i]);
            serie.getData().add(new XYChart.Data<String, Number>(zones[i], nb));
        }
        barChart.getData().add(serie);

        HBox graphiques = new HBox(20, pieChart, barChart);

        // 3. Classement fiabilité citoyens
        VBox boxTop = new VBox(5);
        boxTop.getChildren().add(new Label("Top citoyens les plus fiables :"));
        ArrayList<Utilisateur> top = this.controller.getClassementFiabilite(this.utilisateurs);
        for (int i = 0; i < top.size(); i++) {
            Utilisateur u = top.get(i);
            boxTop.getChildren().add(new Label((i + 1) + ". " + u.getNom() + " (" + u.getNbConfirmations() + " confirmations)"));
        }

        VBox box = new VBox(15, graphiques, boxTop);
        box.setPadding(new Insets(15));
        return box;
    }
}