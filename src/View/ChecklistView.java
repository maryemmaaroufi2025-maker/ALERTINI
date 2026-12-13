package View;

import Service.AppareilDAO;
import models.*;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ChecklistView extends BorderPane {

    private final Checklist checklist;
    private final AppareilDAO appareilDAO;
    private final ObservableList<LigneChecklist> lignesObservable;

    private ComboBox<Appareil> comboAppareils;
    private TextField txtHeuresParJour;
    private TableView<LigneChecklist> tableChecklist;
    private ProgressBar progressQuota;
    private Label lblStatsQuota;
    private Label lblAlerte;

    public ChecklistView() {
        this.checklist = new Checklist(); // Quota 350 kWh par défaut (RG6)
        this.appareilDAO = new AppareilDAO();
        this.lignesObservable = FXCollections.observableArrayList();

        construireInterface();
        actualiserIndicateurs();
    }

    private void construireInterface() {
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: #F4F7F6;");

        // --- HAUT : Logo, Titre et Jauge de Quota (RG6) ---
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(15));
        topBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        ImageView logoView = new ImageView(new Image(new java.io.File("data/icone.jpg").toURI().toString()));        logoView.setFitHeight(48);
        logoView.setPreserveRatio(true);

        Label lblTitre = new Label("Checklist Énergétique & Suivi du Quota Mensuel");
        lblTitre.setFont(Font.font("System", FontWeight.BOLD, 20));
        lblTitre.setTextFill(Color.web("#1B4332"));

        HBox enteteTitre = new HBox(12, logoView, lblTitre);
        enteteTitre.setAlignment(Pos.CENTER_LEFT);

        lblStatsQuota = new Label();
        lblStatsQuota.setFont(Font.font("System", FontWeight.BOLD, 14));

        progressQuota = new ProgressBar(0);
        progressQuota.setPrefWidth(Double.MAX_VALUE);
        progressQuota.setPrefHeight(22);

        lblAlerte = new Label();
        lblAlerte.setWrapText(true);
        lblAlerte.setPadding(new Insets(10));
        lblAlerte.setMaxWidth(Double.MAX_VALUE);
        lblAlerte.setFont(Font.font("System", FontWeight.BOLD, 13));

        topBox.getChildren().addAll(enteteTitre, lblStatsQuota, progressQuota, lblAlerte);
        this.setTop(topBox);

        // --- CENTRE : Formulaire d'ajout + Tableau ---
        VBox centerBox = new VBox(15);
        centerBox.setPadding(new Insets(15, 0, 0, 0));

        HBox formAjout = new HBox(10);
        formAjout.setAlignment(Pos.CENTER_LEFT);
        formAjout.setPadding(new Insets(12));
        formAjout.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        comboAppareils = new ComboBox<>();
        comboAppareils.setPromptText("Choisir un appareil...");
        comboAppareils.setPrefWidth(220);
        comboAppareils.getItems().addAll(appareilDAO.chargerAppareils());
        if (!comboAppareils.getItems().isEmpty()) {
            comboAppareils.getSelectionModel().selectFirst();
        }

        txtHeuresParJour = new TextField();
        txtHeuresParJour.setPromptText("Heures / jour (ex: 3.5)");
        txtHeuresParJour.setPrefWidth(135);

        Button btnAjouter = new Button("+ Ajouter à ma checklist");
        btnAjouter.setStyle("-fx-background-color: #2D6A4F; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAjouter.setOnAction(e -> ajouterLigneAction());

        Button btnNouvelAppareil = new Button("Nouvel appareil CSV");
        btnNouvelAppareil.setStyle("-fx-background-color: #40916C; -fx-text-fill: white; -fx-cursor: hand;");
        btnNouvelAppareil.setOnAction(e -> ouvrirDialogNouvelAppareil());

        formAjout.getChildren().addAll(new Label("Appareil :"), comboAppareils, new Label("Durée :"), txtHeuresParJour, btnAjouter, btnNouvelAppareil);

        tableChecklist = new TableView<>(lignesObservable);
        tableChecklist.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableChecklist.setPlaceholder(new Label("Aucun appareil ajouté. Sélectionnez un appareil ci-dessus pour estimer votre consommation."));

        TableColumn<LigneChecklist, String> colNom = new TableColumn<>("Appareil");
        colNom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAppareil().getNom()));

        TableColumn<LigneChecklist, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(cell -> {
            Appareil a = cell.getValue().getAppareil();
            String type = (a instanceof AppareilThermique)
                    ? "Thermique (x" + ((AppareilThermique) a).getCoefficientEte() + ")"
                    : "Standard";
            return new SimpleStringProperty(type);
        });

        TableColumn<LigneChecklist, Number> colPuissance = new TableColumn<>("Puissance (W)");
        colPuissance.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getAppareil().getPuissanceW()));

        TableColumn<LigneChecklist, Number> colHeures = new TableColumn<>("Heures / jour");
        colHeures.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getHeuresParJour()));

        TableColumn<LigneChecklist, String> colConso = new TableColumn<>("Conso. Mensuelle (kWh)");
        colConso.setCellValueFactory(cell -> new SimpleStringProperty(
                String.format("%.2f kWh", cell.getValue().getConsommationMensuelle())));

        tableChecklist.getColumns().addAll(colNom, colType, colPuissance, colHeures, colConso);
        VBox.setVgrow(tableChecklist, Priority.ALWAYS);

        Button btnSupprimer = new Button("Supprimer l'appareil sélectionné");
        btnSupprimer.setStyle("-fx-background-color: #D90429; -fx-text-fill: white; -fx-cursor: hand;");
        btnSupprimer.setOnAction(e -> supprimerLigneAction());

        centerBox.getChildren().addAll(formAjout, tableChecklist, btnSupprimer);
        this.setCenter(centerBox);
    }

    private void ajouterLigneAction() {
        Appareil selection = comboAppareils.getValue();
        if (selection == null) {
            afficherErreur("Veuillez sélectionner un appareil dans la liste.");
            return;
        }

        try {
            double heures = Double.parseDouble(txtHeuresParJour.getText().trim().replace(",", "."));
            LigneChecklist nouvelleLigne = new LigneChecklist(selection, heures); // RG12
            checklist.ajouterLigne(nouvelleLigne);
            lignesObservable.add(nouvelleLigne);
            txtHeuresParJour.clear();
            actualiserIndicateurs();
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez saisir un nombre valide pour les heures par jour (ex: 2.5).");
        } catch (IllegalArgumentException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void supprimerLigneAction() {
        LigneChecklist selection = tableChecklist.getSelectionModel().getSelectedItem();
        if (selection != null) {
            checklist.supprimerLigne(selection);
            lignesObservable.remove(selection);
            actualiserIndicateurs();
        } else {
            afficherErreur("Veuillez sélectionner une ligne dans le tableau à supprimer.");
        }
    }

    private void actualiserIndicateurs() {
        double total = checklist.calculerTotal();
        double quota = checklist.getQuotaMensuel();
        double pourcentage = checklist.calculerPourcentage();

        lblStatsQuota.setText(String.format("Consommation estimée : %.2f kWh / %.0f kWh (%.1f%%)", total, quota, pourcentage));
        progressQuota.setProgress(Math.min(pourcentage / 100.0, 1.0));
        lblAlerte.setText(checklist.genererAlerte());

        if (pourcentage >= 100.0) {
            progressQuota.setStyle("-fx-accent: #D90429;");
            lblAlerte.setStyle("-fx-background-color: #FFE5E5; -fx-text-fill: #9B0000; -fx-background-radius: 6; -fx-border-color: #D90429; -fx-border-radius: 6;");
        } else if (pourcentage >= 80.0) {
            progressQuota.setStyle("-fx-accent: #F77F00;");
            lblAlerte.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #B35900; -fx-background-radius: 6; -fx-border-color: #F77F00; -fx-border-radius: 6;");
        } else {
            progressQuota.setStyle("-fx-accent: #2D6A4F;");
            lblAlerte.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #1B4332; -fx-background-radius: 6; -fx-border-color: #2D6A4F; -fx-border-radius: 6;");
        }
    }

    private void ouvrirDialogNouvelAppareil() {
        Dialog<Appareil> dialog = new Dialog<>();
        dialog.setTitle("Nouvel appareil");
        dialog.setHeaderText("Ajouter un appareil au catalogue CSV");

        ButtonType btnValiderType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValiderType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txtNom = new TextField();
        txtNom.setPromptText("Ex: Four électrique");
        TextField txtPuissance = new TextField();
        txtPuissance.setPromptText("Ex: 2200");
        ComboBox<String> comboType = new ComboBox<>(FXCollections.observableArrayList("STANDARD", "THERMIQUE"));
        comboType.setValue("STANDARD");
        TextField txtCoeff = new TextField("1.2");
        txtCoeff.setDisable(true);

        comboType.setOnAction(e -> txtCoeff.setDisable(!"THERMIQUE".equals(comboType.getValue())));

        grid.add(new Label("Nom de l'appareil :"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Puissance (Watts) :"), 0, 1);
        grid.add(txtPuissance, 1, 1);
        grid.add(new Label("Catégorie :"), 0, 2);
        grid.add(comboType, 1, 2);
        grid.add(new Label("Coefficient été :"), 0, 3);
        grid.add(txtCoeff, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bouton -> {
            if (bouton == btnValiderType) {
                try {
                    String nom = txtNom.getText().trim();
                    if (nom.isEmpty()) throw new IllegalArgumentException("Le nom est obligatoire.");
                    double puissance = Double.parseDouble(txtPuissance.getText().trim().replace(",", "."));
                    int nouvelId = comboAppareils.getItems().size() + 1;

                    if ("THERMIQUE".equals(comboType.getValue())) {
                        double coeff = Double.parseDouble(txtCoeff.getText().trim().replace(",", "."));
                        return new AppareilThermique(nouvelId, nom, puissance, coeff);
                    } else {
                        return new AppareilStandard(nouvelId, nom, puissance);
                    }
                } catch (Exception ex) {
                    afficherErreur("Saisie invalide : " + ex.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nouvelAppareil -> {
            appareilDAO.ajouterAppareil(nouvelAppareil);
            comboAppareils.getItems().add(nouvelAppareil);
            comboAppareils.setValue(nouvelAppareil);
        });
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de saisie");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}