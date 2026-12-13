package View;

import Service.CoupureService;
import models.Coupure;
import models.CoupureImprevue;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public final class AlertesController {
    private final CoupureService service;
    private final int citoyen;
    private final int zone;
    private final boolean admin;
    public AlertesController(CoupureService service, int citoyen, int zone, boolean admin) {
        this.service = service;
        this.citoyen = citoyen;
        this.zone = zone;
        this.admin = admin;
        chargerLieux();
    }
    // Les valeurs proviennent du csv existant du membre 1.
    private final java.util.Map<Integer, List<String>> lieux = new java.util.LinkedHashMap<>();
    private void chargerLieux() {
        try (var lignes = java.nio.file.Files.lines(Path.of("data", "zones.csv"))) {
            lignes.map(l -> l.split(";", -1)).filter(c -> c.length >= 4 && c[0].strip().matches("[0-9]+"))
                    .forEach(c -> lieux.put(Integer.parseInt(c[0].strip()), List.of(c[1].strip(), c[2].strip(), c[3].strip())));
        } catch (java.io.IOException e) { throw new IllegalArgumentException("Lecture de zones.csv impossible.", e); }
    }
    public int zoneInitiale() { return zone; }
    public String nomQuartier() { return lieu(zone).get(2); }
    private List<String> lieu(int id) { return lieux.getOrDefault(id, List.of("", "", "Zone " + id)); }
    public String quartier(int id) { return lieu(id).get(2); }
    public List<String> regions() { return lieux.values().stream().map(l -> l.get(0)).distinct().sorted().toList(); }
    public List<String> villes(String region) {
        return lieux.values().stream().filter(l -> region == null || l.get(0).equals(region))
                .map(l -> l.get(1)).distinct().sorted().toList();
    }
    public String region(int id) { return lieu(id).get(0); }
    public String ville(int id) { return lieu(id).get(1); }
    public List<Integer> quartiers(String region, String ville) {
        return lieux.keySet().stream().filter(id -> correspond(id, region, ville)).toList();
    }
    private boolean correspond(int id, String region, String ville) {
        return (region == null || region(id).equals(region)) && (ville == null || ville(id).equals(ville));
    }
    public String periode(Coupure c, LocalDateTime instant) {
        if (instant.isBefore(c.getDebut())) return "À venir";
        return c.estActive(instant) ? "En cours" : "Terminées";
    }
    public List<Coupure> rechercher(String region, String ville, Integer quartier, String categorie) {
        var instant = service.maintenant();
        return service.toutesLesCoupures().stream()
                .filter(c -> quartier == null || c.getIdZone() == quartier)
                .filter(c -> correspond(c.getIdZone(), region, ville))
                .filter(c -> "Toutes".equals(categorie) || periode(c, instant).equals(categorie))
                .sorted(java.util.Comparator.comparing(Coupure::getDebut).reversed()).toList();
    }
    public String contribuer(int cible, String remarque) { return service.signalerOuConfirmer(citoyen, cible, remarque); }
    public int confirmations(Coupure c) { return service.confirmations(c); }
    public boolean estAdmin() { return admin; }
    public LocalDateTime maintenant() { return service.maintenant().withNano(0); }
    public List<Coupure> lister() { return service.getCoupuresParZone(zone); }
    public List<Coupure> enCours() {
        LocalDateTime instant = service.maintenant();

        return lister().stream()
                .filter(coupure -> coupure.estActive(instant))
                .toList();
    }
    public String statut() { return service.getStatutZone(zone); }
    public String estimation(Coupure c) { return service.estimation(c); }
    private LocalDateTime lireHeure(String texte) {
        try { return LocalDateTime.parse(texte.strip().replace(' ', 'T')); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Format attendu : 2026-12-10 18:30."); }
    }
    public String signaler(String debut, String remarque) {
        Coupure c = service.signaler(citoyen, zone, lireHeure(debut), remarque);
        return "Signalement enregistré • n° " + c.getIdCoupure();
    }
    public String confirmer(Coupure c) {
        return service.confirmerActive(citoyen, c.getIdZone(), c.getIdCoupure());
    }
    public String terminer(Coupure c, String heure) {
        long duree = service.signalerRetourCourant(citoyen, c.getIdZone(), c.getIdCoupure(), lireHeure(heure));
        return "Retour enregistré • durée : " + duree + " min";
    }
    public String importer(Path path) {
        if (!admin) throw new IllegalArgumentException("Import réservé à l’administrateur.");
        var rapport = service.importerCsv(path);
        return rapport.importees() + " ligne(s) importée(s).\n" + String.join("\n", rapport.erreurs());
    }
}
