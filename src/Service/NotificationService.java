package Service;

import models.Notification;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    private final List<Notification> notifications = new ArrayList<>();
    private int prochainId = 1;

    // Lit le fichier CSV
    public void chargerCsv() {
        try {
            List<String> lignes = Files.readAllLines(Path.of("data", "notifications.csv"));
            for (int i = 1; i < lignes.size(); i++) {   // on saute la ligne des titres
                try {
                    String[] c = lignes.get(i).split(";");
                    Notification n = new Notification(
                            Integer.parseInt(c[0]), Integer.parseInt(c[1]), c[2],
                            LocalDateTime.parse(c[3]), Boolean.parseBoolean(c[4]));
                    notifications.add(n);
                    prochainId = Math.max(prochainId, n.getIdNotification() + 1);
                } catch (RuntimeException e) {
                    System.out.println("Ligne " + (i + 1) + " ignorée");
                }
            }
        } catch (IOException e) {
            System.out.println("Fichier notifications.csv introuvable ou illisible");
        }
    }

    // Envoie un message à un utilisateur
    public void envoyer(int idUtilisateur, String message) {
        notifications.add(new Notification(
                prochainId++, idUtilisateur, message, LocalDateTime.now(), false));
    }

    // Envoie à toute une liste, sauf à l'auteur de l'action (règle RG9)
    public void notifierZone(List<Integer> idUtilisateurs, int idAuteur, String message) {
        for (int id : idUtilisateurs) {
            if (id != idAuteur) {
                envoyer(id, message);
            }
        }
    }

    // Les messages non lus d'un utilisateur
    public List<Notification> getNonLues(int idUtilisateur) {
        List<Notification> resultat = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getIdUtilisateur() == idUtilisateur && !n.isLue()) {
                resultat.add(n);
            }
        }
        return resultat;
    }

    public void marquerToutesCommeLues(int idUtilisateur) {
        for (Notification n : getNonLues(idUtilisateur)) {
            n.marquerCommeLue();
        }
    }
    public int compterTout() { // donne un nombre entier
        return notifications.size();// combien de messages dans la liste
    }

    public int compterNonLues() {
        int total = 0;// on commence à zéro
        for (Notification n : notifications) {// on regarde chaque message, un par un
            if (!n.isLue()) total++;// "!" = pas : s'il n'est pas lu, on ajoute 1
        }
        return total;       // on donne le résultat
    }
}

