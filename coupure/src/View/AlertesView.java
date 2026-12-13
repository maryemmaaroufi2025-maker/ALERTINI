package View;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import models.Coupure;
import models.CoupureImprevue;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import java.time.format.DateTimeFormatter;
import java.io.File;
import java.util.function.Supplier;

public final class AlertesView extends VBox {
    private final AlertesController controller;
    private final ListView<Coupure> liste = new ListView<>();
    private final Label heure = new Label();
    private static final DateTimeFormatter FORMAT_HORLOGE = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm:ss");
    private final TextField remarque = new TextField();
    private final Label statut = new Label();
    private final Label message = new Label();

    private final ComboBox<String> region = new ComboBox<>();
    private final ComboBox<String> ville = new ComboBox<>();
    private final ComboBox<Integer> quartier = new ComboBox<>();
    private final ComboBox<String> categorie = new ComboBox<>();
    private boolean remplir;

    public AlertesView(AlertesController controller) {
        super(10);
        this.controller = controller;
        setPadding(new Insets(14, 24, 18, 24));
        getStyleClass().add("alertini");
        getStylesheets().add(AlertesView.class.getResource("visuel/theme.css").toExternalForm());
        afficherHeure();
        remarque.setPromptText("Remarque facultative");
        message.visibleProperty().bind(message.textProperty().isNotEmpty());
        message.managedProperty().bind(message.visibleProperty());
        message.setWrapText(true);
        heure.getStyleClass().add("horloge");
        statut.getStyleClass().add("compteur");

        Button signaler = bouton("Signaler une coupure", () -> controller.contribuer(quartier.getValue() == null ? 0 : quartier.getValue(), remarque.getText()));
        Button confirmer = bouton("Chez moi aussi", () -> controller.confirmer(selection()));
        Button retour = bouton("Signaler le retour", () -> controller.terminer(selection(), controller.maintenant().toString()));
        signaler.getStyleClass().add("primaire");
        TilePane actions = new TilePane(10, 6, signaler, confirmer, retour);
        actions.setPrefColumns(controller.estAdmin() ? 4 : 3);
        for (var b : actions.getChildren()) ((Button)b).setMaxWidth(Double.MAX_VALUE);
        if (controller.estAdmin()) actions.getChildren().add(bouton("Importer un CSV", this::choisirCsv));
        liste.getSelectionModel().selectedItemProperty().addListener((obs, avant, c) -> {
            if (c != null) message.setText("Début et fin estimés ou enregistrés : " + controller.estimation(c));
        });
        Label titrePage = new Label("Coupures d’électricité");
        titrePage.getStyleClass().add("titre-page");
        region.getItems().setAll(controller.regions());
        region.setPromptText("Tous les gouvernorats");
        ville.setPromptText("Toutes les villes");
        quartier.setPromptText("Tous les quartiers");
        quartier.setConverter(new javafx.util.StringConverter<Integer>() {
            public String toString(Integer id) { return id == null ? "" : controller.quartier(id) + " · " + id; }
            public Integer fromString(String texte) { return null; }
        });
        categorie.getItems().setAll("Toutes", "Terminées", "En cours", "À venir");
        categorie.setValue("Toutes");
        int initial = controller.zoneInitiale();
        if (initial > 0) region.setValue(controller.region(initial));
        remplirVilles();
        if (initial > 0) ville.setValue(controller.ville(initial));
        remplirQuartiers();
        if (initial > 0) quartier.setValue(initial);
        region.setOnAction(e -> {
            if (remplir) return;
            remplir = true;
            remplirVilles();
            remplirQuartiers();
            remplir = false;
            actualiser();
        });
        ville.setOnAction(e -> {
            if (remplir) return;
            remplir = true;
            remplirQuartiers();
            remplir = false;
            actualiser();
        });
        quartier.setOnAction(e -> { if (!remplir) actualiser(); });
        categorie.setOnAction(e -> actualiser());
        Button toutesZones = new Button("Toutes les zones");
        toutesZones.setOnAction(e -> {
            remplir = true;
            region.setValue(null);
            remplirVilles();
            remplirQuartiers();
            remplir = false;
            actualiser();
        });
        FlowPane filtres = new FlowPane(12, 7, champ("Gouvernorat", region), champ("Ville / délégation", ville), champ("Quartier", quartier), toutesZones, champ("Catégorie", categorie));
        filtres.setRowValignment(javafx.geometry.VPos.BOTTOM);
        liste.setPlaceholder(new Label("Aucune coupure pour ces filtres."));
        liste.setPrefHeight(168);
        liste.setMinHeight(100);
        liste.setCellFactory(v -> new ListCell<Coupure>() {
            @Override protected void updateItem(Coupure c, boolean vide) {
                super.updateItem(c, vide);
                setText(null);
                setGraphic(null);
                if (vide || c == null) return;
                Label titre = new Label(controller.quartier(c.getIdZone()) + " · " + controller.periode(c, controller.maintenant()) + " · " + c.getStatut());
                titre.getStyleClass().add("titre-carte");
                String depuis = c.getDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));
                VBox carte = new VBox(5, titre, new Label("Début : " + depuis));
                if (c instanceof CoupureImprevue incident) {
                    int n = incident.getNbConfirmations();
                    carte.getChildren().add(new Label("1 signalement initial · " + n
                            + (n > 1 ? " confirmations" : " confirmation") + " · "
                            + (1 + n) + (n == 0 ? " citoyen au total" : " citoyens au total")));
                }
                if (!(c instanceof CoupureImprevue)) carte.getChildren().add(new Label(controller.confirmations(c) + " confirmation(s)"));
                carte.setPadding(new Insets(8));
                carte.getStyleClass().add("carte");
                carte.prefWidthProperty().bind(liste.widthProperty().subtract(28));
                setGraphic(carte);
            }
        });
        var minuterie = new Timeline(new KeyFrame(javafx.util.Duration.seconds(5), e -> actualiser()));
        var horloge = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> afficherHeure()));
        horloge.setCycleCount(Timeline.INDEFINITE);
        minuterie.setCycleCount(Timeline.INDEFINITE);
        sceneProperty().addListener((obs, avant, scene) -> {
            if (scene == null) {
                minuterie.stop();
                horloge.stop();
            } else {
                afficherHeure();
                horloge.play();
                minuterie.play();
            }
        });
        StackPane cadran = new StackPane(heure);
        getChildren().addAll(titrePage, filtres, statut, liste,
                cadran, remarque, actions, message);
        VBox.setVgrow(liste, Priority.ALWAYS);
        actualiser();
    }
    private VBox champ(String titre, ComboBox<?> choix) {
        Label etiquette = new Label(titre);
        etiquette.setLabelFor(choix);
        etiquette.getStyleClass().add("etiquette");
        choix.setPrefWidth(170);
        return new VBox(4, etiquette, choix);
    }
    private void remplirVilles() {
        ville.setValue(null);
        ville.getItems().setAll(controller.villes(region.getValue()));
    }
    private void remplirQuartiers() {
        quartier.setValue(null);
        quartier.getItems().setAll(controller.quartiers(region.getValue(), ville.getValue()));
    }
    private void afficherHeure() {
        heure.setText(controller.maintenant().format(FORMAT_HORLOGE));
    }

    private void actualiser() {
        var actives = controller.rechercher(region.getValue(), ville.getValue(), quartier.getValue(), categorie.getValue());
        if (!liste.getItems().equals(actives)) {
            Coupure avant = liste.getSelectionModel().getSelectedItem();
            liste.getItems().setAll(actives);
            message.setText("");
            if (actives.size() == 1) liste.getSelectionModel().selectFirst();
            else if (avant != null && actives.contains(avant)) liste.getSelectionModel().select(avant);
        }
        liste.refresh();
        statut.setText("Coupures affichées · " + actives.size());
    }
    private Coupure selection() {
        Coupure c = liste.getSelectionModel().getSelectedItem();
        if (c == null) throw new IllegalArgumentException("Sélectionnez une coupure dans la liste.");
        return c;
    }
    private Button bouton(String titre, Supplier<String> action) {
        Button b = new Button(titre);
        b.setOnAction(e -> {
            try {
                String reponse = action.get();
                actualiser();
                message.setText(reponse);
            } catch (IllegalArgumentException ex) { message.setText(ex.getMessage()); }
        });
        return b;
    }
    private String choisirCsv() {
        FileChooser choix = new FileChooser();
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
        File fichier = choix.showOpenDialog(getScene().getWindow());
        return fichier == null ? "Import annulé." : controller.importer(fichier.toPath());
    }
}
