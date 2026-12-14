package View;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.Coupure;
import models.LieuRepli;
import models.Utilisateur;

import java.time.LocalTime;
import java.util.ArrayList;

public class ServicesStatsView {
    private final ServicesStatsController controller;
    private final ArrayList<Coupure> coupures;
    private final ArrayList<Utilisateur> utilisateurs;

    public ServicesStatsView(ServicesStatsController controller, ArrayList<Coupure> coupures, ArrayList<Utilisateur> utilisateurs) {
        this.controller = controller;
        this.coupures = coupures;
        this.utilisateurs = utilisateurs;
    }

    public Parent getView() {
        // En-tête harmonisé avec Style.java (logo + grand titre vert foncé)
        HBox entete = new HBox(12, Style.logo(42), Style.titre("Services & Statistiques"));
        entete.setAlignment(Pos.CENTER_LEFT);

        TabPane tabPane = new TabPane();
        tabPane.setStyle(Style.CADRE);

        Tab tabLieux = new Tab("Lieux de repli", creerOngletLieux());
        tabLieux.setClosable(false);

        Tab tabStats = new Tab("Statistiques", creerOngletStats());
        tabStats.setClosable(false);

        tabPane.getTabs().addAll(tabLieux, tabStats);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        VBox racine = new VBox(14, entete, tabPane);
        racine.setStyle(Style.PAGE);
        return racine;
    }

    private VBox creerOngletLieux() {
        ComboBox<String> comboZone = new ComboBox<>();
        comboZone.getItems().addAll("TOUTES", "Z1", "Z2", "Z3", "Z4");
        comboZone.setValue("TOUTES");

        CheckBox chkGen = new CheckBox("Avec groupe électrogène");
        chkGen.setStyle("-fx-font-weight: bold; -fx-text-fill: #14301f;");

        CheckBox chkOuvert = new CheckBox("Ouvert maintenant");
        chkOuvert.setStyle("-fx-font-weight: bold; -fx-text-fill: #14301f;");

        Button btnRechercher = Style.boutonPrincipal("Rechercher");

        HBox barreFiltres = new HBox(12, Style.texte("Zone :"), comboZone, chkGen, chkOuvert, btnRechercher);
        barreFiltres.setAlignment(Pos.CENTER_LEFT);
        VBox carteFiltres = Style.carte(barreFiltres);

        TableView<LieuRepli> table = new TableView<>();
        table.setStyle(Style.CADRE);
        table.setPlaceholder(new Label("Aucun lieu de repli trouvé pour ces critères."));

        TableColumn<LieuRepli, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNom()));

        TableColumn<LieuRepli, String> colZone = new TableColumn<>("Zone");
        colZone.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdZone()));

        TableColumn<LieuRepli, String> colAdresse = new TableColumn<>("Adresse");
        colAdresse.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAdresse()));

        TableColumn<LieuRepli, String> colHoraires = new TableColumn<>("Horaires");
        colHoraires.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHoraires()));

        TableColumn<LieuRepli, String> colGen = new TableColumn<>("Groupe électrogène");
        colGen.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isGroupeElectrogene() ? "Oui" : "Non"
        ));

        TableColumn<LieuRepli, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().estOuvertMaintenant(LocalTime.now()) ? "Ouvert maintenant" : "Fermé"
        ));

        table.getColumns().addAll(colNom, colZone, colAdresse, colHoraires, colGen, colStatut);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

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

        VBox box = new VBox(14, carteFiltres, table);
        box.setStyle(Style.PAGE);
        return box;
    }

    private VBox creerOngletStats() {
        // 1. PieChart par type de coupure dans une carte blanche Style
        int[] statsType = this.controller.getStatsParType(this.coupures);
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Coupures par type");
        pieChart.getData().add(new PieChart.Data("Officielles (" + statsType[0] + ")", statsType[0]));
        pieChart.getData().add(new PieChart.Data("Imprévues (" + statsType[1] + ")", statsType[1]));
        pieChart.getData().add(new PieChart.Data("Confirmées (" + statsType[2] + ")", statsType[2]));
        VBox cartePie = Style.carte(Style.texte("Répartition par type"), pieChart);
        HBox.setHgrow(cartePie, Priority.ALWAYS);

        // 2. BarChart par zone dans une carte blanche Style
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Zone");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Nombre de coupures");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Coupures par zone");

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Coupures");
        // les 5 premières zones qui ont des coupures
        String[] zones = this.coupures.stream().map(c -> String.valueOf(c.getIdZone()))
                .distinct().limit(5).toArray(String[]::new);
        for (int i = 0; i < zones.length; i++) {
            int nb = this.controller.getNbCoupuresZone(this.coupures, zones[i]);
            serie.getData().add(new XYChart.Data<>(zones[i], nb));
        }
        barChart.getData().add(serie);
        VBox carteBar = Style.carte(Style.texte("Coupures par zone"), barChart);
        HBox.setHgrow(carteBar, Priority.ALWAYS);

        HBox graphiques = new HBox(14, cartePie, carteBar);

        // 3. Classement fiabilité citoyens dans une carte blanche Style
        VBox boxTop = Style.carte(Style.texte("Top citoyens les plus fiables :"));
        ArrayList<Utilisateur> top = this.controller.getClassementFiabilite(this.utilisateurs);
        if (top.isEmpty()) {
            boxTop.getChildren().add(new Label("Aucune confirmation enregistrée pour le moment."));
        } else {
            for (int i = 0; i < top.size(); i++) {
                Utilisateur u = top.get(i);
                boxTop.getChildren().add(Style.texte((i + 1) + ". " + u.getNom() + " (" + u.getNbConfirmations() + " confirmations)"));
            }
        }

        VBox box = new VBox(14, graphiques, boxTop);
        box.setStyle(Style.PAGE);
        return box;
    }
}