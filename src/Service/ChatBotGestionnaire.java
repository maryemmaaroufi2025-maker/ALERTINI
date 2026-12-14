package Service;

import models.Meteo;
import models.QuestionReponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Assistant virtuel A REGLES (pas d'IA) : cherche la meilleure ligne de la base
 * questions/reponses (mots-cles), fournit la meteo d'une zone et detecte la ville
 * citee dans la question. Aucune dependance vers les classes des autres membres.
 */
public class ChatBotGestionnaire {
    private static final Pattern DATE = Pattern.compile("\\b(\\d{2}/\\d{2}/\\d{4})\\b");

    private ArrayList<QuestionReponse> baseQR = new ArrayList<>();
    private ArrayList<Meteo> meteos = new ArrayList<>();
    private ArrayList<String> erreursChargement = new ArrayList<>();
    private String idZoneCourante;
    private boolean afficherSource = false;      // true : ajoute "Source : ..." sous chaque reponse

    public ArrayList<QuestionReponse> getBaseQR() { return new ArrayList<>(baseQR); }
    public ArrayList<String> getErreursChargement() { return new ArrayList<>(erreursChargement); }
    public String getIdZoneCourante() { return idZoneCourante; }
    public void setIdZoneCourante(String idZone) { this.idZoneCourante = idZone; }
    public boolean isAfficherSource() { return afficherSource; }
    public void setAfficherSource(boolean afficherSource) { this.afficherSource = afficherSource; }

    // ---------------------------------------------------------- chargement CSV

    /** Charge questions_reponses.csv (idQR;question;motsCles;reponse;idZone). Retourne le nb de lignes lues. */
    public int chargerQuestionsReponsesCSV(String chemin) {
        int ok = 0;
        try (BufferedReader br = Files.newBufferedReader(Paths.get(chemin), StandardCharsets.UTF_8)) {
            br.readLine();
            String ligne;
            int n = 1;
            while ((ligne = br.readLine()) != null) {
                n++;
                if (ligne.trim().isEmpty()) continue;
                String[] p = ligne.split(";", -1);
                try {
                    if (p.length < 4) throw new IllegalArgumentException("au moins 4 colonnes attendues");
                    baseQR.add(new QuestionReponse(p[0], p[1], p[2], p[3], p.length > 4 ? p[4] : ""));
                    ok++;
                } catch (IllegalArgumentException e) {
                    erreursChargement.add("questions_reponses.csv ligne " + n + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            erreursChargement.add("Fichier illisible : " + chemin);
        }
        return ok;
    }

    /** Charge meteo.csv (idMeteo;idZone;gouvernorat;delegation;temperatureC;condition;dateMaj;reseau). */
    public int chargerMeteoCSV(String chemin) {
        int ok = 0;
        try (BufferedReader br = Files.newBufferedReader(Paths.get(chemin), StandardCharsets.UTF_8)) {
            br.readLine();
            String ligne;
            int n = 1;
            while ((ligne = br.readLine()) != null) {
                n++;
                if (ligne.trim().isEmpty()) continue;
                String[] p = ligne.split(";", -1);
                try {
                    if (p.length < 7) throw new IllegalArgumentException("au moins 7 colonnes attendues");
                    meteos.add(new Meteo(p[0], p[1], p[2], p[3], Double.parseDouble(p[4].trim().replace(',', '.')),
                            p[5], p[6], p.length > 7 ? p[7] : ""));
                    ok++;
                } catch (IllegalArgumentException e) {     // inclut NumberFormatException
                    erreursChargement.add("meteo.csv ligne " + n + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            erreursChargement.add("Fichier illisible : " + chemin);
        }
        return ok;
    }

    // ---------------------------------------------------------- meteo et zones

    /** Meteo la plus recente d'une zone, ou null. */
    public Meteo getMeteoParZone(String idZone) {
        Meteo derniere = null;
        for (Meteo m : meteos)
            if (m.getIdZone().equals(idZone) && (derniere == null || m.getDate().isAfter(derniere.getDate())))
                derniere = m;
        return derniere;
    }

    /** Meteo d'une zone a une date precise (JJ/MM/AAAA), ou null. */
    public Meteo getMeteoParZoneEtDate(String idZone, String date) {
        LocalDate d = Meteo.parserDate(date);
        if (d == null) return null;
        for (Meteo m : meteos)
            if (m.getIdZone().equals(idZone) && m.getDate().equals(d)) return m;
        return null;
    }

    /** Identifiants des zones connues (issues de meteo.csv), sans doublon. */
    public ArrayList<String> getIdsZones() {
        ArrayList<String> ids = new ArrayList<>();
        for (Meteo m : meteos) if (!ids.contains(m.getIdZone())) ids.add(m.getIdZone());
        return ids;
    }

    /** Ex. : "Tunis - Tunis Ville". */
    public String getLibelleZone(String idZone) {
        Meteo m = getMeteoParZone(idZone);
        return (m == null) ? idZone : m.getLibelleZone();
    }

    private String getVille(String idZone) {
        Meteo m = getMeteoParZone(idZone);
        return (m == null) ? idZone : m.getGouvernorat();
    }

    /** Zone dont la ville (gouvernorat ou delegation) est citee dans le texte normalise, sinon null. */
    private String detecterZone(String texteNormalise) {
        String texte = " " + texteNormalise + " ";
        for (String id : getIdsZones()) {
            Meteo m = getMeteoParZone(id);
            if (texte.contains(" " + QuestionReponse.normaliser(m.getGouvernorat()) + " ")) return id;
        }
        for (String id : getIdsZones()) {
            Meteo m = getMeteoParZone(id);
            if (texte.contains(" " + QuestionReponse.normaliser(m.getDelegation()) + " ")) return id;
        }
        return null;
    }

    // ---------------------------------------------------------- assistant

    public String repondre(String questionUtilisateur) {
        return repondre(questionUtilisateur, idZoneCourante);
    }

    /**
     * Repond a une question. La zone citee dans la question (ex. "a Sfax") est prioritaire,
     * sinon on utilise la zone selectionnee par l'utilisateur.
     */
    public String repondre(String questionUtilisateur, String idZone) {
        if (questionUtilisateur == null || questionUtilisateur.trim().isEmpty())
            return "Veuillez saisir une question.";

        String normalise = QuestionReponse.normaliser(questionUtilisateur);
        String texte = " " + normalise + " ";
        String zone = detecterZone(normalise);
        if (zone == null) zone = idZone;

        // 1) Meteo (avec une date JJ/MM/AAAA facultative dans la question)
        if (texte.contains(" meteo ") || texte.contains(" temperature ") || texte.contains(" temps ")
                || texte.contains(" canicule ")) {
            Matcher dm = DATE.matcher(questionUtilisateur);
            String date = dm.find() ? dm.group(1) : null;
            Meteo m = (zone == null) ? null : (date == null ? getMeteoParZone(zone) : getMeteoParZoneEtDate(zone, date));
            if (m == null)
                return "Aucune météo disponible" + (zone == null ? "" : " pour " + getVille(zone))
                     + (date == null ? "." : " à la date du " + date + ".");
            return construireReponseMeteo(m, date != null) + source("meteo.csv");
        }

        // 2) Base questions/reponses : meilleure ligne generale ou de la zone
        QuestionReponse meilleure = null;
        int meilleurScore = 0;
        for (QuestionReponse qr : baseQR) {
            if (!qr.concerneZone(zone)) continue;
            int s = qr.calculerScore(questionUtilisateur);
            if (s > 0 && !qr.getIdZone().isEmpty()) s += 5;     // la reponse propre a la zone est prioritaire
            if (s > meilleurScore) { meilleurScore = s; meilleure = qr; }
        }
        if (meilleure != null)
            return meilleure.getReponse() + source("base Q/R " + meilleure.getIdQR());

        return "Je n'ai pas compris. Essayez avec des mots comme : coupure, confirmer, "
             + "consommation, repli, météo.";
    }

    private String source(String s) { return afficherSource ? "\nSource : " + s : ""; }

    /** Ex. : "À Tunis, il fait 29.5 °C avec un temps ensoleillé. Aucune coupure programmée actuellement, pensez à ..." */
    private String construireReponseMeteo(Meteo m, boolean avecDate) {
        String debut = avecDate ? "Le " + m.getDateMaj() + ", à " + m.getGouvernorat() : "À " + m.getGouvernorat();
        String cond = m.getCondition().toLowerCase(Locale.FRENCH);
        String phraseCond = cond.equals("canicule") ? "un état de canicule" : "un temps " + cond;
        StringBuilder sb = new StringBuilder(debut + ", il fait "
                + String.format(Locale.US, "%.1f", m.getTemperatureC()) + " °C avec " + phraseCond + ".");

        String conseil = conseil(m);
        String details;
        if (!m.getReseau().isEmpty() && conseil != null) details = m.getReseau() + ", " + conseil;
        else if (!m.getReseau().isEmpty()) details = m.getReseau();
        else if (conseil != null) details = Character.toUpperCase(conseil.charAt(0)) + conseil.substring(1);
        else details = "";
        if (!details.isEmpty()) sb.append(' ').append(details).append('.');
        return sb.toString();
    }

    /** Conseil lie a la temperature (null si rien de particulier). */
    private String conseil(Meteo m) {
        double t = m.getTemperatureC();
        if (t >= 33 || m.getCondition().equalsIgnoreCase("canicule"))
            return "risque élevé de coupure d'électricité, débranchez les appareils sensibles";
        if (t >= 28) return "pensez à limiter la climatisation aux heures de pointe";
        if (t <= 12) return "pensez à limiter le chauffage électrique aux heures de pointe";
        return null;
    }
}
