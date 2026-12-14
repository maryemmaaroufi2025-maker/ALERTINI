package models;

import java.time.LocalDateTime;

public final class CoupureImprevueConfirmee extends CoupureImprevue {
    private final LocalDateTime heureConfirmation;
    public CoupureImprevueConfirmee(CoupureImprevue origine, LocalDateTime heure) {
        super(origine);
        if (!origine.peutEtreConfirmee() || heure == null) throw new IllegalArgumentException("Trois confirmations requises.");
        heureConfirmation = heure;
    }
    public LocalDateTime getHeureConfirmation() { return heureConfirmation; }
    public String getStatut() { return getFin() == null ? "Confirmée" : "Terminée"; }
    public LocalDateTime estimerFin() {
        // Marge de démonstration uniquement tant que l'incident reste ouvert.
        return getFin() == null ? super.estimerFin().plusMinutes(15) : getFin();
    }


}
