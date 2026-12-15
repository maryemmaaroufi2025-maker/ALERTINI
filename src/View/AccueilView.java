package View;

import Service.AppSessionService;
import Service.AuthService;
import Service.ChatBotGestionnaire;
import Service.LieuStatService;
import Service.NotificationService;
import Service.UtilisateurDAO;
import javafx.scene.Node;                      // n'importe quel élément affichable
import javafx.scene.Parent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ComboBox;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;           // boutons en ligne, avec retour à la ligne
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.*;

import java.time.LocalDate;
import java.util.ArrayList;

public class AccueilView {

    private final AppSessionService session;               // qui est connecté
    private final NotificationService notificationService; // les messages
    private ChecklistView vueChecklist;                    // gardée pour ne pas perdre la saisie

    public AccueilView(AppSessionService session, NotificationService notificationService) {
        this.session = session;
        this.notificationService = notificationService;
    }

    public Parent creer() {
        int id = session.getIdUtilisateur();
        Zone zone = AuthService.getConnecte().getZone();   // zone de la personne

        // ----- Cartes : état de la zone (Membre 3) et météo (Membre 4) -----
        HBox cartes = new HBox(12,
                Style.carte(Style.texte("État de votre zone : " + zone.getQuartier()),
                        new Label(MainApp.getCoupures().getStatutZone(zone.getIdZone()))),
                Style.carte(Style.texte("Météo"), new Label(resumeMeteo(zone))));



        // ----- Notifications -----
        Label compteur = Style.texte("Notifications non lues : "
                + notificationService.getNonLues(id).size());

        ListView<String> liste = new ListView<>();
        liste.setStyle(Style.CADRE);
        liste.setPrefHeight(250);
        liste.setPlaceholder(new Label("Aucune notification affichée"));

        Button ouvrir = Style.boutonPrincipal("Ouvrir mes notifications");
        ouvrir.setOnAction(e -> {
            for (Notification n : notificationService.getNonLues(id)) {
                liste.getItems().add(n.getMessage());
            }
            notificationService.marquerToutesCommeLues(id);   // marquées « lues » à l'ouverture
            compteur.setText("Notifications non lues : 0");
            ouvrir.setDisable(true);
        });

        FlowPane boutons = new FlowPane(10, 10, ouvrir);   // 10 = espace entre les boutons
        VBox page = new VBox(14, Style.titre("Bonjour " + session.getNom()), cartes);
        boolean citoyen = "CITOYEN".equals(AuthService.getConnecte().getRole());
        GridPane services = new GridPane();
        if (citoyen) {
            Label bienvenue = new Label("Bienvenue sur ALERTINI");
            page.getChildren().clear();
            Button profil = Style.boutonSecondaire("Mon profil");
            profil.setOnAction(e -> MainApp.afficher("profil"));
            Button quitter = Style.boutonSecondaire("Se déconnecter");
            quitter.setOnAction(e -> MainApp.deconnecter());
            Label marque = new Label("⚡  ALERTINI");
            marque.setStyle("-fx-text-fill: #104c35; -fx-font-weight: bold; -fx-font-size: 20px;");
            marque.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(marque, Priority.ALWAYS);
            HBox bandeau = new HBox(10, marque, profil, quitter);
            bandeau.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            bandeau.setStyle("-fx-background-color: #f8fbf5; -fx-padding: 10 16; -fx-background-radius: 10;");
            bienvenue.setStyle("-fx-font-family: Georgia; -fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: white;");
            Label presentation = new Label("Suivez les coupures d’électricité dans votre quartier, signalez une interruption "
                    + "et retrouvez les alertes et les offres de vos partenaires locaux.");
            presentation.setWrapText(true);
            presentation.setMaxWidth(830);
            presentation.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            presentation.setStyle("-fx-font-size: 17px; -fx-text-fill: #f3faf2;");
            VBox introduction = new VBox(8, bienvenue, presentation);
            introduction.setAlignment(javafx.geometry.Pos.CENTER);
            introduction.setStyle("-fx-background-color: linear-gradient(to right, #0d462c, #175b38, #0d462c); -fx-padding: 20 26;");
            page.getChildren().addAll(bandeau, introduction);
            cartes.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
            services.setHgap(10);
            services.setVgap(10);
            for (int i = 0; i < 4; i++) {
                ColumnConstraints colonne = new ColumnConstraints();
                colonne.setPercentWidth(25);
                services.getColumnConstraints().add(colonne);
            }
            VBox notifications = new VBox(14, Style.titre("Mes notifications"), notificationsCitoyen(id, page, zone), cartes);
            notifications.setStyle(Style.CADRE + "-fx-padding: 16;");
            notifications.setMinWidth(0);
            GridPane colonnes = new GridPane();
            colonnes.setHgap(14);
            for (int i = 0; i < 2; i++) {
                ColumnConstraints colonne = new ColumnConstraints();
                colonne.setPercentWidth(50);
                colonnes.getColumnConstraints().add(colonne);
            }
            ScrollPane gauche = new ScrollPane(notifications);
            gauche.setFitToWidth(true);
            gauche.setFitToHeight(true);
            gauche.setMinWidth(0);
            gauche.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
            colonnes.addRow(0, gauche, panneauAnnonces());
            VBox.setVgrow(colonnes, Priority.ALWAYS);
            colonnes.setMinHeight(0);
            page.getChildren().addAll(colonnes, services);
        } else {
            page.getChildren().addAll(compteur, liste, boutons);
        }

        page.setStyle(Style.PAGE);



        // ----- Un bouton par partie -----
        ajouterBouton(boutons, "Coupures", () -> montrer(page, new AlertesView(
                new AlertesController(MainApp.getCoupures(), id, zone.getIdZone(), session.estAdmin()))));

        ajouterBouton(boutons, "Ma checklist", () -> {
            if (vueChecklist == null) vueChecklist = new ChecklistView(); // créée une fois
            montrer(page, vueChecklist);
        });

        ajouterBouton(boutons, "Assistant et météo", () -> {
            ChatBotView chat = new ChatBotView(MainApp.getAssistant());
            String idMeteo = zoneMeteo(zone);              // zone météo de la personne
            if (idMeteo != null) chat.choisirZone(idMeteo);
            montrer(page, chat.getRoot());
        });

        ajouterBouton(boutons, "Lieux et statistiques", () -> montrer(page, new ServicesStatsView(
                new ServicesStatsController(new LieuStatService()),
                new ArrayList<>(MainApp.getCoupures().toutesLesCoupures()),
                new ArrayList<>(new UtilisateurDAO().lister())).getView()));

        if (!citoyen) ajouterBouton(boutons, "Mon profil", () -> MainApp.afficher("profil"));


        if (session.estAdmin()) {   // réservé à l'administrateur
            ajouterBouton(boutons, "Tableau de bord", () -> {
                Scene scene = page.getScene();
                scene.setRoot(new AdminDashboardView(notificationService,
                        () -> scene.setRoot(creer())).creer());
            });
        }

        if (!citoyen) ajouterBouton(boutons, "Se déconnecter", MainApp::deconnecter);


        if (citoyen) {
            boutons.getChildren().remove(ouvrir);
            var raccourcis = new ArrayList<>(boutons.getChildren());
            boutons.getChildren().clear();
            for (int i = 0; i < raccourcis.size(); i++) {
                Button raccourci = (Button) raccourcis.get(i);
                raccourci.setMaxWidth(Double.MAX_VALUE);
                raccourci.setWrapText(true);
                raccourci.setMinHeight(56);
                services.add(raccourci, i, 0);
            }
        }
        return page;
    }

    // L’aperçu se lit dès l’accueil. Ouvrir la liste marque les messages présentés comme lus.
    private VBox notificationsCitoyen(int id, VBox page, Zone zone) {
        VBox bloc = new VBox(9);
        var messages = notificationService.getNonLues(id);
        if (messages.isEmpty()) {
            bloc.getChildren().add(new Label("Aucune nouvelle notification"));
            return bloc;
        }
        messages.sort(java.util.Comparator.comparing(Notification::getDate)
                .thenComparingInt(Notification::getIdNotification).reversed());
        var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
        Notification derniere = messages.get(0);
        Label texte = Style.texte(derniere.getMessage());
        texte.setWrapText(true);
        bloc.setStyle("-fx-background-color: #fff4d8; -fx-border-color: #e7bb62; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 16;");
        Button coupures = Style.boutonPrincipal("Voir les coupures");
        coupures.setOnAction(e -> montrer(page, new AlertesView(new AlertesController(
                MainApp.getCoupures(), id, zone.getIdZone(), session.estAdmin()))));
        Button lire = Style.boutonSecondaire("Ouvrir mes notifications (" + messages.size() + ")");
        lire.setOnAction(e -> {
            VBox contenu = new VBox(12);
            for (Notification n : messages) {
                Label message = new Label(n.getMessage());
                message.setWrapText(true);
                contenu.getChildren().add(Style.carte(Style.texte(n.getDate().format(format)), message));
            }
            ScrollPane lecture = new ScrollPane(contenu);
            lecture.setFitToWidth(true);
            montrer(page, lecture);
            messages.forEach(Notification::marquerCommeLue);
        });
        bloc.getChildren().addAll(Style.texte("Dernière notification"), new Label(derniere.getDate().format(format)),
                texte, new FlowPane(8, 8, coupures, lire));
        return bloc;
    }

    // Offres fixes de démonstration, affichées uniquement sur l’accueil citoyen.
    private VBox panneauAnnonces() {
        ComboBox<String> filtre = new ComboBox<>();
        filtre.getItems().addAll("Toutes", "Produit", "Service");
        filtre.setValue("Toutes");
        filtre.setAccessibleText("Catégorie des annonces partenaires");
        VBox cartes = new VBox(8);
        ajouterOffre(cartes, filtre, "Kit solaire résidentiel", "Produit", "Ariana", "solaire.jpg", "+216 XX XXX 001", "solaire.example");
        ajouterOffre(cartes, filtre, "Dépannage électroménager", "Service", "Tunis", "depannage.jpg", "+216 XX XXX 002", "depannage.example");
        ajouterOffre(cartes, filtre, "Lampe rechargeable de secours", "Produit", "Ben Arous", "lampe.jpg", "+216 XX XXX 003", "eclairage.example");
        ajouterOffre(cartes, filtre, "Entretien de panneaux photovoltaïques", "Service", "Sfax", "solaire.jpg", "+216 XX XXX 004", "entretien.example");
        ajouterOffre(cartes, filtre, "Diagnostic de lave-linge", "Service", "Sousse", "depannage.jpg", "+216 XX XXX 005", "diagnostic.example");
        ajouterOffre(cartes, filtre, "Location de lanternes rechargeables", "Service", "Nabeul", "lampe.jpg", "+216 XX XXX 006", "location.example");
        ScrollPane defilement = new ScrollPane(cartes);
        defilement.setFitToWidth(true);
        defilement.setMinHeight(0);
        defilement.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        defilement.setStyle("-fx-background: #f4f8f5; -fx-background-color: transparent;");
        VBox.setVgrow(defilement, Priority.ALWAYS);
        defilement.setMinWidth(0);
        FlowPane entete = new FlowPane(12, 4, Style.titre("Annonces partenaires"), filtre);
        VBox panneau = new VBox(8, entete, defilement);
        panneau.setStyle(Style.CADRE + "-fx-padding: 14;");
        panneau.setMinHeight(0);
        panneau.setMinWidth(0);
        return panneau;
    }

    private void ajouterOffre(VBox cartes, ComboBox<String> filtre, String titre, String type, String lieu,
                              String image, String telephone, String domaine) {
        HBox carte = annonce(titre, type, lieu, image, telephone, domaine);
        carte.visibleProperty().bind(filtre.valueProperty().isEqualTo("Toutes")
                .or(filtre.valueProperty().isEqualTo(type)));
        carte.managedProperty().bind(carte.visibleProperty());
        cartes.getChildren().add(carte);
    }

    private HBox annonce(String titre, String type, String lieu, String image, String telephone, String domaine) {
        Label nom = Style.texte(titre);
        nom.setWrapText(true);
        Label badge = new Label(type);
        badge.setStyle("-fx-background-color: #e4f2e8; -fx-text-fill: #155237; -fx-background-radius: 8; -fx-padding: 2 8;");
        VBox texte = new VBox(5, badge, nom, new Label(lieu));
        for (String ligne : new String[]{"Tél. · " + telephone, "E-mail · contact@" + domaine,
                "Site web · www." + domaine}) {
            Label contact = new Label(ligne);
            contact.setWrapText(true);
            contact.setStyle("-fx-text-fill: #36574a;");
            texte.getChildren().add(contact);
        }
        texte.setMinWidth(0);
        HBox carte = new HBox(10);
        carte.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        carte.setStyle(Style.CADRE + "-fx-padding: 10;");
        java.net.URL fichier = AccueilView.class.getResource("/View/partenaire/" + image);
        if (fichier != null) {
            var miniature = new javafx.scene.image.ImageView(
                    new javafx.scene.image.Image(fichier.toExternalForm()));
            var photo = miniature.getImage();
            double largeur = Math.min(photo.getWidth(), photo.getHeight() * 1.45);
            double hauteur = largeur / 1.45;
            miniature.setViewport(new javafx.geometry.Rectangle2D((photo.getWidth() - largeur) / 2,
                    (photo.getHeight() - hauteur) / 2, largeur, hauteur));
            miniature.fitWidthProperty().bind(javafx.beans.binding.Bindings.max(76,
                    javafx.beans.binding.Bindings.min(250, carte.widthProperty().multiply(0.34))));
            miniature.fitHeightProperty().bind(miniature.fitWidthProperty().divide(1.45));
            carte.setMinWidth(0);
            carte.getChildren().add(miniature);
        }
        carte.getChildren().add(texte);
        HBox.setHgrow(texte, Priority.ALWAYS);
        return carte;
    }

    // Crée un bouton, lui dit quoi faire au clic, et le pose dans la rangée
    private void ajouterBouton(FlowPane rangee, String texte, Runnable action) {
        Button b = Style.boutonSecondaire(texte);
        b.setOnAction(e -> action.run());
        rangee.getChildren().add(b);
    }

    // Affiche l'écran d'un membre avec un bouton « Retour » au-dessus
    private void montrer(VBox page, Node contenu) {
        Scene scene = page.getScene();                     // on retient la fenêtre
        Button retour = Style.boutonSecondaire("Retour à l'accueil");
        retour.setOnAction(e -> {
            MainApp.diffuserAlertes();                     // coupures -> notifications
            scene.setRoot(creer());                        // accueil mis à jour
        });
        VBox ecran = new VBox(10, retour, contenu);
        VBox.setVgrow(contenu, Priority.ALWAYS);           // prend la place restante
        ecran.setStyle(Style.PAGE);
        scene.setRoot(ecran);
    }

    // Cherche la zone de meteo.csv qui a le même gouvernorat que la personne
    private String zoneMeteo(Zone zone) {
        ChatBotGestionnaire a = MainApp.getAssistant();
        for (String idMeteo : a.getIdsZones()) {
            if (a.getMeteoParZone(idMeteo).getGouvernorat().equalsIgnoreCase(zone.getGouvernorat())) {
                return idMeteo;
            }
        }
        return null;                                       // pas de météo pour ce gouvernorat
    }

    // Texte de la carte météo : celle d'aujourd'hui, sinon la plus récente
    private String resumeMeteo(Zone zone) {
        String idMeteo = zoneMeteo(zone);
        if (idMeteo == null) return "Non disponible";
        Meteo m = MainApp.getAssistant().getMeteoParZoneEtDate(idMeteo,
                LocalDate.now().format(Meteo.FORMAT_DATE));
        if (m == null) m = MainApp.getAssistant().getMeteoParZone(idMeteo);
        return m.getTemperatureC() + " °C, " + m.getCondition() + " (" + m.getDateMaj() + ")";
    }
}
