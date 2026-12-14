package View;

import Service.AppSessionService;
import Service.AuthService;
import Service.ChatBotGestionnaire;
import Service.LieuStatService;
import Service.NotificationService;
import Service.UtilisateurDAO;
import javafx.scene.Node;                      // n'importe quel élément affichable
import javafx.scene.Parent;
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
        VBox page = new VBox(14, Style.titre("Bonjour " + session.getNom()),
                cartes, compteur, liste, boutons);
        page.setStyle(Style.PAGE);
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

        ajouterBouton(boutons, "Mon profil", () -> MainApp.afficher("profil"));
        //ajout dapres membre5 : Bouton vers Lieux de repli & Statistiques (Membre 5)
        Button btnServicesStats = Style.boutonSecondaire("Lieux de repli & Stats");
        btnServicesStats.setOnAction(e -> {
            Scene scene = page.getScene();
            LieuStatService statService = new LieuStatService();
            ServicesStatsController statsController = new ServicesStatsController(statService);

            ArrayList<Coupure> coupures = new ArrayList<>();
            ArrayList<Utilisateur> utilisateurs = new ArrayList<>();

            Parent contenuStats = new ServicesStatsView(statsController, coupures, utilisateurs).getView();

            Button retour = Style.boutonSecondaire("Retour à l'accueil");
            retour.setOnAction(ev -> scene.setRoot(creer()));

            VBox ecran = new VBox(10, retour, contenuStats);
            VBox.setVgrow(contenuStats, Priority.ALWAYS);
            ecran.setStyle(Style.PAGE);
            scene.setRoot(ecran);
        });
        boutons.getChildren().add(btnServicesStats);
       //fin ajout membre 5

        if (session.estAdmin()) {   // réservé à l'administrateur
            ajouterBouton(boutons, "Tableau de bord", () -> {
                Scene scene = page.getScene();
                scene.setRoot(new AdminDashboardView(notificationService,
                        () -> scene.setRoot(creer())).creer());
            });
        }

        ajouterBouton(boutons, "Se déconnecter", MainApp::deconnecter);


        return page;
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
