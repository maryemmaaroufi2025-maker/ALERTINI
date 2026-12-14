package Service;

import models.Coupure;

import models.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;



public final class CoupureService {
    public record RapportImport(int importees, List<String> erreurs) {
        public RapportImport { erreurs = List.copyOf(erreurs); }
    }
    public record AlerteZone(int idZone, int auteur, String message) {}
    private final Map<Integer,Integer> moyennes;
    private final ArrayList<Coupure> coupures = new ArrayList<>();
    private final List<AlerteZone> alertes = new ArrayList<>();
    private final Clock horloge;
    public CoupureService(Map<Integer,Integer> moyennes, Clock horloge) {
        this.moyennes = Map.copyOf(moyennes);
        this.horloge = Objects.requireNonNull(horloge);
    }
    private final Map<Integer, Set<Integer>> temoinsOfficiels = new HashMap<>();

    public List<Coupure> toutesLesCoupures() { return List.copyOf(coupures); }

    public int confirmations(Coupure c) {
        if (c instanceof CoupureImprevue i) return i.getNbConfirmations();
        return temoinsOfficiels.getOrDefault(c.getIdCoupure(), Set.of()).size();
    }

    public String confirmerActive(int acteur, int zone, int id) {
        Coupure c = getCoupuresParZone(zone).stream()
                .filter(x -> x.getIdCoupure() == id && x.estActive(maintenant())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cette coupure n’est pas en cours."));
        if (c instanceof CoupureImprevue) c = confirmer(acteur, zone, id);
        else if (!temoinsOfficiels.computeIfAbsent(id, cle -> new HashSet<>()).add(acteur))
            throw new IllegalArgumentException("Tu as déjà confirmé cette coupure.");
        return c.getStatut() + " · " + confirmations(c) + " confirmation(s)";
    }

    public String signalerOuConfirmer(int acteur, int zone, String remarque) {
        if (zone <= 0) throw new IllegalArgumentException("Choisis le quartier concerné.");
        LocalDateTime instant = maintenant();
        var actives = getCoupuresParZone(zone).stream().filter(c -> c.estActive(instant)).toList();
        if (actives.size() > 1) throw new IllegalArgumentException("Plusieurs coupures en cours : sélectionne la bonne puis « Chez moi aussi ».");
        if (actives.size() == 1) return confirmerActive(acteur, zone, actives.get(0).getIdCoupure());
        return "Premier signalement enregistré · n° " + signaler(acteur, zone, instant, remarque).getIdCoupure();
    }

    public LocalDateTime maintenant() { return LocalDateTime.now(horloge); }
    public List<Coupure> getCoupuresParZone(int zone) {
        return coupures.stream().filter(c -> c.getIdZone() == zone).toList();
    }
    public String getStatutZone(int zone) {
        return getCoupuresParZone(zone).stream().filter(c -> c.estActive(maintenant()))
                .map(Coupure::getStatut).findFirst().orElse("Aucune coupure active");
    }
    public List<AlerteZone> getAlertes() { return List.copyOf(alertes); }
    private int moyenne(int zone) {
        Integer valeur = moyennes.get(zone);
        if (valeur == null || valeur <= 0) throw new IllegalArgumentException("Zone inconnue ou durée moyenne invalide.");
        return valeur;
    }
    private void notifier(int zone, int auteur, Notifiable source) {
        alertes.add(new AlerteZone(zone, auteur, source.genererAlerte()));
    }
    public CoupureImprevue signaler(int citoyen, int zone, LocalDateTime debut, String remarque) {
        int duree = moyenne(zone);
        if (debut == null || debut.isAfter(maintenant())) throw new IllegalArgumentException("Début absent ou futur.");
        for (Coupure c : getCoupuresParZone(zone)) {
            if (!c.getDebut().isAfter(maintenant()) && (c.getFin() == null || c.getFin().isAfter(debut)))
                throw new IllegalArgumentException("Cette période recouvre une coupure déjà enregistrée.");
        }
        int id = 1;
        Set<Integer> ids = new HashSet<>();
        for (Coupure c : coupures) ids.add(c.getIdCoupure());
        while (ids.contains(id)) id++;
        CoupureImprevue nouvelle = new CoupureImprevue(id, zone, debut, citoyen, remarque, duree);
        coupures.add(nouvelle);
        notifier(zone, citoyen, nouvelle);
        return nouvelle;
    }
    private CoupureImprevue chercher(int id, int zone) {
        for (Coupure c : getCoupuresParZone(zone))
            if (c.getIdCoupure() == id && c instanceof CoupureImprevue imprevue) return imprevue;
        throw new IllegalArgumentException("Choisissez une coupure imprévue de votre zone.");
    }
    public CoupureImprevue confirmer(int citoyen, int zone, int id) {
        CoupureImprevue c = chercher(id, zone);
        LocalDateTime heure = maintenant();
        c.ajouterConfirmation(citoyen, heure);
        if (c.peutEtreConfirmee() && !(c instanceof CoupureImprevueConfirmee)) {
            CoupureImprevueConfirmee confirmee = new CoupureImprevueConfirmee(c, heure);
            coupures.set(coupures.indexOf(c), confirmee);
            notifier(zone, citoyen, confirmee);
            return confirmee;
        }
        return c;
    }
    public long signalerRetourCourant(int citoyen, int zone, int id, LocalDateTime retour) {
        if (citoyen <= 0 || retour == null || retour.isAfter(maintenant())) throw new IllegalArgumentException("Citoyen ou heure de retour invalide.");
        CoupureImprevue c = chercher(id, zone);
        c.terminer(retour);
        notifier(zone, citoyen, c);
        return c.getDureeMinutes();
    }
    public String estimation(Estimable c) {
        return c.estimerDebut() + " → " + c.estimerFin();
    }
    public RapportImport importerCsv(Path fichier) {
        int nombre = 0;
        List<String> erreurs = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(fichier)) {
            String entete = in.readLine();
            if (entete == null || !entete.replace("\uFEFF","").strip().equals("idCoupure;idZone;debut;fin;motif"))
                return new RapportImport(0, List.of("Ligne 1 : en-tête invalide."));
            String ligne;
            int numero = 1;
            while ((ligne = in.readLine()) != null) {
                numero++;
                if (ligne.isBlank()) continue;
                try {
                    // Les quatre premiers champs ont un format fixe. Le motif peut contenir un point-virgule.
                    String[] champs = ligne.split(";", 5);
                    if (champs.length != 5) throw new IllegalArgumentException("Cinq champs attendus.");
                    String domaine = champs[4].strip().toLowerCase(Locale.ROOT);
                    if (domaine.startsWith("eau potable") || domaine.startsWith("travaux de voirie"))
                        throw new IllegalArgumentException("Hors réseau électrique.");
                    int id = Integer.parseInt(champs[0].strip());
                    int zone = Integer.parseInt(champs[1].strip());
                    moyenne(zone);
                    if (coupures.stream().anyMatch(c -> c.getIdCoupure() == id)) throw new IllegalArgumentException("Identifiant déjà chargé.");
                    coupures.add(new CoupureOfficielle(id, zone, LocalDateTime.parse(champs[2].strip()),
                            LocalDateTime.parse(champs[3].strip()), champs[4]));
                    nombre++;
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    erreurs.add("Ligne " + numero + " : " + e.getMessage());
                }
            }
        } catch (IOException e) { erreurs.add("Lecture impossible : " + fichier); }
        return new RapportImport(nombre, erreurs);
    }



}
