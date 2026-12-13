package models;

public abstract class Appareil {
    //Attributs
    //protected = accessibles directement dans les classes filles
    protected int idAppareil;
    protected String nom;
    protected double puissanceW;

    //constructeur appelé par les classes filles via super(...)
    public Appareil(int idAppareil, String nom, double puissanceW) {
        if (puissanceW <= 0) {
            throw new IllegalArgumentException("La puissance de l'appareil doit être strictement positive (RG12).");
        }
        this.idAppareil = idAppareil;
        this.nom = nom;
        this.puissanceW = puissanceW;
    }

    //methode abstraite (Polymorphisme)
    public abstract double calculerConsommationMensuelle(double heuresParJour);

    // Getters & Setters
    public int getIdAppareil() {return idAppareil;}
    public void setIdAppareil(int idAppareil) {this.idAppareil = idAppareil;}
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}
    public double getPuissanceW() {return puissanceW;}
    public void setPuissanceW(double puissanceW) {
        if (puissanceW <= 0) {
            throw new IllegalArgumentException("La puissance doit être strictement positive.");
        }
        this.puissanceW = puissanceW;
    }

    @Override
    public String toString() {
        return nom + " (" + puissanceW + " W)";
    }
}
