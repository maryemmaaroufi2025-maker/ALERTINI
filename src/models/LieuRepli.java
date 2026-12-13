package models;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LieuRepli {
    private String idLieu;
    private String nom;
    private String idZone;
    private String adresse;
    private String horaires; // Format "HH:mm-HH:mm"
    private boolean groupeElectrogene;

    public LieuRepli(String idLieu, String nom, String idZone, String adresse, String horaires, boolean groupeElectrogene) {
        setIdLieu(idLieu);
        setNom(nom);
        setIdZone(idZone);
        setAdresse(adresse);
        setHoraires(horaires);
        this.groupeElectrogene = groupeElectrogene;
    }

    public boolean estOuvertMaintenant(LocalTime heure) {
        if (heure == null || horaires == null || !horaires.contains("-")) {
            return false;
        }
        try {
            String[] parties = horaires.split("-");
            DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime ouverture = LocalTime.parse(parties[0].trim(), f);
            LocalTime fermeture = LocalTime.parse(parties[1].trim(), f);

            // Cas d'un horaire qui passe minuit (ex: 18:00-02:00)
            if (fermeture.isBefore(ouverture)) {
                return !heure.isBefore(ouverture) || !heure.isAfter(fermeture);
            }
            return !heure.isBefore(ouverture) && !heure.isAfter(fermeture);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public String getIdLieu() {
        return this.idLieu;
    }

    public void setIdLieu(String idLieu) {
        if (idLieu == null || idLieu.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant du lieu est obligatoire.");
        }
        this.idLieu = idLieu.trim();
    }

    public String getNom() {
        return this.nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du lieu est obligatoire.");
        }
        this.nom = nom.trim();
    }

    public String getIdZone() {
        return this.idZone;
    }

    public void setIdZone(String idZone) {
        if (idZone == null || idZone.trim().isEmpty()) {
            throw new IllegalArgumentException("La zone est obligatoire.");
        }
        this.idZone = idZone.trim();
    }

    public String getAdresse() {
        return this.adresse;
    }

    public void setAdresse(String adresse) {
        if (adresse == null) {
            this.adresse = "";
        } else {
            this.adresse = adresse.trim();
        }
    }

    public String getHoraires() {
        return this.horaires;
    }

    public void setHoraires(String horaires) {
        if (horaires == null || !horaires.contains("-")) {
            throw new IllegalArgumentException("Format d'horaires invalide (attendu HH:mm-HH:mm).");
        }
        this.horaires = horaires.trim();
    }

    public boolean isGroupeElectrogene() {
        return this.groupeElectrogene;
    }

    public void setGroupeElectrogene(boolean groupeElectrogene) {
        this.groupeElectrogene = groupeElectrogene;
    }

    @Override
    public String toString() {
        String gen = this.groupeElectrogene ? "Avec groupe électrogène" : "Sans groupe électrogène";
        return this.nom + " (" + this.idZone + ") - " + this.adresse + " [" + this.horaires + "] - " + gen;
    }
}