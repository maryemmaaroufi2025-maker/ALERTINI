package tn.alertini.service;

import tn.alertini.dao.UtilisateurDAO;
import tn.alertini.model.*;

public class AuthService {
    private static Utilisateur connecte;
    private final UtilisateurDAO dao = new UtilisateurDAO();

    public void inscrire(String nom, String email, String mdp, String role, Zone zone) {
        nom = nom.trim();
        email = email.trim().toLowerCase();
        if (nom.isEmpty() || nom.contains(";")) throw new IllegalArgumentException("Veuillez saisir un nom valide.");
        if (!email.matches("[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]+")) throw new IllegalArgumentException("Votre E-mail est invalide.");
        if (mdp.length() < 8) throw new IllegalArgumentException("Le mot de passe doit avoir au moins 8 caractères.");
        if (role == null || zone == null) throw new IllegalArgumentException("Veuillez choisir un rôle et une zone.");
        if (dao.chercherParEmail(email).isPresent()) throw new IllegalArgumentException("Cet e-mail est déjà utilisé.");
        String statut = role.equals("PARTENAIRE") ? "EN_ATTENTE" : "VALIDE";
        dao.enregistrer(new Utilisateur(dao.prochainId(), nom, email, MotDePasse.hacher(mdp), role, 0, statut, zone));
    }
    public void modifierProfil(String nom, Zone zone) {
        nom = nom.trim();
        if (nom.isEmpty() || nom.contains(";")) throw new IllegalArgumentException("Saisissez un nom valide.");
        if (zone == null) throw new IllegalArgumentException("Choisissez un quartier.");
        connecte.setNom(nom);
        connecte.setZone(zone);
        dao.enregistrer(connecte);
    }
    public void changerMotDePasse(String ancien, String nouveau, String confirmation) {
        if (!connecte.verifierMotDePasse(ancien)) throw new IllegalArgumentException("Ancien mot de passe incorrect.");
        if (nouveau.length() < 8) throw new IllegalArgumentException("Le nouveau mot de passe doit avoir au moins 8 caractères.");
        if (!nouveau.equals(confirmation)) throw new IllegalArgumentException("La confirmation ne correspond pas.");
        connecte.setMotDePasseHache(MotDePasse.hacher(nouveau));
        dao.enregistrer(connecte);
    }

    public Utilisateur connecter(String email, String mdp) {
        Utilisateur u = dao.chercherParEmail(email.trim())
                .filter(x -> x.verifierMotDePasse(mdp))
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou mot de passe incorrect."));
        connecte = u;
        return u;
    }
    public void creerAdminSiAbsent(Zone zone) {
        if (dao.chercherParEmail("admin@alertini.tn").isEmpty())
            dao.enregistrer(new Utilisateur(dao.prochainId(), "Administrateur", "admin@alertini.tn",
                    MotDePasse.hacher("admin123"), "ADMIN", 0, "VALIDE", zone));
    }
    public static Utilisateur getConnecte() { return connecte; }
    public static void deconnecter() { connecte = null; }
}