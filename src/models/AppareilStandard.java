package models;

//herite d'Appareil et calcule la consommation electrique mensuelle en kWh sur 30 jours
public class AppareilStandard extends Appareil{
    public AppareilStandard(int idAppareil, String nom, double puissanceW) {
        // Appel au constructeur de la classe mère Appareil
        super(idAppareil, nom, puissanceW);
    }

    // Implémentation concrète de la méthode abstraite de la classe mère
    @Override
    public double calculerConsommationMensuelle(double heuresParJour) {
        if (heuresParJour < 0 || heuresParJour > 24) {
            throw new IllegalArgumentException("Le nombre d'heures par jour doit être compris entre 0 et 24.");
        }
        // Division par 1000.0 pour convertir les Watts en kiloWatts (kW), puis x 30 jours
        return (this.puissanceW * heuresParJour * 30.0) / 1000.0;
    }
}
