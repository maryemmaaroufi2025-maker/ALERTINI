package View;

import Service.ChatBotGestionnaire;
import models.Meteo;

import java.util.ArrayList;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ChatBotView {

    private ChatBotGestionnaire gestionnaire;
    private BorderPane root;

    private ComboBox<String> comboGouvernorat;
    private Label lblTemperature;
    private Label lblDescription;
    private Label lblMiseAJour;
    private TextField champDate;
    private Button btnRechercherMeteo;

    private VBox zoneMessages;
    private ScrollPane scrollMessages;
    private TextField champQuestion;
    private Button btnEnvoyer;
    private FlowPane zoneQuestionsSuggerees;

    public ChatBotView(ChatBotGestionnaire gestionnaire) {
        this.gestionnaire = gestionnaire;
        this.root = new BorderPane();
        initialiserComposants();
        remplirListes();
        configurerEvenements();
    }

    private void initialiserComposants() {
        root.getStyleClass().add("root-container");

        Label titre = new Label("Assistant virtuel Alertini");
        titre.getStyleClass().add("titre-principal");
        Label sousTitre = new Label("Posez vos questions sur l'électricité, les coupures ou la météo");
        sousTitre.getStyleClass().add("sous-titre");
        VBox zoneTitre = new VBox(titre, sousTitre);
        zoneTitre.getStyleClass().add("zone-titre");
        root.setTop(zoneTitre);

        zoneMessages = new VBox();
        zoneMessages.getStyleClass().add("zone-messages");
        scrollMessages = new ScrollPane(zoneMessages);
        scrollMessages.setFitToWidth(true);
        scrollMessages.getStyleClass().add("scroll-messages");
        VBox.setVgrow(scrollMessages, Priority.ALWAYS);
        zoneMessages.heightProperty().addListener((obs, ancien, nouveau) -> scrollMessages.setVvalue(1.0));
        ajouterMessage("Bonjour ! Posez-moi une question sur les coupures de votre zone, la consommation ou la météo.", false);

        champQuestion = new TextField();
        champQuestion.setPromptText("Écrivez votre question ici...");
        champQuestion.getStyleClass().add("champ-question");
        champQuestion.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(champQuestion, Priority.ALWAYS);

        btnEnvoyer = new Button("Envoyer");
        btnEnvoyer.getStyleClass().add("bouton-envoyer");

        HBox barreSaisie = new HBox(champQuestion, btnEnvoyer);
        barreSaisie.getStyleClass().add("barre-saisie");

        VBox carteChat = new VBox(scrollMessages, barreSaisie);
        carteChat.getStyleClass().add("carte");
        HBox.setHgrow(carteChat, Priority.ALWAYS);

        Label titreMeteo = new Label("Météo de la zone");
        titreMeteo.getStyleClass().add("carte-titre");

        comboGouvernorat = new ComboBox<>();
        comboGouvernorat.setMaxWidth(Double.MAX_VALUE);

        lblTemperature = new Label("-");
        lblTemperature.getStyleClass().add("temperature");
        lblDescription = new Label("-");
        lblDescription.getStyleClass().add("condition");
        lblMiseAJour = new Label("");
        lblMiseAJour.getStyleClass().add("mise-a-jour");

        VBox blocTemperature = new VBox(lblTemperature, lblDescription, lblMiseAJour);
        blocTemperature.getStyleClass().add("bloc-temperature");

        champDate = new TextField();
        champDate.setPromptText("Date (JJ/MM/AAAA)");
        champDate.getStyleClass().add("champ-question");
        HBox.setHgrow(champDate, Priority.ALWAYS);
        champDate.setMaxWidth(Double.MAX_VALUE);

        btnRechercherMeteo = new Button("Rechercher météo");
        btnRechercherMeteo.getStyleClass().add("bouton-secondaire");

        HBox barreDate = new HBox(champDate, btnRechercherMeteo);
        barreDate.getStyleClass().add("barre-date");

        VBox carteMeteo = new VBox(titreMeteo, comboGouvernorat, blocTemperature, barreDate);
        carteMeteo.getStyleClass().add("carte");
        carteMeteo.getStyleClass().add("carte-droite");

        Label titreQuestions = new Label("Questions suggérées");
        titreQuestions.getStyleClass().add("carte-titre");

        zoneQuestionsSuggerees = new FlowPane();
        zoneQuestionsSuggerees.getStyleClass().add("zone-chips");

        VBox carteQuestions = new VBox(titreQuestions, zoneQuestionsSuggerees);
        carteQuestions.getStyleClass().add("carte");
        carteQuestions.getStyleClass().add("carte-droite");

        VBox colonneDroite = new VBox(carteMeteo, carteQuestions);
        colonneDroite.getStyleClass().add("colonne-droite");
        colonneDroite.setPrefWidth(300);
        colonneDroite.setMinWidth(300);
        colonneDroite.setMaxWidth(300);

        HBox contenu = new HBox(carteChat, colonneDroite);
        contenu.getStyleClass().add("contenu");
        root.setCenter(contenu);
    }

    private void remplirListes() {
        ArrayList<String> questions = gestionnaire.getListeQuestions();
        ArrayList<String> dejaVues = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            String q = questions.get(i);
            if (!dejaVues.contains(q)) {
                dejaVues.add(q);
                Button chip = new Button(q);
                chip.getStyleClass().add("chip");
                chip.setOnAction(e -> envoyerQuestion(q));
                zoneQuestionsSuggerees.getChildren().add(chip);
            }
        }

        ArrayList<Meteo> meteos = gestionnaire.getListeMeteo();
        for (int i = 0; i < meteos.size(); i++) {
            Meteo m = meteos.get(i);
            String zone = m.getGouvernorat() + " - " + m.getDelegation();
            if (!comboGouvernorat.getItems().contains(zone)) {
                comboGouvernorat.getItems().add(zone);
            }
        }

        if (!comboGouvernorat.getItems().isEmpty()) {
            comboGouvernorat.getSelectionModel().selectFirst();
            afficherMeteoSelectionnee();
        }
    }

    private void configurerEvenements() {
        btnEnvoyer.setOnAction(e -> traiterEnvoiQuestion());
        champQuestion.setOnAction(e -> traiterEnvoiQuestion());

        comboGouvernorat.setOnAction(e -> afficherMeteoSelectionnee());

        btnRechercherMeteo.setOnAction(e -> rechercherMeteoParDate());
        champDate.setOnAction(e -> rechercherMeteoParDate());
    }

    private void traiterEnvoiQuestion() {
        String question = champQuestion.getText();
        envoyerQuestion(question);
        champQuestion.setText("");
    }

    private void envoyerQuestion(String question) {
        if (question == null || question.trim().equals("")) {
            return;
        }
        ajouterMessage(question, true);
        ajouterMessage(gestionnaire.repondre(question), false);
    }

    private void ajouterMessage(String texte, boolean estUtilisateur) {
        Label bulle = new Label(texte);
        bulle.setWrapText(true);
        bulle.setMaxWidth(420);
        if (estUtilisateur) {
            bulle.getStyleClass().add("bulle-utilisateur");
        } else {
            bulle.getStyleClass().add("bulle-assistant");
        }

        HBox ligne = new HBox(bulle);
        if (estUtilisateur) {
            ligne.setAlignment(Pos.CENTER_RIGHT);
        } else {
            ligne.setAlignment(Pos.CENTER_LEFT);
        }
        zoneMessages.getChildren().add(ligne);
    }

    // partie de la création de l'affichage des informations météo de la zone sélectionnée
    private void afficherMeteoSelectionnee() {
        String zoneChoisie = comboGouvernorat.getValue();
        if (zoneChoisie == null || zoneChoisie.equals("")) {
            return;
        }

        Meteo derniere = null;
        ArrayList<Meteo> meteos = gestionnaire.getListeMeteo();
        for (int i = 0; i < meteos.size(); i++) {
            Meteo m = meteos.get(i);
            if (zoneChoisie.equals(m.getGouvernorat() + " - " + m.getDelegation())) {
                derniere = m;
            }
        }

        afficherMeteo(derniere);
    }

    private void rechercherMeteoParDate() {
        String zoneChoisie = comboGouvernorat.getValue();
        String dateSaisie = champDate.getText();
        if (zoneChoisie == null || dateSaisie == null || dateSaisie.trim().equals("")) {
            afficherMeteoSelectionnee();
            return;
        }

        Meteo trouvee = null;
        ArrayList<Meteo> meteos = gestionnaire.getListeMeteo();
        for (int i = 0; i < meteos.size(); i++) {
            Meteo m = meteos.get(i);
            if (zoneChoisie.equals(m.getGouvernorat() + " - " + m.getDelegation())
                    && dateSaisie.trim().equals(m.getDateMaj())) {
                trouvee = m;
            }
        }

        afficherMeteo(trouvee);
    }

    private void afficherMeteo(Meteo m) {
        if (m == null) {
            lblTemperature.setText("-");
            lblDescription.setText("Pas de donnée pour cette date");
            lblMiseAJour.setText("");
        } else {
            lblTemperature.setText(m.getTemperatureC() + " °C");
            lblDescription.setText(m.getCondition());
            lblMiseAJour.setText("Mis à jour : " + m.getDateMaj());
        }
    }

    // partie de la création du getter getRoot() utilisé par ChatBotDemoApp
    public BorderPane getRoot() {
        return root;
    }
}