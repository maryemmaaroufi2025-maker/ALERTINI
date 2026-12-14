package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Meteo d'une zone a une date donnee (meteo.csv). */
public class Meteo {
    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String idMeteo;
    private String idZone;
    private String gouvernorat;
    private String delegation;
    private double temperatureC;
    private String condition;
    private String dateMaj;      // JJ/MM/AAAA
    private String reseau;       // situation du reseau (peut etre vide)

    public Meteo(String idMeteo, String idZone, String gouvernorat, String delegation,
                 double temperatureC, String condition, String dateMaj, String reseau) {
        setIdMeteo(idMeteo);
        setIdZone(idZone);
        setGouvernorat(gouvernorat);
        setDelegation(delegation);
        setTemperatureC(temperatureC);
        setCondition(condition);
        setDateMaj(dateMaj);
        setReseau(reseau);
    }

    public String getIdMeteo() { return idMeteo; }
    public String getIdZone() { return idZone; }
    public String getGouvernorat() { return gouvernorat; }
    public String getDelegation() { return delegation; }
    public double getTemperatureC() { return temperatureC; }
    public String getCondition() { return condition; }
    public String getDateMaj() { return dateMaj; }
    public String getReseau() { return reseau; }

    private static String obligatoire(String v, String nom) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(nom + " obligatoire");
        return v.trim();
    }
    public void setIdMeteo(String v) { this.idMeteo = obligatoire(v, "idMeteo"); }
    public void setIdZone(String v) { this.idZone = obligatoire(v, "idZone"); }
    public void setGouvernorat(String v) { this.gouvernorat = obligatoire(v, "gouvernorat"); }
    public void setDelegation(String v) { this.delegation = obligatoire(v, "delegation"); }
    public void setCondition(String v) { this.condition = obligatoire(v, "condition"); }
    public void setReseau(String v) { this.reseau = (v == null) ? "" : v.trim(); }
    public void setTemperatureC(double t) {
        if (t < -50 || t > 60) throw new IllegalArgumentException("temperature invalide : " + t);
        this.temperatureC = t;
    }
    public void setDateMaj(String v) {
        String d = obligatoire(v, "dateMaj");
        if (parserDate(d) == null) throw new IllegalArgumentException("date invalide (JJ/MM/AAAA) : " + d);
        this.dateMaj = d;
    }

    /** Convertit "JJ/MM/AAAA" en LocalDate, ou retourne null si le format est invalide. */
    public static LocalDate parserDate(String texte) {
        if (texte == null) return null;
        try {
            return LocalDate.parse(texte.trim(), FORMAT_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public LocalDate getDate() { return parserDate(dateMaj); }

    /** Ex. : "Tunis - Tunis Ville" (libelle affiche dans la liste des zones). */
    public String getLibelleZone() { return gouvernorat + " - " + delegation; }

    /** Ex. : "29.5 °C - Ensoleillé (Tunis - Tunis Ville) - 12/12/2026" */
    public String getResumeMeteo() {
        return String.format(Locale.US, "%.1f °C - %s (%s) - %s", temperatureC, condition, getLibelleZone(), dateMaj);
    }
}
