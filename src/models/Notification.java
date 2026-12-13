package models;

import java.time.LocalDateTime;

public class Notification {

    private int idNotification;    // numéro du message
    private int idUtilisateur;     // qui le reçoit
    private String message;        // le texte
    private LocalDateTime date;    // quand il a été envoyé
    private boolean lue;           // lu ou pas ?

    // Constructeur : fabrique une nouvelle notification
    public Notification(int idNotification, int idUtilisateur,
                        String message, LocalDateTime date, boolean lue) {
        if (idNotification <= 0 || idUtilisateur <= 0) {
            throw new IllegalArgumentException("Les numéros doivent être positifs");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Le message est vide");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire");
        }
        this.idNotification = idNotification;
        this.idUtilisateur = idUtilisateur;
        this.message = message;
        this.date = date;
        this.lue = lue;
    }

    // Getters : pour lire les informations
    public int getIdNotification() { return idNotification; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public String getMessage() { return message; }
    public LocalDateTime getDate() { return date; }
    public boolean isLue() { return lue; }

    // Seule modification autorisée : marquer comme lue
    public void marquerCommeLue() {
        this.lue = true;
    }
}
/* pourquoi pas de stters ?
Je n'ai pas mis de setters pour protéger les données.
Les valeurs sont vérifiées dans le constructeur,
et la seule modification possible est marquer comme lue
*/
