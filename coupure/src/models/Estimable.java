package models;

import java.time.LocalDateTime;

public interface Estimable {
    LocalDateTime estimerDebut();
    LocalDateTime estimerFin();
}
