package tn.alertini.model;
import tn.alertini.service.MotDePasse;

public class Utilisateur {
    private final int idUtilisateur;
    private String nom;
    private final String email, role;
    private String motDePasseHache;
    private int nbConfirmations;
    private String statutCompte; // (en attente/valide/refuse)
    private Zone zone;

    public Utilisateur(int id, String nom, String email, String hache, String role,
                       int nbConfirmations, String statutCompte, Zone zone) {
        this.idUtilisateur = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHache = hache;
        this.role = role;
        this.nbConfirmations = nbConfirmations;
        this.statutCompte = statutCompte;
        this.zone = zone;
    }
    public boolean verifierMotDePasse(String mdp) { return MotDePasse.verifier(mdp, motDePasseHache); }
    public void incrementerConfirmations() { nbConfirmations++; }
    public String getNiveauFiabilite() {
        return nbConfirmations >= 10 ? "Très fiable" : nbConfirmations >= 3 ? "Fiable" : "Nouveau";
    }
    public int getIdUtilisateur() { return idUtilisateur; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getMotDePasseHache() { return motDePasseHache; }
    public String getRole() { return role; }
    public int getNbConfirmations() { return nbConfirmations; }
    public String getStatutCompte() { return statutCompte; }
    public Zone getZone() { return zone; }
    public void setNom(String nom) { this.nom = nom; }
    public void setZone(Zone zone) { this.zone = zone; }
    public void setMotDePasseHache(String hache) { this.motDePasseHache = hache; }
    public void setStatutCompte(String s) { this.statutCompte = s; }
}
