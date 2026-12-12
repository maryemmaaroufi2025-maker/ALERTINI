package models;

import java.util.ArrayList;
import java.util.List;

public class Checklist implements Notifiable {
    private double quotaMensuel;
    private List<LigneChecklist> lignes;

    //constructeur non param
    public Checklist() {
        this.quotaMensuel = 350.0; // Règle de gestion RG6
        this.lignes = new ArrayList<>();
    }
    //constructeur param
    public Checklist(double quotaMensuel) {
        if (quotaMensuel <= 0) {
            throw new IllegalArgumentException("Le quota mensuel doit être strictement positif.");
        }
        this.quotaMensuel = quotaMensuel;
        this.lignes = new ArrayList<>();
    }

    public void ajouterLigne(LigneChecklist ligne) {
        if (ligne != null) {
            this.lignes.add(ligne);
        }
    }

    public void supprimerLigne(LigneChecklist ligne) {
        this.lignes.remove(ligne);
    }

    // Parcourt toutes les lignes et additionne leurs consommations mensuelles
    public double calculerTotal() {
        double total = 0.0;
        for (LigneChecklist ligne : lignes) {
            total += ligne.getConsommationMensuelle(); // Appel polymorphique
        }
        return total;
    }

    // Calcule le pourcentage d'atteinte du quota
    public double calculerPourcentage() {
        return (calculerTotal() / this.quotaMensuel) * 100.0;
    }

    public boolean estEnDepassement() {
        return calculerTotal() > this.quotaMensuel;
    }

    @Override
    public String genererAlerte() {
        double total = calculerTotal();
        double pourcentage = calculerPourcentage();

        if (pourcentage >= 100.0) {
            return String.format("ALERTE DÉPASSEMENT : Vous avez atteint %.1f kWh (%.0f%% du quota de %.0f kWh).",
                    total, pourcentage, quotaMensuel);
        } else if (pourcentage >= 80.0) {
            return String.format("AVERTISSEMENT PRÉVENTIF : Vous approchez du seuil avec %.1f kWh (%.0f%% du quota de %.0f kWh).",
                    total, pourcentage, quotaMensuel);
        } else {
            return String.format("Consommation maîtrisée : %.1f kWh (%.0f%% du quota mensuel).",
                    total, pourcentage);
        }
    }

    //Getters & Setters
    public double getQuotaMensuel() {return quotaMensuel;}
    public List<LigneChecklist> getLignes() {return lignes;}
    public void setQuotaMensuel(double quotaMensuel) {
        if (quotaMensuel <= 0) {
            throw new IllegalArgumentException("Le quota mensuel doit être strictement positif.");
        }
        this.quotaMensuel = quotaMensuel;
    }
}
