package Service;

import models.Coupure;
import models.Utilisateur;
import models.CoupureImprevue;
import models.CoupureImprevueConfirmee;
import models.CoupureOfficielle;
import models.LieuRepli;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;

public class LieuStatService {
    private ArrayList<LieuRepli> lieux;

    public LieuStatService() {
        this.lieux = new ArrayList<LieuRepli>();
        chargerLieux("data/lieux_repli.csv");
    }

    public void chargerLieux(String cheminFichier) {
        this.lieux.clear();
        try {
            BufferedReader br = new BufferedReader(new FileReader(cheminFichier));
            String ligne = br.readLine(); // Sauter la ligne d'en-tête
            while ((ligne = br.readLine()) != null) {
                if (ligne.trim().isEmpty()) {
                    continue;
                }
                String[] cols = ligne.split(";");
                if (cols.length >= 6) {
                    try {
                        boolean avecGen = Boolean.parseBoolean(cols[5].trim());
                        LieuRepli l = new LieuRepli(cols[0], cols[1], cols[2], cols[3], cols[4], avecGen);
                        this.lieux.add(l);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ligne ignorée dans lieux_repli.csv : " + e.getMessage());
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Erreur de lecture du fichier " + cheminFichier + " : " + e.getMessage());
        }
    }

    public ArrayList<LieuRepli> getLieux() {
        return this.lieux;
    }

    public ArrayList<LieuRepli> filtrerLieux(String idZone, boolean avecGenerateur, boolean ouvertMaintenant) {
        ArrayList<LieuRepli> resultat = new ArrayList<LieuRepli>();
        LocalTime maintenant = LocalTime.now();

        for (int i = 0; i < this.lieux.size(); i++) {
            LieuRepli l = this.lieux.get(i);

            boolean okZone = (idZone == null || idZone.equals("TOUTES") || l.getIdZone().equals(idZone));
            boolean okGen = (!avecGenerateur || l.isGroupeElectrogene());
            boolean okOuvert = (!ouvertMaintenant || l.estOuvertMaintenant(maintenant));

            if (okZone && okGen && okOuvert) {
                resultat.add(l);
            }
        }
        return resultat;
    }

    // --- STATISTIQUES (E16) ---

    // Retourne un tableau de 3 entiers : [0]=Officielles, [1]=Imprévues, [2]=Confirmées
    public int[] compterCoupuresParType(ArrayList<Coupure> coupures) {
        int[] compteurs = new int[3];
        if (coupures == null) {
            return compteurs;
        }

        for (Coupure c : coupures) {
            // Appel polymorphique sur getStatut()
            String statut = c.getStatut();

            // Tester CoupureImprevueConfirmee AVANT CoupureImprevue (héritage à 3 niveaux)
            if (c instanceof CoupureOfficielle) {
                compteurs[0]++;
            } else if (c instanceof CoupureImprevueConfirmee) {
                compteurs[2]++;
            } else if (c instanceof CoupureImprevue) {
                compteurs[1]++;
            }
        }
        return compteurs;
    }

    // Compte le nombre de coupures pour une zone donnée (sans tester le type concret)
    public int compterCoupuresPourZone(ArrayList<Coupure> coupures, String idZone) {
        int total = 0;
        if (coupures == null || idZone == null) {
            return 0;
        }
        for (Coupure c : coupures) {
            if (String.valueOf(c.getIdZone()).equals(idZone)) {   // idZone des coupures = un nombre
                total++;
            }
        }
        return total;
    }

    // Retourne les 5 citoyens ayant le plus grand nombre de confirmations
    public ArrayList<Utilisateur> classementFiabilite(ArrayList<Utilisateur> utilisateurs) {
        ArrayList<Utilisateur> copie = new ArrayList<Utilisateur>();
        if (utilisateurs == null) {
            return copie;
        }
        for (Utilisateur u : utilisateurs) {
            copie.add(u);
        }

        for (int i = 0; i < copie.size() - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < copie.size(); j++) {
                if (copie.get(j).getNbConfirmations() > copie.get(maxIdx).getNbConfirmations()) {
                    maxIdx = j;
                }
            }
            Utilisateur temp = copie.get(i);
            copie.set(i, copie.get(maxIdx));
            copie.set(maxIdx, temp);
        }

        ArrayList<Utilisateur> top5 = new ArrayList<Utilisateur>();
        for (int i = 0; i < copie.size() && i < 5; i++) {
            top5.add(copie.get(i));
        }
        return top5;
    }
}