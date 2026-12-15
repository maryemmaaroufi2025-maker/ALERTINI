package View;

import Service.AppSessionService;
import Service.AuthService;
import Service.ChatBotGestionnaire;
import Service.CoupureService;
import Service.UtilisateurDAO;              // connexion (Membre 1)
import Service.NotificationService;
import Service.ZoneDAO;                  // lit zones.csv (Membre 1)
import javafx.application.Application;
import javafx.fxml.FXMLLoader;           // lit les fichiers .fxml
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Utilisateur;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainApp extends Application {

    private static Stage stage;          // la fenêtre, partagée par les écrans
    private static final NotificationService notifications = new NotificationService();
    private static final AppSessionService session = new AppSessionService();

    // Services des autres membres : créés UNE seule fois pour garder les données
    private static CoupureService coupures;                                    // Membre 3
    private static final ChatBotGestionnaire assistant = new ChatBotGestionnaire(); // Membre 4
    private static int alertesEnvoyees = 0;   // alertes déjà transformées en notifications

    // Charge les fichiers CSV au démarrage
    private static void chargerDonnees() {
        notifications.chargerCsv();
        Map<Integer, Integer> moyennes = new HashMap<>();   // zone -> durée moyenne
        for (models.Zone z : new ZoneDAO().lister()) {
            moyennes.put(z.getIdZone(), z.getDureeMoyenneMin() > 0 ? z.getDureeMoyenneMin() : 60);
        }
        coupures = new CoupureService(moyennes, Clock.system(ZoneId.of("Africa/Tunis")));
        coupures.importerCsv(Path.of("data", "coupures_officielles.csv"));
        assistant.chargerQuestionsReponsesCSV("data/questions_reponses.csv");
        assistant.chargerMeteoCSV("data/meteo.csv");
    }

    public static CoupureService getCoupures() { return coupures; }
    public static ChatBotGestionnaire getAssistant() { return assistant; }

    // Règle RG9 : les citoyens de la zone sont prévenus, sauf l'auteur
    public static void diffuserAlertes() {
        List<CoupureService.AlerteZone> alertes = coupures.getAlertes();
        for (int i = alertesEnvoyees; i < alertes.size(); i++) {
            CoupureService.AlerteZone a = alertes.get(i);
            List<Integer> citoyens = new UtilisateurDAO().citoyensDeZone(a.idZone())
                    .stream().map(Utilisateur::getIdUtilisateur).toList();
            notifications.notifierZone(citoyens, a.auteur(), a.message());
        }
        alertesEnvoyees = alertes.size();
    }

    @Override
    public void start(Stage s) {
        stage = s;
        chargerDonnees();                // lit tous les CSV
        // crée le compte administrateur la première fois
        new AuthService().creerAdminSiAbsent(new ZoneDAO().lister().get(0));

        stage.setScene(new Scene(new VBox(), 1000, 700)); // fenêtre vide
        stage.setTitle("Alertini");
        stage.getIcons().add(Style.imageLogo());          // notre icône
        afficher("connexion");                            // premier écran
        stage.show();
    }

    // Change d'écran : "connexion", "inscription", "profil" ou "accueil"
    public static void afficher(String vue) {
        Parent ecran;
        if (vue.equals("accueil")) {
            Utilisateur u = AuthService.getConnecte();    // qui s'est connecté
            session.ouvrirSession(u.getIdUtilisateur(), u.getNom(), u.getRole(),
                    u.getZone().getIdZone());
            if ("PARTENAIRE".equals(u.getRole())
                    && "VALIDE".equals(u.getStatutCompte())) {
                PartenaireView partenaire = new PartenaireView();

                var quitter = Style.boutonSecondaire("Se déconnecter");
                quitter.setOnAction(e -> MainApp.deconnecter());
                partenaire.setBottom(quitter);

                ecran = partenaire;
            } else {
                ecran = new AccueilView(session, notifications).creer();
            }
        } else {
            try {                                         // lit le fichier .fxml
                ecran = FXMLLoader.load(MainApp.class.getResource("/View/" + vue + ".fxml"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            ecran.getStylesheets().add(                   // ajoute ses couleurs
                    MainApp.class.getResource("/View/style.css").toExternalForm());
        }
        stage.getScene().setRoot(ecran);                  // change le contenu
    }

    // Déconnexion : on oublie la personne et on revient à la connexion
    public static void deconnecter() {
        AuthService.deconnecter();
        session.fermerSession();
        afficher("connexion");
    }

    public static void main(String[] args) {
        launch(args);
    }
}