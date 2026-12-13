package tn.alertini.dao;

import java.nio.file.Path;
import java.util.*;
import tn.alertini.model.Utilisateur;

public class UtilisateurDAO {
    private static final Path FICHIER = Path.of("data", "utilisateurs.csv");
    private final ZoneDAO zones = new ZoneDAO();

    public List<Utilisateur> lister() {
        return new ArrayList<>(Csv.lire(FICHIER).stream().map(c -> new Utilisateur(
                Integer.parseInt(c[0]), c[1], c[2], c[3], c[4], Integer.parseInt(c[5]), c[6],
                zones.chercher(Integer.parseInt(c[7])))).toList());
    }
    public Optional<Utilisateur> chercherParEmail(String email) {
        return lister().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }
    public List<Utilisateur> citoyensDeZone(int idZone) {
        return lister().stream().filter(u -> u.getRole().equals("CITOYEN")
                && u.getZone().getIdZone() == idZone).toList();
    }
    public int prochainId() {
        return lister().stream().mapToInt(Utilisateur::getIdUtilisateur).max().orElse(0) + 1;
    }

    public void enregistrer(Utilisateur u) {
        List<Utilisateur> tous = lister();
        tous.removeIf(x -> x.getIdUtilisateur() == u.getIdUtilisateur());
        tous.add(u);
        Csv.ecrire(FICHIER, tous.stream().map(x -> String.join(";",
                String.valueOf(x.getIdUtilisateur()), x.getNom(), x.getEmail(), x.getMotDePasseHache(),
                x.getRole(), String.valueOf(x.getNbConfirmations()), x.getStatutCompte(),
                String.valueOf(x.getZone().getIdZone()))).toList());
    }
}