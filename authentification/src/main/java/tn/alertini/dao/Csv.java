package tn.alertini.dao;

import java.io.*;
import java.nio.file.*;
import java.util.List;

final class Csv {
    static List<String[]> lire(Path f) {
        if (!Files.exists(f)) return List.of();
        try {
            return Files.readAllLines(f).stream().filter(l -> !l.isBlank())
                    .map(l -> l.split(";", -1)).toList();
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    static void ecrire(Path f, List<String> lignes) {
        try {
            Files.createDirectories(f.getParent());
            Files.write(f, lignes);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
