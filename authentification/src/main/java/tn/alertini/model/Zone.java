package tn.alertini.model;

public class Zone {
    private final int idZone;
    private final String gouvernorat, delegation, quartier;
    private final int dureeMoyenneMin;

    public Zone(int idZone, String gouvernorat, String delegation, String quartier, int dureeMoyenneMin) {
        this.idZone = idZone;
        this.gouvernorat = gouvernorat;
        this.delegation = delegation;
        this.quartier = quartier;
        this.dureeMoyenneMin = dureeMoyenneMin;
    }
    public int getIdZone() { return idZone; }
    public String getGouvernorat() { return gouvernorat; }
    public String getDelegation() { return delegation; }
    public String getQuartier() { return quartier; }
    public int getDureeMoyenneMin() { return dureeMoyenneMin; }
    @Override public String toString() { return quartier; }
}