package models;

//Elle relie un Appareil a son temps d'utilisation quotidien (-heuresParJour)
//fournit l'attribut derive -/consommationMensuelle en appelant polymorphiquement appareil.calculerConsommationMensuelle(heuresParJour)
//Règle de gestion RG12 : Validation stricte des heures saisies (entre 0 exclus et 24 inclus).
public class LigneChecklist {
    private Appareil appareil;
    private double heuresParJour;

    public LigneChecklist(Appareil appareil, double heuresParJour) {
        // Contrôle de validité (RG12) avant de créer l'objet
        if (appareil == null) {
            throw new IllegalArgumentException("L'appareil ne peut pas être nul.");
        }
        if (heuresParJour <= 0 || heuresParJour > 24) {
            // Lève une exception interceptée ensuite par l'interface graphique pour afficher une alerte
            throw new IllegalArgumentException("La durée d'utilisation doit être entre 0 et 24h (RG12).");
        }
        this.appareil = appareil;
        this.heuresParJour = heuresParJour;
    }

    // Attribut derive /consommationMensuelle du diagramme de classes
    // Java appelle automatiquement la bonne méthode (Standard ou Thermique) selon le type réel de l'objet
    public double getConsommationMensuelle() {
        return appareil.calculerConsommationMensuelle(heuresParJour);
    }

    //Getters & Setters
    public Appareil getAppareil() {return appareil;}
    public double getHeuresParJour() {return heuresParJour;}
    public void setAppareil(Appareil appareil) {this.appareil = appareil;}
    public void setHeuresParJour(double heuresParJour) {
        if (heuresParJour <= 0 || heuresParJour > 24) {
            throw new IllegalArgumentException("La durée d'utilisation doit être entre 0 et 24h (RG12).");
        }
        this.heuresParJour = heuresParJour;
    }
}
