package View;

import Service.ChatBotGestionnaire;
import models.Meteo;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;


public class ChatBotView {
    private  ChatBotGestionnaire gestionnaire;
    private  ArrayList<String> idsZones;

    private final BorderPane root = new BorderPane();
    private final VBox messages = new VBox(10);
    private final ScrollPane scroll = new ScrollPane(messages);
    private final TextField champQuestion = new TextField();
    private final Button boutonEnvoyer = new Button("Envoyer ➤");

    private final ComboBox<String> choixZone = new ComboBox<>();
    private final Label temperature = new Label("--");
    private final Label condition = new Label("Pas de donnée");
    private final Label majMeteo = new Label("");
    private final TextField champDate = new TextField();
    private final Button boutonMeteo = new Button("Rechercher météo");
    private final Label erreurDate = new Label();

    public ChatBotView(ChatBotGestionnaire gestionnaire) {
        this.gestionnaire = gestionnaire;
        this.idsZones = gestionnaire.getIdsZones();
        chargerFeuilleDeStyle();
        construire();
        if (!idsZones.isEmpty()) {
            choixZone.getSelectionModel().select(0);
            zoneChangee();                                    // affiche la meteo de la premiere zone
        }
        ajouterMessage("Bonjour ! Posez-moi une question sur les coupures de votre zone, "
                + "la consommation ou la météo.", false);
    }

    public BorderPane getRoot() { return root; }

    /** Selectionne une zone (par exemple celle de l'utilisateur connecte). */
    public void choisirZone(String idZone) {
        int i = idsZones.indexOf(idZone);
        if (i >= 0) {
            choixZone.getSelectionModel().select(i);
            zoneChangee();
        }
    }

    // ------------------------------------------------------------------ construction

    private void chargerFeuilleDeStyle() {
        URL css = getClass().getResource("/alertini.css");
        if (css != null) {
            root.getStylesheets().add(css.toExternalForm());
        } else if (new File("alertini.css").exists()) {          // secours : fichier a la racine du projet
            root.getStylesheets().add(new File("alertini.css").toURI().toString());
        } else {
            System.err.println("alertini.css introuvable : l'ecran s'affichera sans style.");
        }
    }

    private void construire() {
        root.getStyleClass().add("page");

        // ----- en-tete
        Label titre = new Label("Assistant virtuel Alertini");
        titre.getStyleClass().add("titre-page");
        Label sous = new Label("Posez vos questions sur l'électricité, les coupures ou la météo");
        sous.getStyleClass().add("sous-titre");
        VBox entete = new VBox(2, titre, sous);
        entete.setPadding(new Insets(0, 0, 14, 0));
        root.setTop(entete);

        // ----- carte de discussion (gauche)
        scroll.getStyleClass().add("zone-messages");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        messages.getStyleClass().add("liste-messages");
        messages.heightProperty().addListener((obs, ancien, nouveau) -> scroll.setVvalue(1.0));
        VBox.setVgrow(scroll, Priority.ALWAYS);

        champQuestion.setPromptText("Écrivez votre question ici...");
        champQuestion.getStyleClass().add("champ-texte");
        champQuestion.setOnAction(e -> envoyer());
        HBox.setHgrow(champQuestion, Priority.ALWAYS);
        boutonEnvoyer.getStyleClass().add("bouton-principal");
        boutonEnvoyer.setOnAction(e -> envoyer());
        HBox saisie = new HBox(10, champQuestion, boutonEnvoyer);
        saisie.setAlignment(Pos.CENTER);

        VBox carteChat = new VBox(12, scroll, saisie);
        carteChat.getStyleClass().add("carte");
        root.setCenter(carteChat);

        // ----- colonne de droite
        root.setRight(construireColonneDroite());
        BorderPane.setMargin(carteChat, new Insets(0, 16, 0, 0));
    }

    private VBox construireColonneDroite() {
        // --- carte meteo
        Label titreMeteo = new Label("Météo de la zone");
        titreMeteo.getStyleClass().add("titre-carte");

        for (String id : idsZones) choixZone.getItems().add(gestionnaire.getLibelleZone(id));
        choixZone.getStyleClass().add("liste-zones");
        choixZone.setMaxWidth(Double.MAX_VALUE);
        choixZone.setOnAction(e -> zoneChangee());

        temperature.getStyleClass().add("meteo-temperature");
        condition.getStyleClass().add("meteo-condition");
        majMeteo.getStyleClass().add("meteo-maj");
        VBox bloc = new VBox(2, temperature, condition, majMeteo);
        bloc.setAlignment(Pos.CENTER);

        champDate.setPromptText("Date (JJ/MM/AAAA)");
        champDate.getStyleClass().add("champ-texte");
        champDate.setOnAction(e -> rechercherMeteo());
        HBox.setHgrow(champDate, Priority.ALWAYS);
        boutonMeteo.getStyleClass().add("bouton-secondaire");
        boutonMeteo.setOnAction(e -> rechercherMeteo());
        boutonMeteo.setMinWidth(Button.USE_PREF_SIZE);          // evite que le texte soit tronque
        HBox ligneDate = new HBox(8, champDate, boutonMeteo);
        ligneDate.setAlignment(Pos.CENTER);

        erreurDate.getStyleClass().add("message-erreur");
        masquerErreur();

        VBox carteMeteo = new VBox(10, titreMeteo, choixZone, bloc, ligneDate, erreurDate);
        carteMeteo.getStyleClass().add("carte");

        // --- carte suggestions
        Label titreSugg = new Label("Questions suggérées");
        titreSugg.getStyleClass().add("titre-carte");
        VBox suggestions = new VBox(8, titreSugg);
        suggestions.getStyleClass().add("carte");
        for (String q : new String[]{"Y a-t-il une coupure dans ma zone ?", "Quand revient le courant ?",
                "Quelle est la météo à Tunis ?", "Comment confirmer une coupure ?", "Où aller pendant une coupure ?"}) {
            Button b = new Button(q);
            b.getStyleClass().add("suggestion");
            b.setOnAction(e -> { champQuestion.setText(q); envoyer(); });
            suggestions.getChildren().add(b);
        }

        VBox droite = new VBox(14, carteMeteo, suggestions);
        droite.setPrefWidth(330);
        droite.setMinWidth(330);
        return droite;
    }

    // ------------------------------------------------------------------ actions

    private String idZoneSelectionnee() {
        int i = choixZone.getSelectionModel().getSelectedIndex();
        return (i < 0 || i >= idsZones.size()) ? null : idsZones.get(i);
    }

    private void zoneChangee() {
        String id = idZoneSelectionnee();
        gestionnaire.setIdZoneCourante(id);
        masquerErreur();
        champDate.clear();
        afficherMeteo(id == null ? null : gestionnaire.getMeteoParZone(id));
    }

    private void rechercherMeteo() {
        String id = idZoneSelectionnee();
        String date = champDate.getText() == null ? "" : champDate.getText().trim();
        if (id == null) return;
        if (date.isEmpty()) {                                  // date vide : meteo la plus recente
            masquerErreur();
            afficherMeteo(gestionnaire.getMeteoParZone(id));
            return;
        }
        if (Meteo.parserDate(date) == null) {
            montrerErreur("Format attendu : JJ/MM/AAAA");
            return;
        }
        Meteo m = gestionnaire.getMeteoParZoneEtDate(id, date);
        if (m == null) {
            montrerErreur("Aucune météo enregistrée pour cette date.");
            return;
        }
        masquerErreur();
        afficherMeteo(m);
    }

    private void afficherMeteo(Meteo m) {
        temperature.setText(m == null ? "--" : String.format(Locale.US, "%.1f °C", m.getTemperatureC()));
        condition.setText(m == null ? "Pas de donnée" : m.getCondition());
        majMeteo.setText(m == null ? "" : "Mise à jour : " + m.getDateMaj());
    }

    private void montrerErreur(String texte) {
        erreurDate.setText(texte);
        erreurDate.setVisible(true);
        erreurDate.setManaged(true);
    }

    private void masquerErreur() {
        erreurDate.setText("");
        erreurDate.setVisible(false);
        erreurDate.setManaged(false);
    }

    private void envoyer() {
        String question = champQuestion.getText();
        if (question == null || question.trim().isEmpty()) {
            ajouterMessage("Veuillez saisir une question.", false);
            return;
        }
        ajouterMessage(question.trim(), true);
        champQuestion.clear();
        ajouterMessage(gestionnaire.repondre(question, idZoneSelectionnee()), false);
    }

    private void ajouterMessage(String texte, boolean moi) {
        Label bulle = new Label(texte);
        bulle.setWrapText(true);
        bulle.setMaxWidth(420);
        bulle.getStyleClass().addAll("bulle", moi ? "bulle-moi" : "bulle-bot");
        HBox ligne = new HBox(bulle);
        ligne.setAlignment(moi ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messages.getChildren().add(ligne);
    }
}
