package models;

//herite d'Appareil et integre l'attribut -coefficientEte qui majore le calcul de consommation
public class AppareilThermique extends Appareil {
    //Attribut spécifique aux appareils thermiques
    private double coefficientEte;

    //constructeur
    public AppareilThermique(int idAppareil, String nom, double puissanceW, double coefficientEte) {
        super(idAppareil, nom, puissanceW); // Initialisation de la partie héritée
        if (coefficientEte <= 0) {
            throw new IllegalArgumentException("Le coefficient d'été doit être strictement positif.");
        }
        this.coefficientEte = coefficientEte;
    }

    //redifinition de la methode abstraite du classe Appareil (polymorphique)
    @Override
    public double calculerConsommationMensuelle(double heuresParJour) {
        if (heuresParJour < 0 || heuresParJour > 24) {
            throw new IllegalArgumentException("Le nombre d'heures par jour doit être compris entre 0 et 24.");
        }
        double consoBase = (this.puissanceW * heuresParJour * 30.0) / 1000.0;
        return consoBase * this.coefficientEte;
    }

    public double getCoefficientEte() {
        return coefficientEte;
    }

    public void setCoefficientEte(double coefficientEte) {
        if (coefficientEte <= 0) {
            throw new IllegalArgumentException("Le coefficient d'été doit être strictement positif.");
        }
        this.coefficientEte = coefficientEte;
    }
}
