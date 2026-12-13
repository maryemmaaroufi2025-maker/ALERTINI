package Service;

import models.Appareil;
import models.AppareilStandard;
import models.AppareilThermique;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Classe d'accès aux données (DAO) gérant la persistance dans data/appareils.csv (RG14).
public class AppareilDAO {
    private final String cheminFichier;

    public AppareilDAO() {
        this("data/appareils.csv");
    }

    public AppareilDAO(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public List<Appareil> chargerAppareils() {
        List<Appareil> appareils = new ArrayList<>();
        File fichier = new File(cheminFichier);

        if (!fichier.exists()) {
            initialiserFichierParDefaut(fichier);
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8))) {
            String ligne;
            boolean premiereLigne = true;

            while ((ligne = br.readLine()) != null) {
                if (premiereLigne) {
                    premiereLigne = false;
                    continue;
                }
                if (ligne.trim().isEmpty()) {
                    continue;
                }

                String[] parties = ligne.split(";");
                if (parties.length >= 5) {
                    int id = Integer.parseInt(parties[0].trim());
                    String type = parties[1].trim().toUpperCase();
                    String nom = parties[2].trim();
                    double puissanceW = Double.parseDouble(parties[3].trim());
                    double coeffEte = Double.parseDouble(parties[4].trim());

                    if ("THERMIQUE".equals(type)) {
                        appareils.add(new AppareilThermique(id, nom, puissanceW, coeffEte));
                    } else {
                        appareils.add(new AppareilStandard(id, nom, puissanceW));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erreur lors de la lecture de " + cheminFichier + " : " + e.getMessage());
        }

        return appareils;
    }

    public void ajouterAppareil(Appareil appareil) {
        File fichier = new File(cheminFichier);
        if (!fichier.exists()) {
            initialiserFichierParDefaut(fichier);
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fichier, true), StandardCharsets.UTF_8))) {
            String type = (appareil instanceof AppareilThermique) ? "THERMIQUE" : "STANDARD";
            double coeff = (appareil instanceof AppareilThermique)
                    ? ((AppareilThermique) appareil).getCoefficientEte()
                    : 1.0;

            String ligne = String.format(java.util.Locale.US, "%d;%s;%s;%.1f;%.2f",
                    appareil.getIdAppareil(),
                    type,
                    appareil.getNom().replace(";", ","),
                    appareil.getPuissanceW(),
                    coeff);

            bw.newLine();
            bw.write(ligne);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture dans " + cheminFichier + " : " + e.getMessage());
        }
    }

    private void initialiserFichierParDefaut(File fichier) {
        if (fichier.getParentFile() != null) {
            fichier.getParentFile().mkdirs();
        }
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            pw.println("id;type;nom;puissanceW;coefficientEte");
            pw.println("1;STANDARD;Télévision LED;120;1.0");
            pw.println("2;STANDARD;Ordinateur portable;65;1.0");
            pw.println("3;STANDARD;Machine à laver;2000;1.0");
            pw.println("4;STANDARD;Éclairage LED (salon + chambres);80;1.0");
            pw.println("5;STANDARD;Micro-ondes;1100;1.0");
            pw.println("6;THERMIQUE;Réfrigérateur combiné;200;1.2");
            pw.println("7;THERMIQUE;Climatiseur Split 12000 BTU;1500;1.3");
            pw.println("8;THERMIQUE;Chauffe-eau électrique;1800;1.1");
        } catch (IOException e) {
            System.err.println("Impossible de créer le fichier CSV par défaut : " + e.getMessage());
        }
    }
}
