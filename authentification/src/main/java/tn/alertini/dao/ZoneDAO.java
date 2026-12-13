package tn.alertini.dao;

import java.nio.file.Path;
import java.util.List;
import tn.alertini.model.Zone;

public class ZoneDAO {
    private static final Path FICHIER = Path.of("data", "zones.csv");

    public List<Zone> lister() {
        return Csv.lire(FICHIER).stream().map(c -> new Zone(Integer.parseInt(c[0]), c[1], c[2], c[3],
                Integer.parseInt(c[4]))).toList();
    }
    public Zone chercher(int id) {
        return lister().stream().filter(z -> z.getIdZone() == id).findFirst().orElse(null);
    }
}
