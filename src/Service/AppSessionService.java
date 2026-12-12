package Service;

public class AppSessionService {

    private int idUtilisateur;   // 0 = personne n'est connecté
    private int idZone;
    private String nom;
    private String role;         // "CITOYEN" ou "ADMIN"

    // À appeler après une connexion réussie
    public void ouvrirSession(int idUtilisateur, String nom, String role, int idZone) {
        if (idUtilisateur <= 0 || nom == null || role == null) {
            throw new IllegalArgumentException("Utilisateur invalide");
        }
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.role = role;
        this.idZone = idZone;
    }

    // Déconnexion : on oublie tout
    public void fermerSession() {
        idUtilisateur = 0;
        idZone = 0;
        nom = null;
        role = null;
    }

    public boolean estConnecte() {
        return idUtilisateur > 0;
    }

    public boolean estAdmin() {
        return "ADMIN".equals(role);
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public int getIdZone() { return idZone; }
    public String getNom() { return nom; }
}

