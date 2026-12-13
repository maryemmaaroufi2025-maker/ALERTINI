package models;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
public abstract class Coupure implements Estimable{
    private final int idCoupure;
    private final int idZone;
    private final LocalDateTime debut;

    //les identifiants

    protected Coupure(int idCoupure, int idZone, LocalDateTime debut) {
        if (idCoupure <= 0 || idZone <= 0) throw new IllegalArgumentException("Identifiant invalide.");
        this.idCoupure = idCoupure;
        this.idZone = idZone;
        this.debut = Objects.requireNonNull(debut, "Début requis.");
    }

    public abstract LocalDateTime getFin();
    public abstract String getStatut();
    public LocalDateTime estimerDebut() { return debut; }


    public boolean estActive(LocalDateTime heure) {
        return !heure.isBefore(debut) && (getFin() == null || heure.isBefore(getFin()));
    }
    public Long getDureeMinutes() {
        return getFin() == null ? null : Duration.between(debut, getFin()).toMinutes();
    }

    @Override public String toString() {
        return "#" + idCoupure + " • " + getStatut() + " • " + debut;
    }
    public int getIdCoupure() {
        return idCoupure;
    }
    public int getIdZone() {
        return idZone;
    }
    public LocalDateTime getDebut() {
        return debut;
    }
}
