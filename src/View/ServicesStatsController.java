package View;

import Service.LieuStatService;
import models.Coupure;
import models.LieuRepli;
import models.Utilisateur;

import java.util.ArrayList;

public class ServicesStatsController {
    private LieuStatService service;

    public ServicesStatsController(LieuStatService service) {
        this.service = service;
    }

    public ArrayList<LieuRepli> rechercherLieux(String idZone, boolean avecGenerateur, boolean ouvertMaintenant) {
        return this.service.filtrerLieux(idZone, avecGenerateur, ouvertMaintenant);
    }

    public int[] getStatsParType(ArrayList<Coupure> coupures) {
        return this.service.compterCoupuresParType(coupures);
    }

    public int getNbCoupuresZone(ArrayList<Coupure> coupures, String idZone) {
        return this.service.compterCoupuresPourZone(coupures, idZone);
    }

    public ArrayList<Utilisateur> getClassementFiabilite(ArrayList<Utilisateur> utilisateurs) {
        return this.service.classementFiabilite(utilisateurs);
    }
}