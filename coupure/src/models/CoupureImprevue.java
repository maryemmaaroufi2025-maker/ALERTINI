package models;
import java.time.LocalDateTime;
import java.util.*;

public  class CoupureImprevue  extends Coupure implements Notifiable{
    private final int signaleur;
    private final String remarque;
    private final int dureeMoyenneMin;
    private final Map<Integer, LocalDateTime> confirmations = new LinkedHashMap<>();
    private LocalDateTime fin;

    public CoupureImprevue(int id, int zone, LocalDateTime debut, int signaleur, String remarque, int moyenne) {
        super(id, zone, debut);
        if (signaleur <= 0 || moyenne <= 0) throw new IllegalArgumentException("Citoyen ou durée moyenne invalide.");
        this.signaleur = signaleur;
        this.remarque = remarque == null ? "" : remarque.strip();
        this.dureeMoyenneMin = moyenne;
    }
    protected CoupureImprevue(CoupureImprevue origine) {
        this(origine.getIdCoupure(), origine.getIdZone(), origine.getDebut(),
                origine.signaleur, origine.remarque, origine.dureeMoyenneMin);
        confirmations.putAll(origine.confirmations);
        fin = origine.fin;
    }
    public void ajouterConfirmation(int citoyen, LocalDateTime date) {
        if (citoyen <= 0 || citoyen == signaleur) throw new IllegalArgumentException("Un autre citoyen doit confirmer.");
        if (fin != null || date == null || date.isBefore(getDebut())) throw new IllegalArgumentException("Confirmation impossible à cette heure.");
        if (confirmations.putIfAbsent(citoyen, date) != null) throw new IllegalArgumentException("Confirmation déjà enregistrée.");
    }
    public boolean peutEtreConfirmee() { return confirmations.size() >= 3; }
    public int getNbConfirmations() { return confirmations.size(); }
    public int getSignaleur() { return signaleur; }
    public String getRemarque() { return remarque; }
    public Map<Integer, LocalDateTime> getConfirmations() { return Map.copyOf(confirmations); }
    public void terminer(LocalDateTime retour) {
        if (fin != null || retour == null || retour.isBefore(getDebut())
                || confirmations.values().stream().anyMatch(date -> date.isAfter(retour)))
            throw new IllegalArgumentException("Heure de retour incohérente ou coupure déjà terminée.");
        fin = retour;
    }
    public LocalDateTime getFin() { return fin; }
    public LocalDateTime estimerFin() { return fin == null ? getDebut().plusMinutes(dureeMoyenneMin) : fin; }
    public String getStatut() { return fin == null ? "Signalée" : "Terminée"; }
    public String genererAlerte() { return "Zone " + getIdZone() + " • Coupure " + getIdCoupure() + " • " + getStatut(); }

}
