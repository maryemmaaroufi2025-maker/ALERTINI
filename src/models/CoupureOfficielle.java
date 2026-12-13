package models;

import java.time.LocalDateTime;

public final class CoupureOfficielle extends Coupure {
    private final LocalDateTime fin;
    private final String motif;
    public CoupureOfficielle(int id, int zone, LocalDateTime debut, LocalDateTime fin, String motif) {
        super(id, zone, debut);
        if (fin == null || !fin.isAfter(debut)) throw new IllegalArgumentException("Fin antérieure ou égale au début.");
        if (motif == null || motif.isBlank()) throw new IllegalArgumentException("Motif requis.");
        this.fin = fin;
        this.motif = motif.strip();
    }
    public String getMotif() { return motif; }
    public LocalDateTime getFin() { return fin; }
    public LocalDateTime estimerFin() { return fin; }
    public String getStatut() { return "Officielle"; }


}
